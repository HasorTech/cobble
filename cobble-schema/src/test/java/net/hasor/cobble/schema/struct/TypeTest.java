/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.struct.types.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TypeTest {
    @Test
    void derivedScalarsDoNotModifySharedPrimitives() {
        BasicType money = new BasicType("Money", BasicType.DECIMAL);
        money.addConstraint(new Constraint("scale", 2));
        assertSame(BasicType.DECIMAL, money.getPrimitive());
        assertNotSame(BasicType.FLOAT, money.getPrimitive());
        assertTrue(BasicType.DECIMAL.getConstraints().isEmpty());
        assertThrows(IllegalStateException.class, () -> BasicType.STRING.setAttribute("x", 1));
    }

    @Test
    void arraysAndUnionsKeepTheirOwnPositions() {
        Structure element = new Structure("Row");
        Property id = element.addProperty("id", BasicType.INTEGER);
        Schema schema = new Schema("sample");
        ArrayType grid = new ArrayType(new ArrayType("LIST", new StructureType(element)));
        schema.setRootType(new UnionType(grid, BasicType.NULL));
        assertEquals(2, grid.getDimensions());
        assertSame(id, schema.getProperty("<0>[][].id"));
        assertThrows(IllegalArgumentException.class, UnionType::new);
        assertThrows(IllegalArgumentException.class, IntersectionType::new);
        assertThrows(NullPointerException.class, () -> new ArrayType(null));
    }

    @Test
    void enumerationKeepsNamesValuesAndMetadata() {
        EnumType state = new EnumType(BasicType.INTEGER);
        EnumElement locked = new EnumElement("LOCKED", 2);
        locked.setAttribute("color", "red");
        state.addElement(locked);
        assertSame(locked, state.getElement("LOCKED"));
        assertEquals(2, state.getElement("LOCKED").getValue());
        assertThrows(IllegalArgumentException.class, () -> state.addElement(new EnumElement("LOCKED", 3)));
        Schema catalog = new Schema("status");
        catalog.addType("State", state);
        catalog.freeze();
        assertThrows(IllegalStateException.class, () -> locked.setDescription("new"));
    }

    @Test
    void attributesAndRulesOwnDefensiveSnapshots() {
        List<String> payload = new ArrayList<>(List.of("a"));
        Constraint rule = new Constraint("allowed", payload);
        rule.setAttribute("source", Map.of("values", payload));
        rule.setAttribute("nullable", null);
        payload.add("b");
        assertEquals(List.of("a"), rule.getValue());
        assertEquals(Map.of("values", List.of("a")), rule.getAttribute("source"));
        assertTrue(rule.hasAttribute("nullable"));
        Constraint copy = new Constraint("other", true);
        copy.mergeAttributes(rule);
        assertTrue(copy.removeAttribute("nullable"));
        assertFalse(copy.removeAttribute("nullable"));
        assertEquals(rule.getAttribute("source"), copy.getAttribute("source"));
        assertTrue(rule.hasAttribute("nullable"));
        assertThrows(UnsupportedOperationException.class, () -> ((List<?>) rule.getValue()).clear());
        List<Object> cycle = new ArrayList<>();
        cycle.add(cycle);
        assertThrows(IllegalArgumentException.class, () -> rule.setAttribute("cycle", cycle));
    }

    @Test
    void attributeViewIsReadOnlyAndMergeKeepsOwnersIndependent() {
        Structure source = new Structure("Source");
        Map<String, Object> view = source.getAttributes();
        source.setAttribute("name", "original");
        source.setAttribute("nullable", null);
        assertTrue(view.containsKey("nullable"));
        assertThrows(UnsupportedOperationException.class, () -> view.put("name", "changed"));
        assertThrows(UnsupportedOperationException.class, () -> view.entrySet().iterator().next().setValue("changed"));

        Structure target = new Structure("Target");
        target.setAttribute("name", "old");
        target.mergeAttributes(source);
        source.setAttribute("name", "updated");
        source.removeAttribute("nullable");
        assertEquals("original", target.getAttribute("name"));
        assertTrue(target.hasAttribute("nullable"));
        assertEquals("updated", view.get("name"));
        assertFalse(view.containsKey("nullable"));

        Schema schema = new Schema("catalog");
        schema.addStructure(target);
        schema.freeze();
        assertThrows(IllegalStateException.class, () -> target.mergeAttributes(source));
        assertThrows(IllegalStateException.class, () -> target.removeAttribute("nullable"));
        assertThrows(IllegalStateException.class, () -> target.setAttribute("name", "changed"));
        assertTrue(target.hasAttribute("nullable"));
    }
}
