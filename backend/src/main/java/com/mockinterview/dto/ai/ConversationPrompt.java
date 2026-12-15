package com.mockinterview.dto.ai;

/** Everything the conversation partner needs to write its next message. */
public record ConversationPrompt(
        String topic,
        String level,
        String translationLanguage,
        String transcript,
        int turnNumber,
        int totalTurns) {
}
