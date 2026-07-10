package io.appgenerator.writer;

import io.appgenerator.exception.GeneratorException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ProjectWriter {
    private final Path targetRoot;

    public ProjectWriter(Path targetRoot) {
        this.targetRoot = targetRoot;
    }

    public Path write(String relativePath, String content) {
        try {
            Path out = targetRoot.resolve(relativePath);
            Files.createDirectories(out.getParent());
            Files.write(out, content.getBytes(StandardCharsets.UTF_8));
            return out;
        } catch (IOException e) {
            throw new GeneratorException("Failed to write file " + relativePath + ": " + e.getMessage(), e);
        }
    }
}

