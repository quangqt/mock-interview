package com.mockinterview.service;

import com.mockinterview.config.AppConfig;
import com.mockinterview.dto.request.AnswerRequest;
import com.mockinterview.dto.request.CreateSessionRequest;
import com.mockinterview.dto.response.SessionListItemResponse;
import com.mockinterview.entity.PracticeSession;
import com.mockinterview.entity.PracticeTurn;
import com.mockinterview.entity.enums.SessionStatus;
import com.mockinterview.entity.json.LanguageFeedback;
import com.mockinterview.entity.json.SessionContext;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import com.mockinterview.mapper.SessionMapper;
import com.mockinterview.policy.ModePolicy;
import com.mockinterview.policy.ModePolicyFactory;
import com.mockinterview.repository.PracticeSessionRepository;
import com.mockinterview.util.TextUtils;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Session lifecycle for every mode: CREATED -> IN_PROGRESS -> EVALUATING -> COMPLETED (or EVALUATION_FAILED -> retry). */
@ApplicationScoped
public class SessionService extends BaseService<PracticeSession, PracticeSessionRepository> {

    private static final Set<SessionStatus> FINISHABLE = Set.of(SessionStatus.IN_PROGRESS, SessionStatus.EVALUATION_FAILED);

    @Inject
    SessionMapper sessionMapper;

    @Inject
    PracticeSessionRepository sessionRepository;

    @Inject
    CvService cvService;

    @Inject
    TurnService turnService;

    @Inject
    LanguageReviewService reviewService;

    @Inject
    PromptFactory promptFactory;

    @Inject
    EvaluationService evaluationService;

    @Inject
    ModePolicyFactory policyFactory;

    @Inject
    AppConfig config;

    @Override
    protected PracticeSessionRepository repository() {
        return sessionRepository;
    }

    @Transactional
    public PracticeSession create(CreateSessionRequest request, String fileName, Path cvFile) {
        ModePolicy policy = policyFactory.forMode(request.mode());
        policy.validate(request);
        String cvText = policy.requiresCv() ? cvService.extractText(fileName, cvFile) : null;
        PracticeSession session = new PracticeSession();
        session.setMode(request.mode());
        session.setShowTranslation(request.showTranslation());
        session.setPassThreshold(config.interview().passThreshold());
        session.setContext(toContext(request, policy.requiresCv() ? fileName : null, cvText));
        policy.applyDefaults(session, request);
        return save(session);
    }

    @Transactional
    public PracticeSession start(UUID id) {
        PracticeSession session = findOrThrow(id);
        requireStatus(session, Set.of(SessionStatus.CREATED));
        turnService.appendNextTurn(session);
        session.setStatus(SessionStatus.IN_PROGRESS);
        return session;
    }

    /** Saves the answer; the English review (if on) runs in parallel with the next AI message. */
    @Transactional
    public PracticeSession answer(UUID id, AnswerRequest request) {
        PracticeSession session = findOrThrow(id);
        requireStatus(session, Set.of(SessionStatus.IN_PROGRESS));
        PracticeTurn pending = session.pendingTurn().orElseThrow(() -> new AppException(ErrorCode.NO_PENDING_TURN));
        pending.markAnswered(request.answer().trim(), request.spoken());
        CompletableFuture<LanguageFeedback> review = session.isLanguageFeedback()
                ? reviewService.reviewAsync(promptFactory.languageReview(session, pending))
                : CompletableFuture.completedFuture(null);
        if (session.answeredCount() < session.getTotalTurns()) {
            turnService.appendNextTurn(session);
        }
        pending.setLanguageFeedback(review.join());
        return session;
    }

    /** Commits the EVALUATING status first, then starts the background evaluation. */
    public PracticeSession finish(UUID id) {
        PracticeSession session = QuarkusTransaction.requiringNew().call(() -> markEvaluating(id));
        evaluationService.evaluateAsync(id);
        return session;
    }

    @Transactional
    public PracticeSession get(UUID id) {
        PracticeSession session = findOrThrow(id);
        session.getTurns().size();
        return session;
    }

    /** Mapped inside the transaction: list items read the (lazy) turns for progress. */
    @Transactional
    public List<SessionListItemResponse> recent(int limit) {
        return sessionRepository.findRecent(limit).stream().map(sessionMapper::toListItem).toList();
    }

    @Transactional
    public Optional<SessionListItemResponse> latestInProgress() {
        return sessionRepository.findLatestInProgress().map(sessionMapper::toListItem);
    }

    @Transactional
    public void remove(UUID id) {
        delete(id);
    }

    private PracticeSession markEvaluating(UUID id) {
        PracticeSession session = findOrThrow(id);
        requireStatus(session, FINISHABLE);
        session.getTurns().removeIf(PracticeTurn::isPending);
        if (session.answeredCount() == 0) {
            throw new AppException(ErrorCode.SESSION_INVALID_STATE, session.getStatus());
        }
        session.setStatus(SessionStatus.EVALUATING);
        return session;
    }

    private SessionContext toContext(CreateSessionRequest r, String cvFileName, String cvText) {
        return new SessionContext(trimToNull(r.candidateName()), trimToNull(r.targetRole()), r.seniority(),
                trimToNull(r.focus()), cvFileName, cvText, trimToNull(r.experienceNote()), trimToNull(r.topic()),
                r.programmingLanguage());
    }

    private String trimToNull(String value) {
        return TextUtils.isBlank(value) ? null : value.trim();
    }

    private void requireStatus(PracticeSession session, Set<SessionStatus> allowed) {
        if (!allowed.contains(session.getStatus())) {
            throw new AppException(ErrorCode.SESSION_INVALID_STATE, session.getStatus());
        }
    }
}
