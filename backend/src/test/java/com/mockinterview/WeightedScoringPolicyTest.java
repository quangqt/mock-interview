package com.mockinterview;

import com.mockinterview.entity.PracticeTurn;
import com.mockinterview.entity.enums.TechnicalVerdict;
import com.mockinterview.entity.enums.TurnStage;
import com.mockinterview.entity.json.LanguageFeedback;
import com.mockinterview.policy.WeightedScoringPolicy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeightedScoringPolicyTest {

    private final WeightedScoringPolicy policy = new WeightedScoringPolicy();

    @Test
    void openingCountsHalf() {
        // (0.5*40 + 1*80 + 1*90) / 2.5 = 76
        int score = policy.overallScore(List.of(turn(TurnStage.OPENING, 40),
                turn(TurnStage.CV_DEEP_DIVE, 80), turn(TurnStage.FOLLOW_UP, 90)));
        assertEquals(76, score);
        assertTrue(policy.passed(score, 70));
        assertFalse(policy.passed(score, 80));
    }

    @Test
    void languageScoreAveragesFeedbackCardsOnly() {
        PracticeTurn a = turn(TurnStage.CONVERSATION, 0);
        a.setLanguageFeedback(new LanguageFeedback(60, "", "", List.of(), List.of(), List.of()));
        PracticeTurn b = turn(TurnStage.CONVERSATION, 0);
        b.setLanguageFeedback(new LanguageFeedback(81, "", "", List.of(), List.of(), List.of()));
        PracticeTurn noCard = turn(TurnStage.CONVERSATION, 0);
        assertEquals(71, policy.languageScore(List.of(a, b, noCard)));
        assertEquals(0, policy.languageScore(List.of(noCard)));
    }

    @Test
    void emptyIsZero() {
        assertEquals(0, policy.overallScore(List.of()));
    }

    private PracticeTurn turn(TurnStage stage, int score) {
        PracticeTurn t = new PracticeTurn();
        t.setStage(stage);
        t.setScore(score);
        return t;
    }

    @Test
    void verdictFollowsTheScoreWhenTheModelGivesNone() {
        var policy = new WeightedScoringPolicy();
        assertEquals(TechnicalVerdict.INCORRECT, policy.verdictFor(0));
        assertEquals(TechnicalVerdict.PARTLY_CORRECT, policy.verdictFor(55));
        assertEquals(TechnicalVerdict.CORRECT, policy.verdictFor(85));
    }
}
