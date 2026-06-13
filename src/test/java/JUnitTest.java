package com.mycompany.Part3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class JUnitTest { // 1. Match filename

    @BeforeEach
    public void setUp() {
        // Reset arrays before each test - use your main class name here
        Part3.totalMessagesSent = 0;        // 2. Change Messages. to Part3.
        Part3.totalDisregarded = 0;
        Part3.totalStored = 0;

        loadTestDataForJUnit();
    }

    public void loadTestDataForJUnit() {
        // Test 1: Send
        String msg1 = "Did you get the cake?";
        String rec1 = "+27834557896";
        long id1 = 16836279;
        String hash1 = Part3.createMessageHash(String.valueOf(id1), 1, msg1);
        Part3.sentMessages[Part3.totalMessagesSent] = msg1;
        Part3.recipientNumbers[Part3.totalMessagesSent] = rec1;
        Part3.messageHashes[Part3.totalMessagesSent] = hash1;
        Part3.messageIDs[Part3.totalMessagesSent] = String.valueOf(id1);
        Part3.totalMessagesSent++;

        // Test 2: Store - LONGEST MESSAGE
        String msg2 = "Where are you? You are late! I have asked you to be on time.";
        String rec2 = "+27838884567";
        long id2 = 34454545;
        String hash2 = Part3.createMessageHash(String.valueOf(id2), 2, msg2);
        Part3.storedMessages[Part3.totalStored] = msg2;
        Part3.recipientNumbers[Part3.totalMessagesSent + Part3.totalDisregarded + Part3.totalStored] = rec2;
        Part3.messageHashes[Part3.totalMessagesSent + Part3.totalDisregarded + Part3.totalStored] = hash2;
        Part3.messageIDs[Part3.totalMessagesSent + Part3.totalDisregarded + Part3.totalStored] = String.valueOf(id2);
        Part3.totalStored++;

        // Test 3: Discard
        String msg3 = "Yohooo, I am at your gate.";
        Part3.disregardedMessages[Part3.totalDisregarded] = msg3;
        Part3.totalDisregarded++;

        // Test 4: Send
        String msg4 = "It is dinner time!";
        String rec4 = "0838884567";
        long id4 = 56785445;
        String hash4 = Part3.createMessageHash(String.valueOf(id4), 4, msg4);
        Part3.sentMessages[Part3.totalMessagesSent] = msg4;
        Part3.recipientNumbers[Part3.totalMessagesSent] = rec4;
        Part3.messageHashes[Part3.totalMessagesSent] = hash4;
        Part3.messageIDs[Part3.totalMessagesSent] = String.valueOf(id4);
        Part3.totalMessagesSent++;

        // Test 5: Store
        String msg5 = "Ok, I am leaving without you.";
        String rec5 = "+27838884567";
        long id5 = 34454548;
        String hash5 = Part3.createMessageHash(String.valueOf(id5), 5, msg5);
        Part3.storedMessages[Part3.totalStored] = msg5;
        Part3.recipientNumbers[Part3.totalMessagesSent + Part3.totalDisregarded + Part3.totalStored] = rec5;
        Part3.messageHashes[Part3.totalMessagesSent + Part3.totalDisregarded + Part3.totalStored] = hash5;
        Part3.messageIDs[Part3.totalMessagesSent + Part3.totalDisregarded + Part3.totalStored] = String.valueOf(id5);
        Part3.totalStored++;
    }

    // 3. Add actual tests
    @Test
    public void testLongestStoredMessage() {
        String longest = Part3.getLongestStoredMessage();
        assertEquals("Where are you? You are late! I have asked you to be on time.", longest);
    }

    @Test
    public void testMessageHash() {
        String hash = Part3.createMessageHash("16836279", 1, "Hi Mike, can you join us?");
        assertEquals("16:1:HIUS", hash);
    }

    @Test
    public void testMessageCounts() {
        assertEquals(2, Part3.totalMessagesSent);
        assertEquals(2, Part3.totalStored);
        assertEquals(1, Part3.totalDisregarded);
    }
}
