package uk.ac.bham.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ConversationTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Conversation getConversationSample1() {
        return new Conversation().id(1L).title("title1");
    }

    public static Conversation getConversationSample2() {
        return new Conversation().id(2L).title("title2");
    }

    public static Conversation getConversationRandomSampleGenerator() {
        return new Conversation().id(longCount.incrementAndGet()).title(UUID.randomUUID().toString());
    }
}
