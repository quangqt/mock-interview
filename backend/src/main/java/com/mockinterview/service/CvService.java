package com.mockinterview.service;

import com.mockinterview.config.AppConfig;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import com.mockinterview.parser.CvParserFactory;
import com.mockinterview.util.TextUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Extracts clean CV text from an uploaded PDF/DOCX. */
@ApplicationScoped
public class CvService {

    @Inject
    CvParserFactory parserFactory;

    @Inject
    AppConfig config;

    public String extractText(String fileName, Path file) {
        if (file == null) {
            throw new AppException(ErrorCode.CV_REQUIRED);
        }
        String text = TextUtils.normalize(parse(fileName, file), config.interview().maxCvChars());
        if (text.isBlank()) {
            throw new AppException(ErrorCode.CV_EMPTY);
        }
        return text;
    }

    private String parse(String fileName, Path file) {
        var parser = parserFactory.forFile(fileName);
        try (InputStream in = Files.newInputStream(file)) {
            return parser.parse(in);
        } catch (IOException e) {
            throw new AppException(ErrorCode.CV_PARSE_FAILED, e);
        }
    }
}
