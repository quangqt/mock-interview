package com.mockinterview.dto.response;

import com.mockinterview.entity.enums.TechnicalVerdict;
import com.mockinterview.entity.json.TechnicalCheck;

import java.util.List;

/**
 * Technical check shown in the report. curated: the correct answer comes from the question bank (written from the
 * official docs); otherwise the model wrote it and sources point to the official docs to check it.
 */
public record TechnicalReviewResponse(
        TechnicalVerdict verdict,
        List<TechnicalCheck.Mistake> mistakes,
        String correctAnswer,
        String correctAnswerTranslation,
        List<String> sources,
        boolean curated) {
}
