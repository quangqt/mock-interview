package com.mockinterview.constant;

/** Spaced review and notebook limits. */
public final class ReviewConstants {

    /** Days until the next review for each Leitner box (index = box). */
    public static final int[] BOX_INTERVAL_DAYS = {0, 1, 3, 7, 14, 30, 60};
    public static final int AGAIN_DELAY_MINUTES = 10;
    public static final int MASTERED_BOX = 5;
    public static final int DEFAULT_DUE_LIMIT = 20;
    public static final int MAX_DUE_LIMIT = 100;
    public static final int NOTEBOOK_LIST_LIMIT = 500;
    public static final int READING_MAX_ITEMS = 6;
    public static final int MAX_NORMALIZED_LENGTH = 500;
    /** Scores from the sentence check mapped to a suggested grade. */
    public static final int EASY_SCORE = 90;
    public static final int GOOD_SCORE = 70;
    public static final int HARD_SCORE = 40;

    private ReviewConstants() {
    }
}
