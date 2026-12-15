package com.mockinterview;

import com.mockinterview.util.ActivityUtils;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ActivityUtilsTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 12);

    @Test
    void streakCountsBackFromTodayOrYesterday() {
        Map<LocalDate, Long> withToday = Map.of(TODAY, 2L, TODAY.minusDays(1), 1L, TODAY.minusDays(3), 4L);
        assertEquals(2, ActivityUtils.streak(withToday, TODAY));
        Map<LocalDate, Long> untilYesterday = Map.of(TODAY.minusDays(1), 1L, TODAY.minusDays(2), 1L);
        assertEquals(2, ActivityUtils.streak(untilYesterday, TODAY));
        assertEquals(0, ActivityUtils.streak(Map.of(TODAY.minusDays(2), 5L), TODAY));
    }

    @Test
    void countsEventsPerLocalDay() {
        ZoneId hcm = ZoneOffset.ofHours(7);
        // 17:30 UTC on the 11th is already 00:30 on the 12th in Vietnam.
        var perDay = ActivityUtils.countByDay(List.of(Instant.parse("2026-12-11T17:30:00Z"),
                Instant.parse("2026-12-12T02:00:00Z"), Instant.parse("2026-12-11T10:00:00Z")), hcm);
        assertEquals(2L, perDay.get(TODAY));
        assertEquals(1L, perDay.get(TODAY.minusDays(1)));
    }
}
