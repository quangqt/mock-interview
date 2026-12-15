package com.mockinterview.policy;

import com.mockinterview.entity.enums.TurnStage;

/**
 * Turn plan of an interview on a programming language: opening question(s), then mostly LANGUAGE_THEORY with a
 * few practical questions spread evenly (the last question is always practical). No follow-ups, so the count stays exact.
 */
public final class LanguageInterviewPlan {

    private LanguageInterviewPlan() {
    }

    /**
     * @param index         0-based index of the turn to create
     * @param practicalStage CV_DEEP_DIVE or DOMAIN_QUESTION
     */
    public static TurnStage stageAt(int index, int total, int opening, int practical, TurnStage practicalStage) {
        if (index < opening) {
            return TurnStage.OPENING;
        }
        int slots = Math.max(1, total - opening);
        // Theory stays the majority: at most half of the slots are practical.
        int count = Math.min(practical, slots / 2);
        int k = index - opening;
        // Bresenham-style spreading: slot k is practical when the running share of practical questions steps up.
        boolean isPractical = (long) (k + 1) * count / slots > (long) k * count / slots;
        return isPractical ? practicalStage : TurnStage.LANGUAGE_THEORY;
    }

    /** 0-based position of a theory question among the theory questions; even positions come from the bank. */
    public static boolean fromBank(int theoryPosition) {
        return theoryPosition % 2 == 0;
    }
}
