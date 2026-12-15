package com.mockinterview.dto.ai;

import com.mockinterview.entity.json.TechnicalCheck;

import java.util.List;

/** JSON returned by the evaluator model for one answer, including the technical check. */
public record TurnEvaluation(
        Integer score,
        String feedback,
        String suggestedAnswer,
        String suggestedAnswerTranslation,
        String verdict,
        List<TechnicalCheck.Mistake> mistakes) {

    public TurnEvaluation(Integer score, String feedback, String suggestedAnswer, String suggestedAnswerTranslation) {
        this(score, feedback, suggestedAnswer, suggestedAnswerTranslation, null, null);
    }
}
