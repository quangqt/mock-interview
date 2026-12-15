package com.mockinterview.dto.ai;

import java.util.List;

/** JSON returned by the model: a correct textbook answer, its translation and the key points it covers. */
public record ReferenceAnswer(String answer, String answerTranslation, List<String> keyPoints) {
}
