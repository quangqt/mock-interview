package com.mockinterview.service;

import com.mockinterview.ai.LlmGateway;
import com.mockinterview.constant.LlmConstants;
import com.mockinterview.constant.ReviewConstants;
import com.mockinterview.dto.ai.SentenceCheck;
import com.mockinterview.dto.ai.SentenceCheckPrompt;
import com.mockinterview.dto.request.CheckSentenceRequest;
import com.mockinterview.dto.request.ReviewRequest;
import com.mockinterview.dto.response.SentenceCheckResponse;
import com.mockinterview.entity.NotebookItem;
import com.mockinterview.entity.ReviewLog;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.ReviewGrade;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import com.mockinterview.policy.SchedulingPolicy;
import com.mockinterview.repository.NotebookItemRepository;
import com.mockinterview.repository.ReviewLogRepository;
import com.mockinterview.util.TextUtils;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.List;

/** Spaced review: which items are due, recording a result, and the AI check of a practice sentence. */
@ApplicationScoped
public class ReviewService {

    @Inject
    NotebookItemRepository itemRepository;

    @Inject
    ReviewLogRepository logRepository;

    @Inject
    SchedulingPolicy schedulingPolicy;

    @Inject
    LlmGateway llmGateway;

    @Inject
    PromptFactory promptFactory;

    @Transactional
    public List<NotebookItem> due(Integer limit) {
        int size = limit == null ? ReviewConstants.DEFAULT_DUE_LIMIT : Math.min(limit, ReviewConstants.MAX_DUE_LIMIT);
        return itemRepository.findDue(Instant.now(), Math.max(1, size));
    }

    @Transactional
    public NotebookItem review(ReviewRequest request) {
        NotebookItem item = itemRepository.getOrThrow(request.itemId());
        Instant now = Instant.now();
        SchedulingPolicy.Schedule next = schedulingPolicy.next(item.getBox(), request.grade(), now);
        item.recordReview(next.box(), next.dueAt(), next.lapse(), now);
        logRepository.persist(ReviewLog.of(item, request.exercise(), request.grade()));
        return item;
    }

    /** Loads the item in a short transaction, then calls the model outside it. */
    public SentenceCheckResponse checkSentence(CheckSentenceRequest request, LanguageCode explanationLanguage) {
        SentenceCheckPrompt prompt = QuarkusTransaction.requiringNew().call(() -> promptFactory.sentenceCheck(
                itemRepository.getOrThrow(request.itemId()), request.sentence().trim(), request.spoken(), explanationLanguage));
        SentenceCheck check = llmGateway.checkSentence(prompt);
        if (check == null || TextUtils.isBlank(check.feedback())) {
            throw new AppException(ErrorCode.LLM_BAD_RESPONSE);
        }
        int score = clamp(check.score());
        boolean correct = Boolean.TRUE.equals(check.correct());
        return new SentenceCheckResponse(correct, score, TextUtils.orEmpty(check.corrected()), check.feedback(),
                suggestedGrade(correct, score));
    }

    private ReviewGrade suggestedGrade(boolean correct, int score) {
        if (correct && score >= ReviewConstants.EASY_SCORE) {
            return ReviewGrade.EASY;
        }
        if (score >= ReviewConstants.GOOD_SCORE) {
            return ReviewGrade.GOOD;
        }
        return score >= ReviewConstants.HARD_SCORE ? ReviewGrade.HARD : ReviewGrade.AGAIN;
    }

    private int clamp(Integer score) {
        int value = score == null ? LlmConstants.MIN_SCORE_VALUE : score;
        return Math.max(LlmConstants.MIN_SCORE_VALUE, Math.min(LlmConstants.MAX_SCORE_VALUE, value));
    }
}
