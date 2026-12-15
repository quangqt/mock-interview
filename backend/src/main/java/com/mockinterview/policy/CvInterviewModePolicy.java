package com.mockinterview.policy;

import com.mockinterview.dto.request.CreateSessionRequest;
import com.mockinterview.entity.PracticeSession;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.entity.enums.TurnStage;
import jakarta.enterprise.context.ApplicationScoped;

/** Mock interview from the uploaded CV, in English or Vietnamese. English feedback is optional (English only). */
@ApplicationScoped
public class CvInterviewModePolicy extends InterviewModePolicy {

    @Override
    public PracticeMode mode() {
        return PracticeMode.CV_INTERVIEW;
    }

    @Override
    public boolean requiresCv() {
        return true;
    }

    @Override
    protected TurnStage mainStage() {
        return TurnStage.CV_DEEP_DIVE;
    }

    @Override
    public void applyDefaults(PracticeSession session, CreateSessionRequest r) {
        LanguageCode language = r.language() == null ? LanguageCode.EN : r.language();
        session.setLanguage(language);
        session.setLanguageFeedback(r.languageFeedback() && language == LanguageCode.EN);
        session.setFeedbackLanguage(feedbackLanguageOrDefault(r));
        session.setLevel(levelOrDefault(r));
        session.setTotalTurns(turnsOrDefault(r));
    }
}
