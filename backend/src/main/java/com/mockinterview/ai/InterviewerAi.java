package com.mockinterview.ai;

import com.mockinterview.constant.PromptPaths;
import com.mockinterview.constant.PromptVariables;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/** LangChain4j AI Service that writes interview questions. Prompt text lives in resources/prompts. Returns raw JSON. */
public interface InterviewerAi {

    @SystemMessage(fromResource = PromptPaths.SYSTEM_INTERVIEWER)
    @UserMessage(fromResource = PromptPaths.NEXT_QUESTION)
    String nextQuestion(
            @V(PromptVariables.LANGUAGE) String language,
            @V(PromptVariables.TRANSLATION_LANGUAGE) String translationLanguage,
            @V(PromptVariables.ROLE) String role,
            @V(PromptVariables.SENIORITY) String seniority,
            @V(PromptVariables.BACKGROUND) String background,
            @V(PromptVariables.EXPERIENCE) String experience,
            @V(PromptVariables.TRANSCRIPT) String transcript,
            @V(PromptVariables.STAGE) String stage,
            @V(PromptVariables.STAGE_GUIDE) String stageGuide,
            @V(PromptVariables.LANGUAGE_FOCUS) String languageFocus,
            @V(PromptVariables.QUESTION_NUMBER) int questionNumber,
            @V(PromptVariables.TOTAL_QUESTIONS) int totalQuestions);
}
