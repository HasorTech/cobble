/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.example;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.MapType;
import net.hasor.cobble.schema.traverse.*;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;
import net.hasor.cobble.schema.traverse.xml.XmlTraverser;
import net.hasor.cobble.schema.traverse.yml.YmlTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OutputExampleTest {
    public static class User {
        public int          id;
        public String       name;
        public List<String> roles;
    }

    @Test
    void readXmlWithJsonSchemaAndReuseTheResult() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","required":["@id","name"],"properties":{
                  "@id":{"type":"integer"}, "name":{"type":"string"},
                  "roles":{"type":"array","items":{"type":"string"}}}}
                """);
        String xml = """
                <user id="7"><name>Ada</name><roles>reader</roles></user>
                """;
        VisitResult result = XmlTraverser.of(schema).visit(xml, ValidateProcessor.validate());
        assertTrue(result.isValid());

        DataTree tree = result.output();
        JavaTarget<User> target = new JavaTarget<>(User.class).bind("@id", "id");
        User user = tree.to(target);
        assertEquals(7, user.id);
        assertEquals("Ada", user.name);
        assertEquals(List.of("reader"), user.roles);

        String json = tree.to(new JsonTarget());
        String yaml = tree.to(new YmlTarget());
        assertEquals(xml.strip(), tree.to(new XmlTarget("user")));
        assertEquals(tree.root(), JsonTraverser.of(schema).visit(json).data());
        assertEquals(tree.root(), YmlTraverser.of(schema).visit(yaml).data());
    }

    @Test
    void mapEachGroupToAListOrArray() {
        Schema user = JsonSchemaProvider.read("""
                {"type":"object","properties":{"id":{"type":"integer"}}}
                """);
        MapType groups = new MapType(BasicType.STRING, new ArrayType(user.getRootType()));
        DataTree tree = JsonTraverser.of(groups).visit("""
                {"east":[{"id":7},{"id":8}],"west":[]}
                """).output();

        JavaTarget<User> target = new JavaTarget<>(User.class);
        Map<String, List<User>> lists = tree.to(target.list().map());
        Map<String, User[]> arrays = tree.to(new JavaTarget<>(User[].class).map());
        assertEquals(7, lists.get("east").get(0).id);
        assertEquals(8, arrays.get("east")[1].id);
        assertEquals(0, arrays.get("west").length);
        assertTrue(lists.get("west").isEmpty());
    }
}
