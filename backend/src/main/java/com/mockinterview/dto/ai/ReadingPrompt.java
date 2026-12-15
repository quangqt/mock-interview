package com.mockinterview.dto.ai;

/** items = one notebook item per line. */
public record ReadingPrompt(String level, String items, String explanationLanguage) {
}
