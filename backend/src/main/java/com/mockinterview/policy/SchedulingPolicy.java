package com.mockinterview.policy;

import com.mockinterview.entity.enums.ReviewGrade;

import java.time.Instant;

/** Strategy: when a notebook item should come back after a review. */
public interface SchedulingPolicy {

    /** New box + next due time for an item in `box` reviewed with `grade` at `now`. */
    Schedule next(int box, ReviewGrade grade, Instant now);

    /** Box from which an item counts as mastered. */
    int masteredBox();

    record Schedule(int box, Instant dueAt, boolean lapse) {
    }
}
