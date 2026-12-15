package com.mockinterview.constant;

/** Technical constants shared across layers (no user-facing text here: use i18n). */
public final class AppConstants {

    public static final String CONFIG_PREFIX = "app";
    public static final int MIN_SCORE = 0;
    public static final int MAX_SCORE = 100;
    public static final int MIN_TURNS = 3;
    public static final int MAX_TURNS = 30;
    public static final int MAX_TEXT_LENGTH = 20_000;
    public static final int MAX_ANSWER_LENGTH = 8_000;
    public static final int MAX_SHORT_TEXT_LENGTH = 255;
    public static final String EMPTY = "";
    public static final String NEW_LINE = "\n";
    public static final String TRANSCRIPT_QUESTION_PREFIX = "Q";
    public static final String TRANSCRIPT_ANSWER_PREFIX = "A";
    public static final String TRANSCRIPT_SEPARATOR = ": ";
    public static final String TRANSCRIPT_SCORE_LABEL = "Score: ";
    public static final String TRANSCRIPT_FEEDBACK_LABEL = "Feedback: ";
    public static final int RECENT_SESSIONS_LIMIT = 50;
    /** Warm-up questions before an interview on a programming language (fewer than usual: theory matters more). */
    public static final int LANGUAGE_OPENING_QUESTIONS = 1;
    /** DailyDialog import: entry inside data.zip, dialogue length kept (lines), rows per transaction. */
    public static final String DIALOGS_ZIP_ENTRY = "data/dialogues.json";
    public static final int DIALOG_MIN_LINES = 4;
    public static final int DIALOG_MAX_LINES = 12;
    public static final int DIALOG_IMPORT_BATCH = 500;
    public static final String SPEAKER_A = "A";
    public static final String SPEAKER_B = "B";
    /** Separator of reference points stored in practice_turn.reference_points. */
    public static final String REFERENCE_POINT_SEPARATOR = "\n";
    public static final int DASHBOARD_RECENT_SESSIONS = 5;
    /** Days of activity shown on the dashboard (12 weeks). */
    public static final int ACTIVITY_DAYS = 84;
    public static final String TRANSCRIPT_AI_PREFIX = "AI";
    public static final String TRANSCRIPT_LEARNER_PREFIX = "Learner";
    public static final String TRANSCRIPT_MISTAKES_LABEL = "Mistakes: ";
    public static final String TRANSCRIPT_ITEM_SEPARATOR = "; ";
    public static final String TRANSCRIPT_ARROW = " -> ";
    public static final String NOT_ANSWERED_MARKER = "(no answer)";
    public static final String LIST_ITEM_PREFIX = "- ";
    public static final String HEADER_ACCEPT_LANGUAGE = "Accept-Language";
    public static final String MULTIPART_FILE = "file";
    public static final String MULTIPART_PAYLOAD = "payload";

    /** Courses in resources/course, in the order shown; the first is the default for "continue". */
    public static final java.util.List<String> COURSE_IDS = java.util.List.of("daily", "it");
    /** XP for finishing a lesson, plus one per exercise right on the first try. */
    public static final int LESSON_BASE_XP = 10;
    public static final int MAX_LESSON_EXERCISES = 200;

    private AppConstants() {
    }

    /** Theory answer verdict from its score when the model gives none. */
    public static final int CORRECT_SCORE = 80;
    public static final int PARTLY_CORRECT_SCORE = 40;
}
