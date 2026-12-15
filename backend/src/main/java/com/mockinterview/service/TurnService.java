package com.mockinterview.service;

import com.mockinterview.dto.ai.GeneratedTurn;
import com.mockinterview.entity.PracticeSession;
import com.mockinterview.entity.PracticeTurn;
import com.mockinterview.entity.enums.TurnStage;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import com.mockinterview.policy.ModePolicy;
import com.mockinterview.policy.ModePolicyFactory;
import com.mockinterview.util.TextUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** Asks the session's mode policy for the next AI message and appends it as a new turn. */
@ApplicationScoped
public class TurnService {

    @Inject
    ModePolicyFactory policyFactory;

    public PracticeTurn appendNextTurn(PracticeSession session) {
        ModePolicy policy = policyFactory.forMode(session.getMode());
        TurnStage stage = policy.nextStage(session);
        PracticeTurn turn = toTurn(policy.generate(session, stage), stage, session.getTurns().size() + 1);
        session.addTurn(turn);
        return turn;
    }

    private PracticeTurn toTurn(GeneratedTurn generated, TurnStage stage, int order) {
        if (generated == null || TextUtils.isBlank(generated.message())) {
            throw new AppException(ErrorCode.LLM_BAD_RESPONSE);
        }
        PracticeTurn turn = new PracticeTurn();
        turn.setOrderIndex(order);
        turn.setStage(stage);
        turn.setAiMessage(generated.message().trim());
        turn.setAiMessageTranslation(TextUtils.isBlank(generated.translation()) ? null : generated.translation().trim());
        turn.setBankQuestionId(generated.bankQuestionId());
        turn.setReferencePoints(generated.referencePoints());
        return turn;
    }
}
