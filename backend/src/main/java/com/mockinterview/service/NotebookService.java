package com.mockinterview.service;

import com.mockinterview.constant.ReviewConstants;
import com.mockinterview.dto.request.SaveNotebookItemRequest;
import com.mockinterview.dto.response.NotebookStatsResponse;
import com.mockinterview.entity.NotebookItem;
import com.mockinterview.entity.enums.NotebookItemType;
import com.mockinterview.policy.SchedulingPolicy;
import com.mockinterview.repository.NotebookItemRepository;
import com.mockinterview.repository.ReviewLogRepository;
import com.mockinterview.util.TextUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** The learner's notebook: save (idempotent), list, delete, stats. */
@ApplicationScoped
public class NotebookService extends BaseService<NotebookItem, NotebookItemRepository> {

    private static final String MISTAKE_KEY_SEPARATOR = " <- ";

    @Inject
    NotebookItemRepository itemRepository;

    @Inject
    ReviewLogRepository logRepository;

    @Inject
    SchedulingPolicy schedulingPolicy;

    @Override
    protected NotebookItemRepository repository() {
        return itemRepository;
    }

    /** Result of a save: created = false when the same item was already in the notebook. */
    public record SaveResult(NotebookItem item, boolean created) {
    }

    @Transactional
    public SaveResult save(SaveNotebookItemRequest request) {
        String key = keyOf(request);
        return itemRepository.findByNormalizedText(key)
                .map(existing -> new SaveResult(existing, false))
                .orElseGet(() -> new SaveResult(save(newItem(request, key)), true));
    }

    @Transactional
    public List<NotebookItem> list(NotebookItemType type, String query) {
        return itemRepository.search(type, query, ReviewConstants.NOTEBOOK_LIST_LIMIT);
    }

    @Transactional
    public void remove(UUID id) {
        logRepository.deleteByItem(findOrThrow(id).getId());
        delete(id);
    }

    @Transactional
    public NotebookStatsResponse stats() {
        Map<NotebookItemType, Long> byType = new EnumMap<>(NotebookItemType.class);
        Arrays.stream(NotebookItemType.values()).forEach(t -> byType.put(t, itemRepository.countByType(t)));
        return new NotebookStatsResponse(itemRepository.count(), itemRepository.countDue(Instant.now()),
                itemRepository.countMastered(schedulingPolicy.masteredBox()), byType);
    }

    private NotebookItem newItem(SaveNotebookItemRequest r, String key) {
        NotebookItem item = new NotebookItem();
        item.setType(r.type());
        item.setText(r.text().trim());
        item.setNormalizedText(key);
        item.setWrongForm(TextUtils.trimToNull(r.wrongForm()));
        item.setMeaning(TextUtils.trimToNull(r.meaning()));
        item.setExample(TextUtils.trimToNull(r.example()));
        item.setSourceSentence(TextUtils.trimToNull(r.sourceSentence()));
        item.setSourceSessionId(r.sessionId());
        item.setSourceTurnId(r.turnId());
        item.setDueAt(Instant.now());
        return item;
    }

    /** A mistake is identified by correction + wrong form, so "I went" as a phrase and as a fix stay separate. */
    private String keyOf(SaveNotebookItemRequest r) {
        String raw = r.type() == NotebookItemType.MISTAKE ? r.text() + MISTAKE_KEY_SEPARATOR + r.wrongForm() : r.text();
        return TextUtils.normalizeKey(raw, ReviewConstants.MAX_NORMALIZED_LENGTH);
    }
}
