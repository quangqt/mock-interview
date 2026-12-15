package com.mockinterview.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** One finished run of a lesson. createdAt = when it was finished. */
@Entity
@Table(name = "lesson_completion")
public class LessonCompletion extends BaseEntity {

    @Column(name = "course_id", nullable = false, length = 40)
    private String courseId;

    @Column(name = "lesson_id", nullable = false, length = 40)
    private String lessonId;

    @Column(nullable = false)
    private int correct;

    @Column(nullable = false)
    private int total;

    @Column(nullable = false)
    private int xp;

    public static LessonCompletion of(String courseId, String lessonId, int correct, int total, int xp) {
        LessonCompletion c = new LessonCompletion();
        c.courseId = courseId;
        c.lessonId = lessonId;
        c.correct = correct;
        c.total = total;
        c.xp = xp;
        return c;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getLessonId() {
        return lessonId;
    }

    public int getCorrect() {
        return correct;
    }

    public int getTotal() {
        return total;
    }

    public int getXp() {
        return xp;
    }
}
