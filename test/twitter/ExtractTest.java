/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Set;

import org.junit.Test;

public class ExtractTest {

    /*
     * TODO: your testing strategies for these methods should go here.
     * See the ic03-testing exercise for examples of what a testing strategy comment looks like.
     * Make sure you have partitions.
     */
    
    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    
    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testGetTimespanTwoTweets() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1, tweet2));
        
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }
    
    @Test
    public void testGetMentionedUsersNoMention() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet1));
        
        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }
    @Test
    public void testGetTimespanOneTweet() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1));
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d1, timespan.getEnd());
    }

    @Test
    public void testGetTimespanUnorderedTweets() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet2, tweet1));
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }

    @Test
    public void testGetMentionedUsersSingleValidMention() {
        Tweet tweet = new Tweet(3, "user", "Hello @Alice", d1);
        Set<String> mentioned = Extract.getMentionedUsers(Arrays.asList(tweet));
        assertTrue("should contain alice", mentioned.contains("alice"));
    }

    @Test
    public void testGetMentionedUsersMultipleMentions() {
        Tweet tweet = new Tweet(4, "user", "@bob meet @Carol and @dave!", d2);
        Set<String> mentioned = Extract.getMentionedUsers(Arrays.asList(tweet));
        assertEquals("expected 3 users", 3, mentioned.size());
        assertTrue(mentioned.containsAll(Arrays.asList("bob", "carol", "dave")));
    }

    @Test
    public void testGetMentionedUsersIgnoreInvalidEmails() {
        Tweet tweet = new Tweet(5, "user", "contact me at bob@mit.edu", d1);
        Set<String> mentioned = Extract.getMentionedUsers(Arrays.asList(tweet));
        assertTrue("should ignore email-like mentions", mentioned.isEmpty());
    }

    @Test
    public void testGetMentionedUsersCaseInsensitive() {
        Tweet t1 = new Tweet(6, "user", "@Alice is cool", d1);
        Tweet t2 = new Tweet(7, "user", "hi @alice", d2);
        Set<String> mentioned = Extract.getMentionedUsers(Arrays.asList(t1, t2));
        assertEquals("should treat case-insensitively", 1, mentioned.size());
        assertTrue(mentioned.contains("alice"));
    }

    /*
     * Warning: all the tests you write here must be runnable against any
     * Extract class that follows the spec. It will be run against several staff
     * implementations of Extract, which will be done by overwriting
     * (temporarily) your version of Extract with the staff's version.
     * DO NOT strengthen the spec of Extract or its methods.
     * 
     * In particular, your test cases must not call helper methods of your own
     * that you have put in Extract, because that means you're testing a
     * stronger spec than Extract says. If you need such helper methods, define
     * them in a different class. If you only need them in this test class, then
     * keep them in this test class.
     */

}

