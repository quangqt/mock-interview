package com.mockinterview.dto.response;

import com.mockinterview.dto.course.Bilingual;

import java.util.List;

public record UnitSummaryResponse(String id, Bilingual title, List<LessonSummaryResponse> lessons) {
}
