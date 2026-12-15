package com.mockinterview.i18n;

import com.mockinterview.constant.MessageKeys;
import jakarta.enterprise.context.ApplicationScoped;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/** Looks up translated text from i18n/messages_{lang}.properties. */
@ApplicationScoped
public class MessageService {

    public String get(String key, Locale locale, Object... args) {
        String pattern = lookup(key, locale);
        return args == null || args.length == 0 ? pattern : MessageFormat.format(pattern, args);
    }

    public String get(String key, Object... args) {
        return get(key, SupportedLocale.DEFAULT.locale(), args);
    }

    private String lookup(String key, Locale locale) {
        try {
            return ResourceBundle.getBundle(MessageKeys.BUNDLE, locale).getString(key);
        } catch (MissingResourceException e) {
            return key;
        }
    }
}
