package com.mockinterview.ai;

import com.mockinterview.dto.ai.ConversationPrompt;
import com.mockinterview.dto.ai.DialogTranslation;
import com.mockinterview.dto.ai.DialogTranslationPrompt;
import com.mockinterview.dto.ai.ConversationReply;
import com.mockinterview.dto.ai.ConversationSummaryPrompt;
import com.mockinterview.dto.ai.EvaluationPrompt;
import com.mockinterview.dto.ai.ReferenceAnswer;
import com.mockinterview.dto.ai.ReferenceAnswerPrompt;
import com.mockinterview.dto.ai.GeneratedQuestion;
import com.mockinterview.dto.ai.LanguageReviewPrompt;
import com.mockinterview.dto.ai.LlmStatus;
import com.mockinterview.dto.ai.QuestionPrompt;
import com.mockinterview.dto.ai.ReadingPassage;
import com.mockinterview.dto.ai.ReadingPrompt;
import com.mockinterview.dto.ai.SentenceCheck;
import com.mockinterview.dto.ai.SentenceCheckPrompt;
import com.mockinterview.dto.ai.SessionSummary;
import com.mockinterview.dto.ai.SummaryPrompt;
import com.mockinterview.dto.ai.TurnEvaluation;
import com.mockinterview.entity.json.LanguageFeedback;

/** Gateway: the only way services talk to an LLM. Tests swap it for a stub. */
public interface LlmGateway {

    GeneratedQuestion generateQuestion(QuestionPrompt prompt);

    ConversationReply generateReply(ConversationPrompt prompt);

    LanguageFeedback reviewLanguage(LanguageReviewPrompt prompt);

    TurnEvaluation evaluateTurn(EvaluationPrompt prompt);

    /** A correct textbook answer to a theory question that has no bank answer, used as the evaluator's reference. */
    ReferenceAnswer writeReferenceAnswer(ReferenceAnswerPrompt prompt);

    SessionSummary summarize(SummaryPrompt prompt);

    SessionSummary summarizeConversation(ConversationSummaryPrompt prompt);

    SentenceCheck checkSentence(SentenceCheckPrompt prompt);

    ReadingPassage writeReading(ReadingPrompt prompt);

    /** Translates the numbered lines of a sample dialogue (one translation per line, same order). */
    DialogTranslation translateDialog(DialogTranslationPrompt prompt);

    LlmStatus status();
}
