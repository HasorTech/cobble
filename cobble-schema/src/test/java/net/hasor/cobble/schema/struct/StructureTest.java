/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.List;
import net.hasor.cobble.schema.struct.search.SchemaPath;
import net.hasor.cobble.schema.struct.types.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StructureTest {
    @Test
    void membersHaveOneOwnerTypesCanBeShared() {
        Structure user = new Structure("User");
        Property name = user.addProperty("name", BasicType.STRING);
        name.setRequired(true);
        name.setAttribute("column", "user_name");
        Property alias = user.addProperty("alias", name.getType());
        assertSame(user, name.getDeclaringStructure());
        assertFalse(alias.isRequired());
        assertNull(alias.getAttribute("column"));
        assertNull(alias.getType().getAttribute("column"));
        assertThrows(IllegalArgumentException.class, () -> user.addProperty("name", BasicType.INTEGER));
        assertThrows(IllegalArgumentException.class, () -> new Structure("Other").addProperty(name));
    }

    @Test
    void pathsEscapeLiteralMemberNames() {
        Schema schema = new Schema("sample");
        Structure data = new Structure(null);
        schema.setRootType(data);
        for (String name : List.of("a.b", "[]", "{}", "@fn[0]", "", "x\"\\y", "编号")) {
            Property field = data.addProperty(name, BasicType.STRING);
            SchemaPath path = schema.findPaths(field).get(0);
            assertSame(field, data.getProperty(name));
            assertEquals(path, new SchemaPath(path.toString()));
            assertSame(field, schema.getProperty(path.toString()));
            assertEquals(path.getRoot(), path.getParent());
        }
        assertThrows(IllegalArgumentException.class, () -> new SchemaPath("user..id"));
        assertThrows(IllegalArgumentException.class, () -> new SchemaPath("items[2]"));
    }

    @Test
    void explicitNullDefaultIsIndependentOfPresence() {
        Property state = new Property("state", new UnionType(BasicType.NULL, BasicType.INTEGER));
        assertFalse(state.hasDefaultValue());
        state.setDefaultValue(null);
        assertTrue(state.hasDefaultValue());
        assertNull(state.getDefaultValue());
        assertFalse(state.isRequired());
        state.clearDefaultValue();
        assertFalse(state.hasDefaultValue());
    }

    @Test
    void methodAndFunctionValuedPropertyAreDifferentMembers() {
        Structure tools = new Structure("Tools");
        FunctionType signature = new FunctionType(new ArrayType(BasicType.STRING));
        signature.addParameter(new Parameter("s", BasicType.STRING));
        Function split = new Function("split", signature);
        tools.addFunction(split);
        Property onSplit = tools.addProperty("onSplit", signature);
        assertSame(signature, onSplit.getType());
        assertEquals(List.of(split, onSplit), tools.getMembers());
        assertEquals(List.of(split), tools.getFunctions("split"));
        assertEquals(2, tools.findPaths(signature).size());
        assertEquals("@fn[0].@arg[0]", tools.findPaths(signature.getParameters().get(0)).get(0).toString());
    }

    @Test
    void sameKindCanBeDeclaredMoreThanOnce() {
        Structure table = new Structure("User");
        Constraint first = new Constraint("unique", "uk_email", List.of("email"));
        Constraint second = new Constraint("unique", "uk_phone", List.of("phone"));
        table.addConstraint(first);
        table.addConstraint(second);
        table.addProperty("id", BasicType.INTEGER).addConstraint(new Constraint("readOnly", true));
        assertEquals(List.of(first, second), table.getConstraints("unique"));
        assertEquals(2, table.findConstraint("unique").size());
        assertEquals(1, table.findConstraint("readOnly").size());
    }
}
