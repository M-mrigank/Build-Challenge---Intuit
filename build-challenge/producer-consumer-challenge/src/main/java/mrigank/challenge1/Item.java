package mrigank.challenge1;

import java.time.Instant;
import java.util.Objects;

public final class Item {
    private final long id;
    private final String data;
    private final Instant timestamp;

    public Item(long id, String data) {
        this(id, data, Instant.now());
    }

    public Item(long id, String data, Instant timestamp) {
        this.id = id;
        this.data = Objects.requireNonNull(data, "data");
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
    }

    public long getId() {
        return id;
    }

    public String getData() {
        return data;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "Item{id=" + id + ", data='" + data + "', timestamp=" + timestamp + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Item item)) return false;
        return id == item.id && data.equals(item.data) && timestamp.equals(item.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, data, timestamp);
    }
}
