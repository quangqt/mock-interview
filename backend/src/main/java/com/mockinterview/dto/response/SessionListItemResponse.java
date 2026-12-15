package com.mockinterview.dto.response;

import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.entity.enums.SessionStatus;

import java.time.Instant;
import java.util.UUID;

public record SessionListItemResponse(UUID id, PracticeMode mode, String title, LanguageCode language,
                                      SessionStatus status, Integer overallScore, Boolean passed, long answeredCount,
                                      int totalTurns, Instant createdAt) {
}
