package mrigank.challenge1;

import mrigank.challenge1.exception.QueueClosedException;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.concurrent.TimeoutException;

public final class SharedQueue {
    private final int capacity;
    private final Object lock = new Object();
    private final Deque<Item> queue = new ArrayDeque<>();
    private boolean closed = false;

    public SharedQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }

    public QueueStatus getQueueStatus() {
        synchronized (lock) {
            return new QueueStatus(queue.size(), capacity, closed);
        }
    }

    public void close() {
        synchronized (lock) {
            closed = true;
            lock.notifyAll();
        }
    }

    public boolean isClosed() {
        synchronized (lock) {
            return closed;
        }
    }

    public void enqueue(Item item, Duration timeout)
            throws QueueClosedException, TimeoutException, InterruptedException {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(timeout, "timeout");
        long timeoutNanos = timeout.toNanos();
        long start = System.nanoTime();

        synchronized (lock) {
            if (closed) throw new QueueClosedException("Queue is closed; cannot enqueue");

            while (queue.size() >= capacity) {
                if (closed) throw new QueueClosedException("Queue is closed while waiting to enqueue");
                long elapsed = System.nanoTime() - start;
                long remaining = timeoutNanos - elapsed;
                if (remaining <= 0) throw new TimeoutException("Timed out waiting to enqueue");

                long millis = remaining / 1_000_000L;
                int nanos = (int) (remaining % 1_000_000L);
                lock.wait(millis, nanos);
            }

            queue.addLast(item);
            lock.notifyAll();
        }
    }

    public Item dequeue(Duration timeout) throws TimeoutException, InterruptedException {
        Objects.requireNonNull(timeout, "timeout");
        long timeoutNanos = timeout.toNanos();
        long start = System.nanoTime();

        synchronized (lock) {
            while (queue.isEmpty()) {
                if (closed) return null;
                long elapsed = System.nanoTime() - start;
                long remaining = timeoutNanos - elapsed;
                if (remaining <= 0) throw new TimeoutException("Timed out waiting to dequeue");

                long millis = remaining / 1_000_000L;
                int nanos = (int) (remaining % 1_000_000L);
                lock.wait(millis, nanos);
            }

            Item item = queue.removeFirst();
            lock.notifyAll();
            return item;
        }
    }
}
