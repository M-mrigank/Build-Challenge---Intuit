package mrigank.challenge1;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class Consumer implements Runnable {

    private final SharedQueue sharedQueue;
    private final List<Item> destinationContainer;
    private final Duration dequeueTimeout;
    private final AtomicBoolean stopRequested;
    private final AtomicInteger consumedCount;

    public Consumer(SharedQueue sharedQueue,
                    List<Item> destinationContainer,
                    Duration dequeueTimeout,
                    AtomicBoolean stopRequested,
                    AtomicInteger consumedCount) {

        this.sharedQueue = Objects.requireNonNull(sharedQueue, "sharedQueue");
        this.destinationContainer = Objects.requireNonNull(destinationContainer, "destinationContainer");
        this.dequeueTimeout = Objects.requireNonNull(dequeueTimeout, "dequeueTimeout");
        this.stopRequested = Objects.requireNonNull(stopRequested, "stopRequested");
        this.consumedCount = Objects.requireNonNull(consumedCount, "consumedCount");
    }

    @Override
    public void run() {
        try {
            while (!stopRequested.get() && !Thread.currentThread().isInterrupted()) {
                try {
                    Item item = sharedQueue.dequeue(dequeueTimeout);
                    if (item == null) {
                        // queue closed + empty -> normal shutdown
                        return;
                    }

                    destinationContainer.add(item);
                    consumedCount.incrementAndGet();
                } catch (TimeoutException e) {
                    Thread.yield();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
