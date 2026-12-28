/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExtensibilityTest {
    static class DbColumn extends Property {
        DbColumn(String name, Type type) {
            super(name, type);
        }
    }

    static class UniqueKey extends Constraint {
        UniqueKey(String name, String column) {
            super("unique", name, List.of(column));
        }
    }

    @Test
    void externalDeclarationsRetainIdentityAndFreezeWithTheirOwner() {
        Structure table = new Structure("User");
        DbColumn column = new DbColumn("email", BasicType.STRING);
        UniqueKey key = new UniqueKey("uk_email", "email");
        table.addProperty(column);
        table.addConstraint(key);
        Schema schema = new Schema("shop");
        schema.setRootType(table);
        schema.freeze();
        assertSame(column, schema.find(DbColumn.class, p -> true).get(0).getTarget());
        assertSame(key, schema.findConstraint("unique").get(0).getTarget());
        assertThrows(IllegalStateException.class, () -> column.setRequired(true));
        assertThrows(IllegalStateException.class, () -> key.setAttribute("index", "BTree"));
        assertThrows(UnsupportedOperationException.class, () -> key.getAttributes().put("index", "BTree"));
    }

    @Test
    void reusableTraversalHasIndependentStatePerCall() {
        Structure user = new Structure("User");
        Property age = user.addProperty("age", BasicType.INTEGER);
        age.addConstraint(new Constraint("minimum", 18));
        age.addConstraint(new Constraint("maximum", 90));
        Schema schema = new Schema("shop");
        schema.setRootType(user);
        TreeTraverser traversal = TreeTraverser.of(schema.freeze());
        IntStream.range(0, 500).parallel().forEach(value -> assertEquals(value >= 18 && value <= 90, traversal.visit(Map.of("age", value), ValidateProcessor.validate()).isValid()));
    }
}
