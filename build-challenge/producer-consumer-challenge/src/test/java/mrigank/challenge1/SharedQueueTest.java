package mrigank.challenge1;

import mrigank.challenge1.exception.QueueClosedException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class SharedQueueTest {

    @Test
    void consumerBlocksUntilProducerEnqueues() throws Exception {
        SharedQueue q = new SharedQueue(1);
        ExecutorService es = Executors.newSingleThreadExecutor();

        Future<Item> f = es.submit(() -> q.dequeue(Duration.ofSeconds(5)));

        Thread.sleep(200);
        assertFalse(f.isDone());

        q.enqueue(new Item(1, "x"), Duration.ofSeconds(2));
        Item got = f.get(2, TimeUnit.SECONDS);
        assertNotNull(got);
        assertEquals(1, got.getId());

        es.shutdownNow();
    }

    @Test
    void producerBlocksWhenQueueFullThenProceedsAfterDequeue() throws Exception {
        SharedQueue q = new SharedQueue(1);
        q.enqueue(new Item(1, "a"), Duration.ofSeconds(1));

        ExecutorService es = Executors.newFixedThreadPool(2);

        Future<Void> enqueueSecond = es.submit(() -> {
            q.enqueue(new Item(2, "b"), Duration.ofSeconds(5));
            return null;
        });

        Thread.sleep(200);
        assertFalse(enqueueSecond.isDone(), "enqueue should block when full");

        Item first = q.dequeue(Duration.ofSeconds(2));
        assertNotNull(first);
        assertEquals(1, first.getId());

        enqueueSecond.get(2, TimeUnit.SECONDS);

        Item second = q.dequeue(Duration.ofSeconds(2));
        assertNotNull(second);
        assertEquals(2, second.getId());

        es.shutdownNow();
    }

    @Test
    void closeUnblocksConsumerAndReturnsNullWhenEmpty() throws Exception {
        SharedQueue q = new SharedQueue(1);
        ExecutorService es = Executors.newSingleThreadExecutor();

        Future<Item> f = es.submit(() -> q.dequeue(Duration.ofSeconds(5)));

        Thread.sleep(200);
        assertFalse(f.isDone());

        q.close();

        Item got = f.get(2, TimeUnit.SECONDS);
        assertNull(got, "Expected null when queue closed and empty");

        es.shutdownNow();
    }

    @Test
    void enqueueFailsIfClosed() {
        SharedQueue q = new SharedQueue(1);
        q.close();
        assertThrows(QueueClosedException.class, () -> q.enqueue(new Item(1, "x"), Duration.ofSeconds(1)));
    }
}
