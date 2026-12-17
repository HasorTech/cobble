/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
/** 按名称管理当前总线的主题。 */
public interface BusContext {
    /** 获取已有主题，首次创建时默认为 PARALLEL。 */
    <T> Topic<T> topic(String name, Class<T> type);

    /** 显式声明模式。同名主题的类型和模式必须一致。 */
    <T> Topic<T> topic(String name, Class<T> type, TopicMode mode);

    /** 声明有界串行主题，容量仅计算排队中的消息，不含正在派发的消息。 */
    <T> Topic<T> serialTopic(String name, Class<T> type, int queueCapacity);

    boolean containsTopic(String name);

    /** 清除订阅，保留主题和普通订阅的发布快照，取消有界订阅尚未执行的交付。 */
    void clearAllListener();
}
