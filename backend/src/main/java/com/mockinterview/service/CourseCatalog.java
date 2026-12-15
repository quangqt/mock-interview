package com.mockinterview.service;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.mockinterview.constant.AppConstants;
import com.mockinterview.constant.PromptPaths;
import com.mockinterview.dto.course.CourseFile;
import com.mockinterview.dto.course.CourseLesson;
import com.mockinterview.dto.course.CourseUnit;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

/** Curated courses from resources/course, loaded once. Content never comes from the model. */
@ApplicationScoped
public class CourseCatalog {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final List<CourseFile> courses = AppConstants.COURSE_IDS.stream().map(CourseCatalog::load).toList();

    public List<CourseFile> courses() {
        return courses;
    }

    public CourseFile course(String id) {
        return courses.stream().filter(c -> c.id().equals(id)).findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.COURSE_NOT_FOUND, id));
    }

    public CourseLesson lesson(String courseId, String lessonId) {
        return course(courseId).lessonsInOrder().stream().filter(l -> l.id().equals(lessonId)).findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.LESSON_NOT_FOUND, lessonId));
    }

    public CourseUnit unitOf(String courseId, String lessonId) {
        return course(courseId).units().stream()
                .filter(u -> u.lessons().stream().anyMatch(l -> l.id().equals(lessonId))).findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.LESSON_NOT_FOUND, lessonId));
    }

    /** The lesson after this one in the course, empty after the last lesson. */
    public Optional<CourseLesson> nextLesson(String courseId, String lessonId) {
        List<CourseLesson> lessons = course(courseId).lessonsInOrder();
        int index = lessons.indexOf(lesson(courseId, lessonId));
        return index + 1 < lessons.size() ? Optional.of(lessons.get(index + 1)) : Optional.empty();
    }

    private static CourseFile load(String id) {
        String path = String.format(PromptPaths.COURSE_TEMPLATE, id);
        try (InputStream in = CourseCatalog.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new AppException(ErrorCode.INTERNAL);
            }
            return JSON.readValue(in, CourseFile.class);
        } catch (IOException e) {
            throw new AppException(ErrorCode.INTERNAL, e);
        }
    }
}
