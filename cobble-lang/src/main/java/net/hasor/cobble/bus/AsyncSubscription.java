/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
/** 有界异步订阅。关闭时取消尚未完成的排队交付，已在执行的回调可以返回。 */
public interface AsyncSubscription extends Subscription {
    /** 下游恢复可写。消费期间到达的通知能唤醒本次返回 PENDING 的消息。 */
    void resume();

    /** 是否正在等待下游恢复。 */
    boolean isPending();

    /** 占用容量的消息数，包括当前回调、等待恢复和串行主题尚未派发的消息。 */
    int size();
}
