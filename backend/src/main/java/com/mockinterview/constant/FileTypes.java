package com.mockinterview.constant;

import java.util.Set;

/** Accepted CV file extensions (lower case, without dot). */
public final class FileTypes {

    public static final Set<String> PDF_EXTENSIONS = Set.of("pdf");
    public static final Set<String> WORD_EXTENSIONS = Set.of("docx", "doc");
    public static final String EXTENSION_SEPARATOR = ".";

    private FileTypes() {
    }
}
