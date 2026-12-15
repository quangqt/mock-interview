package com.mockinterview.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** One line of a sample dialogue; speaker is "A" or "B". */
@Entity
@Table(name = "dialog_line")
public class DialogLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dialog_id", nullable = false)
    private SampleDialog dialog;

    @Column(name = "order_index", nullable = false)
    private int orderIndex;

    @Column(nullable = false, length = 1)
    private String speaker;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(columnDefinition = "TEXT")
    private String translation;

    public static DialogLine of(int orderIndex, String speaker, String text) {
        DialogLine line = new DialogLine();
        line.orderIndex = orderIndex;
        line.speaker = speaker;
        line.text = text;
        return line;
    }

    public SampleDialog getDialog() {
        return dialog;
    }

    public void setDialog(SampleDialog dialog) {
        this.dialog = dialog;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    public String getSpeaker() {
        return speaker;
    }

    public String getText() {
        return text;
    }

    public String getTranslation() {
        return translation;
    }

    public void setTranslation(String translation) {
        this.translation = translation;
    }
}
