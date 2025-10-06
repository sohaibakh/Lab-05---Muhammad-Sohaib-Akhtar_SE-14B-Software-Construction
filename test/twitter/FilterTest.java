package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class FilterTest {

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "alyssa", "this is another tweet about data", d3);

    /**
     * TESTING STRATEGY:
     * 
     * For writtenBy:
     *  - No tweets
     *  - One tweet matches
     *  - Multiple tweets match
     *  - Case-insensitive check
     * 
     * For inTimespan:
     *  - No tweets in range
     *  - Some tweets in range
     *  - All tweets in range
     *  - Edge inclusion: tweet timestamp == start/end
     * 
     * For containing:
     *  - No match
     *  - One match
     *  - Multiple matches
     *  - Case-insensitive
     *  - Word appears as substring
     */

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false;
    }

    /* ===================== writtenBy ===================== */

    @Test
    public void testWrittenByEmptyList() {
        assertTrue(Filter.writtenBy(Collections.emptyList(), "alyssa").isEmpty());
    }

    @Test
    public void testWrittenBySingleMatch() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "alyssa");
        assertEquals(1, writtenBy.size());
        assertTrue(writtenBy.contains(tweet1));
    }

    @Test
    public void testWrittenByMultipleMatches() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "alyssa");
        assertEquals(2, writtenBy.size());
        assertTrue(writtenBy.containsAll(Arrays.asList(tweet1, tweet3)));
    }

    @Test
    public void testWrittenByCaseInsensitive() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "ALYSSA");
        assertEquals(1, writtenBy.size());
        assertTrue(writtenBy.contains(tweet1));
    }

    /* ===================== inTimespan ===================== */

    @Test
    public void testInTimespanNoneInRange() {
        Instant start = Instant.parse("2016-02-17T13:00:00Z");
        Instant end = Instant.parse("2016-02-17T14:00:00Z");
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(start, end));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testInTimespanAllInRange() {
        Instant start = Instant.parse("2016-02-17T09:00:00Z");
        Instant end = Instant.parse("2016-02-17T13:00:00Z");
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(start, end));
        assertEquals(3, result.size());
        assertTrue(result.containsAll(Arrays.asList(tweet1, tweet2, tweet3)));
    }

    @Test
    public void testInTimespanEdgeInclusive() {
        Instant start = Instant.parse("2016-02-17T10:00:00Z");
        Instant end = Instant.parse("2016-02-17T11:00:00Z");
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(start, end));
        assertTrue(result.containsAll(Arrays.asList(tweet1, tweet2)));
        assertFalse(result.contains(tweet3));
    }

    /* ===================== containing ===================== */

    @Test
    public void testContainingNoMatches() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("banana"));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testContainingSingleWordMatch() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("rivest"));
        assertEquals(2, result.size());
    }

    @Test
    public void testContainingCaseInsensitive() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("RIVEST"));
        assertEquals(2, result.size());
    }

    @Test
    public void testContainingPartialWordNotMatch() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1), Arrays.asList("rive"));
        // "rive" is a substring but not a full word boundary
        assertTrue(result.isEmpty());
    }

    @Test
    public void testContainingMultipleWords() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2, tweet3), Arrays.asList("talk", "data"));
        assertTrue(result.containsAll(Arrays.asList(tweet1, tweet2, tweet3)));
    }
}
