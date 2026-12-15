package com.mockinterview;

import com.mockinterview.ai.LlmGateway;
import com.mockinterview.dto.ai.ConversationPrompt;
import com.mockinterview.dto.ai.DialogTranslation;
import com.mockinterview.dto.ai.DialogTranslationPrompt;
import com.mockinterview.dto.ai.ConversationReply;
import com.mockinterview.dto.ai.ConversationSummaryPrompt;
import com.mockinterview.dto.ai.EvaluationPrompt;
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
import com.mockinterview.dto.ai.ReferenceAnswer;
import com.mockinterview.dto.ai.ReferenceAnswerPrompt;
import com.mockinterview.dto.ai.TurnEvaluation;
import com.mockinterview.entity.json.TechnicalCheck;
import com.mockinterview.entity.enums.HighlightType;
import com.mockinterview.entity.json.LanguageFeedback;
import io.quarkus.test.Mock;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/** Replaces the real LLM in tests and records the prompts it receives. */
@Mock
@ApplicationScoped
public class StubLlmGateway implements LlmGateway {

    public static final int STUB_SCORE = 80;
    public static final int STUB_LANGUAGE_SCORE = 65;
    private final List<QuestionPrompt> questionPrompts = new CopyOnWriteArrayList<>();
    private final List<LanguageReviewPrompt> reviewPrompts = new CopyOnWriteArrayList<>();
    private final List<EvaluationPrompt> evaluationPrompts = new CopyOnWriteArrayList<>();
    private final AtomicBoolean failNextReview = new AtomicBoolean();

    /** Accessed through methods: CDI client proxies do not forward field access. */
    public QuestionPrompt lastQuestionPrompt() {
        return questionPrompts.get(questionPrompts.size() - 1);
    }

    public LanguageReviewPrompt lastReviewPrompt() {
        return reviewPrompts.get(reviewPrompts.size() - 1);
    }

    public void failNextReview() {
        failNextReview.set(true);
    }

    @Override
    public GeneratedQuestion generateQuestion(QuestionPrompt prompt) {
        questionPrompts.add(prompt);
        return new GeneratedQuestion("Question " + prompt.questionNumber() + " " + prompt.stage(), "Câu hỏi " + prompt.questionNumber());
    }

    @Override
    public ConversationReply generateReply(ConversationPrompt prompt) {
        return new ConversationReply("Reply " + prompt.turnNumber() + " about " + prompt.topic(), "");
    }

    @Override
    public LanguageFeedback reviewLanguage(LanguageReviewPrompt prompt) {
        reviewPrompts.add(prompt);
        if (failNextReview.getAndSet(false)) {
            throw new com.mockinterview.exception.AppException(com.mockinterview.exception.ErrorCode.LLM_BAD_RESPONSE);
        }
        return new LanguageFeedback(STUB_LANGUAGE_SCORE, "Fixed: " + prompt.answer(), "Natural: " + prompt.answer(),
                List.of(new LanguageFeedback.Mistake("I go", "I went", "Dùng quá khứ")),
                List.of(new LanguageFeedback.Highlight(HighlightType.PHRASE, "Natural", "Tự nhiên", "Example.")),
                List.of());
    }

    /** Evaluation prompts sent so far (newest last). */
    public List<EvaluationPrompt> evaluationPrompts() {
        return List.copyOf(evaluationPrompts);
    }

    @Override
    public TurnEvaluation evaluateTurn(EvaluationPrompt prompt) {
        evaluationPrompts.add(prompt);
        return new TurnEvaluation(STUB_SCORE, "Good answer", "Suggested: " + prompt.question(), "Gợi ý",
                "PARTLY_CORRECT", List.of(new TechnicalCheck.Mistake(prompt.answer(), "Not quite")));
    }

    @Override
    public ReferenceAnswer writeReferenceAnswer(ReferenceAnswerPrompt prompt) {
        return new ReferenceAnswer("Reference answer", "Đáp án tham khảo", List.of("Point A", "Point B"));
    }

    @Override
    public SessionSummary summarize(SummaryPrompt prompt) {
        return new SessionSummary("Solid candidate", List.of("Clear", "Hands-on"), List.of("More numbers"));
    }

    @Override
    public SessionSummary summarizeConversation(ConversationSummaryPrompt prompt) {
        return new SessionSummary("Good chat about " + prompt.topic(), List.of("Fluent"), List.of("Past tense"));
    }

    @Override
    public SentenceCheck checkSentence(SentenceCheckPrompt prompt) {
        boolean uses = prompt.sentence().toLowerCase().contains(prompt.itemText().toLowerCase());
        return new SentenceCheck(uses, uses ? 95 : 30, "Corrected: " + prompt.sentence(), "Feedback in " + prompt.explanationLanguage());
    }

    @Override
    public ReadingPassage writeReading(ReadingPrompt prompt) {
        return new ReadingPassage("Title " + prompt.level(), "Passage with " + prompt.items(), "Bản dịch");
    }

    private final java.util.concurrent.atomic.AtomicInteger dialogTranslations = new java.util.concurrent.atomic.AtomicInteger();

    @Override
    public DialogTranslation translateDialog(DialogTranslationPrompt prompt) {
        dialogTranslations.incrementAndGet();
        return new DialogTranslation(java.util.stream.IntStream.rangeClosed(1, prompt.lineCount())
                .mapToObj(i -> "Dòng " + i).toList());
    }

    /** How many times a dialogue translation was requested from the model. */
    public int dialogTranslations() {
        return dialogTranslations.get();
    }

    @Override
    public LlmStatus status() {
        return new LlmStatus("STUB", "stub", "local", true);
    }
}
