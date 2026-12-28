/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InnerJsonUtilsTest {
    @Test
    void preservesPrecisionNullsAndEscapedText() {
        String text = "{\"items\":[12345678901234567890.0100,null,\"中\\n\\\"😀\"]}";
        Object root = InnerJsonUtils.parse(text);
        List<?> items = InnerJsonUtils.list(InnerJsonUtils.map(root).get("items"));
        assertEquals(new BigDecimal("12345678901234567890.0100"), items.get(0));
        assertNull(items.get(1));
        assertEquals("中\n\"😀", items.get(2));
        assertThrows(UnsupportedOperationException.class, items::clear);
        assertEquals(root, InnerJsonUtils.parse(InnerJsonUtils.write(root)));
        assertEquals(root, InnerJsonUtils.freeze(root));
    }

    @Test
    void rejectsMalformedAndUnsupportedValues() {
        for (String input : List.of("{\"k\":1,\"k\":2}", "[1,]", "\"\\q\"", "01", "null true", "1e+")) {
            assertThrows(IllegalArgumentException.class, () -> InnerJsonUtils.parse(input));
        }
        assertThrows(IllegalArgumentException.class, () -> InnerJsonUtils.write(Map.of(1, 2)));
        assertThrows(IllegalArgumentException.class, () -> InnerJsonUtils.write(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> InnerJsonUtils.write(new Object()));
    }
}
