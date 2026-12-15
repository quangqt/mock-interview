package com.mockinterview.dto.request;

import com.mockinterview.constant.AppConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** spoken = the text came from the microphone; the reviewer then looks for misheard words. */
public record AnswerRequest(@NotBlank @Size(max = AppConstants.MAX_ANSWER_LENGTH) String answer, boolean spoken) {
}
