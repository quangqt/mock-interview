package com.mockinterview.dto.response;

/** After finishing a lesson. nextLessonId is null after the last lesson of the course. */
public record LessonResultResponse(int xp, int accuracy, long totalXp, int itemsAdded, String nextLessonId) {
}
