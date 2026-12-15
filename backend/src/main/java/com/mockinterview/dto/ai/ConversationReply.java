package com.mockinterview.dto.ai;

/** JSON returned by the conversation partner model. */
public record ConversationReply(String message, String translation) {
}
