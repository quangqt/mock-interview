package com.mockinterview.dto.request;

import com.mockinterview.constant.AppConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** A sentence the learner wrote (or said, spoken = true) using a notebook item. */
public record CheckSentenceRequest(@NotNull UUID itemId, @NotBlank @Size(max = AppConstants.MAX_ANSWER_LENGTH) String sentence,
                                   boolean spoken) {
}
