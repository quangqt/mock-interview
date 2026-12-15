package com.mockinterview.mapper;

import com.mockinterview.dto.response.ReportResponse;
import com.mockinterview.dto.response.SessionListItemResponse;
import com.mockinterview.dto.response.SessionResponse;
import com.mockinterview.entity.PracticeSession;
import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.entity.enums.SessionStatus;
import com.mockinterview.entity.json.SessionContext;
import com.mockinterview.util.TextUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class SessionMapper implements BaseMapper<PracticeSession, SessionResponse> {

    @Inject
    TurnMapper turnMapper;

    @Override
    public SessionResponse toResponse(PracticeSession s) {
        SessionContext c = s.getContext();
        var current = s.pendingTurn().map(turnMapper::toResponse).orElse(null);
        var history = s.answeredTurns().stream().map(turnMapper::toResponse).toList();
        return new SessionResponse(s.getId(), s.getMode(), s.getStatus(), title(s), c.candidateName(), c.targetRole(),
                c.seniority(), c.focus(), c.topic(), s.getLanguage(), s.isShowTranslation(), s.isLanguageFeedback(),
                s.getFeedbackLanguage(), s.getLevel(), c.cvFileName(), s.getTotalTurns(), s.answeredCount(),
                isReadyToFinish(s), current, history, s.getCreatedAt());
    }

    public ReportResponse toReport(PracticeSession s) {
        var turns = s.answeredTurns().stream().map(turnMapper::toReview).toList();
        return new ReportResponse(s.getId(), s.getMode(), s.getStatus(), title(s), s.getContext().candidateName(),
                s.getContext().seniority(), s.getLanguage(), s.getLevel(), s.getOverallScore(), s.getPassed(),
                s.getPassThreshold(), s.getSummary(), TextUtils.splitLines(s.getStrengths()),
                TextUtils.splitLines(s.getImprovements()), turns, s.getCreatedAt());
    }

    public SessionListItemResponse toListItem(PracticeSession s) {
        return new SessionListItemResponse(s.getId(), s.getMode(), title(s), s.getLanguage(), s.getStatus(),
                s.getOverallScore(), s.getPassed(), s.answeredCount(), s.getTotalTurns(), s.getCreatedAt());
    }

    /** What the session is about: the topic for conversations, the role for interviews. */
    private String title(PracticeSession s) {
        return s.getMode() == PracticeMode.DAILY_CONVERSATION ? s.getContext().topic() : s.getContext().targetRole();
    }

    private boolean isReadyToFinish(PracticeSession s) {
        return s.getStatus() == SessionStatus.IN_PROGRESS && s.answeredCount() >= s.getTotalTurns();
    }
}
