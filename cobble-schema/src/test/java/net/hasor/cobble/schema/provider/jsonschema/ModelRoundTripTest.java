/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.openapi.OpenApiProvider;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.*;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ModelRoundTripTest {
    @Test
    void ownersAndReferencesRemainIndependent() {
        Schema schema = new Schema("shop");
        Structure user = new Structure("User");
        Structure address = new Structure("Address");
        address.addProperty("city", BasicType.STRING).setRequired(true);
        schema.addStructure(user);
        schema.addStructure(address);
        schema.setRootType(user);
        Property home = user.addProperty("home", address);
        home.getType().setAttribute("key", "use");
        home.addConstraint(new Constraint("readOnly", true));
        user.addProperty("work", address);
        Constraint unique = new Constraint("unique", "uk_home", List.of("home"));
        unique.setAttribute("key", "index");
        user.addConstraint(unique);
        user.addConstraint(new Constraint("unique", "uk_work", List.of("work")));
        schema.setAttribute("key", "document");
        schema.getRootType().setAttribute("key", "type");
        user.setAttribute("key", "structure");
        home.setAttribute("key", "property");
        Schema copy = JsonSchemaProvider.read(JsonSchemaProvider.write(schema.freeze()));
        assertEquals("document", copy.getAttribute("key"));
        assertEquals("type", copy.getRootType().getAttribute("key"));
        assertEquals("structure", copy.findStructure("User").getAttribute("key"));
        assertEquals("property", copy.getProperty("home").getAttribute("key"));
        assertEquals("use", copy.getProperty("home").getType().getAttribute("key"));
        assertNull(copy.getProperty("work").getType().getAttribute("key"));
        assertEquals(1, copy.findConstraint("readOnly").size());
        assertEquals(2, copy.findConstraint("unique").size());
        assertEquals("index", copy.findConstraint("unique").get(0).getTarget().getAttribute("key"));
        assertEquals("uk_work", copy.findConstraint("unique").get(1).getTarget().getName());
        assertSame(copy.getProperty("home.city"), copy.getProperty("work.city"));
        assertSame(copy.findStructure("Address").getProperty("city"), copy.getProperty("home.city"));
        assertFalse(TreeTraverser.of(copy).visit(Map.of("home", Map.of()), ValidateProcessor.validate()).isValid());
    }

    @Test
    void typedCatalogCanExistWithoutData() {
        Schema catalog = new Schema("types");
        catalog.addType("Money", new BasicType("money", BasicType.DECIMAL));
        catalog.addType("Ratio", BasicType.FLOAT);
        Schema copy = JsonSchemaProvider.read(JsonSchemaProvider.write(catalog));
        assertNull(copy.getRootType());
        assertSame(BasicType.DECIMAL, ((BasicType) copy.findType("Money")).getPrimitive());
        assertSame(BasicType.FLOAT, ((BasicType) copy.findType("Ratio")).getPrimitive());
    }

    @Test
    void explicitNullAndEnumsKeepTheirMeaning() {
        Schema schema = new Schema("sample");
        EnumType colors = new EnumType(BasicType.INTEGER);
        EnumElement red = new EnumElement("RED", 1);
        red.setAttribute("hex", "ff0000");
        colors.addElement(red);
        Structure item = new Structure("Item");
        item.addProperty("color", new UnionType(colors, BasicType.NULL)).setDefaultValue(null);
        schema.setRootType(item);
        Schema result = JsonSchemaProvider.read(JsonSchemaProvider.write(schema));
        assertTrue(result.getProperty("color").hasDefaultValue());
        assertNull(result.getProperty("color").getDefaultValue());
        EnumType restored = (EnumType) ((UnionType) result.getProperty("color").getType()).getAlternatives().get(0);
        assertEquals("ff0000", restored.getElement("RED").getAttribute("hex"));
        assertFalse(TreeTraverser.of(result).visit(Map.of("color", 2), ValidateProcessor.validate()).isValid());
    }

    @Test
    void detachedComponentsResolveSiblingDefinitions() {
        Schema schema = JsonSchemaProvider.read("""
                {"$defs":{"Address":{"type":"object","properties":{"city":{"type":"string"}}},
                  "User":{"type":"object","properties":{"home":{"$ref":"#/$defs/Address"}}}}}
                """);
        var api = OpenApiProvider.toOpenApi("Users", "1", schema.getTypes());
        Type user = OpenApiProvider.fromOpenApi(api, "User");
        assertTrue(TreeTraverser.of(user).visit(Map.of("home", Map.of("city", "x")), ValidateProcessor.validate()).isValid());
        assertFalse(TreeTraverser.of(user).visit(Map.of("home", Map.of("city", 3)), ValidateProcessor.validate()).isValid());
    }

    @Test
    void recursiveAnonymousObjectAndPointerEscapes() {
        Schema schema = new Schema("sample");
        Structure node = new Structure(null);
        node.addProperty("next", node);
        node.addProperty("id", BasicType.INTEGER);
        schema.setRootType(node);
        Schema copy = JsonSchemaProvider.read(JsonSchemaProvider.write(schema));
        assertSame(copy.getProperty("id"), copy.getProperty("next.next.id"));
        assertFalse(TreeTraverser.of(copy).visit(Map.of("next", Map.of("id", "bad")), ValidateProcessor.validate()).isValid());
    }

    @Test
    void unsupportedFunctionReportsItsPosition() {
        Structure row = new Structure("Row");
        row.addProperty("fn", new FunctionType(BasicType.VOID));
        var error = assertThrows(IllegalArgumentException.class, () -> JsonSchemaProvider.write(new StructureType(row)));
        assertTrue(error.getMessage().contains("#/properties/fn"));
    }

    @Test
    void extractingATypeDoesNotCopyFieldAssertionsOrMetadata() {
        Schema schema = new Schema("test");
        Structure row = new Structure("Input");
        schema.setRootType(row);
        Property age = row.addProperty("age", BasicType.INTEGER);
        age.setAttribute("column", "age");
        age.setDefaultValue(22);
        age.addConstraint(new Constraint("minimum", 18));
        Schema copy = JsonSchemaProvider.read(JsonSchemaProvider.write(schema));
        Type type = copy.getProperty("age").getType();
        assertEquals(Map.of("type", "integer"), JsonSchemaProvider.toValue(type));
        assertFalse(TreeTraverser.of(copy).visit(Map.of("age", 15), ValidateProcessor.validate()).isValid());
        assertTrue(TreeTraverser.of(type).visit(15, ValidateProcessor.validate()).isValid());
    }

    @Test
    void detachedDefinitionsCarryOnlyReachableDependencies() {
        Schema schema = JsonSchemaProvider.read("""
                {"$defs":{"A":{"properties":{"b":{"$ref":"#/$defs/B"}}},
                          "B":{"properties":{"c":{"$ref":"#/$defs/C"}}},
                          "C":{"properties":{"b":{"$ref":"#/$defs/B"},"id":{"type":"integer"}}},
                          "Unused":{"type":"boolean"}}}
                """);
        var detached = JsonSchemaProvider.toMap(schema.findType("A"));
        assertEquals(Set.of("B", "C"), ((Map<?, ?>) detached.get("$defs")).keySet());
        Schema restored = JsonSchemaProvider.read(detached);
        assertSame(restored.getProperty("b.c.id"), restored.getProperty("b.c.b.c.id"));
        assertNotNull(restored.getProperty("b.c.id"));
    }
}
