package com.mockinterview.dto.ai;

public record EvaluationPrompt(
        String language,
        String translationLanguage,
        String explanationLanguage,
        String role,
        String seniority,
        String background,
        String question,
        String answer,
        String referencePoints,
        String referenceAnswer,
        String questionKind) {
}
