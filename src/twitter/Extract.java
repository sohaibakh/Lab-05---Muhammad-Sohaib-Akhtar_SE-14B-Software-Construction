package twitter;

import java.time.Instant;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extract consists of methods that extract information from a list of tweets.
 * DO NOT change method signatures or specs.
 */
public class Extract {

    /**
     * Get the time period spanned by tweets.
     * @param tweets list of tweets with distinct ids, not modified by this method.
     * @return a minimum-length time interval that contains the timestamp of
     *         every tweet in the list.
     * @throws IllegalArgumentException if tweets is empty
     */
    public static Timespan getTimespan(List<Tweet> tweets) {
        if (tweets == null) {
            throw new NullPointerException("tweets list is null");
        }
        if (tweets.isEmpty()) {
            throw new IllegalArgumentException("Cannot compute timespan of an empty list");
        }

        Instant min = tweets.get(0).getTimestamp();
        Instant max = tweets.get(0).getTimestamp();

        for (Tweet t : tweets) {
            Instant ts = t.getTimestamp();
            if (ts.isBefore(min)) {
                min = ts;
            }
            if (ts.isAfter(max)) {
                max = ts;
            }
        }

        return new Timespan(min, max);
    }

    /**
     * Get usernames mentioned in a list of tweets.
     * @param tweets list of tweets with distinct ids, not modified by this method.
     * @return the set of usernames who are mentioned in the text of the tweets.
     *         A username-mention is "@" followed by a Twitter username (as
     *         defined by Tweet.getAuthor()'s spec).
     *         The username-mention cannot be immediately preceded or followed by any
     *         character valid in a Twitter username.
     *         E.g. bitdiddle@mit.edu does NOT contain a mention of mit.
     *         Twitter usernames are case-insensitive, and the returned set may
     *         include a username at most once (lowercase).
     */
    public static Set<String> getMentionedUsers(List<Tweet> tweets) {
        if (tweets == null) {
            throw new NullPointerException("tweets list is null");
        }

        Set<String> mentions = new HashSet<>();
        // Regex explanation:
        // (?<=^|[^A-Za-z0-9_]) ensures preceding char is not part of username
        // @
        // (\\w+) captures one or more word characters (letters, digits, underscore)
        // (?=$|[^A-Za-z0-9_]) ensures following char is not a username char
        Pattern mentionPattern = Pattern.compile("(?<=^|[^A-Za-z0-9_])@(\\w+)(?=$|[^A-Za-z0-9_])");

        for (Tweet t : tweets) {
            String text = t.getText();
            Matcher m = mentionPattern.matcher(text);
            while (m.find()) {
                String user = m.group(1).toLowerCase();
                mentions.add(user);
            }
        }
        return mentions;
    }
}
