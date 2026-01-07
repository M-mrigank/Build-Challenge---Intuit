package mrigank.challenge1;

import mrigank.challenge1.exception.QueueClosedException;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class Producer implements Runnable {

    private final List<Item> sourceContainer;
    private final SharedQueue sharedQueue;
    private final Duration enqueueTimeout;
    private final AtomicBoolean stopRequested;
    private final AtomicInteger producedCount;

    public Producer(List<Item> sourceContainer,
                    SharedQueue sharedQueue,
                    Duration enqueueTimeout,
                    AtomicBoolean stopRequested,
                    AtomicInteger producedCount) {

        this.sourceContainer = Objects.requireNonNull(sourceContainer, "sourceContainer");
        this.sharedQueue = Objects.requireNonNull(sharedQueue, "sharedQueue");
        this.enqueueTimeout = Objects.requireNonNull(enqueueTimeout, "enqueueTimeout");
        this.stopRequested = Objects.requireNonNull(stopRequested, "stopRequested");
        this.producedCount = Objects.requireNonNull(producedCount, "producedCount");
    }

    @Override
    public void run() {
        try {
            for (Item item : sourceContainer) {
                if (stopRequested.get() || Thread.currentThread().isInterrupted()) break;

                while (!stopRequested.get() && !Thread.currentThread().isInterrupted()) {
                    try {
                        sharedQueue.enqueue(item, enqueueTimeout);
                        producedCount.incrementAndGet();
                        break;
                    } catch (TimeoutException e) {
                        // backpressure: give other thread a chance and retry
                        Thread.yield();
                    } catch (QueueClosedException e) {
                        // manager/consumer closed the queue
                        return;
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            // signal no more items are coming
            sharedQueue.close();
        }
    }
}
