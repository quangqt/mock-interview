package com.mockinterview.entity;

import com.mockinterview.entity.converter.LanguageFeedbackConverter;
import com.mockinterview.entity.converter.TechnicalCheckConverter;
import com.mockinterview.entity.enums.TurnStage;
import com.mockinterview.entity.json.LanguageFeedback;
import com.mockinterview.entity.json.TechnicalCheck;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/** One AI message (question or conversation reply), the learner's answer, and its feedback. */
@Entity
@Table(name = "practice_turn")
public class PracticeTurn extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private PracticeSession session;

    @Column(name = "order_index", nullable = false)
    private int orderIndex;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TurnStage stage;

    @Column(name = "ai_message", nullable = false, columnDefinition = "TEXT")
    private String aiMessage;

    @Column(name = "ai_message_translation", columnDefinition = "TEXT")
    private String aiMessageTranslation;

    @Column(columnDefinition = "TEXT")
    private String answer;

    /** The answer came from the microphone (speech recognition), not the keyboard. */
    @Column(nullable = false)
    private boolean spoken;

    @Column(name = "answered_at")
    private Instant answeredAt;

    private Integer score;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Column(name = "suggested_answer", columnDefinition = "TEXT")
    private String suggestedAnswer;

    @Column(name = "suggested_answer_translation", columnDefinition = "TEXT")
    private String suggestedAnswerTranslation;

    /** Set when the question came from the curated bank (resources/question-bank). */
    @Column(name = "bank_question_id", length = 40)
    private String bankQuestionId;

    /** Key points of a correct answer (bank questions), one per line; given to the evaluator and shown in the report. */
    @Column(name = "reference_points", columnDefinition = "TEXT")
    private String referencePoints;

    /** Reference answer the model wrote for an AI theory question (bank questions use the bank's answer). */
    @Column(name = "reference_answer", columnDefinition = "TEXT")
    private String referenceAnswer;

    @Column(name = "reference_answer_translation", columnDefinition = "TEXT")
    private String referenceAnswerTranslation;

    @Convert(converter = TechnicalCheckConverter.class)
    @Column(name = "technical_check", columnDefinition = "TEXT")
    private TechnicalCheck technicalCheck;

    @Convert(converter = LanguageFeedbackConverter.class)
    @Column(name = "language_feedback", columnDefinition = "TEXT")
    private LanguageFeedback languageFeedback;

    /** Theory questions (bank or AI) get a technical check; experience and scenario questions do not. */
    public boolean asksTheory() {
        return stage == TurnStage.LANGUAGE_THEORY || bankQuestionId != null;
    }

    public boolean isPending() {
        return answeredAt == null;
    }

    public boolean isAnswered() {
        return answeredAt != null;
    }

    public void markAnswered(String answerText, boolean fromSpeech) {
        this.answer = answerText;
        this.spoken = fromSpeech;
        this.answeredAt = Instant.now();
    }

    public PracticeSession getSession() {
        return session;
    }

    void setSession(PracticeSession session) {
        this.session = session;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }

    public TurnStage getStage() {
        return stage;
    }

    public void setStage(TurnStage stage) {
        this.stage = stage;
    }

    public String getAiMessage() {
        return aiMessage;
    }

    public void setAiMessage(String aiMessage) {
        this.aiMessage = aiMessage;
    }

    public String getAiMessageTranslation() {
        return aiMessageTranslation;
    }

    public void setAiMessageTranslation(String aiMessageTranslation) {
        this.aiMessageTranslation = aiMessageTranslation;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean isSpoken() {
        return spoken;
    }

    public Instant getAnsweredAt() {
        return answeredAt;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public String getSuggestedAnswer() {
        return suggestedAnswer;
    }

    public void setSuggestedAnswer(String suggestedAnswer) {
        this.suggestedAnswer = suggestedAnswer;
    }

    public String getSuggestedAnswerTranslation() {
        return suggestedAnswerTranslation;
    }

    public void setSuggestedAnswerTranslation(String suggestedAnswerTranslation) {
        this.suggestedAnswerTranslation = suggestedAnswerTranslation;
    }

    public String getBankQuestionId() {
        return bankQuestionId;
    }

    public void setBankQuestionId(String bankQuestionId) {
        this.bankQuestionId = bankQuestionId;
    }

    public String getReferencePoints() {
        return referencePoints;
    }

    public void setReferencePoints(String referencePoints) {
        this.referencePoints = referencePoints;
    }

    public LanguageFeedback getLanguageFeedback() {
        return languageFeedback;
    }

    public void setLanguageFeedback(LanguageFeedback languageFeedback) {
        this.languageFeedback = languageFeedback;
    }

    public String getReferenceAnswer() {
        return referenceAnswer;
    }

    public void setReferenceAnswer(String referenceAnswer) {
        this.referenceAnswer = referenceAnswer;
    }

    public String getReferenceAnswerTranslation() {
        return referenceAnswerTranslation;
    }

    public void setReferenceAnswerTranslation(String referenceAnswerTranslation) {
        this.referenceAnswerTranslation = referenceAnswerTranslation;
    }

    /** An AI theory question still waiting for its reference answer. */
    public boolean needsReferenceAnswer() {
        return asksTheory() && bankQuestionId == null && referenceAnswer == null;
    }

    public TechnicalCheck getTechnicalCheck() {
        return technicalCheck;
    }

    public void setTechnicalCheck(TechnicalCheck technicalCheck) {
        this.technicalCheck = technicalCheck;
    }
}
