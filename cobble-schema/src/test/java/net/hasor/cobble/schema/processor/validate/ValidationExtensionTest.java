/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.AnyType;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.Transformer;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidationExtensionTest {
    @Test
    void nestedTrialsUseTheOriginalInputAndTheEditedValue() {
        var schema = JsonSchemaProvider.read("""
                {"allOf":[{"properties":{"name":{"minLength":3}}}]}
                """);
        Map<String, String> input = Map.of("name", "old");
        Transformer edit = (type, value, path, ctx, edits) -> {
            if (path.equals("/name")) {
                edits.replace("new");
            }
        };
        List<Object> seen = new ArrayList<>();
        var processor = new ValidateProcessor().with("minLength", (constraint, ctx) -> {
            assertSame(input, ctx.rootInput());
            seen.add(ctx.value());
        });
        TreeTraverser.of(schema).visit(input, edit, processor);
        assertEquals(List.of("new"), seen);
    }

    @Test
    void rulesSeeTheOriginalValueAcrossSamePositionTrialsAndReplacements() {
        var schema = JsonSchemaProvider.read("""
                {"properties":{"qty":{"allOf":[{"minimum":2}]},"extra":{"minimum":1}}}
                """);
        Map<String, Integer> input = Map.of("qty", 1);
        Transformer edit = (type, value, path, ctx, edits) -> {
            if (path.isEmpty()) {
                edits.addProperty("extra", 4);
            } else if (path.equals("/qty")) {
                edits.replace(3);
            }
        };
        List<String> paths = new ArrayList<>();
        var validator = new ValidateProcessor().with("minimum", (constraint, ctx) -> {
            paths.add(ctx.path());
            assertSame(input, ctx.rootInput());
            assertEquals(ctx.path().equals("/qty"), ctx.hasSource());
            assertSame(input.get(ctx.path().substring(1)), ctx.source());
            assertEquals(ctx.hasSource() ? 3 : 4, ((Number) ctx.value()).intValue());
        });
        TreeTraverser.of(schema).visit(input, edit, validator);
        assertEquals(List.of("/qty", "/extra"), paths);
    }

    @Test
    void replacementIsTheOnlyHandlerForACompositeKeyword() {
        AtomicInteger calls = new AtomicInteger();
        Validator replacement = (rule, ctx) -> calls.incrementAndGet();
        var validator = new ValidateProcessor(Map.of("not", replacement, "minimum", replacement));
        var type = new BasicType("price", BasicType.INTEGER);
        type.addConstraint(new Constraint("minimum", 10));
        type.addConstraint(new Constraint("not", BasicType.INTEGER));
        assertTrue(TreeTraverser.of(type).visit(2, validator).isValid());
        assertEquals(2, calls.get());
    }

    @Test
    void everyContainsDeclarationIsCheckedInEitherOrder() {
        for (var types : List.of(List.of(BasicType.STRING, BasicType.INTEGER), List.of(BasicType.INTEGER, BasicType.STRING))) {
            ArrayType array = new ArrayType(new AnyType());
            types.forEach(t -> array.addConstraint(new Constraint("contains", t.getName(), t)));
            var visitor = TreeTraverser.of(array);
            assertFalse(visitor.visit(List.of("x"), ValidateProcessor.validate()).isValid());
            assertTrue(visitor.visit(List.of("x", 1), ValidateProcessor.validate()).isValid());
        }
    }

    @Test
    void customValidationCanActivateABranchAndItsChildren() {
        Structure address = new Structure("Address");
        Property code = address.addProperty("code", BasicType.STRING);
        code.setRequired(true);
        code.setDefaultValue("OK");
        Structure delivery = new Structure("Delivery");
        delivery.addProperty("address", new StructureType(address));
        Structure order = new Structure("Order");
        order.addConstraint(new Constraint("order:delivery", new StructureType(delivery)));
        ValidateProcessor validate = new ValidateProcessor().with("order:delivery", (rule, ctx) -> {
            if (ctx.value() instanceof Map<?, ?> data && Boolean.TRUE.equals(data.get("deliver"))) {
                ctx.apply(rule, null, (Type) rule.getValue());
            }
        });
        var visitor = TreeTraverser.of(new StructureType(order));
        assertTrue(visitor.visit(Map.of("deliver", false, "address", Map.of()), validate).isValid());
        assertFalse(visitor.visit(Map.of("deliver", true, "address", Map.of()), validate).isValid());
        assertFalse(visitor.visit(Map.of("deliver", true, "address", Map.of("code", 1)), validate).isValid());
        assertTrue(visitor.visit(Map.of("deliver", true, "address", Map.of("code", "ok")), validate).isValid());
    }

    @Test
    void compositionOverridesReceiveTheActualConstraintExactlyOnce() {
        Schema schema = JsonSchemaProvider.read("""
                {"oneOf":[{"type":"integer"},{"type":"number"}]}
                """);
        Constraint oneOf = schema.getRootType().getConstraints("oneOf").get(0);
        List<Constraint> seen = new ArrayList<>();
        ValidateProcessor replace = new ValidateProcessor().with("oneOf", (rule, ctx) -> seen.add(rule));
        TreeTraverser reader = TreeTraverser.of(schema);
        assertFalse(reader.visit(7, ValidateProcessor.validate()).isValid());
        assertTrue(reader.visit(7, replace).isValid());
        assertEquals(List.of(oneOf), seen);
    }

    @Test
    void replacementsAreLocalAndRunOncePerDeclaration() {
        List<String> calls = new ArrayList<>();
        Type type = new BasicType("range", BasicType.INTEGER);
        type.addConstraint(new Constraint("lower", "a", 1));
        type.addConstraint(new Constraint("upper", "b", 5));
        type.addConstraint(new Constraint("lower", "c", 3));
        var visitor = TreeTraverser.of(type);
        var original = new ValidateProcessor().with("lower", (rule, ctx) -> calls.add(rule.getName()));
        var changed = original.with("upper", (rule, ctx) -> calls.add(rule.getName()));
        visitor.visit(3, original);
        visitor.visit(3, changed);
        assertEquals(List.of("a", "c", "a", "b", "c"), calls);
    }

    @Test
    void uncommittedTrialKeepsItsOwnEffects() {
        Structure trial = new Structure("Trial");
        trial.addConstraint(new Constraint("test:reject", true));
        Structure order = new Structure("Order");
        order.addConstraint(new Constraint("test:probe", new StructureType(trial)));
        ValidateProcessor validate = new ValidateProcessor();
        validate = validate.with("test:reject", (rule, ctx) -> {
            ctx.cover("local");
            ctx.require("missing");
            ctx.forbid("secret");
        });
        validate = validate.with("test:probe", (rule, ctx) -> {
            ValidationResult result = ctx.evaluate(rule, null, (Type) rule.getValue());
            assertEquals(Set.of("local"), result.covered());
            assertEquals(2, result.violations().size());
            assertFalse(ctx.covered("local"));
        });
        var data = Map.of("secret", "keep");
        var result = TreeTraverser.of(new StructureType(order)).visit(data, validate);
        assertEquals(data, result.data());
        assertTrue(result.findings().isEmpty());
    }

    @Test
    void overridingSpecificMappingsPreservesOtherInterpreters() {
        ValidateProcessor validate = new ValidateProcessor().with("patternProperties", (rule, ctx) -> {
        }).with("prefixItems", (rule, ctx) -> {
        });
        var schema = JsonSchemaProvider.read("""
                {"patternProperties":{"^x":{"type":"string"}},"additionalProperties":{"type":"integer"}}
                """);
        var visitor = TreeTraverser.of(schema);
        assertFalse(visitor.visit(Map.of("x", "text"), validate).isValid());
        assertTrue(visitor.visit(Map.of("x", 1), validate).isValid());
        var array = JsonSchemaProvider.read("""
                {"prefixItems":[{"type":"string"}],"items":{"type":"integer"}}
                """);
        assertFalse(TreeTraverser.of(array).visit(List.of("text"), validate).isValid());
        assertTrue(TreeTraverser.of(array).visit(List.of(1), validate).isValid());
    }

    @Test
    void interpreterSeesNamedDeclarationMetadataAndEscapedDataPath() {
        Structure input = new Structure("Input");
        Property field = input.addProperty("a/b", BasicType.STRING);
        Constraint constraint = new Constraint("orders:format", "id", "SO-");
        constraint.setAttribute("source", "orders");
        field.addConstraint(constraint);
        ValidateProcessor validate = new ValidateProcessor().with("orders:format", (rule, ctx) -> {
            assertEquals("id", rule.getName());
            assertEquals("orders", rule.getAttribute("source"));
            assertEquals("a/b", ctx.property().getName());
            assertEquals("a/b", ctx.location().getLast().getName());
            assertEquals(BasicType.STRING, ctx.type());
            assertEquals("/a~1b", ctx.path());
            assertTrue(ctx.constraints().contains(rule));
            if (!ctx.value().toString().startsWith(rule.getValue().toString())) {
                ctx.reject(rule.getKind(), "Bad prefix");
            }
        });
        var visitor = TreeTraverser.of(new StructureType(input));
        assertFalse(visitor.visit(Map.of("a/b", "X"), validate).isValid());
        assertTrue(visitor.visit(Map.of("a/b", "SO-1"), validate).isValid());
    }

    @Test
    void requiredOverrideAlsoAppliesToRequiredPropertyDeclarations() {
        Structure input = new Structure("Input");
        input.addProperty("id", BasicType.STRING).setRequired(true);
        var visitor = TreeTraverser.of(new StructureType(input));
        ValidateProcessor standard = new ValidateProcessor();
        ValidateProcessor relaxed = standard.with("required", (rule, ctx) -> assertEquals(List.of("id"), rule.getValue()));
        assertFalse(visitor.visit(Map.of(), standard).isValid());
        assertTrue(visitor.visit(Map.of(), relaxed).isValid());
    }
}
