package com.mockinterview.util;

import com.mockinterview.constant.AppConstants;
import com.mockinterview.constant.FileTypes;

import java.util.Locale;

public final class FileNameUtils {

    private FileNameUtils() {
    }

    /** "My CV.PDF" -> "pdf"; no extension -> empty string. */
    public static String extension(String fileName) {
        if (fileName == null) {
            return AppConstants.EMPTY;
        }
        int dot = fileName.lastIndexOf(FileTypes.EXTENSION_SEPARATOR);
        return dot < 0 ? AppConstants.EMPTY : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
