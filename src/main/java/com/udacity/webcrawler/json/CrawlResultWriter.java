package com.udacity.webcrawler.json;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Responsible for converting a {@link CrawlResult} into JSON
 * and writing it either to a file or any provided {@link Writer}.
 */
public final class CrawlResultWriter {

    private final CrawlResult result;

    /**
     * Creates a writer that serializes the given {@link CrawlResult}.
     *
     * @param result the result data to be written.
     */
    public CrawlResultWriter(CrawlResult result) {
        this.result = Objects.requireNonNull(result, "CrawlResult cannot be null");
    }

    /**
     * Writes the crawl result to a file as formatted JSON.
     * If the file already exists, it will be overwritten.
     *
     * @param filePath the path to the destination file.
     */
    public void write(Path filePath) {
        Objects.requireNonNull(filePath, "Path cannot be null");
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            write(writer);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write crawl result to file: " + filePath, e);
        }
    }

    /**
     * Writes the crawl result JSON representation to a provided {@link Writer}.
     *
     * @param writer the output writer; not closed automatically.
     */
    public void write(Writer writer) {
        Objects.requireNonNull(writer, "Writer cannot be null");
        try {
            ObjectMapper mapper = new ObjectMapper();
            // Ensure the provided writer is not closed automatically
            mapper.disable(JsonGenerator.Feature.AUTO_CLOSE_TARGET);
            mapper.writerWithDefaultPrettyPrinter().writeValue(writer, result);
        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize CrawlResult", e);
        }
    }
}
