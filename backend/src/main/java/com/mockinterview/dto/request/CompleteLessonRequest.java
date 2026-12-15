package com.mockinterview.dto.request;

import com.mockinterview.constant.AppConstants;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Result of one lesson run: exercises right on the first try out of all exercises. */
public record CompleteLessonRequest(@Min(0) @Max(AppConstants.MAX_LESSON_EXERCISES) int correct,
                                    @Min(1) @Max(AppConstants.MAX_LESSON_EXERCISES) int total) {
}
