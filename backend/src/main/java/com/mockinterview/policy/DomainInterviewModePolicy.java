package com.mockinterview.policy;

import com.mockinterview.dto.request.CreateSessionRequest;
import com.mockinterview.entity.PracticeSession;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.entity.enums.TurnStage;
import jakarta.enterprise.context.ApplicationScoped;

/** Technical interview practice in English on a role + focus areas (no CV). Always reviews the English. */
@ApplicationScoped
public class DomainInterviewModePolicy extends InterviewModePolicy {

    @Override
    public PracticeMode mode() {
        return PracticeMode.DOMAIN_INTERVIEW;
    }

    @Override
    public boolean requiresCv() {
        return false;
    }

    @Override
    protected TurnStage mainStage() {
        return TurnStage.DOMAIN_QUESTION;
    }

    @Override
    public void applyDefaults(PracticeSession session, CreateSessionRequest r) {
        session.setLanguage(LanguageCode.EN);
        session.setLanguageFeedback(true);
        session.setFeedbackLanguage(feedbackLanguageOrDefault(r));
        session.setLevel(levelOrDefault(r));
        session.setTotalTurns(turnsOrDefault(r));
    }
}
