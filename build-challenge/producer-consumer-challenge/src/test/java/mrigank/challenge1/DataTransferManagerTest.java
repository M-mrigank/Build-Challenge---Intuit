package mrigank.challenge1;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;

class DataTransferManagerTest {

    /**
     * Blocks the first add() call until the test releases it.
     * Useful for reliably forcing waitForCompletion(...) to time out.
     */
    static final class BlockingDestinationList<E> extends ArrayList<E> {
        private final CountDownLatch firstAddReached = new CountDownLatch(1);
        private final CountDownLatch allowAdd = new CountDownLatch(1);

        @Override
        public boolean add(E e) {
            firstAddReached.countDown();
            try {
                allowAdd.await(); // interruptible
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return false;
            }
            return super.add(e);
        }

        boolean awaitFirstAdd(long time, TimeUnit unit) throws InterruptedException {
            return firstAddReached.await(time, unit);
        }

        void release() {
            allowAdd.countDown();
        }
    }

    @Test
    @Timeout(10)
    void transfersAllItemsSuccessfully() throws Exception {
        List<Item> source = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            source.add(new Item(i, "d-" + i));
        }
        List<Item> dest = new ArrayList<>();

        DataTransferManager manager = new DataTransferManager(
                source,
                dest,
                10,
                Duration.ofMillis(200),
                Duration.ofMillis(200)
        );

        manager.startTransfer();
        manager.waitForCompletion(Duration.ofSeconds(10));

        assertEquals(50, manager.getProducedCount());
        assertEquals(50, manager.getConsumedCount());
        assertEquals(50, manager.getDestinationContainer().size());

        QueueStatus s = manager.getQueueStatus();
        assertTrue(s.closed(), "Queue should be closed after producer completes");
        assertEquals(0, s.size(), "Queue should be empty after consumer drains");
    }

    @Test
    @Timeout(10)
    void waitForCompletionTimesOutIfTooShort() throws Exception {
        List<Item> source = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            source.add(new Item(i, "x"));
        }

        BlockingDestinationList<Item> dest = new BlockingDestinationList<>();

        DataTransferManager manager = new DataTransferManager(
                source,
                dest,
                10,
                Duration.ofMillis(100),
                Duration.ofMillis(100)
        );

        manager.startTransfer();

        // If this isn't true, the test can't prove what it intends to prove.
        assertTrue(dest.awaitFirstAdd(2, TimeUnit.SECONDS),
                "Consumer never reached destination.add();");

        try {
            assertThrows(TimeoutException.class,
                    () -> manager.waitForCompletion(Duration.ofMillis(50)));
        } finally {
            // unblock and stop; then ensure threads actually exit
            dest.release();
            manager.stopTransfer();

            try {
                manager.waitForCompletion(Duration.ofSeconds(2));
            } catch (TimeoutException e) {
                fail("stopTransfer() did not terminate threads within 2 seconds");
            }
        }
    }
}
