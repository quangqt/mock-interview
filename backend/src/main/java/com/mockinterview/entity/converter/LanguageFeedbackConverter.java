package com.mockinterview.entity.converter;

import com.mockinterview.entity.json.LanguageFeedback;
import jakarta.persistence.Converter;

@Converter
public class LanguageFeedbackConverter extends JsonAttributeConverter<LanguageFeedback> {

    @Override
    protected Class<LanguageFeedback> type() {
        return LanguageFeedback.class;
    }
}
