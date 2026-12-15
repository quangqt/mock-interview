package com.mockinterview.parser;

import com.mockinterview.constant.FileTypes;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.parser.apache.poi.ApachePoiDocumentParser;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Set;

@ApplicationScoped
public class DocxCvParser extends BaseLangChainCvParser {

    private final DocumentParser parser = new ApachePoiDocumentParser();

    @Override
    protected DocumentParser documentParser() {
        return parser;
    }

    @Override
    protected Set<String> extensions() {
        return FileTypes.WORD_EXTENSIONS;
    }
}
