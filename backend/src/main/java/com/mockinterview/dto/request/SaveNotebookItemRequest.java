package com.mockinterview.dto.request;

import com.mockinterview.constant.AppConstants;
import com.mockinterview.constant.ReviewConstants;
import com.mockinterview.entity.enums.NotebookItemType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** Saves a highlight or a mistake from a feedback card. For MISTAKE: text = correction, wrongForm = original. */
public record SaveNotebookItemRequest(
        @NotNull NotebookItemType type,
        @NotBlank @Size(max = ReviewConstants.MAX_NORMALIZED_LENGTH) String text,
        @Size(max = AppConstants.MAX_TEXT_LENGTH) String wrongForm,
        @Size(max = AppConstants.MAX_TEXT_LENGTH) String meaning,
        @Size(max = AppConstants.MAX_TEXT_LENGTH) String example,
        @Size(max = AppConstants.MAX_TEXT_LENGTH) String sourceSentence,
        UUID sessionId,
        UUID turnId) {
}
