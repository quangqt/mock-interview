package com.mockinterview.entity.converter;

import com.mockinterview.entity.json.SessionContext;
import jakarta.persistence.Converter;

@Converter
public class SessionContextConverter extends JsonAttributeConverter<SessionContext> {

    @Override
    protected Class<SessionContext> type() {
        return SessionContext.class;
    }
}
