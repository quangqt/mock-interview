package com.mockinterview.entity;

import com.mockinterview.entity.enums.ExerciseType;
import com.mockinterview.entity.enums.ReviewGrade;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** One review of a notebook item (for progress stats later). createdAt = when it was reviewed. */
@Entity
@Table(name = "review_log")
public class ReviewLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private NotebookItem item;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExerciseType exercise;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ReviewGrade grade;

    public static ReviewLog of(NotebookItem item, ExerciseType exercise, ReviewGrade grade) {
        ReviewLog log = new ReviewLog();
        log.item = item;
        log.exercise = exercise;
        log.grade = grade;
        return log;
    }

    public NotebookItem getItem() {
        return item;
    }

    public ExerciseType getExercise() {
        return exercise;
    }

    public ReviewGrade getGrade() {
        return grade;
    }
}
