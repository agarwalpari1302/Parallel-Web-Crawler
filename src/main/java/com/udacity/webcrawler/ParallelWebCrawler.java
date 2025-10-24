package com.udacity.webcrawler;

import com.udacity.webcrawler.json.CrawlResult;
import com.udacity.webcrawler.parser.PageParser;
import com.udacity.webcrawler.parser.PageParserFactory;

import javax.inject.Inject;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;
import java.util.regex.Pattern;

/**
 * A multithreaded implementation of {@link WebCrawler} that uses
 * {@link ForkJoinPool} to crawl multiple pages concurrently.
 */
final class ParallelWebCrawler implements WebCrawler {

    private final Clock clock;
    private final Duration timeout;
    private final int maxDepth;
    private final int topWordCount;
    private final ForkJoinPool pool;
    private final PageParserFactory parserFactory;
    private final List<Pattern> ignoredUrls;

    @Inject
    ParallelWebCrawler(
            Clock clock,
            PageParserFactory parserFactory,
            @Timeout Duration timeout,
            @PopularWordCount int topWordCount,
            @MaxDepth int maxDepth,
            @IgnoredUrls List<Pattern> ignoredUrls,
            @TargetParallelism int threadCount) {

        this.clock = Objects.requireNonNull(clock);
        this.parserFactory = Objects.requireNonNull(parserFactory);
        this.timeout = Objects.requireNonNull(timeout);
        this.topWordCount = topWordCount;
        this.maxDepth = maxDepth;
        this.ignoredUrls = Objects.requireNonNull(ignoredUrls);
        this.pool = new ForkJoinPool(Math.min(threadCount, getMaxParallelism()));
    }

    /**
     * Launches the crawling process from a list of starting URLs.
     */
    @Override
    public CrawlResult crawl(List<String> startingUrls) {
        Instant deadline = clock.instant().plus(timeout);

        Map<String, Integer> wordCounts = new ConcurrentHashMap<>();
        Set<String> visitedUrls = ConcurrentHashMap.newKeySet();

        for (String url : startingUrls) {
            pool.invoke(new CrawlTask(url, maxDepth, deadline, visitedUrls, wordCounts));
        }

        if (wordCounts.isEmpty()) {
            return new CrawlResult.Builder()
                    .setWordCounts(Collections.emptyMap())
                    .setUrlsVisited(visitedUrls.size())
                    .build();
        }

        return new CrawlResult.Builder()
                .setWordCounts(WordCounts.sort(wordCounts, topWordCount))
                .setUrlsVisited(visitedUrls.size())
                .build();
    }

    /**
     * Recursive task for crawling a single page and its linked pages.
     */
    private final class CrawlTask extends RecursiveAction {
        private final String url;
        private final int depth;
        private final Instant deadline;
        private final Set<String> visited;
        private final Map<String, Integer> counts;

        CrawlTask(String url, int depth, Instant deadline,
                  Set<String> visited, Map<String, Integer> counts) {
            this.url = url;
            this.depth = depth;
            this.deadline = deadline;
            this.visited = visited;
            this.counts = counts;
        }

        @Override
        protected void compute() {
            if (depth == 0 || clock.instant().isAfter(deadline)) return;
            if (isIgnored(url)) return;
            if (!visited.add(url)) return;

            PageParser.Result result = parserFactory.get(url).parse();

            // Merge word counts safely across threads
            result.getWordCounts().forEach(
                    (word, count) -> counts.merge(word, count, Integer::sum)
            );

            // Create subtasks for links
            List<CrawlTask> subtasks = new ArrayList<>();
            for (String link : result.getLinks()) {
                subtasks.add(new CrawlTask(link, depth - 1, deadline, visited, counts));
            }

            invokeAll(subtasks);
        }

        private boolean isIgnored(String link) {
            for (Pattern pattern : ignoredUrls) {
                if (pattern.matcher(link).matches()) {
                    return true;
                }
            }
            return false;
        }
    }

    @Override
    public int getMaxParallelism() {
        return Runtime.getRuntime().availableProcessors();
    }
}
