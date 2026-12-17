/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
import java.util.concurrent.Executor;
import net.hasor.cobble.concurrent.future.Future;

/** 类型化事件主题。 */
public interface Topic<T> {
    String getName();

    Class<T> getType();

    TopicMode getMode();

    /** 在派发线程直接调用。串行排队后可能由上一条消息的完成线程派发。 */
    Subscription subscribe(BusListener<? super T> listener);

    /** 由订阅者提供并管理执行器，执行器必须执行任务或显式抛出拒绝异常。 */
    Subscription subscribe(Executor executor, BusListener<? super T> listener);

    /**
     * 每订阅一条有界 FIFO，容量包括执行中和等待恢复的消息。执行器由调用者管理，
     * 必须异步接管并执行任务或显式抛出拒绝异常，禁止内联执行或静默丢弃。
     */
    AsyncSubscription subscribeAsync(Executor executor, int capacity, AsyncBusListener<? super T> listener);

    /**
     * 注册一次可写通知。可写时在锁外立即执行，否则等容量释放。每主题只保留一个等待者，
     * 若已有等待者则返回 false。通知只表示可以尝试，不预留容量，回调应只唤醒发布者。
     */
    boolean onWritable(Runnable notification);

    /** 仅接收下一条被接受的消息。 */
    Subscription subscribeOnce(BusListener<? super T> listener);

    Subscription subscribeOnce(Executor executor, BusListener<? super T> listener);

    /**
     * 发布时确定订阅快照。全部回调结束后通知结果，任一回调失败或被拒绝则发布失败。
     * 主题或任意有界订阅满时整次发布被拒，Future 的直接失败原因为 RejectedExecutionException。
     * 已准入后的执行器拒绝和消费错误包装为 BusException，不能重发整条广播。取消 Future 不撤回消息。
     * 串行回调内不要等待同一主题的后续消息。
     */
    Future<Void> publish(T message);

    int listenerCount();

    void clearListener();
}
