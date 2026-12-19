package uk.ac.bham.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class LlmModelTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static LlmModel getLlmModelSample1() {
        return new LlmModel().id(1L).name("name1").provider("provider1").contextWindow(1);
    }

    public static LlmModel getLlmModelSample2() {
        return new LlmModel().id(2L).name("name2").provider("provider2").contextWindow(2);
    }

    public static LlmModel getLlmModelRandomSampleGenerator() {
        return new LlmModel()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .provider(UUID.randomUUID().toString())
            .contextWindow(intCount.incrementAndGet());
    }
}
