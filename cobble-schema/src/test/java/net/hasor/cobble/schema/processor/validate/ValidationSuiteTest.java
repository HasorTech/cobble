/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.InnerJsonUtils;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.provider.jsonschema.SchemaDraft;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import static net.hasor.cobble.schema.InnerJsonUtils.list;
import static net.hasor.cobble.schema.InnerJsonUtils.map;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Every case of the bundled JSON Schema Test Suite, read through the JSON Schema provider. */
class ValidationSuiteTest {
    @TestFactory
    List<DynamicTest> validationSuite() throws IOException {
        List<DynamicTest> results = new ArrayList<>();
        try (var stream = getClass().getResourceAsStream("/json-schema/validation.jsonl")) {
            // Each group starts in column one, including in the pretty-printed fixture.
            String groups = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            for (String json : groups.split("\\R(?=\\{)")) {
                Map<String, Object> group = map(InnerJsonUtils.parse(json));
                for (Object draft : list(group.get("drafts"))) {
                    String version = draft.toString();
                    Schema schema = load(group, version);
                    for (Object test : list(group.get("tests"))) {
                        var item = map(test);
                        String name = version + " / " + group.get("description") + " / " + item.get("description");
                        results.add(DynamicTest.dynamicTest(name, () -> {
                            VisitResult result = TreeTraverser.of(schema).visit(item.get("data"), ValidateProcessor.validate());
                            assertEquals(item.get("valid"), result.isValid(), () -> result.findings().toString());
                        }));
                    }
                }
            }
        }
        assertEquals(6052, results.size());
        return results;
    }

    /** The suite selects one draft per release; external schemas share it unless they declare their own. */
    private Schema load(Map<String, Object> group, String version) {
        SchemaDraft draft = SchemaDraft.ofVersion(version);
        Map<String, Object> externals = map(group.get("externalSchemas"));
        Schema schema = JsonSchemaProvider.compile(group.get("schema"), draft, externals);
        for (var entry : externals.entrySet()) {
            schema = JsonSchemaProvider.withResource(schema, entry.getKey(), JsonSchemaProvider.compile(entry.getValue(), draft, externals));
        }
        return schema;
    }
}
