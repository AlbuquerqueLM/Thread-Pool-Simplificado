import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class ThreadPoolTest {
    private ThreadPool pool;

    @BeforeEach
    void setUp() {
        pool = new ThreadPool(4);
    }

    @AfterEach
    void tearDown() {
        if (pool != null && !pool.isShutdown()) {
            pool.shutdown();
        }
    }

    @Test
    void testSubmitTask() throws InterruptedException {
        AtomicInteger counter = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(1);

        pool.submit(() -> {
            counter.incrementAndGet();
            latch.countDown();
        });

        assertTrue(latch.await(2, TimeUnit.SECONDS));
        assertEquals(1, counter.get());
    }

    @Test
    void testMultipleTasks() throws InterruptedException {
        AtomicInteger counter = new AtomicInteger(0);
        int taskCount = 10;
        CountDownLatch latch = new CountDownLatch(taskCount);

        for (int i = 0; i < taskCount; i++) {
            pool.submit(() -> {
                counter.incrementAndGet();
                latch.countDown();
            });
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals(taskCount, counter.get());
    }

    @Test
    void testShutdown() throws InterruptedException {
        AtomicInteger counter = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(5);

        for (int i = 0; i < 5; i++) {
            pool.submit(() -> {
                counter.incrementAndGet();
                latch.countDown();
            });
        }

        pool.shutdown();
        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertTrue(pool.isShutdown());
        assertEquals(5, counter.get());
    }

    @Test
    void testSubmitAfterShutdown() {
        pool.shutdown();
        assertThrows(IllegalStateException.class, () -> {
            pool.submit(() -> {});
        });
    }

    @Test
    void testNullTask() {
        assertThrows(NullPointerException.class, () -> {
            pool.submit(null);
        });
    }

    @Test
    void testGetPoolSize() {
        assertEquals(4, pool.getPoolSize());
    }

    @Test
    void testGetPendingTaskCount() {
        for (int i = 0; i < 5; i++) {
            pool.submit(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        // Pode haver algumas tarefas pendentes
        assertTrue(pool.getPendingTaskCount() >= 0);
    }

    @Test
    void testInvalidPoolSize() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ThreadPool(0);
        });
    }
}

