package com.mockinterview.service;

import com.mockinterview.ai.LlmGateway;
import com.mockinterview.constant.AppConstants;
import com.mockinterview.dto.ai.EvaluationPrompt;
import com.mockinterview.dto.ai.LanguageReviewPrompt;
import com.mockinterview.dto.ai.ReferenceAnswer;
import com.mockinterview.dto.ai.ReferenceAnswerPrompt;
import com.mockinterview.dto.ai.SessionSummary;
import com.mockinterview.dto.ai.TurnEvaluation;
import com.mockinterview.entity.PracticeSession;
import com.mockinterview.entity.PracticeTurn;
import com.mockinterview.entity.enums.SessionStatus;
import com.mockinterview.entity.enums.TechnicalVerdict;
import com.mockinterview.entity.json.TechnicalCheck;
import com.mockinterview.entity.json.LanguageFeedback;
import com.mockinterview.policy.ModePolicyFactory;
import com.mockinterview.policy.ScoringPolicy;
import com.mockinterview.repository.PracticeSessionRepository;
import com.mockinterview.repository.PracticeTurnRepository;
import com.mockinterview.util.TextUtils;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Background job at the end of a session. Fills missing English feedback cards, then either scores every
 * interview answer + summary, or (conversation) averages the English scores + summary.
 * DB work runs in short transactions; LLM calls run outside them.
 */
@ApplicationScoped
public class EvaluationService {

    private static final Logger LOG = Logger.getLogger(EvaluationService.class);

    @Inject
    PracticeSessionRepository sessionRepository;

    @Inject
    PracticeTurnRepository turnRepository;

    @Inject
    PromptFactory promptFactory;

    @Inject
    LlmGateway llmGateway;

    @Inject
    LanguageReviewService reviewService;

    @Inject
    ScoringPolicy scoringPolicy;

    @Inject
    ModePolicyFactory policyFactory;

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    public void evaluateAsync(UUID sessionId) {
        executor.submit(() -> evaluate(sessionId));
    }

    void evaluate(UUID sessionId) {
        try {
            fillMissingLanguageFeedback(sessionId);
            if (QuarkusTransaction.requiringNew().call(() -> scoresTurns(sessionId))) {
                writeReferenceAnswers(sessionId);
                evaluateTurns(sessionId);
                summarizeInterview(sessionId);
            } else {
                summarizeConversation(sessionId);
            }
        } catch (RuntimeException e) {
            LOG.errorf(e, "Evaluation failed for session %s", sessionId);
            QuarkusTransaction.requiringNew().run(() -> updateStatus(sessionId, SessionStatus.EVALUATION_FAILED));
        }
    }

    private boolean scoresTurns(UUID sessionId) {
        return policyFactory.forMode(sessionRepository.getOrThrow(sessionId).getMode()).scoresTurns();
    }

    private void fillMissingLanguageFeedback(UUID sessionId) {
        Map<UUID, LanguageReviewPrompt> prompts = QuarkusTransaction.requiringNew().call(() -> prompts(sessionId,
                t -> t.getSession().isLanguageFeedback() && t.getLanguageFeedback() == null,
                (s) -> t -> promptFactory.languageReview(s, t)));
        prompts.forEach((turnId, prompt) -> {
            LanguageFeedback feedback = reviewService.review(prompt);
            QuarkusTransaction.requiringNew().run(() -> turnRepository.getOrThrow(turnId).setLanguageFeedback(feedback));
        });
    }

    /** AI theory questions get a reference answer first, so the evaluator judges against it instead of its memory. */
    private void writeReferenceAnswers(UUID sessionId) {
        Map<UUID, ReferenceAnswerPrompt> prompts = QuarkusTransaction.requiringNew().call(() -> prompts(sessionId,
                PracticeTurn::needsReferenceAnswer, (s) -> t -> promptFactory.referenceAnswer(s, t)));
        prompts.forEach((turnId, prompt) -> {
            ReferenceAnswer reference = llmGateway.writeReferenceAnswer(prompt);
            QuarkusTransaction.requiringNew().run(() -> applyReference(turnId, reference));
        });
    }

    private void applyReference(UUID turnId, ReferenceAnswer reference) {
        if (reference == null || TextUtils.isBlank(reference.answer())) {
            return;
        }
        PracticeTurn turn = turnRepository.getOrThrow(turnId);
        turn.setReferenceAnswer(reference.answer());
        turn.setReferenceAnswerTranslation(blankToNull(reference.answerTranslation()));
        if (reference.keyPoints() != null && !reference.keyPoints().isEmpty()) {
            turn.setReferencePoints(String.join(AppConstants.REFERENCE_POINT_SEPARATOR, reference.keyPoints()));
        }
    }

    private void evaluateTurns(UUID sessionId) {
        Map<UUID, EvaluationPrompt> prompts = QuarkusTransaction.requiringNew().call(() -> prompts(sessionId,
                t -> t.getScore() == null, (s) -> t -> promptFactory.evaluation(s, t)));
        prompts.forEach((turnId, prompt) -> {
            TurnEvaluation result = llmGateway.evaluateTurn(prompt);
            QuarkusTransaction.requiringNew().run(() -> applyEvaluation(turnId, result));
        });
    }

    /** Builds one prompt per answered turn that matches the filter, keyed by turn id, in turn order. */
    private <P> Map<UUID, P> prompts(UUID sessionId, Predicate<PracticeTurn> filter,
                                     Function<PracticeSession, Function<PracticeTurn, P>> builder) {
        PracticeSession session = sessionRepository.getOrThrow(sessionId);
        Function<PracticeTurn, P> build = builder.apply(session);
        return session.answeredTurns().stream().filter(filter)
                .collect(Collectors.toMap(PracticeTurn::getId, build, (a, b) -> a, LinkedHashMap::new));
    }

    private void applyEvaluation(UUID turnId, TurnEvaluation result) {
        PracticeTurn turn = turnRepository.getOrThrow(turnId);
        turn.setScore(clampScore(result.score()));
        turn.setFeedback(result.feedback());
        turn.setSuggestedAnswer(result.suggestedAnswer());
        turn.setSuggestedAnswerTranslation(TextUtils.isBlank(result.suggestedAnswerTranslation())
                ? null : result.suggestedAnswerTranslation());
        turn.setTechnicalCheck(turn.asksTheory() ? technicalCheck(result) : null);
    }

    /** A correct answer has no wrong statements: the small model sometimes lists missing points there, so drop them. */
    private TechnicalCheck technicalCheck(TurnEvaluation result) {
        TechnicalVerdict verdict = verdict(result.verdict(), clampScore(result.score()));
        List<TechnicalCheck.Mistake> mistakes = result.mistakes() == null || verdict == TechnicalVerdict.CORRECT
                ? List.of() : result.mistakes().stream().filter(m -> m != null && !TextUtils.isBlank(m.correction())).toList();
        return new TechnicalCheck(verdict, mistakes);
    }

    /** The model's verdict for a theory answer; when it is missing, unknown or NOT_APPLICABLE it follows the score. */
    private TechnicalVerdict verdict(String value, int score) {
        TechnicalVerdict parsed = null;
        if (!TextUtils.isBlank(value)) {
            try {
                parsed = TechnicalVerdict.valueOf(value.trim().toUpperCase(Locale.ROOT).replace(' ', '_'));
            } catch (IllegalArgumentException e) {
                parsed = null;
            }
        }
        return parsed != null && parsed != TechnicalVerdict.NOT_APPLICABLE ? parsed : scoringPolicy.verdictFor(score);
    }

    private String blankToNull(String value) {
        return TextUtils.isBlank(value) ? null : value;
    }

    private void summarizeInterview(UUID sessionId) {
        var prompt = QuarkusTransaction.requiringNew().call(() -> promptFactory.summary(sessionRepository.getOrThrow(sessionId)));
        SessionSummary summary = llmGateway.summarize(prompt);
        QuarkusTransaction.requiringNew().run(() -> {
            PracticeSession session = sessionRepository.getOrThrow(sessionId);
            int overall = scoringPolicy.overallScore(session.answeredTurns());
            complete(session, summary, overall, scoringPolicy.passed(overall, session.getPassThreshold()));
        });
    }

    private void summarizeConversation(UUID sessionId) {
        var prompt = QuarkusTransaction.requiringNew().call(
                () -> promptFactory.conversationSummary(sessionRepository.getOrThrow(sessionId)));
        SessionSummary summary = llmGateway.summarizeConversation(prompt);
        QuarkusTransaction.requiringNew().run(() -> {
            PracticeSession session = sessionRepository.getOrThrow(sessionId);
            complete(session, summary, scoringPolicy.languageScore(session.answeredTurns()), null);
        });
    }

    private void complete(PracticeSession session, SessionSummary summary, int overall, Boolean passed) {
        session.setOverallScore(overall);
        session.setPassed(passed);
        session.setSummary(summary.summary());
        session.setStrengths(TextUtils.joinLines(summary.strengths()));
        session.setImprovements(TextUtils.joinLines(summary.improvements()));
        session.setStatus(SessionStatus.COMPLETED);
    }

    private void updateStatus(UUID sessionId, SessionStatus status) {
        sessionRepository.getOrThrow(sessionId).setStatus(status);
    }

    private int clampScore(Integer score) {
        int value = score == null ? AppConstants.MIN_SCORE : score;
        return Math.max(AppConstants.MIN_SCORE, Math.min(AppConstants.MAX_SCORE, value));
    }

    @PreDestroy
    void shutdown() {
        executor.shutdown();
    }
}
