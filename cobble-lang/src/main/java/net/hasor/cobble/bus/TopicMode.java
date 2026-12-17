/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
/** 同一主题内多条消息的执行关系。 */
public enum TopicMode {
    /** 按入队顺序派发，上一条消息的全部监听器结束后才派发下一条。 */
    SERIAL,
    /** 每条消息独立派发，允许并发。 */
    PARALLEL
}
