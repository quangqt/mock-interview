package com.mockinterview.service;

import com.mockinterview.ai.LlmGateway;
import com.mockinterview.constant.ReviewConstants;
import com.mockinterview.dto.ai.ReadingPassage;
import com.mockinterview.dto.ai.ReadingPrompt;
import com.mockinterview.dto.response.ReadingResponse;
import com.mockinterview.entity.NotebookItem;
import com.mockinterview.entity.enums.EnglishLevel;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import com.mockinterview.mapper.NotebookItemMapper;
import com.mockinterview.repository.NotebookItemRepository;
import com.mockinterview.util.TextUtils;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

/** Reading practice: an AI passage built around notebook items (due first, then the newest). */
@ApplicationScoped
public class ReadingService {

    @Inject
    NotebookItemRepository itemRepository;

    @Inject
    NotebookItemMapper mapper;

    @Inject
    PromptFactory promptFactory;

    @Inject
    LlmGateway llmGateway;

    public ReadingResponse generate(EnglishLevel level, LanguageCode explanationLanguage) {
        EnglishLevel chosen = level == null ? EnglishLevel.B1 : level;
        var items = QuarkusTransaction.requiringNew().call(() -> mapper.toResponseList(pickItems()));
        ReadingPrompt prompt = promptFactory.reading(chosen, items, explanationLanguage);
        ReadingPassage passage = llmGateway.writeReading(prompt);
        if (passage == null || TextUtils.isBlank(passage.passage())) {
            throw new AppException(ErrorCode.LLM_BAD_RESPONSE);
        }
        return new ReadingResponse(TextUtils.orEmpty(passage.title()), passage.passage().trim(),
                TextUtils.trimToNull(passage.translation()), items);
    }

    private List<NotebookItem> pickItems() {
        int max = ReviewConstants.READING_MAX_ITEMS;
        Map<UUID, NotebookItem> picked = new LinkedHashMap<>();
        Stream.concat(itemRepository.findDue(Instant.now(), max).stream(), itemRepository.findRecent(max).stream())
                .forEach(i -> picked.putIfAbsent(i.getId(), i));
        return picked.values().stream().limit(max).toList();
    }
}
