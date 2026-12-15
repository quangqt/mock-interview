package com.mockinterview;

import com.mockinterview.dto.course.Bilingual;
import com.mockinterview.dto.course.CourseFile;
import com.mockinterview.dto.course.CourseLesson;
import com.mockinterview.dto.course.LessonItem;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import com.mockinterview.service.CourseCatalog;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseCatalogTest {

    private final CourseCatalog catalog = new CourseCatalog();

    @Test
    void bothCoursesHaveSixUnitsOfThreeLessons() {
        assertEquals(List.of("daily", "it"), catalog.courses().stream().map(CourseFile::id).toList());
        for (CourseFile course : catalog.courses()) {
            assertEquals(6, course.units().size(), course.id());
            course.units().forEach(u -> assertEquals(3, u.lessons().size(), u.id()));
        }
    }

    @Test
    void lessonContentIsCompleteAndIdsAreUnique() {
        Set<String> ids = new HashSet<>();
        for (CourseFile course : catalog.courses()) {
            for (CourseLesson lesson : course.lessonsInOrder()) {
                assertTrue(ids.add(lesson.id()), lesson.id());
                assertTrue(lesson.items().size() >= 4 && lesson.items().size() <= 5, lesson.id());
                assertEquals(3, lesson.sentences().size(), lesson.id());
                assertTrue(lesson.dialogue().size() >= 4 && lesson.dialogue().size() <= 6, lesson.id());
                lesson.items().forEach(item -> assertItem(lesson, item, ids));
                lesson.sentences().forEach(s -> assertBilingual(lesson.id(), s));
                lesson.dialogue().forEach(line -> assertTrue(Set.of("A", "B").contains(line.speaker())
                        && !line.en().isBlank() && !line.vi().isBlank(), lesson.id()));
            }
        }
    }

    @Test
    void unknownIdsAreNotFound() {
        assertEquals(ErrorCode.COURSE_NOT_FOUND, assertThrows(AppException.class, () -> catalog.course("x")).errorCode());
        assertEquals(ErrorCode.LESSON_NOT_FOUND, assertThrows(AppException.class, () -> catalog.lesson("daily", "t1-1")).errorCode());
        assertEquals("d1-2", catalog.nextLesson("daily", "d1-1").orElseThrow().id());
        assertEquals("d2-1", catalog.nextLesson("daily", "d1-3").orElseThrow().id());
        assertFalse(catalog.nextLesson("it", "t6-3").isPresent());
    }

    private static void assertItem(CourseLesson lesson, LessonItem item, Set<String> ids) {
        assertTrue(ids.add(item.id()), item.id());
        assertNotNull(item.type(), item.id());
        assertBilingual(item.id(), item.meaning());
        assertBilingual(item.id(), item.example());
        assertTrue(item.example().en().toLowerCase(Locale.ROOT).contains(item.text().toLowerCase(Locale.ROOT)),
                lesson.id() + ": example must contain " + item.text());
    }

    private static void assertBilingual(String where, Bilingual text) {
        assertTrue(text != null && !text.en().isBlank() && !text.vi().isBlank(), where);
    }
}
