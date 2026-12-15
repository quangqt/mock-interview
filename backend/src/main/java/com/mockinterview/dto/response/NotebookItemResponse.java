package com.mockinterview.dto.response;

import com.mockinterview.entity.enums.NotebookItemType;

import java.time.Instant;
import java.util.UUID;

public record NotebookItemResponse(UUID id, NotebookItemType type, String text, String wrongForm, String meaning,
                                   String example, String sourceSentence, UUID sourceSessionId, int box,
                                   boolean mastered, Instant dueAt, int reviewCount, int lapses, Instant createdAt) {
}
