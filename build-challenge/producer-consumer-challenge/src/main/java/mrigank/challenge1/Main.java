package mrigank.challenge1;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public final class Main {
    public static void main(String[] args) {
        List<Item> source = new ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            source.add(new Item(i, "payload-" + i));
        }

        List<Item> destination = new ArrayList<>();

        DataTransferManager manager = new DataTransferManager(
                source,
                destination,
                10,
                Duration.ofMillis(500),
                Duration.ofMillis(500)
        );

        ScheduledExecutorService statusPrinter = Executors.newSingleThreadScheduledExecutor();
        statusPrinter.scheduleAtFixedRate(() -> {
            QueueStatus s = manager.getQueueStatus();
            System.out.printf("[status] size=%d/%d closed=%s%n", s.size(), s.capacity(), s.closed());
        }, 0, 200, TimeUnit.MILLISECONDS);

        try {
            manager.startTransfer();
            manager.waitForCompletion(Duration.ofSeconds(15));
        } catch (TimeoutException e) {
            System.err.println("Timed out. Stopping transfer...");
            manager.stopTransfer();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            manager.stopTransfer();
        } finally {
            statusPrinter.shutdownNow();
        }

        System.out.printf(
                "Transfer complete. Produced=%d Consumed=%d DestinationSize=%d%n",
                manager.getProducedCount(),
                manager.getConsumedCount(),
                manager.getDestinationContainer().size()
        );
    }
}
