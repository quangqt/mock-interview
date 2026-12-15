package com.mockinterview.ai;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.mockinterview.constant.AppConstants;
import com.mockinterview.constant.LlmConstants;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;

/** Turns a model reply into a record: drops <think> blocks and code fences, keeps the outer JSON object. */
@ApplicationScoped
public class LlmJsonParser {

    /** Lenient: models sometimes write enum values in lower case or invent new ones (read as null). */
    private final ObjectMapper mapper = JsonMapper.builder()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true)
            .configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS, true)
            .build();

    public <T> T parse(String raw, Class<T> type) {
        try {
            return mapper.readValue(extractJson(raw), type);
        } catch (Exception e) {
            throw new AppException(ErrorCode.LLM_BAD_RESPONSE, e);
        }
    }

    String extractJson(String raw) {
        String text = raw == null ? AppConstants.EMPTY : raw.replaceAll(LlmConstants.THINK_BLOCK_REGEX, AppConstants.EMPTY);
        int start = text.indexOf(LlmConstants.JSON_OBJECT_START);
        int end = text.lastIndexOf(LlmConstants.JSON_OBJECT_END);
        if (start < 0 || end <= start) {
            throw new AppException(ErrorCode.LLM_BAD_RESPONSE);
        }
        return text.substring(start, end + 1);
    }
}
