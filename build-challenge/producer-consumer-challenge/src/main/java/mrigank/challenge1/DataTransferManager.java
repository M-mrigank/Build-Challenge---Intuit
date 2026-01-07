package mrigank.challenge1;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class DataTransferManager {

    private final SharedQueue sharedQueue;

    private Thread producerThread;
    private Thread consumerThread;

    private final AtomicBoolean stopRequested = new AtomicBoolean(false);
    private final AtomicInteger producedCount = new AtomicInteger(0);
    private final AtomicInteger consumedCount = new AtomicInteger(0);

    private final List<Item> sourceContainer;
    private final List<Item> destinationContainer;

    private final Duration enqueueTimeout;
    private final Duration dequeueTimeout;

    public DataTransferManager(List<Item> sourceContainer,
                               List<Item> destinationContainer,
                               int queueCapacity,
                               Duration enqueueTimeout,
                               Duration dequeueTimeout) {

        this.sourceContainer = Objects.requireNonNull(sourceContainer, "sourceContainer");
        this.destinationContainer = Collections.synchronizedList(
                Objects.requireNonNull(destinationContainer, "destinationContainer")
        );

        this.sharedQueue = new SharedQueue(queueCapacity);
        this.enqueueTimeout = Objects.requireNonNull(enqueueTimeout, "enqueueTimeout");
        this.dequeueTimeout = Objects.requireNonNull(dequeueTimeout, "dequeueTimeout");
    }

    public void startTransfer() {
        stopRequested.set(false);

        Producer producer = new Producer(sourceContainer, sharedQueue, enqueueTimeout, stopRequested, producedCount);
        Consumer consumer = new Consumer(sharedQueue, destinationContainer, dequeueTimeout, stopRequested, consumedCount);

        producerThread = new Thread(producer, "producer-thread");
        consumerThread = new Thread(consumer, "consumer-thread");

        consumerThread.start();
        producerThread.start();
    }

    public void stopTransfer() {
        stopRequested.set(true);
        sharedQueue.close(); // wake up anyone blocked in enqueue/dequeue

        if (producerThread != null) producerThread.interrupt();
        if (consumerThread != null) consumerThread.interrupt();
    }

    public QueueStatus getQueueStatus() {
        return sharedQueue.getQueueStatus();
    }

    /**
     * Waits for both threads to finish. Throws TimeoutException if the deadline is exceeded.
     * Note: Thread.join(0) waits forever, so we always join in small time slices.
     */
    public void waitForCompletion(Duration timeout) throws TimeoutException, InterruptedException {
        Objects.requireNonNull(timeout, "timeout");

        long deadlineNanos = System.nanoTime() + timeout.toNanos();

        joinUntilDeadline(producerThread, deadlineNanos);
        joinUntilDeadline(consumerThread, deadlineNanos);

        boolean done =
                (producerThread == null || !producerThread.isAlive()) &&
                        (consumerThread == null || !consumerThread.isAlive());

        if (!done) {
            throw new TimeoutException("Transfer did not complete within timeout");
        }
    }

    private static void joinUntilDeadline(Thread t, long deadlineNanos)
            throws InterruptedException, TimeoutException {

        if (t == null) return;

        while (t.isAlive()) {
            long remainingNanos = deadlineNanos - System.nanoTime();
            if (remainingNanos <= 0) {
                throw new TimeoutException("Timed out waiting for thread: " + t.getName());
            }

            long millis = Math.max(1, remainingNanos / 1_000_000L);
            int nanos = (int) (remainingNanos % 1_000_000L);

            t.join(millis, nanos);
        }
    }

    public int getProducedCount() {
        return producedCount.get();
    }

    public int getConsumedCount() {
        return consumedCount.get();
    }

    public List<Item> getDestinationContainer() {
        return destinationContainer;
    }
}
