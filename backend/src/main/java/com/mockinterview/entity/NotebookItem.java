package com.mockinterview.entity;

import com.mockinterview.entity.enums.NotebookItemType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/** Something worth remembering (from a feedback card) plus its spaced-review state. */
@Entity
@Table(name = "notebook_item")
public class NotebookItem extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotebookItemType type;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    /** Lower-case text without extra spaces/punctuation: saving the same thing twice returns the same item. */
    @Column(name = "normalized_text", nullable = false, unique = true, length = 500)
    private String normalizedText;

    /** For MISTAKE items: what the learner wrote wrongly (text holds the correction). */
    @Column(name = "wrong_form", columnDefinition = "TEXT")
    private String wrongForm;

    @Column(columnDefinition = "TEXT")
    private String meaning;

    @Column(columnDefinition = "TEXT")
    private String example;

    @Column(name = "source_sentence", columnDefinition = "TEXT")
    private String sourceSentence;

    @Column(name = "source_session_id")
    private UUID sourceSessionId;

    @Column(name = "source_turn_id")
    private UUID sourceTurnId;

    /** Leitner box: 0 = new / forgotten, higher = remembered for longer. */
    @Column(nullable = false)
    private int box;

    @Column(name = "due_at", nullable = false)
    private Instant dueAt;

    @Column(name = "review_count", nullable = false)
    private int reviewCount;

    @Column(nullable = false)
    private int lapses;

    @Column(name = "last_reviewed_at")
    private Instant lastReviewedAt;

    /** Applies one review result computed by the SchedulingPolicy. */
    public void recordReview(int newBox, Instant nextDue, boolean lapse, Instant now) {
        this.box = newBox;
        this.dueAt = nextDue;
        this.reviewCount++;
        this.lastReviewedAt = now;
        if (lapse) {
            this.lapses++;
        }
    }

    public NotebookItemType getType() {
        return type;
    }

    public void setType(NotebookItemType type) {
        this.type = type;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getNormalizedText() {
        return normalizedText;
    }

    public void setNormalizedText(String normalizedText) {
        this.normalizedText = normalizedText;
    }

    public String getWrongForm() {
        return wrongForm;
    }

    public void setWrongForm(String wrongForm) {
        this.wrongForm = wrongForm;
    }

    public String getMeaning() {
        return meaning;
    }

    public void setMeaning(String meaning) {
        this.meaning = meaning;
    }

    public String getExample() {
        return example;
    }

    public void setExample(String example) {
        this.example = example;
    }

    public String getSourceSentence() {
        return sourceSentence;
    }

    public void setSourceSentence(String sourceSentence) {
        this.sourceSentence = sourceSentence;
    }

    public UUID getSourceSessionId() {
        return sourceSessionId;
    }

    public void setSourceSessionId(UUID sourceSessionId) {
        this.sourceSessionId = sourceSessionId;
    }

    public UUID getSourceTurnId() {
        return sourceTurnId;
    }

    public void setSourceTurnId(UUID sourceTurnId) {
        this.sourceTurnId = sourceTurnId;
    }

    public int getBox() {
        return box;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public void setDueAt(Instant dueAt) {
        this.dueAt = dueAt;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public int getLapses() {
        return lapses;
    }

    public Instant getLastReviewedAt() {
        return lastReviewedAt;
    }
}
