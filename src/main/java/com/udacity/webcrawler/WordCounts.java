package com.udacity.webcrawler;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Provides a functional method to sort and extract the most frequent words
 * discovered during the web crawl.
 */
final class WordCounts {

    private WordCounts() {
        // Prevent instantiation
    }

    /**
     * Sorts the given word frequency map and returns the top entries
     * based on the following priority:
     * <ol>
     *   <li>Higher frequency first.</li>
     *   <li>Longer words come before shorter ones.</li>
     *   <li>Alphabetical order breaks remaining ties.</li>
     * </ol>
     *
     * @param wordCounts        an unsorted map of word frequencies
     * @param popularWordCount  number of top words to include in result
     * @return a new ordered map containing at most {@code popularWordCount} entries
     */
    static Map<String, Integer> sort(Map<String, Integer> wordCounts, int popularWordCount) {
        if (wordCounts == null || wordCounts.isEmpty() || popularWordCount <= 0) {
            return Map.of();
        }

        Comparator<Map.Entry<String, Integer>> byFrequency =
                Map.Entry.<String, Integer>comparingByValue().reversed();

        Comparator<Map.Entry<String, Integer>> byLength =
                Comparator.comparingInt((Map.Entry<String, Integer> e) -> e.getKey().length()).reversed();

        Comparator<Map.Entry<String, Integer>> byAlphabet =
                Map.Entry.comparingByKey();

        Comparator<Map.Entry<String, Integer>> combined =
                byFrequency.thenComparing(byLength).thenComparing(byAlphabet);

        return wordCounts.entrySet().stream()
                .sorted(combined)
                .limit(popularWordCount)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }
}
