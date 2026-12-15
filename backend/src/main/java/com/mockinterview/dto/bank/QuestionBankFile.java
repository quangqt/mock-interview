package com.mockinterview.dto.bank;

import com.mockinterview.entity.enums.ProgrammingLanguage;

import java.util.List;

/**
 * Content of resources/question-bank/{track}.json. topics guide the AI when it writes extra theory questions;
 * docs is the official documentation to check answers the AI wrote itself.
 */
public record QuestionBankFile(ProgrammingLanguage language, String docs, List<String> topics, List<BankQuestion> questions) {
}
