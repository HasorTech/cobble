/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.reflect.resolvable;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResolvableTypeTest {
    @Test
    void destinationAcceptsItsSubtypesForClassAndTypeArguments() {
        for (var destination : List.of(ResolvableType.forClass(Number.class), ResolvableType.forRawClass(Number.class))) {
            assertTrue(destination.isAssignableFrom(Integer.class));
            assertTrue(destination.isAssignableFrom(ResolvableType.forClass(Integer.class)));
            assertFalse(destination.isAssignableFrom(Object.class));
            assertFalse(destination.isAssignableFrom(ResolvableType.forClass(Object.class)));
        }
    }

    @Test
    void genericArgumentsRemainInvariantAcrossImplementations() {
        var source = ResolvableType.forClassWithGenerics(ArrayList.class, Integer.class);
        assertTrue(ResolvableType.forClassWithGenerics(List.class, Integer.class).isAssignableFrom(source));
        assertFalse(ResolvableType.forClassWithGenerics(List.class, Number.class).isAssignableFrom(source));
        assertTrue(ResolvableType.forRawClass(List.class).isAssignableFrom(source));
    }

    @Test
    void primitiveConversionsApplyToScalarsOnly() {
        assertTrue(ResolvableType.forClass(long.class).isAssignableFrom(int.class));
        assertTrue(ResolvableType.forClass(int.class).isAssignableFrom(Integer.class));
        assertFalse(ResolvableType.forClass(int.class).isAssignableFrom(long.class));
        assertFalse(ResolvableType.forClass(long[].class).isAssignableFrom(int[].class));
        assertFalse(ResolvableType.forClass(int[].class).isAssignableFrom(Integer[].class));
        assertTrue(ResolvableType.forClass(Number[].class).isAssignableFrom(Integer[].class));
    }
}
