package com.mockinterview.ai;

import com.mockinterview.constant.PromptPaths;
import com.mockinterview.constant.PromptVariables;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/** LangChain4j AI Service for English teaching: feedback cards, practice sentence checks, reading passages. Returns raw JSON. */
public interface TutorAi {

    @SystemMessage(fromResource = PromptPaths.SYSTEM_TUTOR)
    @UserMessage(fromResource = PromptPaths.REVIEW_LANGUAGE)
    String review(
            @V(PromptVariables.SITUATION) String situation,
            @V(PromptVariables.LEVEL) String level,
            @V(PromptVariables.EXPLANATION_LANGUAGE) String explanationLanguage,
            @V(PromptVariables.AI_MESSAGE) String aiMessage,
            @V(PromptVariables.ANSWER) String answer,
            @V(PromptVariables.INPUT_METHOD) String inputMethod);

    @SystemMessage(fromResource = PromptPaths.SYSTEM_TUTOR)
    @UserMessage(fromResource = PromptPaths.CHECK_SENTENCE)
    String checkSentence(
            @V(PromptVariables.LEVEL) String level,
            @V(PromptVariables.EXPLANATION_LANGUAGE) String explanationLanguage,
            @V(PromptVariables.ITEM_TEXT) String itemText,
            @V(PromptVariables.ITEM_TYPE) String itemType,
            @V(PromptVariables.MEANING) String meaning,
            @V(PromptVariables.SENTENCE) String sentence,
            @V(PromptVariables.INPUT_METHOD) String inputMethod);

    @SystemMessage(fromResource = PromptPaths.SYSTEM_TUTOR)
    @UserMessage(fromResource = PromptPaths.READING_PASSAGE)
    String writeReading(
            @V(PromptVariables.LEVEL) String level,
            @V(PromptVariables.EXPLANATION_LANGUAGE) String explanationLanguage,
            @V(PromptVariables.ITEMS) String items);

    @SystemMessage(fromResource = PromptPaths.SYSTEM_TUTOR)
    @UserMessage(fromResource = PromptPaths.TRANSLATE_DIALOG)
    String translateDialog(
            @V(PromptVariables.LEVEL) String level,
            @V(PromptVariables.EXPLANATION_LANGUAGE) String targetLanguage,
            @V(PromptVariables.LINE_COUNT) int lineCount,
            @V(PromptVariables.LINES) String lines);
}
