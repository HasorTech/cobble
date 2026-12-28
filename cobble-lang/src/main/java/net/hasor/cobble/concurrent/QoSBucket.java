/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.concurrent;
import java.util.concurrent.TimeUnit;

/**
 * 描述：线程安全的令牌桶限流器，时间窗刷新误差为毫秒级。 定义有效的限流器需要满足：
 * <ol>
 * <li>速率rate > 0，单位为次数/秒
 * <li>时间窗timeWindow >= 1，单位为毫秒
 * <li>峰值peak >= rate * timeWindow / 1000.0
 * </ol>
 */
public class QoSBucket {
    private static final int  DEFAULT_RATE   = 50;
    private static final int  DEFAULT_PEAK   = 100;
    private static final int  DEFAULT_WINDOW = 10;
    private static final long TOKEN          = 1000L; // 千分之一令牌为单位，每毫秒补充 rate 份。
    private final        int  rate;
    private final        int  peak;
    private final        int  timeWindow;
    private              long tokens;
    private              long lastRefreshTime;

    public QoSBucket(int rate) {
        this(rate, DEFAULT_PEAK, DEFAULT_WINDOW);
    }

    public QoSBucket() {
        this(DEFAULT_RATE, DEFAULT_PEAK, DEFAULT_WINDOW);
    }

    public QoSBucket(int rate, int peak, int timeWindow) {
        this.rate = rate;
        this.peak = peak;
        this.timeWindow = timeWindow;
        this.tokens = Math.max(TOKEN, (long) rate * timeWindow);
        this.lastRefreshTime = System.nanoTime();
    }

    public int getRate() {
        return rate;
    }

    public int getPeak() {
        return peak;
    }

    public int getTimeWindow() {
        return timeWindow;
    }

    /** 尝试获取一个令牌。 */
    public boolean check() {
        return this.tryAcquire() == 0;
    }

    /**
     * 尝试获取一个令牌，不等待、不预订。补充和扣减在同一次检查中完成。
     * @return 成功返回 0，否则返回下次可能取得令牌前至少需要等待的毫秒数。
     */
    public synchronized long tryAcquire() {
        if (this.rate <= 0 || this.peak <= 0 || this.timeWindow <= 0) {
            throw new IllegalStateException("Invalid rate, peak or time window");
        }

        long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - this.lastRefreshTime);
        // 同时满足刷新窗口和一个完整令牌的要求，提前检查不会推迟下次刷新。
        long missing = TOKEN - this.tokens % TOKEN;
        long interval = Math.max(this.timeWindow, (missing + this.rate - 1) / this.rate);
        if (elapsed >= interval) {
            long capacity = this.peak * TOKEN;
            // 长时间空闲时先判断是否已满，避免 elapsed * rate 溢出。
            this.tokens = elapsed > capacity / this.rate ? capacity : Math.min(capacity, this.tokens + elapsed * this.rate);
            this.lastRefreshTime += TimeUnit.MILLISECONDS.toNanos(elapsed);
        }

        if (this.tokens < TOKEN) {
            return interval - elapsed;
        }
        this.tokens -= TOKEN;
        return 0;
    }

    @Override
    public synchronized String toString() {
        return "QoSBucket [tokens=" + tokens / TOKEN + ", rate=" + rate + ", peak=" + peak + ", timeWindow=" + timeWindow + "]";
    }

    /**
     * 限流器有效性验证。限流器的配置必须满足以下条件：
     * <ol>
     * <li>速率rate、峰值peak配置为大于0
     * <li>时间窗timeWindow不小于1
     * <li>峰值不小于速率与时间窗的乘积
     * </ol>
     * @return true/false
     */
    public boolean validate() {
        if (rate <= 0 || peak <= 0 || timeWindow < 1) {
            return false;
        }
        return this.peak * TOKEN >= (long) this.rate * this.timeWindow;
    }
}
