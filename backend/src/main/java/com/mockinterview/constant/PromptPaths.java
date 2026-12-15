package com.mockinterview.constant;

/** Classpath locations of prompt templates (prompt text never lives in Java code). */
public final class PromptPaths {

    public static final String SYSTEM_INTERVIEWER = "/prompts/system-interviewer.txt";
    public static final String NEXT_QUESTION = "/prompts/next-question.txt";
    public static final String SYSTEM_EVALUATOR = "/prompts/system-evaluator.txt";
    public static final String EVALUATE_TURN = "/prompts/evaluate-turn.txt";
    public static final String REFERENCE_ANSWER = "/prompts/reference-answer.txt";
    public static final String SUMMARIZE = "/prompts/summarize-interview.txt";
    public static final String SYSTEM_PARTNER = "/prompts/system-conversation-partner.txt";
    public static final String CONVERSATION_REPLY = "/prompts/conversation-reply.txt";
    public static final String SYSTEM_TUTOR = "/prompts/system-tutor.txt";
    public static final String REVIEW_LANGUAGE = "/prompts/review-language.txt";
    public static final String SUMMARIZE_CONVERSATION = "/prompts/summarize-conversation.txt";
    public static final String CHECK_SENTENCE = "/prompts/check-sentence.txt";
    public static final String READING_PASSAGE = "/prompts/reading-passage.txt";
    public static final String TRANSLATE_DIALOG = "/prompts/translate-dialog.txt";
    /** One guide per TurnStage used by interviews, e.g. /prompts/stage/FOLLOW_UP.txt */
    public static final String STAGE_GUIDE_TEMPLATE = "/prompts/stage/%s.txt";
    /** Curated course content, e.g. /course/daily.json */
    public static final String COURSE_TEMPLATE = "/course/%s.json";
    public static final String QUESTION_BANK_TEMPLATE = "/question-bank/%s.json";

    private PromptPaths() {
    }
}
