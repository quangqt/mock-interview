package com.mockinterview.mapper;

import com.mockinterview.constant.AppConstants;
import com.mockinterview.dto.bank.BankQuestion;
import com.mockinterview.dto.response.TechnicalReviewResponse;
import com.mockinterview.dto.response.TurnResponse;
import com.mockinterview.dto.response.TurnReviewResponse;
import com.mockinterview.entity.PracticeTurn;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.ProgrammingLanguage;
import com.mockinterview.entity.enums.TechnicalVerdict;
import com.mockinterview.entity.json.TechnicalCheck;
import com.mockinterview.service.QuestionBankService;
import com.mockinterview.util.TextUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class TurnMapper implements BaseMapper<PracticeTurn, TurnResponse> {

    @Inject
    QuestionBankService questionBank;

    @Override
    public TurnResponse toResponse(PracticeTurn t) {
        return new TurnResponse(t.getId(), t.getOrderIndex(), t.getStage(), t.getAiMessage(),
                t.getAiMessageTranslation(), t.getAnswer(), t.isSpoken(), t.getLanguageFeedback());
    }

    public TurnReviewResponse toReview(PracticeTurn t) {
        return new TurnReviewResponse(t.getOrderIndex(), t.getStage(), t.getAiMessage(), t.getAiMessageTranslation(),
                t.getAnswer(), t.isSpoken(), t.getScore(), t.getFeedback(), t.getSuggestedAnswer(),
                t.getSuggestedAnswerTranslation(), t.getLanguageFeedback(), keyPoints(t), technical(t));
    }

    private List<String> keyPoints(PracticeTurn t) {
        return TextUtils.isBlank(t.getReferencePoints()) ? List.of()
                : List.of(t.getReferencePoints().split(AppConstants.REFERENCE_POINT_SEPARATOR));
    }

    /** Bank questions show the curated answer and its sources; other technical questions show the model's answer. */
    private TechnicalReviewResponse technical(PracticeTurn t) {
        if (!t.asksTheory()) {
            return null;
        }
        TechnicalCheck check = t.getTechnicalCheck();
        Optional<BankQuestion> bank = questionBank.find(t.getBankQuestionId());
        TechnicalVerdict verdict = check == null ? null : check.verdict();
        if (bank.isEmpty() && (verdict == null || verdict == TechnicalVerdict.NOT_APPLICABLE)) {
            return null;
        }
        List<TechnicalCheck.Mistake> mistakes = check == null || check.mistakes() == null ? List.of() : check.mistakes();
        if (bank.isPresent()) {
            boolean vietnamese = t.getSession().getLanguage() == LanguageCode.VI;
            BankQuestion q = bank.get();
            return new TechnicalReviewResponse(verdict, mistakes, vietnamese ? q.answer().vi() : q.answer().en(),
                    vietnamese ? q.answer().en() : q.answer().vi(), q.sources(), true);
        }
        return new TechnicalReviewResponse(verdict, mistakes, t.getReferenceAnswer(), t.getReferenceAnswerTranslation(),
                docs(t), false);
    }

    private List<String> docs(PracticeTurn t) {
        ProgrammingLanguage language = t.getSession().getContext().programmingLanguage();
        return language == null ? List.of() : List.of(questionBank.bank(language).docs());
    }
}
