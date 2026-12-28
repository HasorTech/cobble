/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import net.hasor.cobble.concurrent.QoSBucket;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author 赵永春 (zyc@hasor.net)
 * @version : 2015年4月5日
 */
@Timeout(12)
public class QosTest {
    private void runSpeedTest(Supplier<QoSBucket> factory) throws InterruptedException {
        long start = System.nanoTime();
        QoSBucket bucket = factory.get();
        // 先积累一秒额度，再连续消费。按桶给出的时间等待，避免忙轮询。
        TimeUnit.SECONDS.sleep(1);
        for (int count = 0; count < 300; count++) {
            long wait;
            while ((wait = bucket.tryAcquire()) > 0) {
                TimeUnit.MILLISECONDS.sleep(wait);
            }
        }

        // 初始一枚令牌，剩余 299 枚按每秒 50 枚发放。
        long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        assertTrue(elapsed >= 5980 && elapsed < 7500, "elapsed millis = " + elapsed);
    }

    @Test
    public void explicitWindowLimitsSustainedRate() throws InterruptedException {
        this.runSpeedTest(() -> new QoSBucket(50, 1000, 10));
    }

    @Test
    public void defaultWindowLimitsSustainedRate() throws InterruptedException {
        this.runSpeedTest(() -> new QoSBucket(50));
    }
}
