package com.mockinterview.dto.bank;

import java.util.List;

/**
 * One curated theory question. difficulty: 1 basic, 2 intermediate, 3 advanced. keyPoints are in English.
 * answer is the reference answer shown in the report; sources are links to the official documentation it is based on.
 */
public record BankQuestion(String id, String topic, int difficulty, String en, String vi, List<String> keyPoints,
                           BankAnswer answer, List<String> sources) {
}
