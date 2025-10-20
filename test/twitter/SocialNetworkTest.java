/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.time.Instant;

import org.junit.Test;

public class SocialNetworkTest {

    /*
     * TODO: your testing strategies for these methods should go here.
     * See the ic03-testing exercise for examples of what a testing strategy comment looks like.
     * Make sure you have partitions.
     */
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testGuessFollowsGraphEmpty() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(new ArrayList<>());
        
        assertTrue("expected empty graph", followsGraph.isEmpty());
    }
    
    @Test
    public void testInfluencersEmpty() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertTrue("expected empty list", influencers.isEmpty());
    }

    /*
     * Warning: all the tests you write here must be runnable against any
     * SocialNetwork class that follows the spec. It will be run against several
     * staff implementations of SocialNetwork, which will be done by overwriting
     * (temporarily) your version of SocialNetwork with the staff's version.
     * DO NOT strengthen the spec of SocialNetwork or its methods.
     * 
     * In particular, your test cases must not call helper methods of your own
     * that you have put in SocialNetwork, because that means you're testing a
     * stronger spec than SocialNetwork says. If you need such helper methods,
     * define them in a different class. If you only need them in this test
     * class, then keep them in this test class.
     */

 // 1. Empty List of Tweets
    @Test
    public void testGuessFollowsGraphEmptyList() {
        List<Tweet> tweets = Collections.emptyList();
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        assertTrue("Expected empty map for empty tweet list", graph.isEmpty());
    }

    // 2. Tweets Without Mentions
    @Test
    public void testGuessFollowsGraphNoMentions() {
        Tweet t1 = new Tweet(1, "alice", "Just a normal tweet", Instant.now());
        Tweet t2 = new Tweet(2, "bob", "Hello world", Instant.now());

        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(Arrays.asList(t1, t2));
        assertTrue("Expected empty map because no mentions", graph.isEmpty());
    }

    // 3. Single Mention
    @Test
    public void testGuessFollowsGraphSingleMention() {
        Tweet t1 = new Tweet(1, "alice", "Hi @bob!", Instant.now());

        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(Arrays.asList(t1));

        assertTrue("Graph should contain alice as key", graph.containsKey("alice"));
        assertTrue("Alice should follow bob", graph.get("alice").contains("bob"));
    }

    // 4. Multiple Mentions
    @Test
    public void testGuessFollowsGraphMultipleMentions() {
        Tweet t1 = new Tweet(1, "alice", "Hi @bob and @charlie!", Instant.now());
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(Arrays.asList(t1));

        Set<String> expectedFollows = new HashSet<>(Arrays.asList("bob", "charlie"));
        assertEquals(expectedFollows, graph.get("alice"));
    }

    // 5. Multiple Tweets from One User
    @Test
    public void testGuessFollowsGraphMultipleTweetsSameUser() {
        Tweet t1 = new Tweet(1, "alice", "Hello @bob!", Instant.now());
        Tweet t2 = new Tweet(2, "alice", "Good morning @charlie", Instant.now());

        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(Arrays.asList(t1, t2));

        Set<String> expectedFollows = new HashSet<>(Arrays.asList("bob", "charlie"));
        assertEquals(expectedFollows, graph.get("alice"));
    }

    /* ------------------------------------------------------------
     * Test cases for influencers()
     * ------------------------------------------------------------ */

    // 6. Empty Graph for influencers()
    @Test
    public void testInfluencersEmptyGraph() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertTrue("Expected empty list for empty graph", influencers.isEmpty());
    }

    // 7. Single User Without Followers
    @Test
    public void testInfluencersSingleUserNoFollowers() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob")));

        List<String> influencers = SocialNetwork.influencers(followsGraph);
        // bob is followed once, alice not followed
        assertEquals(Arrays.asList("bob", "alice"), influencers);
    }

    // 8. Single Influencer
    @Test
    public void testInfluencersSingleInfluencer() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob")));
        followsGraph.put("charlie", new HashSet<>(Arrays.asList("bob")));

        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertEquals("Bob should be first as the only influencer", "bob", influencers.get(0));
    }

    // 9. Multiple Influencers
    @Test
    public void testInfluencersMultipleInfluencers() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob", "charlie")));
        followsGraph.put("bob", new HashSet<>(Arrays.asList("charlie")));
        followsGraph.put("charlie", new HashSet<>(Arrays.asList("bob")));

        List<String> influencers = SocialNetwork.influencers(followsGraph);

        // bob (2 followers), charlie (2 followers), alice (0 followers)
        assertTrue(influencers.indexOf("bob") < influencers.indexOf("alice"));
        assertTrue(influencers.indexOf("charlie") < influencers.indexOf("alice"));
    }

    // 10. Tied Influence
    @Test
    public void testInfluencersTiedInfluence() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob")));
        followsGraph.put("charlie", new HashSet<>(Arrays.asList("david")));
        // bob and david each have one follower
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertTrue("bob should be in the list", influencers.contains("bob"));
        assertTrue("david should be in the list", influencers.contains("david"));
    }
}
