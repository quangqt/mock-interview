package com.mockinterview.ai;

import com.mockinterview.config.AppConfig;
import com.mockinterview.constant.LlmConstants;
import com.mockinterview.dto.ai.LlmStatus;
import com.mockinterview.entity.enums.LlmProviderType;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.ollama.OllamaChatModel;
import jakarta.enterprise.context.ApplicationScoped;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Local models through Ollama (default, free, private). */
@ApplicationScoped
public class OllamaChatModelProvider implements ChatModelProvider {

    @Override
    public LlmProviderType type() {
        return LlmProviderType.OLLAMA;
    }

    @Override
    public ChatModel create(AppConfig.Llm config) {
        AppConfig.Ollama ollama = config.ollama();
        var builder = OllamaChatModel.builder()
                .baseUrl(ollama.baseUrl())
                .modelName(ollama.model())
                .temperature(config.temperature())
                .timeout(config.timeout())
                .numCtx(ollama.numCtx())
                .responseFormat(ResponseFormat.JSON)
                .logRequests(config.logRequests())
                .logResponses(config.logRequests());
        ollama.think().ifPresent(builder::think);
        return builder.build();
    }

    @Override
    public LlmStatus status(AppConfig.Llm config) {
        AppConfig.Ollama ollama = config.ollama();
        return new LlmStatus(type().name(), ollama.model(), ollama.baseUrl(), modelInstalled(ollama));
    }

    private boolean modelInstalled(AppConfig.Ollama ollama) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(ollama.baseUrl() + LlmConstants.OLLAMA_TAGS_PATH))
                    .timeout(Duration.ofSeconds(LlmConstants.STATUS_TIMEOUT_SECONDS))
                    .GET().build();
            HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == LlmConstants.HTTP_OK && response.body().contains(ollama.model());
        } catch (Exception e) {
            return false;
        }
    }
}
