package com.mockinterview.dto.response;

import java.util.List;

/** A short passage written around notebook items (items appear in it word for word). Not stored. */
public record ReadingResponse(String title, String passage, String translation, List<NotebookItemResponse> items) {
}
