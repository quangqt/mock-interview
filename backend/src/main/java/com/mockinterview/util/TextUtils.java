package com.mockinterview.util;

import com.mockinterview.constant.AppConstants;

import java.util.Arrays;
import java.util.List;

public final class TextUtils {

    private static final String MULTI_BLANK_LINES = "(\\r?\\n\\s*){3,}";
    private static final String DOUBLE_NEW_LINE = "\n\n";
    private static final String WHITESPACE = "\\s+";
    private static final String SPACE = " ";
    private static final String EDGE_PUNCTUATION = "^[\\p{Punct}\\s…“”‘’]+|[\\p{Punct}\\s…“”‘’]+$";

    private TextUtils() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public static String orEmpty(String value) {
        return value == null ? AppConstants.EMPTY : value;
    }

    /** Collapses big gaps from PDF extraction and cuts to maxChars so prompts stay small. */
    public static String normalize(String value, int maxChars) {
        String cleaned = orEmpty(value).replaceAll(MULTI_BLANK_LINES, DOUBLE_NEW_LINE).trim();
        return cleaned.length() <= maxChars ? cleaned : cleaned.substring(0, maxChars);
    }

    /** Key for "the same text": lower case, single spaces, no punctuation at the edges, at most maxLength chars. */
    public static String normalizeKey(String value, int maxLength) {
        String key = orEmpty(value).toLowerCase(java.util.Locale.ROOT).replaceAll(WHITESPACE, SPACE)
                .replaceAll(EDGE_PUNCTUATION, AppConstants.EMPTY).trim();
        return key.length() <= maxLength ? key : key.substring(0, maxLength);
    }

    public static String trimToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }

    public static String joinLines(List<String> items) {
        return items == null ? AppConstants.EMPTY : String.join(AppConstants.NEW_LINE, items);
    }

    public static List<String> splitLines(String value) {
        if (isBlank(value)) {
            return List.of();
        }
        return Arrays.stream(value.split(AppConstants.NEW_LINE)).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
