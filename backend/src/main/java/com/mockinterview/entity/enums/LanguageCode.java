package com.mockinterview.entity.enums;

/** Interview languages. The human-readable name comes from i18n (language.name.*). */
public enum LanguageCode {
    EN,
    VI;

    /** The language used for translations of a question asked in this language. */
    public LanguageCode counterpart() {
        return this == EN ? VI : EN;
    }
}
