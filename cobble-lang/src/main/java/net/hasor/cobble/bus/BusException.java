/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
/** 首个监听器异常作为 cause，其余异常通过 getSuppressed() 获取。 */
public class BusException extends RuntimeException {
    public BusException(String topic, Throwable cause) {
        super("Failed to deliver event on topic " + topic, cause);
    }
}
