package com.mockinterview.ai;

import com.mockinterview.config.AppConfig;
import com.mockinterview.dto.ai.LlmStatus;
import com.mockinterview.entity.enums.LlmProviderType;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.enterprise.context.ApplicationScoped;

/** Any OpenAI-compatible endpoint: Groq, Gemini (OpenAI compatibility), OpenRouter, OpenAI, LM Studio... */
@ApplicationScoped
public class OpenAiCompatibleChatModelProvider implements ChatModelProvider {

    @Override
    public LlmProviderType type() {
        return LlmProviderType.OPENAI_COMPATIBLE;
    }

    @Override
    public ChatModel create(AppConfig.Llm config) {
        AppConfig.OpenAi openAi = config.openai();
        String apiKey = openAi.apiKey().filter(k -> !k.isBlank())
                .orElseThrow(() -> new AppException(ErrorCode.LLM_NOT_CONFIGURED));
        return OpenAiChatModel.builder()
                .baseUrl(openAi.baseUrl())
                .apiKey(apiKey)
                .modelName(openAi.model())
                .temperature(config.temperature())
                .timeout(config.timeout())
                .responseFormat(openAi.jsonMode() ? ResponseFormat.JSON : ResponseFormat.TEXT)
                .logRequests(config.logRequests())
                .logResponses(config.logRequests())
                .build();
    }

    @Override
    public LlmStatus status(AppConfig.Llm config) {
        AppConfig.OpenAi openAi = config.openai();
        boolean configured = openAi.apiKey().filter(k -> !k.isBlank()).isPresent();
        return new LlmStatus(type().name(), openAi.model(), openAi.baseUrl(), configured);
    }
}
