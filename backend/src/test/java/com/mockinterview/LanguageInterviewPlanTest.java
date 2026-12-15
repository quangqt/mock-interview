package com.mockinterview;

import com.mockinterview.dto.bank.BankQuestion;
import com.mockinterview.dto.bank.QuestionBankFile;
import com.mockinterview.entity.enums.ProgrammingLanguage;
import com.mockinterview.entity.enums.TurnStage;
import com.mockinterview.policy.LanguageInterviewPlan;
import com.mockinterview.service.QuestionBankService;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import static com.mockinterview.entity.enums.TurnStage.DOMAIN_QUESTION;
import static com.mockinterview.entity.enums.TurnStage.LANGUAGE_THEORY;
import static com.mockinterview.entity.enums.TurnStage.OPENING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LanguageInterviewPlanTest {

    private static List<TurnStage> plan(int total) {
        return IntStream.range(0, total).mapToObj(i -> LanguageInterviewPlan.stageAt(i, total, 1, 3, DOMAIN_QUESTION)).toList();
    }

    @Test
    void spreadsThreePracticalQuestionsAndEndsWithOne() {
        assertEquals(List.of(OPENING, LANGUAGE_THEORY, LANGUAGE_THEORY, DOMAIN_QUESTION, LANGUAGE_THEORY,
                DOMAIN_QUESTION, LANGUAGE_THEORY, DOMAIN_QUESTION), plan(8));
        assertEquals(3, plan(15).stream().filter(s -> s == DOMAIN_QUESTION).count());
    }

    @Test
    void shortInterviewsKeepTheoryAsTheMajority() {
        assertEquals(List.of(OPENING, LANGUAGE_THEORY, DOMAIN_QUESTION), plan(3));
        assertEquals(List.of(OPENING, LANGUAGE_THEORY, LANGUAGE_THEORY, DOMAIN_QUESTION), plan(4));
    }

    @Test
    void theoryAlternatesBankAndAi() {
        assertTrue(LanguageInterviewPlan.fromBank(0));
        assertFalse(LanguageInterviewPlan.fromBank(1));
        assertTrue(LanguageInterviewPlan.fromBank(2));
    }

    @Test
    void everyQuestionBankIsComplete() {
        QuestionBankService service = new QuestionBankService();
        Set<String> ids = new HashSet<>();
        for (ProgrammingLanguage language : ProgrammingLanguage.values()) {
            QuestionBankFile bank = service.bank(language);
            assertEquals(language, bank.language());
            assertTrue(bank.questions().size() >= 25, language + " has too few questions");
            assertFalse(bank.topics().isEmpty());
            assertTrue(bank.docs().startsWith("https://"), language + " has no docs link");
            for (BankQuestion q : bank.questions()) {
                assertTrue(ids.add(q.id()), "duplicate id " + q.id());
                assertTrue(q.difficulty() >= 1 && q.difficulty() <= 3, q.id());
                assertFalse(q.en().isBlank() || q.vi().isBlank(), q.id());
                assertTrue(q.keyPoints().size() >= 2, q.id());
                assertTrue(bank.topics().contains(q.topic()), q.id());
                assertFalse(q.answer().en().isBlank() || q.answer().vi().isBlank(), q.id() + " has no reference answer");
                assertFalse(q.sources().isEmpty(), q.id() + " has no sources");
            }
        }
    }
}
