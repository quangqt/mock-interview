package com.mockinterview.entity.enums;

import java.util.Arrays;
import java.util.Optional;

/** Topics of the DailyDialog dataset; sourceLabel is the label used in its files. */
public enum DialogTopic {
    ORDINARY_LIFE("Ordinary Life"),
    WORK("Work"),
    TOURISM("Tourism"),
    RELATIONSHIP("Relationship"),
    HEALTH("Health"),
    FINANCE("Finance"),
    SCHOOL_LIFE("School Life"),
    ATTITUDE_EMOTION("Attitude & Emotion"),
    CULTURE_EDUCATION("Culture & Education"),
    POLITICS("Politics");

    private final String sourceLabel;

    DialogTopic(String sourceLabel) {
        this.sourceLabel = sourceLabel;
    }

    public static Optional<DialogTopic> fromSourceLabel(String label) {
        return Arrays.stream(values()).filter(t -> t.sourceLabel.equals(label)).findFirst();
    }
}
