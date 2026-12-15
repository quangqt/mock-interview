package com.mockinterview.dto.ai;

/** Everything the interviewer model needs to write the next question. background = CV text or focus areas. */
public record QuestionPrompt(
        String language,
        String translationLanguage,
        String role,
        String seniority,
        String background,
        String experience,
        String transcript,
        String stage,
        String stageGuide,
        String languageFocus,
        int questionNumber,
        int totalQuestions) {
}
