package com.mockinterview.service;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.mockinterview.constant.PromptPaths;
import com.mockinterview.dto.bank.BankQuestion;
import com.mockinterview.dto.bank.QuestionBankFile;
import com.mockinterview.entity.enums.ProgrammingLanguage;
import com.mockinterview.entity.enums.Seniority;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import com.mockinterview.repository.PracticeTurnRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/** Curated theory questions per track (programming language, framework or discipline) (resources/question-bank), rotated so the least asked come first. */
@ApplicationScoped
public class QuestionBankService {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Inject
    PracticeTurnRepository turnRepository;

    private final Map<ProgrammingLanguage, QuestionBankFile> banks = new ConcurrentHashMap<>();

    public QuestionBankFile bank(ProgrammingLanguage language) {
        return banks.computeIfAbsent(language, QuestionBankService::load);
    }

    /** The bank question with this id, in any track (ids carry the track prefix, e.g. java-001). */
    public Optional<BankQuestion> find(String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (ProgrammingLanguage language : ProgrammingLanguage.values()) {
            Optional<BankQuestion> match = bank(language).questions().stream().filter(q -> q.id().equals(id)).findFirst();
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }

    /** A question for this seniority not asked in this session; among those, one of the least asked overall. */
    public Optional<BankQuestion> pick(ProgrammingLanguage language, Seniority seniority, Collection<String> askedIds) {
        List<BankQuestion> allowed = bank(language).questions().stream()
                .filter(q -> fitsSeniority(q.difficulty(), seniority) && !askedIds.contains(q.id())).toList();
        if (allowed.isEmpty()) {
            return Optional.empty();
        }
        Map<String, Long> asked = turnRepository.countByBankQuestion(allowed.stream().map(BankQuestion::id).toList());
        long fewest = allowed.stream().mapToLong(q -> asked.getOrDefault(q.id(), 0L)).min().orElse(0);
        List<BankQuestion> candidates = allowed.stream().filter(q -> asked.getOrDefault(q.id(), 0L) == fewest).toList();
        return Optional.of(candidates.get(ThreadLocalRandom.current().nextInt(candidates.size())));
    }

    /** Intern/junior get basic + intermediate, middle everything, senior/lead intermediate + advanced. */
    static boolean fitsSeniority(int difficulty, Seniority seniority) {
        if (seniority == null) {
            return true;
        }
        return switch (seniority) {
            case INTERN, JUNIOR -> difficulty <= 2;
            case MIDDLE -> true;
            case SENIOR, LEAD -> difficulty >= 2;
        };
    }

    private static QuestionBankFile load(ProgrammingLanguage language) {
        String path = String.format(PromptPaths.QUESTION_BANK_TEMPLATE, language.bankFile());
        try (InputStream in = QuestionBankService.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new AppException(ErrorCode.INTERNAL);
            }
            return JSON.readValue(in, QuestionBankFile.class);
        } catch (IOException e) {
            throw new AppException(ErrorCode.INTERNAL, e);
        }
    }
}
