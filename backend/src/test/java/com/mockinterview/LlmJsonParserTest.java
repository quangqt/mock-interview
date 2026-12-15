package com.mockinterview;

import com.mockinterview.ai.LlmJsonParser;
import com.mockinterview.dto.ai.GeneratedQuestion;
import com.mockinterview.entity.enums.HighlightType;
import com.mockinterview.entity.json.LanguageFeedback;
import com.mockinterview.exception.AppException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LlmJsonParserTest {

    private final LlmJsonParser parser = new LlmJsonParser();

    @Test
    void stripsThinkBlockAndFences() {
        String raw = "<think>{\"q\":1} reasoning</think>\n```json\n{\"question\":\"Why Kafka?\",\"translation\":\"Tại sao Kafka?\"}\n```";
        GeneratedQuestion q = parser.parse(raw, GeneratedQuestion.class);
        assertEquals("Why Kafka?", q.question());
        assertEquals("Tại sao Kafka?", q.translation());
    }

    @Test
    void ignoresUnknownFields() {
        GeneratedQuestion q = parser.parse("{\"question\":\"A\",\"extra\":true}", GeneratedQuestion.class);
        assertEquals("A", q.question());
    }

    @Test
    void readsFeedbackCardWithLenientEnums() {
        String raw = "{\"score\":72,\"corrected\":\"I went\",\"natural\":\"I went there yesterday.\","
                + "\"mistakes\":[{\"original\":\"I go\",\"correction\":\"I went\",\"explanation\":\"qua khu\"}],"
                + "\"highlights\":[{\"type\":\"phrase\",\"text\":\"went there\"},{\"type\":\"IDIOM\",\"text\":\"x\"}],"
                + "\"pronunciationHints\":[]}";
        LanguageFeedback f = parser.parse(raw, LanguageFeedback.class);
        assertEquals(72, f.score());
        assertEquals("I went", f.mistakes().get(0).correction());
        assertEquals(HighlightType.PHRASE, f.highlights().get(0).type());
        assertNull(f.highlights().get(1).type());
    }

    @Test
    void failsOnNonJson() {
        assertThrows(AppException.class, () -> parser.parse("no json here", GeneratedQuestion.class));
    }
}
