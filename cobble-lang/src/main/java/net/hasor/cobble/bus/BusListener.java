/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
import java.util.EventListener;

/** 回调返回或抛出异常表示本次处理结束。 */
@FunctionalInterface
public interface BusListener<T> extends EventListener {
    void onEvent(T message) throws Throwable;
}
