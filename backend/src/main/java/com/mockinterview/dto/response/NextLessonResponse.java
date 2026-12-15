package com.mockinterview.dto.response;

import com.mockinterview.dto.course.Bilingual;

/** The lesson to continue with, shown on the dashboard. */
public record NextLessonResponse(String courseId, Bilingual courseTitle, String lessonId, Bilingual title) {
}
