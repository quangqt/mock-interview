package com.mockinterview.ai;

import com.mockinterview.config.AppConfig;
import com.mockinterview.dto.ai.LlmStatus;
import com.mockinterview.entity.enums.LlmProviderType;
import dev.langchain4j.model.chat.ChatModel;

/** Strategy: one implementation per LLM backend. Add a provider = add a bean implementing this. */
public interface ChatModelProvider {

    LlmProviderType type();

    ChatModel create(AppConfig.Llm config);

    LlmStatus status(AppConfig.Llm config);
}
