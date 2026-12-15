package com.mockinterview.dto.request;

import com.mockinterview.entity.enums.EnglishLevel;

/** level null = B1. */
public record ReadingRequest(EnglishLevel level) {
}
