package com.mockinterview.dto.response;

import com.mockinterview.entity.enums.EnglishLevel;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.entity.enums.Seniority;

import com.mockinterview.entity.enums.ProgrammingLanguage;

import java.util.List;

/** Values the frontend needs to build the setup form. */
public record OptionsResponse(List<PracticeMode> modes, List<LanguageCode> languages, List<Seniority> seniorities,
                              List<EnglishLevel> levels, int defaultQuestions, int defaultConversationTurns,
                              int minTurns, int maxTurns, int passThreshold, List<String> acceptedFileTypes,
                              List<ProgrammingLanguage> programmingLanguages) {
}
