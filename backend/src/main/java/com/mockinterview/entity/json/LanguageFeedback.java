package com.mockinterview.entity.json;

import com.mockinterview.entity.enums.HighlightType;

import java.util.List;

/**
 * English feedback on one answer (JSON returned by the tutor model, stored in practice_turn.language_feedback).
 * corrected / natural / example are English; explanation, meaning and tip are in the session's feedback language.
 */
public record LanguageFeedback(
        Integer score,
        String corrected,
        String natural,
        List<Mistake> mistakes,
        List<Highlight> highlights,
        List<PronunciationHint> pronunciationHints) {

    public record Mistake(String original, String correction, String explanation) {
    }

    /** text is copied word for word from the natural sentence or the AI message, so the UI can mark it. */
    public record Highlight(HighlightType type, String text, String meaning, String example) {
    }

    /** A word the speech recognition probably misheard: what it heard, what was meant, how to say it. */
    public record PronunciationHint(String heard, String meant, String tip) {
    }
}
