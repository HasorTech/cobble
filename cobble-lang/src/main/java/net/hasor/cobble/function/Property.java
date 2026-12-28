/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.function;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Bean 属性的读写入口。每次调用时传入目标实例，属性本身不持有该实例。 */
public class Property {
    private Field  field;
    private Method readerMethod;
    private Method writerMethod;

    public void setReader(Method readerMethod) {
        this.readerMethod = readerMethod;
    }

    public void setField(Field field) {
        this.field = field;
    }

    public void setWriter(Method writerMethod) {
        this.writerMethod = writerMethod;
    }

    public Field getField() {
        return this.field;
    }

    /** 优先返回读取方法，其次返回字段。没有反射入口时返回 null。 */
    public AccessibleObject getReaderHandler() {
        if (this.readerMethod != null) {
            return this.readerMethod;
        }
        return this.field;
    }

    /** 优先返回写入方法，其次返回非 final 字段。没有反射入口时返回 null。 */
    public AccessibleObject getWriterHandler() {
        if (this.writerMethod != null) {
            return this.writerMethod;
        }
        return this.field != null && !Modifier.isFinal(this.field.getModifiers()) ? this.field : null;
    }

    public boolean isReadOnly() {
        return getWriterHandler() == null;
    }

    public Object get(Object instance) {
        try {
            AccessibleObject reader = getReaderHandler();
            if (reader instanceof Method method) {
                return method.invoke(instance);
            }
            return reader instanceof Field field ? field.get(instance) : null;
        } catch (Exception e) {
            return null;
        }
    }

    public void set(Object instance, Object value) {
        try {
            AccessibleObject writer = getWriterHandler();
            if (writer instanceof Method method) {
                method.invoke(instance, value);
            } else if (writer instanceof Field field) {
                field.set(instance, value);
            }
        } catch (Exception e) {
        }
    }
}
