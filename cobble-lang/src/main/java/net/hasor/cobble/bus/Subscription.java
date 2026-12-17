/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
/** 一次独立注册。普通订阅取消不影响已经发布的消息。有界异步订阅的关闭规则见 AsyncSubscription。 */
public interface Subscription extends AutoCloseable {
    Topic<?> getTopic();

    boolean isActive();

    /** 仅首次成功移除时返回 true。 */
    boolean unsubscribe();

    @Override
    default void close() {
        unsubscribe();
    }
}
