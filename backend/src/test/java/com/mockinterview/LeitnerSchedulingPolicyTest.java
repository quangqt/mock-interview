package com.mockinterview;

import com.mockinterview.entity.enums.ReviewGrade;
import com.mockinterview.policy.LeitnerSchedulingPolicy;
import com.mockinterview.policy.SchedulingPolicy.Schedule;
import com.mockinterview.util.TextUtils;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeitnerSchedulingPolicyTest {

    private static final Instant NOW = Instant.parse("2026-12-12T10:00:00Z");
    private final LeitnerSchedulingPolicy policy = new LeitnerSchedulingPolicy();

    @Test
    void goodMovesUpOneBox() {
        Schedule s = policy.next(0, ReviewGrade.GOOD, NOW);
        assertEquals(1, s.box());
        assertEquals(NOW.plus(Duration.ofDays(1)), s.dueAt());
        assertFalse(s.lapse());
    }

    @Test
    void easySkipsABoxAndIsCappedAtTheLastBox() {
        assertEquals(3, policy.next(1, ReviewGrade.EASY, NOW).box());
        Schedule top = policy.next(6, ReviewGrade.EASY, NOW);
        assertEquals(6, top.box());
        assertEquals(NOW.plus(Duration.ofDays(60)), top.dueAt());
    }

    @Test
    void againResetsToBoxZeroSoon() {
        Schedule s = policy.next(4, ReviewGrade.AGAIN, NOW);
        assertEquals(0, s.box());
        assertEquals(NOW.plus(Duration.ofMinutes(10)), s.dueAt());
        assertTrue(s.lapse());
    }

    @Test
    void hardKeepsBoxWithHalfIntervalAtLeastOneDay() {
        assertEquals(NOW.plus(Duration.ofDays(3)), policy.next(3, ReviewGrade.HARD, NOW).dueAt());
        Schedule zero = policy.next(0, ReviewGrade.HARD, NOW);
        assertEquals(0, zero.box());
        assertEquals(NOW.plus(Duration.ofDays(1)), zero.dueAt());
    }

    @Test
    void normalizeKeyIgnoresCaseSpacesAndEdgePunctuation() {
        assertEquals("look forward to", TextUtils.normalizeKey("  \"Look   Forward to...\" ", 500));
        assertEquals("abc", TextUtils.normalizeKey("ABCDEF", 3));
    }
}
