package com.mockinterview.ai;

import com.mockinterview.constant.PromptPaths;
import com.mockinterview.constant.PromptVariables;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/** LangChain4j AI Service that scores answers, writes model answers and session summaries. Returns raw JSON. */
public interface EvaluatorAi {

    @SystemMessage(fromResource = PromptPaths.SYSTEM_EVALUATOR)
    @UserMessage(fromResource = PromptPaths.EVALUATE_TURN)
    String evaluateTurn(
            @V(PromptVariables.LANGUAGE) String language,
            @V(PromptVariables.TRANSLATION_LANGUAGE) String translationLanguage,
            @V(PromptVariables.EXPLANATION_LANGUAGE) String explanationLanguage,
            @V(PromptVariables.ROLE) String role,
            @V(PromptVariables.SENIORITY) String seniority,
            @V(PromptVariables.BACKGROUND) String background,
            @V(PromptVariables.QUESTION) String question,
            @V(PromptVariables.ANSWER) String answer,
            @V(PromptVariables.REFERENCE_POINTS) String referencePoints,
            @V(PromptVariables.REFERENCE_ANSWER) String referenceAnswer,
            @V(PromptVariables.QUESTION_KIND) String questionKind);

    @SystemMessage(fromResource = PromptPaths.SYSTEM_EVALUATOR)
    @UserMessage(fromResource = PromptPaths.REFERENCE_ANSWER)
    String writeReferenceAnswer(
            @V(PromptVariables.LANGUAGE) String language,
            @V(PromptVariables.EXPLANATION_LANGUAGE) String explanationLanguage,
            @V(PromptVariables.ROLE) String role,
            @V(PromptVariables.SENIORITY) String seniority,
            @V(PromptVariables.LANGUAGE_FOCUS) String track,
            @V(PromptVariables.QUESTION) String question);

    @SystemMessage(fromResource = PromptPaths.SYSTEM_EVALUATOR)
    @UserMessage(fromResource = PromptPaths.SUMMARIZE)
    String summarize(
            @V(PromptVariables.LANGUAGE) String language,
            @V(PromptVariables.ROLE) String role,
            @V(PromptVariables.SENIORITY) String seniority,
            @V(PromptVariables.TURN_RESULTS) String turnResults);

    @SystemMessage(fromResource = PromptPaths.SYSTEM_TUTOR)
    @UserMessage(fromResource = PromptPaths.SUMMARIZE_CONVERSATION)
    String summarizeConversation(
            @V(PromptVariables.TOPIC) String topic,
            @V(PromptVariables.LEVEL) String level,
            @V(PromptVariables.EXPLANATION_LANGUAGE) String explanationLanguage,
            @V(PromptVariables.TURN_RESULTS) String turnResults);
}
