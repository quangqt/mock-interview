package com.mockinterview.dto.course;

import com.mockinterview.entity.enums.NotebookItemType;

/** A word or phrase taught in a lesson; its example always contains the text. */
public record LessonItem(String id, String text, NotebookItemType type, Bilingual meaning, Bilingual example) {
}
