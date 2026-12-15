package com.mockinterview.dto.response;

import com.mockinterview.entity.enums.DialogTopic;

import java.util.List;
import java.util.UUID;

public record DialogResponse(UUID id, DialogTopic topic, boolean translated, List<DialogLineResponse> lines) {
}
