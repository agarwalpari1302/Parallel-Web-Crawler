package com.udacity.webcrawler.json;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable data model that stores the outcome of a web crawl:
 * - The most frequent words found
 * - The number of unique URLs visited
 */
public final class CrawlResult {

    private final Map<String, Integer> wordCounts;
    private final int urlsVisited;

    private CrawlResult(Map<String, Integer> wordCounts, int urlsVisited) {
        this.wordCounts = wordCounts;
        this.urlsVisited = urlsVisited;
    }

    /**
     * Returns an unmodifiable map of words encountered during the crawl,
     * where each entry represents a word and its total count.
     * <p>
     * Only the top N entries (as configured in {@code popularWordCount})
     * are included, and ties are resolved by:
     * <ul>
     *     <li>Higher frequency first</li>
     *     <li>Longer words next</li>
     *     <li>Alphabetical order last</li>
     * </ul>
     */
    public Map<String, Integer> getWordCounts() {
        return wordCounts;
    }

    /**
     * Returns how many distinct URLs were visited.
     * A URL is counted even if the request failed,
     * and duplicate URLs are never counted twice.
     */
    public int getUrlsVisited() {
        return urlsVisited;
    }

    /**
     * Builder for constructing {@link CrawlResult} instances safely.
     */
    public static final class Builder {
        private Map<String, Integer> counts = new HashMap<>();
        private int visited;

        /**
         * Sets the aggregated word counts.
         */
        public Builder setWordCounts(Map<String, Integer> wordCounts) {
            this.counts = new HashMap<>(Objects.requireNonNull(wordCounts));
            return this;
        }

        /**
         * Sets the number of unique pages visited.
         */
        public Builder setUrlsVisited(int visitedCount) {
            this.visited = visitedCount;
            return this;
        }

        /**
         * Builds an immutable {@link CrawlResult} with validated data.
         */
        public CrawlResult build() {
            return new CrawlResult(Collections.unmodifiableMap(counts), visited);
        }
    }
}
