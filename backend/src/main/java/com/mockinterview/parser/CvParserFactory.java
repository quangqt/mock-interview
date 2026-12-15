package com.mockinterview.parser;

import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import com.mockinterview.util.FileNameUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

/** Factory: picks the CvParser strategy matching a file name. Add a new format by adding a CvParser bean. */
@ApplicationScoped
public class CvParserFactory {

    @Inject
    Instance<CvParser> parsers;

    public CvParser forFile(String fileName) {
        String extension = FileNameUtils.extension(fileName);
        return parsers.stream()
                .filter(p -> p.supports(extension))
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.CV_UNSUPPORTED_TYPE, extension));
    }
}
