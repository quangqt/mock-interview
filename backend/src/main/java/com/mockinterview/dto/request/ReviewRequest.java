package com.mockinterview.dto.request;

import com.mockinterview.entity.enums.ExerciseType;
import com.mockinterview.entity.enums.ReviewGrade;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ReviewRequest(@NotNull UUID itemId, @NotNull ExerciseType exercise, @NotNull ReviewGrade grade) {
}
