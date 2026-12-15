package com.mockinterview.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Pure helpers for the activity calendar and streak. */
public final class ActivityUtils {

    private ActivityUtils() {
    }

    /** Number of events per local day. */
    public static Map<LocalDate, Long> countByDay(Collection<Instant> events, ZoneId zone) {
        return events.stream().map(i -> i.atZone(zone).toLocalDate())
                .collect(Collectors.groupingBy(Function.identity(), TreeMap::new, Collectors.counting()));
    }

    /**
     * Consecutive active days ending today, or ending yesterday when today has no activity yet
     * (the streak is still alive until the day is over).
     */
    public static int streak(Map<LocalDate, Long> perDay, LocalDate today) {
        LocalDate day = perDay.getOrDefault(today, 0L) > 0 ? today : today.minusDays(1);
        int count = 0;
        while (perDay.getOrDefault(day, 0L) > 0) {
            count++;
            day = day.minusDays(1);
        }
        return count;
    }
}
