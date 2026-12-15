package com.mockinterview.i18n;

import com.mockinterview.entity.enums.LanguageCode;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;

import java.util.List;
import java.util.Locale;

/** Picks the response locale from the Accept-Language header. */
@RequestScoped
public class LocaleResolver {

    @Context
    HttpHeaders headers;

    /** The request language as a LanguageCode (EN / VI share their names with SupportedLocale). */
    public LanguageCode language() {
        return LanguageCode.valueOf(SupportedLocale.from(resolve()).name());
    }

    public Locale resolve() {
        List<Locale> accepted = headers == null ? List.of() : headers.getAcceptableLanguages();
        return accepted.stream()
                .map(SupportedLocale::from)
                .findFirst()
                .orElse(SupportedLocale.DEFAULT)
                .locale();
    }
}
