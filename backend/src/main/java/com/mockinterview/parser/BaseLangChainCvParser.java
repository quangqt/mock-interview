package com.mockinterview.parser;

import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentParser;

import java.io.InputStream;
import java.util.Set;

/** Template Method: shared parse + error handling, subclasses supply the LangChain4j parser and extensions. */
public abstract class BaseLangChainCvParser implements CvParser {

    protected abstract DocumentParser documentParser();

    protected abstract Set<String> extensions();

    @Override
    public boolean supports(String extension) {
        return extensions().contains(extension);
    }

    @Override
    public String parse(InputStream content) {
        try {
            Document document = documentParser().parse(content);
            return document.text();
        } catch (RuntimeException e) {
            throw new AppException(ErrorCode.CV_PARSE_FAILED, e);
        }
    }
}
