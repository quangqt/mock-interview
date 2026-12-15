package com.mockinterview.dto.response;

import com.mockinterview.entity.enums.EnglishLevel;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.entity.enums.Seniority;
import com.mockinterview.entity.enums.SessionStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Result of a session. passed is null for modes without pass/fail (conversation). */
public record ReportResponse(
        UUID id,
        PracticeMode mode,
        SessionStatus status,
        String title,
        String candidateName,
        Seniority seniority,
        LanguageCode language,
        EnglishLevel level,
        Integer overallScore,
        Boolean passed,
        int passThreshold,
        String summary,
        List<String> strengths,
        List<String> improvements,
        List<TurnReviewResponse> turns,
        Instant createdAt) {
}
