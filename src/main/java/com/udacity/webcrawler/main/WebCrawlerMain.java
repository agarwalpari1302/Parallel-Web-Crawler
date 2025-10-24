package com.udacity.webcrawler.main;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.udacity.webcrawler.WebCrawler;
import com.udacity.webcrawler.WebCrawlerModule;
import com.udacity.webcrawler.json.ConfigurationLoader;
import com.udacity.webcrawler.json.CrawlResult;
import com.udacity.webcrawler.json.CrawlResultWriter;
import com.udacity.webcrawler.json.CrawlerConfiguration;
import com.udacity.webcrawler.profiler.Profiler;
import com.udacity.webcrawler.profiler.ProfilerModule;

import javax.inject.Inject;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

/**
 * Main entry point for the Web Crawler application.
 * <p>
 * Responsible for:
 * - Loading configuration from JSON.
 * - Running the web crawler.
 * - Writing crawl results and profiler output.
 */
public final class WebCrawlerMain {

    private final CrawlerConfiguration config;

    @Inject
    private WebCrawler crawler;

    @Inject
    private Profiler profiler;

    private WebCrawlerMain(CrawlerConfiguration config) {
        this.config = Objects.requireNonNull(config, "Crawler configuration cannot be null");
    }

    /**
     * Executes the crawl workflow:
     * 1. Injects crawler and profiler modules.
     * 2. Runs the crawler.
     * 3. Writes the result and profiling data.
     */
    private void run() {
        // Setup dependency injection
        Injector injector = Guice.createInjector(
                new WebCrawlerModule(config),
                new ProfilerModule()
        );
        injector.injectMembers(this);

        // Run the crawl
        CrawlResult result = crawler.crawl(config.getStartPages());
        CrawlResultWriter resultWriter = new CrawlResultWriter(result);

        // === Write crawl results ===
        String resultPath = config.getResultPath();
        if (resultPath != null && !resultPath.isEmpty()) {
            Path outputPath = Path.of(resultPath);
            resultWriter.write(outputPath);
        } else {
            try (Writer consoleWriter = new OutputStreamWriter(System.out, StandardCharsets.UTF_8)) {
                resultWriter.write(consoleWriter);
                consoleWriter.flush();
            } catch (Exception e) {
                throw new RuntimeException("Failed to write crawl results to stdout", e);
            }
        }

        // === Write profiler output ===
        String profilePath = config.getProfileOutputPath();
        if (profilePath != null && !profilePath.isEmpty()) {
            Path path = Path.of(profilePath);
            try (BufferedWriter profileWriter = Files.newBufferedWriter(
                    path,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {
                profiler.writeData(profileWriter);
            } catch (Exception e) {
                throw new RuntimeException("Failed to write profiler data to file", e);
            }
        } else {
            try (Writer consoleWriter = new OutputStreamWriter(System.out, StandardCharsets.UTF_8)) {
                profiler.writeData(consoleWriter);
                consoleWriter.flush();
            } catch (Exception e) {
                throw new RuntimeException("Failed to write profiler data to stdout", e);
            }
        }
    }

    /**
     * Application entry point.
     *
     * @param args expects a single argument: path to the crawler configuration JSON.
     */
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Usage: WebCrawlerMain <path-to-config.json>");
            return;
        }

        Path configPath = Path.of(args[0]);
        CrawlerConfiguration config = new ConfigurationLoader(configPath).load();

        new WebCrawlerMain(config).run();
    }
}
