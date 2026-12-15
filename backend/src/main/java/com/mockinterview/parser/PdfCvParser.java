package com.mockinterview.parser;

import com.mockinterview.constant.FileTypes;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Set;

@ApplicationScoped
public class PdfCvParser extends BaseLangChainCvParser {

    private final DocumentParser parser = new ApachePdfBoxDocumentParser();

    @Override
    protected DocumentParser documentParser() {
        return parser;
    }

    @Override
    protected Set<String> extensions() {
        return FileTypes.PDF_EXTENSIONS;
    }
}
