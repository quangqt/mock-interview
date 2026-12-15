package com.mockinterview.ai;

import com.mockinterview.config.AppConfig;
import com.mockinterview.constant.LlmConstants;
import com.mockinterview.dto.ai.ConversationPrompt;
import com.mockinterview.dto.ai.DialogTranslation;
import com.mockinterview.dto.ai.DialogTranslationPrompt;
import com.mockinterview.dto.ai.ConversationReply;
import com.mockinterview.dto.ai.ConversationSummaryPrompt;
import com.mockinterview.dto.ai.EvaluationPrompt;
import com.mockinterview.dto.ai.ReferenceAnswer;
import com.mockinterview.dto.ai.ReferenceAnswerPrompt;
import com.mockinterview.dto.ai.GeneratedQuestion;
import com.mockinterview.dto.ai.LanguageReviewPrompt;
import com.mockinterview.dto.ai.LlmStatus;
import com.mockinterview.dto.ai.QuestionPrompt;
import com.mockinterview.dto.ai.ReadingPassage;
import com.mockinterview.dto.ai.ReadingPrompt;
import com.mockinterview.dto.ai.SentenceCheck;
import com.mockinterview.dto.ai.SentenceCheckPrompt;
import com.mockinterview.dto.ai.SessionSummary;
import com.mockinterview.dto.ai.SummaryPrompt;
import com.mockinterview.dto.ai.TurnEvaluation;
import com.mockinterview.entity.json.LanguageFeedback;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import dev.langchain4j.service.AiServices;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/** LlmGateway backed by LangChain4j AI Services, with JSON parsing and a small retry loop. */
@ApplicationScoped
public class LangChainLlmGateway implements LlmGateway {

    private static final Logger LOG = Logger.getLogger(LangChainLlmGateway.class);

    @Inject
    ChatModelFactory chatModelFactory;

    @Inject
    LlmJsonParser jsonParser;

    @Inject
    AppConfig config;

    private final Map<Class<?>, Object> services = new ConcurrentHashMap<>();

    @Override
    public GeneratedQuestion generateQuestion(QuestionPrompt p) {
        return callWithRetry(GeneratedQuestion.class, () -> interviewer().nextQuestion(
                p.language(), p.translationLanguage(), p.role(), p.seniority(), p.background(), p.experience(),
                p.transcript(), p.stage(), p.stageGuide(), p.languageFocus(), p.questionNumber(), p.totalQuestions()));
    }

    @Override
    public TurnEvaluation evaluateTurn(EvaluationPrompt p) {
        return callWithRetry(TurnEvaluation.class, () -> evaluator().evaluateTurn(
                p.language(), p.translationLanguage(), p.explanationLanguage(), p.role(), p.seniority(), p.background(),
                p.question(), p.answer(), p.referencePoints(), p.referenceAnswer(), p.questionKind()));
    }

    @Override
    public ReferenceAnswer writeReferenceAnswer(ReferenceAnswerPrompt p) {
        return callWithRetry(ReferenceAnswer.class, () -> evaluator().writeReferenceAnswer(
                p.language(), p.explanationLanguage(), p.role(), p.seniority(), p.track(), p.question()));
    }

    @Override
    public ConversationReply generateReply(ConversationPrompt p) {
        return callWithRetry(ConversationReply.class, () -> service(ConversationPartnerAi.class).nextReply(
                p.topic(), p.level(), p.translationLanguage(), p.transcript(), p.turnNumber(), p.totalTurns()));
    }

    @Override
    public LanguageFeedback reviewLanguage(LanguageReviewPrompt p) {
        return callWithRetry(LanguageFeedback.class, () -> service(TutorAi.class).review(
                p.situation(), p.level(), p.explanationLanguage(), p.aiMessage(), p.answer(), p.inputMethod()));
    }

    @Override
    public SessionSummary summarize(SummaryPrompt p) {
        return callWithRetry(SessionSummary.class,
                () -> evaluator().summarize(p.language(), p.role(), p.seniority(), p.turnResults()));
    }

    @Override
    public SessionSummary summarizeConversation(ConversationSummaryPrompt p) {
        return callWithRetry(SessionSummary.class, () -> evaluator().summarizeConversation(
                p.topic(), p.level(), p.explanationLanguage(), p.turnResults()));
    }

    @Override
    public SentenceCheck checkSentence(SentenceCheckPrompt p) {
        return callWithRetry(SentenceCheck.class, () -> service(TutorAi.class).checkSentence(LlmConstants.DEFAULT_LEVEL,
                p.explanationLanguage(), p.itemText(), p.itemType(), p.meaning(), p.sentence(), p.inputMethod()));
    }

    @Override
    public ReadingPassage writeReading(ReadingPrompt p) {
        return callWithRetry(ReadingPassage.class,
                () -> service(TutorAi.class).writeReading(p.level(), p.explanationLanguage(), p.items()));
    }

    @Override
    public DialogTranslation translateDialog(DialogTranslationPrompt p) {
        return callWithRetry(DialogTranslation.class,
                () -> service(TutorAi.class).translateDialog(LlmConstants.DEFAULT_LEVEL, p.targetLanguage(), p.lineCount(), p.lines()));
    }

    @Override
    public LlmStatus status() {
        return chatModelFactory.status();
    }

    private <T> T callWithRetry(Class<T> type, Supplier<String> call) {
        int attempts = config.llm().maxRetries() + 1;
        AppException last = null;
        for (int i = 0; i < attempts; i++) {
            try {
                return jsonParser.parse(invoke(call), type);
            } catch (AppException e) {
                if (e.errorCode() != ErrorCode.LLM_BAD_RESPONSE) {
                    throw e;
                }
                LOG.warnf("Invalid JSON from model (attempt %d/%d)", i + 1, attempts);
                last = e;
            }
        }
        throw last;
    }

    private String invoke(Supplier<String> call) {
        try {
            return call.get();
        } catch (AppException e) {
            throw e;
        } catch (RuntimeException e) {
            LOG.error("LLM call failed", e);
            throw new AppException(ErrorCode.LLM_UNAVAILABLE, e);
        }
    }

    private InterviewerAi interviewer() {
        return service(InterviewerAi.class);
    }

    private EvaluatorAi evaluator() {
        return service(EvaluatorAi.class);
    }

    /** One LangChain4j AI Service per interface, built lazily on first use. */
    private <S> S service(Class<S> type) {
        return type.cast(services.computeIfAbsent(type,
                t -> AiServices.builder(t).chatModel(chatModelFactory.chatModel()).build()));
    }
}
