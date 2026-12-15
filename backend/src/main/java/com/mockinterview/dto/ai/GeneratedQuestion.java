package com.mockinterview.dto.ai;

/** JSON returned by the interviewer model. */
public record GeneratedQuestion(String question, String translation) {
}
