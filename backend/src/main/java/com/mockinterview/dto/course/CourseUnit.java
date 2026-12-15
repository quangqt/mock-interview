package com.mockinterview.dto.course;

import java.util.List;

public record CourseUnit(String id, Bilingual title, List<CourseLesson> lessons) {
}
