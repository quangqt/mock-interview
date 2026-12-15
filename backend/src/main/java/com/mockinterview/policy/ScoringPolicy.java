package com.mockinterview.policy;

import com.mockinterview.constant.AppConstants;
import com.mockinterview.entity.PracticeTurn;
import com.mockinterview.entity.enums.TechnicalVerdict;

import java.util.List;
import java.util.Objects;

/** Strategy: turns per-answer scores into one overall percentage. */
public interface ScoringPolicy {

    int overallScore(List<PracticeTurn> turns);

    /** Verdict of a theory answer when the model gave none: follows the score of that answer. */
    default TechnicalVerdict verdictFor(int score) {
        if (score >= AppConstants.CORRECT_SCORE) {
            return TechnicalVerdict.CORRECT;
        }
        return score >= AppConstants.PARTLY_CORRECT_SCORE ? TechnicalVerdict.PARTLY_CORRECT : TechnicalVerdict.INCORRECT;
    }

    default boolean passed(int overallScore, int threshold) {
        return overallScore >= threshold;
    }

    /** Average English score of the feedback cards (turns without a card are skipped). */
    default int languageScore(List<PracticeTurn> turns) {
        return (int) Math.round(turns.stream()
                .map(PracticeTurn::getLanguageFeedback).filter(Objects::nonNull)
                .map(f -> f.score() == null ? AppConstants.MIN_SCORE : f.score())
                .mapToInt(s -> Math.max(AppConstants.MIN_SCORE, Math.min(AppConstants.MAX_SCORE, s)))
                .average().orElse(AppConstants.MIN_SCORE));
    }
}
