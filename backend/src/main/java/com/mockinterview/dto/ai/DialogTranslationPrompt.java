package com.mockinterview.dto.ai;

/** lines: numbered "1. A: text" lines; lineCount: how many translations must come back. */
public record DialogTranslationPrompt(String targetLanguage, int lineCount, String lines) {
}
