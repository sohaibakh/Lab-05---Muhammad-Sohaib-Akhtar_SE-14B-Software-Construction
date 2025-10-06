/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Filter consists of methods that filter a list of tweets for those matching a
 * condition.
 */
public class Filter {

    /**
     * Find tweets written by a particular user.
     */
    public static List<Tweet> writtenBy(List<Tweet> tweets, String username) {
        List<Tweet> result = new ArrayList<>();
        for (Tweet tweet : tweets) {
            if (tweet.getAuthor().equalsIgnoreCase(username)) {
                result.add(tweet);
            }
        }
        return result;
    }

    /**
     * Find tweets that were sent during a particular timespan.
     */
    public static List<Tweet> inTimespan(List<Tweet> tweets, Timespan timespan) {
        List<Tweet> result = new ArrayList<>();
        Instant start = timespan.getStart();
        Instant end = timespan.getEnd();

        for (Tweet tweet : tweets) {
            Instant timestamp = tweet.getTimestamp();
            if (!timestamp.isBefore(start) && !timestamp.isAfter(end)) {
                result.add(tweet);
            }
        }
        return result;
    }

    /**
     * Find tweets that contain certain words (case-insensitive).
     */
    public static List<Tweet> containing(List<Tweet> tweets, List<String> words) {
        List<Tweet> result = new ArrayList<>();

        for (Tweet tweet : tweets) {
            // Split tweet text into words by whitespace
            String[] tweetWords = tweet.getText().toLowerCase(Locale.ROOT).split("\\s+");

            for (String word : words) {
                String wordLower = word.toLowerCase(Locale.ROOT);

                for (String token : tweetWords) {
                    // Clean leading/trailing punctuation from token
                    String cleaned = token.replaceAll("^[^a-zA-Z0-9#@]+|[^a-zA-Z0-9#@]+$", "");
                    if (cleaned.equals(wordLower)) {
                        result.add(tweet);
                        // stop checking further once matched
                        wordLower = null;
                        break;
                    }
                }
                if (wordLower == null) break;
            }
        }

        return result;
    }
}