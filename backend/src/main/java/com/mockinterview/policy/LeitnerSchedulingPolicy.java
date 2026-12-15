package com.mockinterview.policy;

import com.mockinterview.constant.ReviewConstants;
import com.mockinterview.entity.enums.ReviewGrade;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Duration;
import java.time.Instant;

/**
 * Leitner boxes with fixed intervals (0, 1, 3, 7, 14, 30, 60 days). AGAIN = back to box 0 in a few minutes,
 * HARD = same box with half the interval (at least a day), GOOD = next box, EASY = skip one box.
 */
@ApplicationScoped
public class LeitnerSchedulingPolicy implements SchedulingPolicy {

    @Override
    public Schedule next(int box, ReviewGrade grade, Instant now) {
        return switch (grade) {
            case AGAIN -> new Schedule(0, now.plus(Duration.ofMinutes(ReviewConstants.AGAIN_DELAY_MINUTES)), true);
            case HARD -> new Schedule(box, now.plus(hardInterval(box)), false);
            case GOOD -> moveTo(box + 1, now);
            case EASY -> moveTo(box + 2, now);
        };
    }

    @Override
    public int masteredBox() {
        return ReviewConstants.MASTERED_BOX;
    }

    private Schedule moveTo(int box, Instant now) {
        int capped = Math.min(box, ReviewConstants.BOX_INTERVAL_DAYS.length - 1);
        return new Schedule(capped, now.plus(Duration.ofDays(ReviewConstants.BOX_INTERVAL_DAYS[capped])), false);
    }

    private Duration hardInterval(int box) {
        int days = ReviewConstants.BOX_INTERVAL_DAYS[Math.min(box, ReviewConstants.BOX_INTERVAL_DAYS.length - 1)] / 2;
        return Duration.ofDays(Math.max(1, days));
    }
}
