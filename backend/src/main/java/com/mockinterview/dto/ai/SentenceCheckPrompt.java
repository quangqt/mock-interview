package com.mockinterview.dto.ai;

public record SentenceCheckPrompt(String itemText, String itemType, String meaning, String sentence, String inputMethod,
                                  String explanationLanguage) {
}
