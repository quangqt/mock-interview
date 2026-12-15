package com.mockinterview.dto.ai;

/** One answer to review for English mistakes, natural phrasing, things to learn and misheard words. */
public record LanguageReviewPrompt(
        String situation,
        String level,
        String explanationLanguage,
        String aiMessage,
        String answer,
        String inputMethod) {
}
