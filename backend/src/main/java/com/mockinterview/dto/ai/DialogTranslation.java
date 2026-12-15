package com.mockinterview.dto.ai;

import java.util.List;

/** Model output: one translation per dialogue line, in order. */
public record DialogTranslation(List<String> translations) {
}
