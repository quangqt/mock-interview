package com.mockinterview.dto.request;

import com.mockinterview.constant.AppConstants;
import com.mockinterview.entity.enums.EnglishLevel;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.entity.enums.ProgrammingLanguage;
import com.mockinterview.entity.enums.Seniority;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * JSON part "payload" of the multipart create request (the CV, only for CV_INTERVIEW, is the "file" part).
 * Which fields are required depends on the mode (checked by the mode's policy).
 */
public record CreateSessionRequest(
        @NotNull PracticeMode mode,
        @Size(max = AppConstants.MAX_SHORT_TEXT_LENGTH) String candidateName,
        @Size(max = AppConstants.MAX_SHORT_TEXT_LENGTH) String targetRole,
        Seniority seniority,
        @Size(max = AppConstants.MAX_TEXT_LENGTH) String focus,
        @Size(max = AppConstants.MAX_SHORT_TEXT_LENGTH) String topic,
        LanguageCode language,
        boolean showTranslation,
        boolean languageFeedback,
        LanguageCode feedbackLanguage,
        EnglishLevel level,
        @Min(AppConstants.MIN_TURNS) @Max(AppConstants.MAX_TURNS) Integer totalTurns,
        @Size(max = AppConstants.MAX_TEXT_LENGTH) String experienceNote,
        ProgrammingLanguage programmingLanguage) {
}
