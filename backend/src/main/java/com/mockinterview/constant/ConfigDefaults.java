package com.mockinterview.constant;

/** Default values used by @ConfigMapping when a property is missing. */
public final class ConfigDefaults {

    public static final String LLM_PROVIDER = "OLLAMA";
    public static final String OLLAMA_BASE_URL = "http://localhost:11434";
    public static final String OLLAMA_MODEL = "qwen3:8b";
    public static final String OPENAI_BASE_URL = "https://api.groq.com/openai/v1";
    public static final String OPENAI_MODEL = "openai/gpt-oss-120b";
    public static final String TEMPERATURE = "0.4";
    public static final String TIMEOUT = "PT3M";
    public static final String NUM_CTX = "8192";
    public static final String PASS_THRESHOLD = "70";
    public static final String DEFAULT_QUESTIONS = "8";
    public static final String OPENING_QUESTIONS = "2";
    public static final String PRACTICAL_QUESTIONS = "3";
    /** Relative to the backend folder, where quarkus:dev runs. */
    public static final String DIALOGS_DATA_PATH = "../data/dailydialog/data.zip";
    public static final String DEFAULT_CONVERSATION_TURNS = "10";
    public static final String MAX_RETRIES = "1";
    public static final String MAX_CV_CHARS = "12000";

    private ConfigDefaults() {
    }
}
