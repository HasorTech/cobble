/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.List;
import net.hasor.cobble.schema.struct.search.FindResult;
import net.hasor.cobble.schema.struct.search.SchemaPath;
import net.hasor.cobble.schema.struct.types.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SchemaTest {
    @Test
    void catalogAndRootHaveIndependentScopes() {
        Schema schema = new Schema("sample");
        Structure unused = new Structure("Unused");
        unused.addProperty("other", BasicType.STRING);
        schema.addStructure(unused);
        schema.addStructure(unused);
        assertThrows(IllegalArgumentException.class, () -> schema.addStructure(new Structure("Unused")));
        schema.addType("Code", BasicType.INTEGER);
        assertSame(BasicType.INTEGER, schema.findType("Code"));
        assertSame(unused, schema.findStructure("Unused"));
        assertNull(schema.getRootType());
        assertTrue(schema.findProperty("other").isEmpty());
        assertEquals(1, unused.findProperty("other").size());
        schema.freeze();
        assertThrows(IllegalStateException.class, () -> unused.addProperty("x", BasicType.STRING));
        assertThrows(UnsupportedOperationException.class, () -> schema.getTypes().clear());
    }

    @Test
    void sharedObjectsHaveAnOccurrenceAtEachPosition() {
        Schema schema = new Schema("shop");
        Structure user = new Structure("User");
        Structure address = new Structure("Address");
        Property city = address.addProperty("city", BasicType.STRING);
        schema.setRootType(user);
        user.addProperty("home", address);
        user.addProperty("work", address);
        user.addProperty("history", new ArrayType(new StructureType(address)));
        user.addProperty("byCode", new MapType(BasicType.STRING, new StructureType(address)));
        assertEquals(List.of("home.city", "work.city", "history[].city", "byCode{}.city"), schema.findPaths(city).stream().map(SchemaPath::toString).toList());
        for (FindResult<Property> match : schema.findProperty("city")) {
            assertSame(city, match.getTarget());
            assertSame(city, schema.getProperty(match.getPath()));
            assertSame(city, schema.getProperty(match.getPath().toString()));
        }
    }

    @Test
    void mutualRecursionTerminatesAndExplicitPathsCanRevisit() {
        Schema schema = new Schema("cycle");
        Structure parent = new Structure("Parent");
        Structure child = new Structure("Child");
        schema.setRootType(parent);
        parent.addProperty("child", child);
        Property key = child.addProperty("id", BasicType.INTEGER);
        child.addProperty("parent", parent);
        schema.freeze();
        assertEquals(1, schema.findProperty("id").size());
        assertEquals(3, schema.findProperty("id", 6).size());
        assertSame(key, schema.getProperty("child.parent.child.id"));
        assertNull(schema.getProperty("child.id.bogus"));
        assertThrows(IllegalArgumentException.class, () -> schema.findProperty("id", -1));
    }

    @Test
    void globalFunctionsDoNotRequireARoot() {
        Schema catalog = new Schema("db");
        FunctionType proc = new FunctionType(BasicType.VOID);
        proc.addParameter(new Parameter("id", BasicType.INTEGER));
        proc.addParameter(new Parameter("name", BasicType.STRING, ParameterMode.OUT));
        proc.addParameter(new Parameter("balance", BasicType.DECIMAL, ParameterMode.INOUT));
        catalog.addFunction(new Function("read", proc));
        catalog.addFunction(new Function("read", new FunctionType(BasicType.NULL)));
        catalog.freeze();
        assertEquals(2, catalog.getFunctions("read").size());
        assertSame(BasicType.NULL, catalog.getFunctions().get(1).getType().getReturnType());
        assertEquals(2, proc.getParameters().get(2).getIndex());
        assertEquals("@global[0].@arg[1]", catalog.findPaths(proc.getParameters().get(1)).get(0).toString());
        assertThrows(IllegalStateException.class, () -> proc.setVariableArguments(true));
    }

    @Test
    void failingValidationLeavesModelEditable() {
        Schema schema = new Schema("catalog");
        FunctionType proc = new FunctionType(BasicType.VOID);
        proc.setVariableArguments(true);
        schema.addFunction(new Function("run", proc));
        assertThrows(IllegalStateException.class, schema::freeze);
        proc.addParameter(new Parameter("args", BasicType.STRING));
        assertSame(schema, schema.freeze());
        Schema invalid = new Schema("invalid");
        invalid.setRootType(new ArrayType(BasicType.VOID));
        assertThrows(IllegalStateException.class, invalid::freeze);
    }

    @Test
    void indexesAreIndependentAndFreezeChecksUnreferencedDefinitionsBeforeSealing() {
        Schema schema = new Schema("catalog");
        Structure row = new Structure("Row");
        schema.addStructure(row);
        BasicType code = new BasicType("Code", BasicType.STRING);
        schema.addType("Row", code);
        assertSame(row, schema.findStructure("Row"));
        assertSame(code, schema.findType("Row"));
        assertThrows(IllegalArgumentException.class, () -> schema.addType("Row", BasicType.STRING));

        FunctionType routine = new FunctionType(BasicType.VOID);
        routine.setVariableArguments(true);
        schema.addType("Routine", routine);
        assertThrows(IllegalStateException.class, schema::freeze);
        row.addProperty("id", code);
        code.setAttribute("db:column", "row_id");
        routine.addParameter(new Parameter("ids", code));
        schema.freeze();
        assertTrue(row.isFrozen());
        assertTrue(code.isFrozen());
        assertTrue(routine.getParameters().get(0).isFrozen());
    }
}
