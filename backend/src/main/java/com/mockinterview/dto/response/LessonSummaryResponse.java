package com.mockinterview.dto.response;

import com.mockinterview.dto.course.Bilingual;
import com.mockinterview.entity.enums.LessonState;

/** A node on the learning path. bestAccuracy is null until the lesson was done once. */
public record LessonSummaryResponse(String id, Bilingual title, LessonState state, int itemCount, Integer bestAccuracy) {
}
