package com.mockinterview.entity.enums;

/** Whether an answer is technically right, judged against the reference answer (or by the model when there is none). */
public enum TechnicalVerdict {
    CORRECT,
    PARTLY_CORRECT,
    INCORRECT,
    NOT_APPLICABLE
}
