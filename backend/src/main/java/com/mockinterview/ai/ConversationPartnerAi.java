package com.mockinterview.ai;

import com.mockinterview.constant.PromptPaths;
import com.mockinterview.constant.PromptVariables;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/** LangChain4j AI Service that plays the other person in an everyday English conversation. Returns raw JSON. */
public interface ConversationPartnerAi {

    @SystemMessage(fromResource = PromptPaths.SYSTEM_PARTNER)
    @UserMessage(fromResource = PromptPaths.CONVERSATION_REPLY)
    String nextReply(
            @V(PromptVariables.TOPIC) String topic,
            @V(PromptVariables.LEVEL) String level,
            @V(PromptVariables.TRANSLATION_LANGUAGE) String translationLanguage,
            @V(PromptVariables.TRANSCRIPT) String transcript,
            @V(PromptVariables.QUESTION_NUMBER) int turnNumber,
            @V(PromptVariables.TOTAL_QUESTIONS) int totalTurns);
}
