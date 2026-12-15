package com.mockinterview.entity.converter;

import com.mockinterview.entity.json.TechnicalCheck;
import jakarta.persistence.Converter;

@Converter
public class TechnicalCheckConverter extends JsonAttributeConverter<TechnicalCheck> {

    @Override
    protected Class<TechnicalCheck> type() {
        return TechnicalCheck.class;
    }
}
