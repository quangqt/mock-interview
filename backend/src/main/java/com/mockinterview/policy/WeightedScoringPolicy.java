package com.mockinterview.policy;

import com.mockinterview.constant.AppConstants;
import com.mockinterview.entity.PracticeTurn;
import com.mockinterview.entity.enums.TurnStage;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Map;

/** Weighted average: technical questions count more than warm-up questions. Unanswered = 0. */
@ApplicationScoped
public class WeightedScoringPolicy implements ScoringPolicy {

    private static final Map<TurnStage, Double> WEIGHTS = Map.of(
            TurnStage.OPENING, 0.5,
            TurnStage.CV_DEEP_DIVE, 1.0,
            TurnStage.DOMAIN_QUESTION, 1.0,
            TurnStage.FOLLOW_UP, 1.0);

    @Override
    public int overallScore(List<PracticeTurn> turns) {
        double weightSum = turns.stream().mapToDouble(this::weight).sum();
        if (weightSum == 0) {
            return AppConstants.MIN_SCORE;
        }
        double weighted = turns.stream().mapToDouble(t -> weight(t) * scoreOf(t)).sum();
        return (int) Math.round(weighted / weightSum);
    }

    private double weight(PracticeTurn turn) {
        return WEIGHTS.getOrDefault(turn.getStage(), 1.0);
    }

    private int scoreOf(PracticeTurn turn) {
        Integer score = turn.getScore();
        return score == null ? AppConstants.MIN_SCORE : score;
    }
}
