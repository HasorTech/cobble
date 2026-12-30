/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import net.hasor.cobble.schema.processor.defaults.DefaultProcessor;
import net.hasor.cobble.schema.processor.defaults.Defaulted;
import net.hasor.cobble.schema.processor.prune.PruneProcessor;
import net.hasor.cobble.schema.processor.prune.Pruned;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.search.PathSegment;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.Processor;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProcessorCompositionTest {
    private static final class ConditionalRule extends Constraint implements TypeLinks {
        ConditionalRule(String kind, Type type) {
            super(kind, type);
        }

        @Override
        public Position position() {
            return Position.CONDITIONAL;
        }

        @Override
        public void linkedTypes(BiConsumer<PathSegment, Type> target) {
            target.accept(null, (Type) getValue());
        }
    }

    private VisitResult defaults(Schema schema, Object input) {
        return TreeTraverser.of(schema).visit(input, new DefaultProcessor(), new ValidateProcessor());
    }

    @Test
    void unknownPropertiesAreCutAndMissingOnesFilled() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object",
                 "properties":{"name":{"type":"string"},"count":{"type":"integer","default":7}},
                 "required":["name","count"],"additionalProperties":false}
                """);
        var data = new LinkedHashMap<String, Object>();
        data.put("name", "li");
        data.put("extra", "cut me");
        VisitResult result = TreeTraverser.of(schema).visit(data, new PruneProcessor(), new DefaultProcessor(), new ValidateProcessor());
        assertEquals(Map.of("name", "li", "count", new java.math.BigDecimal(7)), result.data());
        var kinds = result.findings().stream().map(net.hasor.cobble.schema.traverse.Finding::kind).toList();
        assertTrue(kinds.contains(Pruned.DROPPED));
        assertTrue(kinds.contains(Defaulted.FILLED));
        assertTrue(result.findings().stream().noneMatch(f -> f.isError()));
        // 未挂 prune 时数据不被裁，违规如实上报
        VisitResult plain = TreeTraverser.of(schema).visit(Map.of("name", "li", "extra", 1), new ValidateProcessor());
        assertFalse(plain.isValid());
        assertEquals(2, ((Map<?, ?>) plain.data()).size());
    }

    @Test
    void requiredWithoutDefaultIsReportedNotSilentlyFilled() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","properties":{"name":{"type":"string"}},"required":["name"]}
                """);
        VisitResult result = TreeTraverser.of(schema).visit(Map.of(), new PruneProcessor(), new ValidateProcessor());
        assertEquals(1, result.findings().size());
        assertEquals("violation", result.firstError().kind());
        assertFalse(result.isValid());
    }

    @Test
    void truncatedMessagesDoNotHideViolations() {
        Schema schema = JsonSchemaProvider.read("""
                {"properties":{"age":{"type":"integer"}},"additionalProperties":false}
                """);
        Map<String, Object> data = new LinkedHashMap<>();
        for (int i = 0; i < 100; i++) {
            data.put("unknown" + i, i);
        }
        data.put("age", "bad");
        VisitResult result = TreeTraverser.of(schema).visit(data, new PruneProcessor(), new ValidateProcessor());
        assertTrue(result.truncated());
        assertEquals("/age", result.firstError().path());
        assertFalse(result.findings().contains(result.firstError()));
        assertEquals(100, result.findings().size());
        assertFalse(result.isValid());
        assertEquals(Map.of("age", "bad"), result.data());
        assertEquals(101, data.size());
    }

    @Test
    void patternPropertiesAndFinalSizeSurvivePruning() {
        Schema schema = JsonSchemaProvider.read("""
                {"patternProperties":{"^x":{"type":"string"}},"additionalProperties":false,"maxProperties":1}
                """);
        VisitResult result = TreeTraverser.of(schema).visit(Map.of("x1", "keep", "y", "drop"), new PruneProcessor(), new ValidateProcessor());
        assertTrue(result.isValid());
        assertEquals(Map.of("x1", "keep"), result.data());
    }

    @Test
    void successfulConditionCoversItsDiscriminatorDuringPruning() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object",
                 "if":{"properties":{"kind":{"const":"A"}},"required":["kind"]},
                 "then":{"properties":{"a":{"type":"string"}}},
                 "else":{"properties":{"b":{"type":"string"}},"required":["b"]},
                 "unevaluatedProperties":false}
                """);
        for (Processor[] processors : List.of(new Processor[] { new PruneProcessor() }, new Processor[] { new PruneProcessor(), new ValidateProcessor() })) {
            var result = TreeTraverser.of(schema).visit(Map.of("kind", "A", "a", "value", "extra", "remove"), processors);
            assertEquals(Map.of("kind", "A", "a", "value"), result.data());
            assertTrue(result.isValid());
        }
    }

    @Test
    void permissionAloneDoesNotDeclareAProperty() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","allOf":[{"additionalProperties":true}],"unevaluatedProperties":false}
                """);
        var data = Map.of("x", "keep");
        assertTrue(TreeTraverser.of(schema).visit(data, new ValidateProcessor()).isValid());
        for (Processor[] processors : List.of(new Processor[] { new PruneProcessor() }, new Processor[] { new PruneProcessor(), new ValidateProcessor() })) {
            var result = TreeTraverser.of(schema).visit(data, processors);
            assertEquals(Map.of(), result.data());
            assertEquals(Pruned.DROPPED, result.findings().get(0).kind());
        }
    }

    @Test
    void nestedConditionalFieldsAreRetainedWithoutGuessingTheirDefaults() {
        Schema schema = JsonSchemaProvider.read("""
                {"properties":{"strict":{"type":"boolean"}},"if":{"required":["strict"]},
                 "then":{"properties":{"child":{"additionalProperties":false}}},
                 "else":{"properties":{"child":{"required":["id"],"properties":{"id":{"default":"added"}}}}}}
                """);
        var visitor = TreeTraverser.of(schema);
        var prune = PruneProcessor.prune();
        var defaults = new DefaultProcessor();
        var children = Map.of("extra", "drop");
        for (int i = 0; i < 2; i++) {
            assertEquals(Map.of("child", Map.of()), visitor.visit(Map.of("child", children), prune, defaults).data());
            assertEquals(Map.of("strict", true, "child", Map.of()), visitor.visit(Map.of("strict", true, "child", children), prune, defaults).data());
        }
    }

    @Test
    void failureToSelectAnAlternativeDoesNotEraseDeclaredButInvalidFields() {
        var schema = JsonSchemaProvider.read("""
                {"oneOf":[{"properties":{"a":{"type":"integer"}},"required":["a"]},
                          {"properties":{"b":{"type":"string"}},"required":["b"]}]}
                """);
        var input = Map.of("a", Map.of("bad", true), "junk", false);
        var result = TreeTraverser.of(schema).visit(input, new PruneProcessor(), new ValidateProcessor());
        assertEquals(Map.of("a", Map.of("bad", true)), result.data());
        assertFalse(result.isValid());
    }

    @Test
    void nestedDefaultsAreVisitedAndNullIsAValue() {
        Schema schema = JsonSchemaProvider.read("""
                {"required":["count","comment"],"properties":{"child":{"type":"object"},
                  "count":{"type":"integer","default":-1,"minimum":1},"comment":{"type":"null","default":null}}}
                """);
        VisitResult result = defaults(schema, Map.of("child", Map.of()));
        assertFalse(result.isValid());
        Map<?, ?> data = (Map<?, ?>) result.data();
        assertTrue(data.containsKey("comment"));
        assertNull(data.get("comment"));
        assertEquals(new java.math.BigDecimal(-1), data.get("count"));
        assertEquals(result.isValid(), TreeTraverser.of(schema).visit(data, new ValidateProcessor()).isValid());
    }

    @Test
    void unconditionalDefaultsSurviveWhileConditionalFieldsAreLeftForValidation() {
        Schema schema = JsonSchemaProvider.read("""
                {"$defs":{"base":{"properties":{"key":{"default":"X"}}}},
                 "properties":{"item":{"allOf":[{"$ref":"#/$defs/base"},{"required":["key"]},
                  {"properties":{"key":{"default":"X"}}}],
                  "if":{"required":["flag"]},
                  "then":{"properties":{"a":{"default":null}},"required":["a"]},
                  "else":{"properties":{"b":{"default":"B"}},"required":["b"]}}}}
                """);
        var yes = defaults(schema, Map.of("item", Map.of("flag", true)));
        assertEquals(Map.of("item", Map.of("key", "X", "flag", true)), yes.data());
        assertEquals("/item/a", yes.firstError().path());
        var no = defaults(schema, Map.of("item", Map.of()));
        assertEquals(Map.of("item", Map.of("key", "X")), no.data());
        assertEquals("/item/b", no.firstError().path());
    }

    @Test
    void conflictingDefaultsAreReportedOnceAndDoNotOverwriteExplicitNull() {
        Schema schema = JsonSchemaProvider.read("""
                {"required":["k/1"],"allOf":[{"properties":{"k/1":{"default":"A"}}},
                                             {"properties":{"k/1":{"default":"B"}}}]}
                """);
        var missing = defaults(schema, Map.of());
        assertEquals(Map.of(), missing.data());
        assertFalse(missing.isValid());
        assertEquals(List.of("/k~11"), missing.findings().stream().filter(f -> Defaulted.CONFLICT.equals(f.kind())).map(f -> f.path()).toList());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("k/1", null);
        var explicit = defaults(schema, data);
        assertEquals(data, explicit.data());
        assertTrue(explicit.findings().isEmpty());
    }

    @Test
    void defaultsAndValidationWorkTogether() {
        Structure schema = new Structure("data");
        Property count = schema.addProperty("count", BasicType.INTEGER);
        count.setDefaultValue(7);
        count.setRequired(true);
        schema.addProperty("name", BasicType.STRING).setRequired(true);
        VisitResult filled = TreeTraverser.of(new StructureType(schema)).visit(new java.util.LinkedHashMap<>(Map.of("name", "li")), ValidateProcessor.validate(), new DefaultProcessor());
        assertTrue(filled.isValid());
        assertEquals(Map.of("name", "li", "count", new java.math.BigDecimal(7)), filled.data());
    }

    @Test
    void unknownBranchNeverAuthorizesChanges() {
        Structure special = new Structure("Special");
        special.addProperty("must", BasicType.INTEGER).setRequired(true);
        special.addConstraint(new Constraint("additionalProperties", false));
        Structure base = new Structure("Base");
        base.addProperty("normal", BasicType.STRING);
        base.addConstraint(new ConditionalRule("order:when", new StructureType(special)));
        Schema schema = new Schema("orders");
        schema.setRootType(base);
        schema.freeze();
        assertSame(special.getProperty("must"), schema.getProperty("@constraint[0].must"));
        assertTrue(special.isFrozen());
        var data = Map.of("normal", "keep");
        var result = TreeTraverser.of(new StructureType(base)).visit(data, PruneProcessor.prune(), ValidateProcessor.validate());
        assertEquals(data, result.data());
        assertTrue(result.findings().isEmpty());
    }

    @Test
    void onlyValidationExecutesTheCondition() {
        var schema = JsonSchemaProvider.read("""
                {"type":"object","if":{"x-flag":true},
                 "then":{"properties":{"optionA":{"default":"A"}},"required":["optionA"]},
                 "else":{"properties":{"optionB":{"default":"B"}},"required":["optionB"]}}
                """);
        AtomicInteger calls = new AtomicInteger();
        ValidateProcessor validate = new ValidateProcessor().with("x-flag", (rule, ctx) -> {
            calls.incrementAndGet();
            ctx.reject(rule.getKind(), "false");
        });
        var visitor = TreeTraverser.of(schema);
        var result = visitor.visit(Map.of(), new DefaultProcessor(), validate);
        assertEquals(Map.of(), result.data());
        assertEquals("/optionB", result.firstError().path());
        assertEquals(1, calls.get());
        assertTrue(visitor.visit(Map.of("optionB", "B"), new DefaultProcessor(), validate).isValid());
    }

    @Test
    void replacingValidationDoesNotDisableStructuralPruning() {
        ValidateProcessor validate = new ValidateProcessor();
        for (String kind : List.of("patternProperties", "items", "prefixItems", "additionalProperties")) {
            validate = validate.with(kind, (rule, ctx) -> {
            });
        }
        var prune = new PruneProcessor();
        var schema = JsonSchemaProvider.read("""
                {"patternProperties":{"^x":{"type":"object","properties":{"n":{"type":"integer"}},
                 "additionalProperties":false}}}
                """);
        var data = Map.of("x", Map.of("n", "bad", "extra", true));
        var visitor = TreeTraverser.of(schema);
        assertFalse(visitor.visit(data, ValidateProcessor.validate()).isValid());
        var result = visitor.visit(data, prune, validate);
        assertTrue(result.isValid());
        assertEquals(Map.of("x", Map.of("n", "bad")), result.data());
        var array = JsonSchemaProvider.read("""
                {"prefixItems":[{"type":"integer"}],"items":{"type":"boolean"}}
                """);
        assertTrue(TreeTraverser.of(array).visit(List.of("a", "b"), validate).isValid());
        var map = JsonSchemaProvider.read("""
                {"type":"object","additionalProperties":{"type":"integer"}}
                """);
        assertTrue(TreeTraverser.of(map).visit(Map.of("x", false), validate).isValid());
    }
}
