package com.mockinterview.policy;

import com.mockinterview.ai.LlmGateway;
import com.mockinterview.config.AppConfig;
import com.mockinterview.constant.AppConstants;
import com.mockinterview.dto.bank.BankQuestion;
import com.mockinterview.entity.json.SessionContext;
import com.mockinterview.service.QuestionBankService;
import com.mockinterview.dto.ai.GeneratedQuestion;
import com.mockinterview.dto.request.CreateSessionRequest;
import com.mockinterview.entity.PracticeSession;
import com.mockinterview.entity.PracticeTurn;
import com.mockinterview.entity.enums.EnglishLevel;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.TurnStage;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import com.mockinterview.dto.ai.GeneratedTurn;
import com.mockinterview.service.PromptFactory;
import com.mockinterview.util.TextUtils;
import jakarta.inject.Inject;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Template for interview modes. First N questions are OPENING; after that a main question
 * (mainStage: CV_DEEP_DIVE or DOMAIN_QUESTION) alternates with a FOLLOW_UP that digs into the answer just given.
 */
public abstract class InterviewModePolicy implements ModePolicy {

    @Inject
    AppConfig config;

    @Inject
    PromptFactory promptFactory;

    @Inject
    LlmGateway llmGateway;

    @Inject
    QuestionBankService questionBank;

    protected abstract TurnStage mainStage();

    @Override
    public void validate(CreateSessionRequest request) {
        if (TextUtils.isBlank(request.targetRole())) {
            throw new AppException(ErrorCode.ROLE_REQUIRED);
        }
    }

    @Override
    public TurnStage nextStage(PracticeSession session) {
        if (session.getContext().programmingLanguage() != null) {
            return LanguageInterviewPlan.stageAt(session.getTurns().size(), session.getTotalTurns(),
                    AppConstants.LANGUAGE_OPENING_QUESTIONS, config.interview().practicalQuestions(), mainStage());
        }
        if (session.getTurns().size() < config.interview().openingQuestions()) {
            return TurnStage.OPENING;
        }
        return session.lastTurn().filter(this::deservesFollowUp).map(t -> TurnStage.FOLLOW_UP).orElse(mainStage());
    }

    @Override
    public GeneratedTurn generate(PracticeSession session, TurnStage stage) {
        if (stage == TurnStage.LANGUAGE_THEORY && LanguageInterviewPlan.fromBank(theoryCount(session))) {
            Optional<GeneratedTurn> fromBank = bankTurn(session);
            if (fromBank.isPresent()) {
                return fromBank.get();
            }
        }
        GeneratedQuestion q = llmGateway.generateQuestion(promptFactory.question(session, stage));
        return q == null ? null : new GeneratedTurn(q.question(), q.translation());
    }

    @Override
    public boolean scoresTurns() {
        return true;
    }

    protected int turnsOrDefault(CreateSessionRequest r) {
        return r.totalTurns() == null ? config.interview().defaultQuestions() : r.totalTurns();
    }

    protected EnglishLevel levelOrDefault(CreateSessionRequest r) {
        return r.level() == null ? EnglishLevel.B1 : r.level();
    }

    protected LanguageCode feedbackLanguageOrDefault(CreateSessionRequest r) {
        return r.feedbackLanguage() == null ? LanguageCode.VI : r.feedbackLanguage();
    }

    private int theoryCount(PracticeSession session) {
        return (int) session.getTurns().stream().filter(t -> t.getStage() == TurnStage.LANGUAGE_THEORY).count();
    }

    /** A curated question, shown without calling the model. */
    private Optional<GeneratedTurn> bankTurn(PracticeSession session) {
        SessionContext c = session.getContext();
        Set<String> asked = session.getTurns().stream().map(PracticeTurn::getBankQuestionId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        return questionBank.pick(c.programmingLanguage(), c.seniority(), asked).map(q -> toTurn(session, q));
    }

    private GeneratedTurn toTurn(PracticeSession session, BankQuestion q) {
        boolean vietnamese = session.getLanguage() == LanguageCode.VI;
        String translation = session.isShowTranslation() ? (vietnamese ? q.en() : q.vi()) : null;
        return new GeneratedTurn(vietnamese ? q.vi() : q.en(), translation, q.id(),
                String.join(AppConstants.REFERENCE_POINT_SEPARATOR, q.keyPoints()));
    }

    private boolean deservesFollowUp(PracticeTurn last) {
        return last.getStage() == mainStage() && !TextUtils.isBlank(last.getAnswer());
    }
}
