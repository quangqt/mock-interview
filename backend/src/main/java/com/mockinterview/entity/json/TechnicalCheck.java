package com.mockinterview.entity.json;

import com.mockinterview.entity.enums.TechnicalVerdict;

import java.util.List;

/**
 * Technical check of one answer (stored in practice_turn.technical_check): the verdict and each wrong statement with
 * its correction, judged against the reference answer.
 */
public record TechnicalCheck(
        TechnicalVerdict verdict,
        List<Mistake> mistakes) {

    /** claim: what the candidate said, quoted; correction: what is actually true, in the explanation language. */
    public record Mistake(String claim, String correction) {
    }
}
