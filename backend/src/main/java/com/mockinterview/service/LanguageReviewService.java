package com.mockinterview.service;

import com.mockinterview.ai.LlmGateway;
import com.mockinterview.dto.ai.LanguageReviewPrompt;
import com.mockinterview.entity.json.LanguageFeedback;
import com.mockinterview.exception.AppException;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Builds the English feedback card of an answer. Runs on a virtual thread so it overlaps with the next
 * AI message. A failed review never fails the answer: the card is simply missing (retried at evaluation).
 */
@ApplicationScoped
public class LanguageReviewService {

    private static final Logger LOG = Logger.getLogger(LanguageReviewService.class);

    @Inject
    LlmGateway llmGateway;

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    public CompletableFuture<LanguageFeedback> reviewAsync(LanguageReviewPrompt prompt) {
        return CompletableFuture.supplyAsync(() -> review(prompt), executor);
    }

    public LanguageFeedback review(LanguageReviewPrompt prompt) {
        try {
            return llmGateway.reviewLanguage(prompt);
        } catch (AppException e) {
            LOG.warnf("Language review failed: %s", e.errorCode());
            return null;
        }
    }

    @PreDestroy
    void shutdown() {
        executor.shutdown();
    }
}
