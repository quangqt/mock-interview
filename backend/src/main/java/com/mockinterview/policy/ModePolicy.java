package com.mockinterview.policy;

import com.mockinterview.dto.request.CreateSessionRequest;
import com.mockinterview.entity.PracticeSession;
import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.entity.enums.TurnStage;
import com.mockinterview.dto.ai.GeneratedTurn;

/** Strategy: everything that differs between practice modes. One bean per mode, picked by ModePolicyFactory. */
public interface ModePolicy {

    PracticeMode mode();

    /** Throws AppException when a field this mode needs is missing. */
    void validate(CreateSessionRequest request);

    /** Fills the mode-specific settings (language, feedback, turn count) on a new session. */
    void applyDefaults(PracticeSession session, CreateSessionRequest request);

    boolean requiresCv();

    /** Which kind of AI message comes next. */
    TurnStage nextStage(PracticeSession session);

    /** Asks the model for the next AI message of the given stage. */
    GeneratedTurn generate(PracticeSession session, TurnStage stage);

    /** Interviews score every answer and write suggested answers; conversations are scored on English only. */
    boolean scoresTurns();
}
