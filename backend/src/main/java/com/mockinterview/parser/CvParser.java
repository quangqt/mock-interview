package com.mockinterview.parser;

import java.io.InputStream;

/** Strategy: turns one CV file format into plain text. */
public interface CvParser {

    boolean supports(String extension);

    String parse(InputStream content);
}
