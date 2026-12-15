package com.mockinterview.dto.ai;

/** JSON returned by the tutor for a reading exercise. */
public record ReadingPassage(String title, String passage, String translation) {
}
