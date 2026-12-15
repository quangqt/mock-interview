package com.mockinterview.entity.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import jakarta.persistence.AttributeConverter;

/** Template: stores a record as JSON text. Subclasses only name the type. */
public abstract class JsonAttributeConverter<T> implements AttributeConverter<T, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    protected abstract Class<T> type();

    @Override
    public String convertToDatabaseColumn(T value) {
        try {
            return value == null ? null : MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new AppException(ErrorCode.INTERNAL, e);
        }
    }

    @Override
    public T convertToEntityAttribute(String json) {
        try {
            return json == null || json.isBlank() ? null : MAPPER.readValue(json, type());
        } catch (JsonProcessingException e) {
            throw new AppException(ErrorCode.INTERNAL, e);
        }
    }
}
