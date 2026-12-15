package com.mockinterview.dto.response;

import com.mockinterview.entity.enums.NotebookItemType;

import java.util.Map;

public record NotebookStatsResponse(long total, long due, long mastered, Map<NotebookItemType, Long> byType) {
}
