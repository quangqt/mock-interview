package com.mockinterview.i18n;

import java.util.Arrays;
import java.util.Locale;

/** Locales the API can answer in. The first one is the default. */
public enum SupportedLocale {
    EN(Locale.ENGLISH),
    VI(Locale.forLanguageTag("vi"));

    public static final SupportedLocale DEFAULT = EN;

    private final Locale locale;

    SupportedLocale(Locale locale) {
        this.locale = locale;
    }

    public Locale locale() {
        return locale;
    }

    public static SupportedLocale from(Locale requested) {
        if (requested == null) {
            return DEFAULT;
        }
        return Arrays.stream(values())
                .filter(s -> s.locale.getLanguage().equals(requested.getLanguage()))
                .findFirst()
                .orElse(DEFAULT);
    }
}
