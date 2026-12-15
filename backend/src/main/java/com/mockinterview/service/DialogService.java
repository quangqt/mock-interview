package com.mockinterview.service;

import com.mockinterview.ai.LlmGateway;
import com.mockinterview.constant.LlmConstants;
import com.mockinterview.constant.MessageKeys;
import com.mockinterview.dto.ai.DialogTranslation;
import com.mockinterview.dto.ai.DialogTranslationPrompt;
import com.mockinterview.dto.response.DialogResponse;
import com.mockinterview.dto.response.DialogTopicsResponse;
import com.mockinterview.entity.DialogLine;
import com.mockinterview.entity.SampleDialog;
import com.mockinterview.entity.enums.DialogTopic;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import com.mockinterview.i18n.MessageService;
import com.mockinterview.i18n.SupportedLocale;
import com.mockinterview.mapper.DialogMapper;
import com.mockinterview.repository.SampleDialogRepository;
import com.mockinterview.util.TextUtils;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Sample dialogues: no model call except a one-time translation per dialogue, which is stored. */
@ApplicationScoped
public class DialogService extends BaseService<SampleDialog, SampleDialogRepository> {

    @Inject
    SampleDialogRepository repository;

    @Inject
    DialogImportService importService;

    @Inject
    DialogMapper mapper;

    @Inject
    LlmGateway llmGateway;

    @Inject
    MessageService messages;

    @Override
    protected SampleDialogRepository repository() {
        return repository;
    }

    @Transactional
    public DialogTopicsResponse topics() {
        Map<DialogTopic, Long> counts = repository.countByTopic();
        List<DialogTopicsResponse.TopicCount> topics = Arrays.stream(DialogTopic.values()).filter(counts::containsKey)
                .map(t -> new DialogTopicsResponse.TopicCount(t, counts.get(t))).toList();
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        return new DialogTopicsResponse(total > 0 || importService.hasDataFile(), importService.isImporting(), total, topics);
    }

    /** A random dialogue of the topic (any topic when null). */
    @Transactional
    public DialogResponse random(DialogTopic topic) {
        Map<DialogTopic, Long> counts = repository.countByTopic();
        DialogTopic chosen = topic != null ? topic : randomTopic(counts);
        long count = chosen == null ? 0 : counts.getOrDefault(chosen, 0L);
        if (count == 0) {
            throw new AppException(ErrorCode.DIALOGS_NOT_LOADED);
        }
        int position = ThreadLocalRandom.current().nextInt((int) count);
        return repository.findByTopicAt(chosen, position).map(mapper::toResponse)
                .orElseThrow(() -> new AppException(ErrorCode.DIALOG_NOT_FOUND));
    }

    /** Translates once (model call outside any transaction), then stores and returns the dialogue. */
    public DialogResponse translate(UUID id) {
        DialogResponse current = QuarkusTransaction.requiringNew().call(() -> mapper.toResponse(findOrThrow(id)));
        if (current.translated()) {
            return current;
        }
        DialogTranslation result = llmGateway.translateDialog(prompt(current));
        if (result == null || result.translations() == null) {
            throw new AppException(ErrorCode.LLM_BAD_RESPONSE);
        }
        return QuarkusTransaction.requiringNew().call(() -> store(id, result.translations()));
    }

    private DialogTranslationPrompt prompt(DialogResponse d) {
        String lines = d.lines().stream().map(l -> String.format(LlmConstants.DIALOG_LINE, l.order(), l.speaker(), l.text()))
                .collect(Collectors.joining("\n"));
        String target = messages.get(MessageKeys.LANGUAGE_NAME_PREFIX + LanguageCode.VI.name(), SupportedLocale.EN.locale());
        return new DialogTranslationPrompt(target, d.lines().size(), lines);
    }

    private DialogResponse store(UUID id, List<String> translations) {
        SampleDialog dialog = findOrThrow(id);
        List<DialogLine> lines = dialog.getLines();
        IntStream.range(0, Math.min(lines.size(), translations.size()))
                .forEach(i -> lines.get(i).setTranslation(TextUtils.trimToNull(translations.get(i))));
        dialog.setTranslated(lines.stream().allMatch(l -> l.getTranslation() != null));
        return mapper.toResponse(dialog);
    }

    private DialogTopic randomTopic(Map<DialogTopic, Long> counts) {
        List<DialogTopic> present = counts.keySet().stream().toList();
        return present.isEmpty() ? null : present.get(ThreadLocalRandom.current().nextInt(present.size()));
    }
}
