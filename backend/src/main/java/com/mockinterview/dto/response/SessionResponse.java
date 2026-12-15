package com.mockinterview.dto.response;

import com.mockinterview.entity.enums.EnglishLevel;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.entity.enums.Seniority;
import com.mockinterview.entity.enums.SessionStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Live state of a session. currentTurn is null when no AI message is waiting for an answer. */
public record SessionResponse(
        UUID id,
        PracticeMode mode,
        SessionStatus status,
        String title,
        String candidateName,
        String targetRole,
        Seniority seniority,
        String focus,
        String topic,
        LanguageCode language,
        boolean showTranslation,
        boolean languageFeedback,
        LanguageCode feedbackLanguage,
        EnglishLevel level,
        String cvFileName,
        int totalTurns,
        long answeredCount,
        boolean readyToFinish,
        TurnResponse currentTurn,
        List<TurnResponse> history,
        Instant createdAt) {
}
