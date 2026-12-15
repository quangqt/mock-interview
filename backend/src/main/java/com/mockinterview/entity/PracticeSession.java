package com.mockinterview.entity;

import com.mockinterview.entity.converter.SessionContextConverter;
import com.mockinterview.entity.enums.EnglishLevel;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.entity.enums.SessionStatus;
import com.mockinterview.entity.json.SessionContext;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** One practice session of any mode: settings, mode context (JSON) and final result. */
@Entity
@Table(name = "practice_session")
public class PracticeSession extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PracticeMode mode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SessionStatus status = SessionStatus.CREATED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 5)
    private LanguageCode language;

    @Column(name = "show_translation", nullable = false)
    private boolean showTranslation;

    /** Review the learner's English after every answer. */
    @Column(name = "language_feedback", nullable = false)
    private boolean languageFeedback;

    /** Language of explanations in the feedback card. */
    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_language", nullable = false, length = 5)
    private LanguageCode feedbackLanguage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 5)
    private EnglishLevel level;

    @Column(name = "total_turns", nullable = false)
    private int totalTurns;

    @Column(name = "pass_threshold", nullable = false)
    private int passThreshold;

    @Convert(converter = SessionContextConverter.class)
    @Column(columnDefinition = "TEXT", nullable = false)
    private SessionContext context;

    @Column(name = "overall_score")
    private Integer overallScore;

    private Boolean passed;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String strengths;

    @Column(columnDefinition = "TEXT")
    private String improvements;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    private List<PracticeTurn> turns = new ArrayList<>();

    public void addTurn(PracticeTurn turn) {
        turn.setSession(this);
        turns.add(turn);
    }

    public Optional<PracticeTurn> pendingTurn() {
        return turns.stream().filter(PracticeTurn::isPending).findFirst();
    }

    public Optional<PracticeTurn> lastTurn() {
        return turns.isEmpty() ? Optional.empty() : Optional.of(turns.get(turns.size() - 1));
    }

    public long answeredCount() {
        return turns.stream().filter(PracticeTurn::isAnswered).count();
    }

    public List<PracticeTurn> answeredTurns() {
        return turns.stream().filter(PracticeTurn::isAnswered).toList();
    }

    public PracticeMode getMode() {
        return mode;
    }

    public void setMode(PracticeMode mode) {
        this.mode = mode;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }

    public LanguageCode getLanguage() {
        return language;
    }

    public void setLanguage(LanguageCode language) {
        this.language = language;
    }

    public boolean isShowTranslation() {
        return showTranslation;
    }

    public void setShowTranslation(boolean showTranslation) {
        this.showTranslation = showTranslation;
    }

    public boolean isLanguageFeedback() {
        return languageFeedback;
    }

    public void setLanguageFeedback(boolean languageFeedback) {
        this.languageFeedback = languageFeedback;
    }

    public LanguageCode getFeedbackLanguage() {
        return feedbackLanguage;
    }

    public void setFeedbackLanguage(LanguageCode feedbackLanguage) {
        this.feedbackLanguage = feedbackLanguage;
    }

    public EnglishLevel getLevel() {
        return level;
    }

    public void setLevel(EnglishLevel level) {
        this.level = level;
    }

    public int getTotalTurns() {
        return totalTurns;
    }

    public void setTotalTurns(int totalTurns) {
        this.totalTurns = totalTurns;
    }

    public int getPassThreshold() {
        return passThreshold;
    }

    public void setPassThreshold(int passThreshold) {
        this.passThreshold = passThreshold;
    }

    public SessionContext getContext() {
        return context;
    }

    public void setContext(SessionContext context) {
        this.context = context;
    }

    public Integer getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(Integer overallScore) {
        this.overallScore = overallScore;
    }

    public Boolean getPassed() {
        return passed;
    }

    public void setPassed(Boolean passed) {
        this.passed = passed;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getStrengths() {
        return strengths;
    }

    public void setStrengths(String strengths) {
        this.strengths = strengths;
    }

    public String getImprovements() {
        return improvements;
    }

    public void setImprovements(String improvements) {
        this.improvements = improvements;
    }

    public List<PracticeTurn> getTurns() {
        return turns;
    }
}
