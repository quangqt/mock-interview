package com.mockinterview.dto.ai;

public record LlmStatus(String provider, String model, String baseUrl, boolean reachable) {
}
