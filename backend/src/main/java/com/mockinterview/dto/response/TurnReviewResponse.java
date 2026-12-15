package com.mockinterview.dto.response;

import com.mockinterview.entity.enums.TurnStage;
import com.mockinterview.entity.json.LanguageFeedback;

import java.util.List;

/** A turn after evaluation: score, feedback, technical check, the answer to use next time and the English feedback card. */
public record TurnReviewResponse(
        int order,
        TurnStage stage,
        String message,
        String messageTranslation,
        String answer,
        boolean spoken,
        Integer score,
        String feedback,
        String suggestedAnswer,
        String suggestedAnswerTranslation,
        LanguageFeedback languageFeedback,
        List<String> keyPoints,
        TechnicalReviewResponse technical) {
}
