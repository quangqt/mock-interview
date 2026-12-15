package com.mockinterview.dto.ai;

import java.util.List;

/** JSON returned by the evaluator model for a whole session. */
public record SessionSummary(String summary, List<String> strengths, List<String> improvements) {
}
