package com.mockinterview.dto.ai;

/**
 * The next message of any mode (interview question or conversation reply) and its optional translation.
 * bankQuestionId / referencePoints are set only for curated bank questions.
 */
public record GeneratedTurn(String message, String translation, String bankQuestionId, String referencePoints) {

    public GeneratedTurn(String message, String translation) {
        this(message, translation, null, null);
    }
}
