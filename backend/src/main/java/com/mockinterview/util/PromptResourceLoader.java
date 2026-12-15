package com.mockinterview.util;

import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Reads and caches small text resources (prompt fragments). */
@ApplicationScoped
public class PromptResourceLoader {

    private final Map<String, String> cache = new ConcurrentHashMap<>();

    public String load(String path) {
        return cache.computeIfAbsent(path, this::read);
    }

    private String read(String path) {
        try (InputStream in = PromptResourceLoader.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new AppException(ErrorCode.INTERNAL, path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            throw new AppException(ErrorCode.INTERNAL, e, path);
        }
    }
}
