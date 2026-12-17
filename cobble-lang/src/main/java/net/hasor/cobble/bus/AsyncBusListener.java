/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
import java.util.EventListener;

/** 同一订阅一次只调用一个回调。暂时不能接收时返回 PENDING，不要等待下游。 */
@FunctionalInterface
public interface AsyncBusListener<T> extends EventListener {
    ConsumeStatus onEvent(T message) throws Throwable;
}