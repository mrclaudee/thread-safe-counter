import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ThreadSafeCounterTest {

    @Test
    public void testCounterWhitMultipleThreads() throws InterruptedException {

        ThreadSafeCounter threadSafeCounter = new ThreadSafeCounter();
        ExecutorService executorService = Executors.newFixedThreadPool(10);

        for (int i = 0; i < 1000; i++) {
            executorService.submit(threadSafeCounter::increment);
        }

        executorService.close();
        executorService.awaitTermination(1, TimeUnit.SECONDS);

        Assertions.assertEquals(1000, threadSafeCounter.getCounter(), "Counter value is incorrect");

    }

}
