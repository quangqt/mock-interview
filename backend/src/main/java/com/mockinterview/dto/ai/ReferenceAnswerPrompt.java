package com.mockinterview.dto.ai;

/** Input for writing a reference answer to a theory question the AI asked (no bank answer exists). */
public record ReferenceAnswerPrompt(
        String language,
        String explanationLanguage,
        String role,
        String seniority,
        String track,
        String question) {
}
