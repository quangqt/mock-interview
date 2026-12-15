package com.mockinterview.dto.course;

import java.util.List;

/** One course file in resources/course (curated, read once). */
public record CourseFile(String id, Bilingual title, Bilingual description, String level, List<CourseUnit> units) {

    /** Lessons in learning order across units. */
    public List<CourseLesson> lessonsInOrder() {
        return units.stream().flatMap(u -> u.lessons().stream()).toList();
    }
}
