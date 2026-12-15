package com.mockinterview.policy;

import com.mockinterview.ai.LlmGateway;
import com.mockinterview.config.AppConfig;
import com.mockinterview.dto.ai.ConversationReply;
import com.mockinterview.dto.request.CreateSessionRequest;
import com.mockinterview.entity.PracticeSession;
import com.mockinterview.entity.enums.EnglishLevel;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.entity.enums.TurnStage;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import com.mockinterview.dto.ai.GeneratedTurn;
import com.mockinterview.service.PromptFactory;
import com.mockinterview.util.TextUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** Everyday English conversation on a topic. Every answer gets an English feedback card; no pass/fail. */
@ApplicationScoped
public class ConversationModePolicy implements ModePolicy {

    @Inject
    AppConfig config;

    @Inject
    PromptFactory promptFactory;

    @Inject
    LlmGateway llmGateway;

    @Override
    public PracticeMode mode() {
        return PracticeMode.DAILY_CONVERSATION;
    }

    @Override
    public void validate(CreateSessionRequest request) {
        if (TextUtils.isBlank(request.topic())) {
            throw new AppException(ErrorCode.TOPIC_REQUIRED);
        }
    }

    @Override
    public void applyDefaults(PracticeSession session, CreateSessionRequest r) {
        session.setLanguage(LanguageCode.EN);
        session.setLanguageFeedback(true);
        session.setFeedbackLanguage(r.feedbackLanguage() == null ? LanguageCode.VI : r.feedbackLanguage());
        session.setLevel(r.level() == null ? EnglishLevel.B1 : r.level());
        session.setTotalTurns(r.totalTurns() == null ? config.practice().defaultConversationTurns() : r.totalTurns());
    }

    @Override
    public boolean requiresCv() {
        return false;
    }

    @Override
    public TurnStage nextStage(PracticeSession session) {
        return TurnStage.CONVERSATION;
    }

    @Override
    public GeneratedTurn generate(PracticeSession session, TurnStage stage) {
        ConversationReply reply = llmGateway.generateReply(promptFactory.conversation(session));
        return reply == null ? null : new GeneratedTurn(reply.message(), reply.translation());
    }

    @Override
    public boolean scoresTurns() {
        return false;
    }
}
