package com.mockinterview.entity.enums;

/**
 * Technical track an interview focuses on: a programming language, a framework (React Native) or a discipline (QA).
 * Each has a question bank in resources/question-bank.
 */
public enum ProgrammingLanguage {
    JAVA("java", "Java"),
    JAVASCRIPT("javascript", "JavaScript / TypeScript"),
    PYTHON("python", "Python"),
    REACT_NATIVE("react-native", "React Native"),
    QA("qa", "QA / software testing");

    private final String bankFile;
    private final String displayName;

    ProgrammingLanguage(String bankFile, String displayName) {
        this.bankFile = bankFile;
        this.displayName = displayName;
    }

    public String bankFile() {
        return bankFile;
    }

    /** Name sent to the model (technical names are not translated). */
    public String displayName() {
        return displayName;
    }
}
