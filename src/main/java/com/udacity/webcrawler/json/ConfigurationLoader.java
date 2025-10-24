package com.udacity.webcrawler.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Utility class that reads crawler configuration details from a JSON file.
 */
public final class ConfigurationLoader {

    private final Path filePath;

    /**
     * Constructs a loader that will read the configuration from the provided path.
     *
     * @param filePath Path to the configuration JSON file.
     */
    public ConfigurationLoader(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath, "File path cannot be null");
    }

    /**
     * Loads the crawler configuration from the path associated with this instance.
     *
     * @return the parsed {@link CrawlerConfiguration} object.
     */
    public CrawlerConfiguration load() {
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            return read(reader);
        } catch (IOException e) {
            throw new RuntimeException("Unable to read configuration file: " + filePath, e);
        }
    }

    /**
     * Parses and constructs a {@link CrawlerConfiguration} from the given reader.
     *
     * @param reader a reader containing JSON-formatted configuration.
     * @return a fully built {@link CrawlerConfiguration} instance.
     */
    public static CrawlerConfiguration read(Reader reader) {
        Objects.requireNonNull(reader, "Reader cannot be null");
        try {
            ObjectMapper mapper = new ObjectMapper();
            // Prevent Jackson from closing the reader automatically
            mapper.disable(JsonParser.Feature.AUTO_CLOSE_SOURCE);
            CrawlerConfiguration.Builder builder =
                    mapper.readValue(reader, CrawlerConfiguration.Builder.class);
            return builder.build();
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse configuration JSON", e);
        }
    }
}
