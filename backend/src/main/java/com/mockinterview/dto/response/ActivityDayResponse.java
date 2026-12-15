package com.mockinterview.dto.response;

import java.time.LocalDate;

/** Answers given + items reviewed on one day. */
public record ActivityDayResponse(LocalDate date, long count) {
}
