package com.mockinterview.dto.response;

import com.mockinterview.dto.course.Bilingual;
import com.mockinterview.dto.course.CourseLesson;
import com.mockinterview.entity.enums.LessonState;

/** Full lesson content for the lesson screen. */
public record LessonResponse(String courseId, Bilingual unitTitle, CourseLesson lesson, LessonState state) {
}
