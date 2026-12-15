package com.mockinterview.ai;

import com.mockinterview.config.AppConfig;
import com.mockinterview.dto.ai.LlmStatus;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import dev.langchain4j.model.chat.ChatModel;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

/** Factory: builds (once, lazily) the ChatModel for the provider selected in app.llm.provider. */
@ApplicationScoped
public class ChatModelFactory {

    @Inject
    AppConfig config;

    @Inject
    Instance<ChatModelProvider> providers;

    private volatile ChatModel chatModel;

    public ChatModel chatModel() {
        if (chatModel == null) {
            synchronized (this) {
                if (chatModel == null) {
                    chatModel = activeProvider().create(config.llm());
                }
            }
        }
        return chatModel;
    }

    public LlmStatus status() {
        return activeProvider().status(config.llm());
    }

    private ChatModelProvider activeProvider() {
        return providers.stream()
                .filter(p -> p.type() == config.llm().provider())
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.LLM_NOT_CONFIGURED));
    }
}
