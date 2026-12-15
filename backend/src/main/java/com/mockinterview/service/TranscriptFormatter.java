package com.mockinterview.service;

import com.mockinterview.constant.AppConstants;
import com.mockinterview.entity.PracticeSession;
import com.mockinterview.entity.PracticeTurn;
import com.mockinterview.entity.json.LanguageFeedback;
import com.mockinterview.util.TextUtils;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.stream.Collectors;

/** Renders past turns as plain text for prompts ("Q1: ... / A1: ..." or "AI: ... / Learner: ..."). */
@ApplicationScoped
public class TranscriptFormatter {

    public String format(PracticeSession session) {
        StringBuilder sb = new StringBuilder();
        session.answeredTurns().forEach(t -> appendNumbered(sb, t));
        return sb.toString().trim();
    }

    public String formatResults(PracticeSession session) {
        StringBuilder sb = new StringBuilder();
        session.answeredTurns().forEach(t -> appendResult(sb, t));
        return sb.toString().trim();
    }

    public String formatConversation(PracticeSession session) {
        StringBuilder sb = new StringBuilder();
        session.answeredTurns().forEach(t -> appendExchange(sb, t));
        return sb.toString().trim();
    }

    public String formatConversationResults(PracticeSession session) {
        StringBuilder sb = new StringBuilder();
        session.answeredTurns().forEach(t -> appendLanguageResult(sb, t));
        return sb.toString().trim();
    }

    private void appendNumbered(StringBuilder sb, PracticeTurn t) {
        numbered(sb, AppConstants.TRANSCRIPT_QUESTION_PREFIX, t.getOrderIndex(), t.getAiMessage());
        numbered(sb, AppConstants.TRANSCRIPT_ANSWER_PREFIX, t.getOrderIndex(), answerOf(t));
    }

    private void appendResult(StringBuilder sb, PracticeTurn t) {
        appendNumbered(sb, t);
        sb.append(AppConstants.TRANSCRIPT_SCORE_LABEL).append(t.getScore()).append(AppConstants.NEW_LINE);
        sb.append(AppConstants.TRANSCRIPT_FEEDBACK_LABEL).append(TextUtils.orEmpty(t.getFeedback()))
                .append(AppConstants.NEW_LINE).append(AppConstants.NEW_LINE);
    }

    private void appendExchange(StringBuilder sb, PracticeTurn t) {
        line(sb, AppConstants.TRANSCRIPT_AI_PREFIX, t.getAiMessage());
        line(sb, AppConstants.TRANSCRIPT_LEARNER_PREFIX, answerOf(t));
    }

    private void appendLanguageResult(StringBuilder sb, PracticeTurn t) {
        appendExchange(sb, t);
        LanguageFeedback f = t.getLanguageFeedback();
        if (f != null) {
            sb.append(AppConstants.TRANSCRIPT_SCORE_LABEL).append(f.score()).append(AppConstants.NEW_LINE);
            sb.append(AppConstants.TRANSCRIPT_MISTAKES_LABEL).append(mistakes(f.mistakes())).append(AppConstants.NEW_LINE);
        }
        sb.append(AppConstants.NEW_LINE);
    }

    private String mistakes(List<LanguageFeedback.Mistake> mistakes) {
        if (mistakes == null) {
            return AppConstants.EMPTY;
        }
        return mistakes.stream().map(m -> m.original() + AppConstants.TRANSCRIPT_ARROW + m.correction())
                .collect(Collectors.joining(AppConstants.TRANSCRIPT_ITEM_SEPARATOR));
    }

    private String answerOf(PracticeTurn t) {
        return TextUtils.isBlank(t.getAnswer()) ? AppConstants.NOT_ANSWERED_MARKER : t.getAnswer();
    }

    private void numbered(StringBuilder sb, String prefix, int order, String text) {
        line(sb, prefix + order, text);
    }

    private void line(StringBuilder sb, String prefix, String text) {
        sb.append(prefix).append(AppConstants.TRANSCRIPT_SEPARATOR).append(text).append(AppConstants.NEW_LINE);
    }
}
