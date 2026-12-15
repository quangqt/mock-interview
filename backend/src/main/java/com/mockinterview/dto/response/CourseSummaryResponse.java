package com.mockinterview.dto.response;

import com.mockinterview.dto.course.Bilingual;

import java.util.List;

/** A course with its path. currentLessonId = first lesson not done yet (null when all are done). */
public record CourseSummaryResponse(String id, Bilingual title, Bilingual description, String level,
                                    List<UnitSummaryResponse> units, int completedLessons, int totalLessons,
                                    long xp, String currentLessonId) {
}
