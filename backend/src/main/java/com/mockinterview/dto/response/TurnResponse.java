package com.mockinterview.dto.response;

import com.mockinterview.entity.enums.TurnStage;
import com.mockinterview.entity.json.LanguageFeedback;

import java.util.UUID;

/** An AI message as shown during the session, with the answer and its feedback card once answered. */
public record TurnResponse(UUID id, int order, TurnStage stage, String message, String messageTranslation,
                           String answer, boolean spoken, LanguageFeedback languageFeedback) {
}
