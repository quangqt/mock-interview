package com.mockinterview.dto.response;

/** speaker: "A" or "B"; translation is null until the dialogue has been translated once. */
public record DialogLineResponse(int order, String speaker, String text, String translation) {
}
