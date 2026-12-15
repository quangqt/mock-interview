package com.mockinterview.entity.enums;

/** Kind of AI message in a turn. Picked by the session's ModePolicy. */
public enum TurnStage {
    OPENING,
    CV_DEEP_DIVE,
    DOMAIN_QUESTION,
    FOLLOW_UP,
    LANGUAGE_THEORY,
    CONVERSATION
}
