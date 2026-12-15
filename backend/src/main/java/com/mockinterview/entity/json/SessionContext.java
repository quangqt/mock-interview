package com.mockinterview.entity.json;

import com.mockinterview.entity.enums.ProgrammingLanguage;
import com.mockinterview.entity.enums.Seniority;

/**
 * Mode-specific settings of a session, stored as JSON in practice_session.context.
 * Interview modes use role/seniority (+ CV or focus); the conversation mode uses topic.
 */
public record SessionContext(
        String candidateName,
        String targetRole,
        Seniority seniority,
        String focus,
        String cvFileName,
        String cvText,
        String experienceNote,
        String topic,
        ProgrammingLanguage programmingLanguage) {
}
