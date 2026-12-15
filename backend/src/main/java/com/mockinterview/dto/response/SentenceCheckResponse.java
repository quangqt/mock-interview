package com.mockinterview.dto.response;

import com.mockinterview.entity.enums.ReviewGrade;

/** AI verdict on a practice sentence, with the grade the UI pre-selects. */
public record SentenceCheckResponse(boolean correct, int score, String corrected, String feedback,
                                    ReviewGrade suggestedGrade) {
}
