/* Copyright 2008-2009 the original author or authors. Licensed under the Apache License, Version 2.0. */
package net.hasor.cobble.concurrent;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QoSBucketTest {
    @Test
    void waitingDoesNotReserveOrPostponeTheNextToken() throws Exception {
        // 初始令牌可立即使用，下一枚需要 200 毫秒。
        long start = System.nanoTime();
        var bucket = new QoSBucket(5, 1, 10);
        assertTrue(bucket.check());
        long delay = bucket.tryAcquire();
        assertTrue(delay > 0 && delay <= 200);
        assertFalse(bucket.check());

        // 等待期间的查询不会预支令牌，也不会重新开始计时。
        TimeUnit.MILLISECONDS.sleep(delay);
        assertEquals(0, bucket.tryAcquire());
        assertTrue(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start) >= 200);
        assertFalse(bucket.check());
    }

    @Test
    void windowControlsBurstRefill() throws Exception {
        // 一个窗口有五枚令牌，不能在窗口内按单枚速度提前发放。
        var bucket = new QoSBucket(50, 5, 100);
        for (int i = 0; i < 5; i++) {
            assertEquals(0, bucket.tryAcquire());
        }
        long delay = bucket.tryAcquire();
        assertTrue(delay > 20 && delay <= 100);

        // 空闲超过一个窗口也只能积累到峰值。
        TimeUnit.MILLISECONDS.sleep(delay + 50);
        for (int i = 0; i < 5; i++) {
            assertTrue(bucket.check());
        }
        assertTrue(bucket.tryAcquire() > 0);
    }

    @Test
    void concurrentAcquisitionSharesOneRefill() throws Exception {
        // 同时竞争一个已经积满的桶，刷新时间与令牌数必须一起更新。
        var bucket = new QoSBucket(4, 1, 1);
        assertTrue(bucket.check());
        var start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(16);
        try {
            var results = new ArrayList<Future<Long>>();
            for (int i = 0; i < 16; i++) {
                results.add(executor.submit(() -> {
                    start.await();
                    return bucket.tryAcquire();
                }));
            }
            TimeUnit.MILLISECONDS.sleep(260);
            start.countDown();
            int granted = 0;
            for (var result : results) {
                long wait = result.get(3, TimeUnit.SECONDS);
                assertTrue(wait >= 0 && wait <= 250);
                if (wait == 0) {
                    granted++;
                }
            }
            assertEquals(1, granted);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void largeRatesDoNotOverflowTheInitialWindow() {
        // 大速率乘以窗口毫秒数超出 int 时仍按真实容量校验。
        var bucket = new QoSBucket(Integer.MAX_VALUE, Integer.MAX_VALUE, 1000);
        assertTrue(bucket.validate());
        assertTrue(bucket.check());
        assertTrue(bucket.check());
        assertFalse(new QoSBucket(Integer.MAX_VALUE, 1, 1000).validate());
    }
}
