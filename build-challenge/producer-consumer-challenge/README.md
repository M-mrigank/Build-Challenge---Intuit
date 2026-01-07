# Producer-Consumer Coding Challenge (Java)

## Overview
Implements a producer-consumer system with:
- Shared queue capacity (default 10)
- Producer waits when full
- Consumer waits when empty
- Graceful termination after all data is processed
- wait/notify synchronization (custom blocking queue)
- Timeout + interruption handling
- Unit tests (JUnit 5)
- Demo main program with real-time status output

## Requirements
- Java 17+
- Maven 3.8+

## Build & Test
```bash

.\mvnw.cmd clean test
```

## Run Demo
```bash

.\mvnw.cmd -DskipTests package
```

## Assumptions / Notes
- One producer and one consumer (easy to extend to multiple).
- Queue supports `close()`:
  - `dequeue(timeout)` returns `null` when the queue is closed AND empty.
  - This enables graceful consumer termination without poison-pill items.
- `enqueue(timeout)` fails with TimeoutException if it cannot enqueue within timeout.
- `stopTransfer()` interrupts threads and closes the queue.

## Sample Output (example)
[status] size=0/10 closed=false
Transfer complete. Produced=30 Consumed=30 DestinationSize=30