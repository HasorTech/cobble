/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.hasor.cobble.function.Property;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BeanPropertyTest {
    static class Parent {
        public String inherited;
    }

    static class Item extends Parent {
        @Deprecated
        private          String  name;
        protected        int     count;
        public           boolean active;
        public final     int     id = 1;
        public transient int     ignored;
        public static    int     version;

        public String getName() {
            return name;
        }

        public void setName(String value) {
            this.name = value.trim();
        }

        public void setName(int value) {
            throw new AssertionError("Wrong setter overload");
        }

        public Boolean isEnabled() {
            return true;
        }

        public String getURL() {
            return "url";
        }

        public void setOnly(String value) {
        }

        public static String getStatic() {
            return "static";
        }

        public void getVoid() {
        }

        public String getArg(int i) {
            return "arg";
        }

        public String isText() {
            return "text";
        }
    }

    record Point(int x, int y) {
    }

    @Test
    void gettersAndMatchingSettersKeepTheirBackingField() throws Exception {
        Map<String, Property> properties = BeanUtils.getDeclaredReadableProperties(Item.class, false);
        assertEquals(Set.of("name", "count", "active", "id", "enabled", "uRL"), properties.keySet());
        Property name = properties.get("name");
        assertEquals(Item.class.getDeclaredField("name"), name.getField());
        assertEquals(Item.class.getDeclaredMethod("getName"), name.getReaderHandler());
        assertEquals(Item.class.getDeclaredMethod("setName", String.class), name.getWriterHandler());
        assertFalse(name.isReadOnly());
        Item item = new Item();
        name.set(item, " abc ");
        assertEquals("abc", name.get(item));
        assertEquals(1, BeanUtils.getPropertyAnnotation(name).length);
        assertEquals(1, BeanUtils.getPropertyAnnotation(Item.class, "name").length);
        assertTrue(properties.get("enabled").isReadOnly());
        assertNull(properties.get("enabled").getWriterHandler());
    }

    @Test
    void visibleFieldsAndFinalFields() {
        Map<String, Property> properties = BeanUtils.getDeclaredReadableProperties(Item.class, true);
        assertEquals(Set.of("count", "active", "id"), properties.keySet());
        Property count = properties.get("count");
        assertInstanceOf(Field.class, count.getReaderHandler());
        assertSame(count.getField(), count.getWriterHandler());
        Item item = new Item();
        count.set(item, 3);
        assertEquals(3, count.get(item));
        assertTrue(properties.get("id").isReadOnly());
        assertNull(properties.get("id").getWriterHandler());
    }

    @Test
    void recordComponentsRemainReadableInBothModes() throws Exception {
        for (boolean fieldsOnly : new boolean[] { false, true }) {
            Map<String, Property> properties = BeanUtils.getDeclaredReadableProperties(Point.class, fieldsOnly);
            assertEquals(List.of("x", "y"), List.copyOf(properties.keySet()));
            Property x = properties.get("x");
            assertEquals(Point.class.getDeclaredMethod("x"), x.getReaderHandler());
            assertEquals(Point.class.getDeclaredField("x"), x.getField());
            assertEquals(7, x.get(new Point(7, 9)));
            assertNull(x.getWriterHandler());
            assertTrue(x.isReadOnly());
        }
    }

    @Test
    void originalFactoriesExposeHandlersAndMapKeysNeedNoReflection() throws Exception {
        Property only = BeanUtils.getPropertyFunc(Item.class, "only");
        assertNull(only.getReaderHandler());
        assertEquals(Item.class.getDeclaredMethod("setOnly", String.class), only.getWriterHandler());
        Property field = BeanUtils.getFieldFunc(Item.class, "active");
        assertSame(field.getField(), field.getReaderHandler());
        assertSame(field.getField(), field.getWriterHandler());
        Property key = BeanUtils.createMapPropertyFunc("name");
        Map<String, String> map = new HashMap<>();
        assertNull(key.getReaderHandler());
        assertNull(key.getWriterHandler());
        assertNull(BeanUtils.getPropertyType(key));
        assertFalse(key.isReadOnly());
        key.set(map, "abc");
        assertEquals("abc", key.get(map));
    }
}
