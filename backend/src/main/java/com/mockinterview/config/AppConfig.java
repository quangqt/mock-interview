package com.mockinterview.config;

import com.mockinterview.constant.AppConstants;
import com.mockinterview.constant.ConfigDefaults;
import com.mockinterview.entity.enums.LlmProviderType;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

import java.time.Duration;
import java.util.Optional;

/** Type-safe view of every "app.*" property in application.properties. */
@ConfigMapping(prefix = AppConstants.CONFIG_PREFIX)
public interface AppConfig {

    Llm llm();

    Interview interview();

    Practice practice();

    Dialogs dialogs();

    interface Llm {
        @WithDefault(ConfigDefaults.LLM_PROVIDER)
        LlmProviderType provider();

        @WithDefault(ConfigDefaults.TEMPERATURE)
        double temperature();

        @WithDefault(ConfigDefaults.TIMEOUT)
        Duration timeout();

        @WithDefault("false")
        boolean logRequests();

        /** Extra attempts when the model returns invalid JSON. */
        @WithDefault(ConfigDefaults.MAX_RETRIES)
        int maxRetries();

        Ollama ollama();

        OpenAi openai();
    }

    interface Ollama {
        @WithDefault(ConfigDefaults.OLLAMA_BASE_URL)
        String baseUrl();

        @WithDefault(ConfigDefaults.OLLAMA_MODEL)
        String model();

        @WithDefault(ConfigDefaults.NUM_CTX)
        int numCtx();

        /** Set false for thinking models (qwen3) to answer faster. Leave empty for models without thinking. */
        Optional<Boolean> think();
    }

    interface OpenAi {
        @WithDefault(ConfigDefaults.OPENAI_BASE_URL)
        String baseUrl();

        @WithDefault(ConfigDefaults.OPENAI_MODEL)
        String model();

        Optional<String> apiKey();

        /** Ask for response_format=json_object. Turn off if a provider rejects it. */
        @WithDefault("true")
        boolean jsonMode();
    }

    interface Interview {
        @WithDefault(ConfigDefaults.PASS_THRESHOLD)
        int passThreshold();

        @WithDefault(ConfigDefaults.DEFAULT_QUESTIONS)
        int defaultQuestions();

        @WithDefault(ConfigDefaults.OPENING_QUESTIONS)
        int openingQuestions();

        @WithDefault(ConfigDefaults.MAX_CV_CHARS)
        int maxCvChars();

        /** Real-world questions in an interview on a programming language; the rest is theory. */
        @WithDefault(ConfigDefaults.PRACTICAL_QUESTIONS)
        int practicalQuestions();
    }

    interface Practice {
        @WithDefault(ConfigDefaults.DEFAULT_CONVERSATION_TURNS)
        int defaultConversationTurns();
    }

    interface Dialogs {
        /** DailyDialog data.zip (ConvLab mirror); imported in the background at startup when present. */
        @WithDefault(ConfigDefaults.DIALOGS_DATA_PATH)
        String dataPath();
    }
}
