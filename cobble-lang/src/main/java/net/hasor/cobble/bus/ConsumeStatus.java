/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
/** 有界订阅一次消费尝试的结果。 */
public enum ConsumeStatus {
    /** 确认本条并释放容量。 */
    CONSUMED,
    /** 保留当前消息，直到下游调用 AsyncSubscription.resume()。 */
    PENDING,
    /** 本条未完成，停止此订阅并取消其余积压。 */
    STOP
}
