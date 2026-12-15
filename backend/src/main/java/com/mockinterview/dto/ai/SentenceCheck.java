package com.mockinterview.dto.ai;

/** JSON returned by the tutor for a practice sentence. */
public record SentenceCheck(Boolean correct, Integer score, String corrected, String feedback) {
}
