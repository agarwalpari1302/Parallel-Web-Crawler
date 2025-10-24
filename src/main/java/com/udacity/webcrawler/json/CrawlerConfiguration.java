package com.udacity.webcrawler.json;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Configuration data model defining all settings for a single web crawl.
 */
@JsonDeserialize(builder = CrawlerConfiguration.Builder.class)
public final class CrawlerConfiguration {

    private final List<String> startPages;
    private final List<Pattern> ignoredUrls;
    private final List<Pattern> ignoredWords;
    private final int parallelism;
    private final String implementationOverride;
    private final int maxDepth;
    private final Duration timeout;
    private final int popularWordCount;
    private final String profileOutputPath;
    private final String resultPath;

    private CrawlerConfiguration(
            List<String> startPages,
            List<Pattern> ignoredUrls,
            List<Pattern> ignoredWords,
            int parallelism,
            String implementationOverride,
            int maxDepth,
            Duration timeout,
            int popularWordCount,
            String profileOutputPath,
            String resultPath) {
        this.startPages = startPages;
        this.ignoredUrls = ignoredUrls;
        this.ignoredWords = ignoredWords;
        this.parallelism = parallelism;
        this.implementationOverride = implementationOverride;
        this.maxDepth = maxDepth;
        this.timeout = timeout;
        this.popularWordCount = popularWordCount;
        this.profileOutputPath = profileOutputPath;
        this.resultPath = resultPath;
    }

    // === Getter Methods ===

    /** Returns all URLs that act as crawl starting points. */
    public List<String> getStartPages() {
        return startPages;
    }

    /** Returns regex patterns of URLs that the crawler should skip. */
    public List<Pattern> getIgnoredUrls() {
        return ignoredUrls;
    }

    /** Returns regex patterns of words that will not be counted. */
    public List<Pattern> getIgnoredWords() {
        return ignoredWords;
    }

    /** Returns the desired level of parallelism (thread count). */
    public int getParallelism() {
        return parallelism;
    }

    /** Returns the optional override for crawler implementation class name. */
    public String getImplementationOverride() {
        return implementationOverride;
    }

    /** Returns the maximum allowed crawl depth. */
    public int getMaxDepth() {
        return maxDepth;
    }

    /** Returns how long the crawler is allowed to run before stopping. */
    public Duration getTimeout() {
        return timeout;
    }

    /** Returns how many top words will be recorded in results. */
    public int getPopularWordCount() {
        return popularWordCount;
    }

    /** Returns path where performance profile data should be written. */
    public String getProfileOutputPath() {
        return profileOutputPath;
    }

    /** Returns path where crawl results should be stored. */
    public String getResultPath() {
        return resultPath;
    }

    // === Builder Class ===

    /**
     * Builder for constructing {@link CrawlerConfiguration} instances from JSON or code.
     */
    public static final class Builder {
        private final Set<String> startPages = new LinkedHashSet<>();
        private final Set<String> ignoredUrls = new LinkedHashSet<>();
        private final Set<String> ignoredWords = new LinkedHashSet<>();
        private int parallelism = -1;
        private String implementationOverride = "";
        private int maxDepth = 0;
        private int timeoutSeconds = 1;
        private int popularWordCount = 0;
        private String profileOutputPath = "";
        private String resultPath = "";

        @JsonProperty("startPages")
        public Builder addStartPages(String... urls) {
            for (String url : urls) {
                this.startPages.add(Objects.requireNonNull(url));
            }
            return this;
        }

        @JsonProperty("ignoredUrls")
        public Builder addIgnoredUrls(String... patterns) {
            for (String pattern : patterns) {
                ignoredUrls.add(Objects.requireNonNull(pattern));
            }
            return this;
        }

        @JsonProperty("ignoredWords")
        public Builder addIgnoredWords(String... patterns) {
            for (String pattern : patterns) {
                ignoredWords.add(Objects.requireNonNull(pattern));
            }
            return this;
        }

        @JsonProperty("parallelism")
        public Builder setParallelism(int parallelism) {
            this.parallelism = parallelism;
            return this;
        }

        @JsonProperty("implementationOverride")
        public Builder setImplementationOverride(String implementationOverride) {
            this.implementationOverride = Objects.requireNonNull(implementationOverride);
            return this;
        }

        @JsonProperty("maxDepth")
        public Builder setMaxDepth(int maxDepth) {
            this.maxDepth = maxDepth;
            return this;
        }

        @JsonProperty("timeoutSeconds")
        public Builder setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
            return this;
        }

        @JsonProperty("popularWordCount")
        public Builder setPopularWordCount(int count) {
            this.popularWordCount = count;
            return this;
        }

        @JsonProperty("profileOutputPath")
        public Builder setProfileOutputPath(String path) {
            this.profileOutputPath = Objects.requireNonNull(path);
            return this;
        }

        @JsonProperty("resultPath")
        public Builder setResultPath(String path) {
            this.resultPath = Objects.requireNonNull(path);
            return this;
        }

        /**
         * Builds a validated {@link CrawlerConfiguration} instance.
         */
        public CrawlerConfiguration build() {
            if (maxDepth < 0) {
                throw new IllegalArgumentException("maxDepth cannot be negative");
            }
            if (timeoutSeconds <= 0) {
                throw new IllegalArgumentException("timeoutSeconds must be positive");
            }
            if (popularWordCount < 0) {
                throw new IllegalArgumentException("popularWordCount cannot be negative");
            }

            return new CrawlerConfiguration(
                    startPages.stream().toList(),
                    ignoredUrls.stream().map(Pattern::compile).toList(),
                    ignoredWords.stream().map(Pattern::compile).toList(),
                    parallelism,
                    implementationOverride,
                    maxDepth,
                    Duration.ofSeconds(timeoutSeconds),
                    popularWordCount,
                    profileOutputPath,
                    resultPath
            );
        }
    }
}
