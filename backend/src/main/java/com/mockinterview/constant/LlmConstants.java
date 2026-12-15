package com.mockinterview.constant;

public final class LlmConstants {

    public static final String OLLAMA_TAGS_PATH = "/api/tags";
    public static final int STATUS_TIMEOUT_SECONDS = 3;
    public static final int HTTP_OK = 200;
    /** Passed to prompts when no translation is wanted. The prompt tells the model to return "". */
    public static final String NO_TRANSLATION = "NONE";
    /** Tells the reviewer how the answer was entered (speech text may contain misheard words). */
    public static final String INPUT_SPEECH = "SPEECH (browser speech recognition, may contain misheard words)";
    public static final String INPUT_TYPED = "TYPED";
    /** Background sent to interview prompts when there is no CV (domain interview). */
    public static final String NO_CV_BACKGROUND = "No CV was provided. Base the interview on the role and these focus areas: ";
    public static final String NOT_SPECIFIED = "not specified";
    /** Programming language focus line: name, then the core topics of its question bank. */
    public static final String LANGUAGE_FOCUS = "%s (core topics: %s)";
    public static final String NO_LANGUAGE_FOCUS = "none (no specific technology)";
    public static final String NO_REFERENCE_POINTS = "none";
    public static final String NO_REFERENCE_ANSWER = "none";
    public static final String QUESTION_KIND_THEORY = "THEORY (a question about a technical concept)";
    public static final String QUESTION_KIND_OTHER = "OTHER (experience, motivation or a practical scenario)";
    /** Numbered dialogue line for translation: number, speaker, text. */
    public static final String DIALOG_LINE = "%d. %s: %s";
    public static final String SITUATION_INTERVIEW = "Job interview for a %s %s position";
    public static final String SITUATION_CONVERSATION = "Everyday conversation about: %s";
    /** One notebook item per line in the reading prompt: "- text (meaning)". */
    public static final String ITEM_LINE = "- %s (%s)";
    /** The sentence check has no session level; the tutor system prompt needs one. */
    public static final String DEFAULT_LEVEL = "B1";
    public static final int MIN_SCORE_VALUE = 0;
    public static final int MAX_SCORE_VALUE = 100;
    public static final String NO_ITEMS = "(no saved items yet: choose useful everyday words yourself)";
    public static final String THINK_BLOCK_REGEX = "(?s)<think>.*?</think>";
    public static final char JSON_OBJECT_START = '{';
    public static final char JSON_OBJECT_END = '}';

    private LlmConstants() {
    }
}
