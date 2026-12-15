package com.mockinterview.dto.course;

import java.util.List;

/** Lesson content: items to learn, sentences that use them, a short dialogue at the end. */
public record CourseLesson(String id, Bilingual title, List<LessonItem> items, List<Bilingual> sentences,
                           List<DialogueLine> dialogue) {
}
