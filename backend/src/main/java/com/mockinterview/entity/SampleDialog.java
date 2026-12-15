package com.mockinterview.entity;

import com.mockinterview.entity.enums.DialogTopic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** A sample everyday dialogue imported from DailyDialog (CC BY-NC-SA 4.0), served without calling the model. */
@Entity
@Table(name = "sample_dialog")
public class SampleDialog extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DialogTopic topic;

    /** Id in the dataset (e.g. dailydialog-train-0): makes the import idempotent. */
    @Column(name = "source_id", nullable = false, unique = true, length = 60)
    private String sourceId;

    /** True once every line has a Vietnamese translation (translated once by the model, then reused). */
    @Column(nullable = false)
    private boolean translated;

    @OneToMany(mappedBy = "dialog", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    private List<DialogLine> lines = new ArrayList<>();

    public void addLine(DialogLine line) {
        line.setDialog(this);
        lines.add(line);
    }

    public DialogTopic getTopic() {
        return topic;
    }

    public void setTopic(DialogTopic topic) {
        this.topic = topic;
    }

    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public boolean isTranslated() {
        return translated;
    }

    public void setTranslated(boolean translated) {
        this.translated = translated;
    }

    public List<DialogLine> getLines() {
        return lines;
    }
}
