/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import net.hasor.cobble.schema.provider.bean.BeanProvider;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.*;
import net.hasor.cobble.schema.traverse.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** The processor that checks data against declarations: what it applies, what it leaves alone, and what can be added to it. */
class ValidateProcessorTest {
    private final Validator phone = (rule, ctx) -> {
        if (!String.valueOf(ctx.value()).matches("1\\d{10}")) {
            ctx.reject(rule.getKind(), "Expected a phone number");
        }
    };

    @Test
    void rulesBelongToTheValidateProcessor() {
        // The walk on its own reports nothing about kinds or members: that is this processor's business.
        Type schema = JsonSchemaProvider.read(Map.of("type", "integer", "required", List.of("a"))).getRootType();
        assertTrue(TreeTraverser.of(schema).visit("text").isValid());
        assertFalse(TreeTraverser.of(schema).visit("text", ValidateProcessor.validate()).isValid());
    }

    @Test
    void unknownConstraintsAreLeftAlone() {
        Type tel = new BasicType("phone", BasicType.STRING);
        tel.addConstraint(new Constraint("x-phone", true));
        assertTrue(TreeTraverser.of(tel).visit("abc", ValidateProcessor.validate()).isValid());
    }

    @Test
    void customRulesAreAddedByKeyword() {
        Type tel = new BasicType("phone", BasicType.STRING);
        tel.addConstraint(new Constraint("x-phone", true));
        VisitResult result = TreeTraverser.of(tel).visit("123", ValidateProcessor.validate(Map.of("x-phone", phone)));
        assertFalse(result.isValid());
        assertEquals("x-phone", ((Violation) result.findings().get(0)).keyword());
        assertEquals("", ((Violation) result.findings().get(0)).schemaLocation());
        assertTrue(TreeTraverser.of(tel).visit("13800000000", ValidateProcessor.validate(Map.of("x-phone", phone))).isValid());
    }

    @Test
    void aCustomRuleReplacesABuiltInOneOfTheSameKeyword() {
        Type schema = new BasicType("count", BasicType.INTEGER);
        schema.addConstraint(new Constraint("minimum", 10));
        Validator lenient = (rule, ctx) -> {
        };
        assertFalse(TreeTraverser.of(schema).visit(5, ValidateProcessor.validate()).isValid());
        assertTrue(TreeTraverser.of(schema).visit(5, ValidateProcessor.validate(Map.of("minimum", lenient))).isValid());
    }

    @Test
    void requiredMembersAreJudgedAfterNormalization() {
        // A required member that is not even declared as a property is still required.
        Type schema = JsonSchemaProvider.read(Map.of("required", List.of("a", "undeclared"))).getRootType();
        VisitResult result = TreeTraverser.of(schema).visit(Map.of("a", 1), ValidateProcessor.validate());
        assertEquals(List.of("/undeclared"), result.findings().stream().map(Finding::path).toList());
        assertEquals("required", ((Violation) result.findings().get(0)).keyword());
    }

    @Test
    void jsrVocabularyIsAssertedHere() {
        Structure user = new Structure("User");
        user.addProperty("mail", BasicType.STRING).addConstraint(new Constraint("email", true));
        user.addProperty("nick", BasicType.STRING).addConstraint(new Constraint("notBlank", true));
        user.addProperty("born", BasicType.STRING).addConstraint(new Constraint("past", true));
        Property amount = user.addProperty("amount", BasicType.NUMBER);
        amount.addConstraint(new Constraint("totalDigits", 5));
        amount.addConstraint(new Constraint("fractionDigits", 2));
        assertTrue(TreeTraverser.of(new StructureType(user)).visit(Map.of("mail", "a@b.org", "nick", "Li", "born", "2020-01-01", "amount", new java.math.BigDecimal("12.34")), ValidateProcessor.validate()).isValid());
        VisitResult result = TreeTraverser.of(new StructureType(user)).visit(Map.of("mail", "nope", "nick", " ", "born", "2999-01-01", "amount", new java.math.BigDecimal("123.456")), ValidateProcessor.validate());
        // The amount breaks both digit rules, so it is reported once for each.
        assertEquals(List.of("/amount", "/amount", "/born", "/mail", "/nick"), result.findings().stream().map(Finding::path).sorted().toList());
        assertEquals(List.of("fractionDigits", "totalDigits"), result.findings().stream().filter(f -> "/amount".equals(f.path())).map(f -> ((Violation) f).keyword()).sorted().toList());
    }

    @Test
    void observingAUnionDoesNotInvokeCustomValidatorsTwice() {
        Type code = new BasicType("Code", BasicType.STRING);
        code.addConstraint(new Constraint("x-code", true));
        var visitor = TreeTraverser.of(new UnionType(code, BasicType.INTEGER));
        var calls = new AtomicInteger();
        ValidateProcessor validator = ValidateProcessor.validate(Map.of("x-code", (rule, ctx) -> calls.incrementAndGet()));
        assertTrue(visitor.visit("foo", validator).isValid());
        assertEquals(1, calls.getAndSet(0));
        assertTrue(visitor.visit("foo", new Processor() {
        }, validator).isValid());
        assertEquals(1, calls.get());
    }

    @Test
    void useSiteRulesApplyToImportedTypesWithoutChangingOtherUses() {
        for (Type age : List.of(BeanProvider.of(Integer.class), JsonSchemaProvider.read(Map.of("type", "integer")).getRootType())) {
            Structure row = new Structure("Row");
            row.addProperty("adult", age).addConstraint(new Constraint("minimum", 18));
            row.addProperty("child", age);
            var visitor = TreeTraverser.of(new StructureType(row));
            VisitResult result = visitor.visit(Map.of("adult", 12, "child", 12), ValidateProcessor.validate());
            assertEquals(List.of("/adult"), result.findings().stream().map(Finding::path).toList());
        }
    }

    @Test
    void nativeCollectionAndEnumSemanticsDoNotIntroduceSyntheticConstraints() {
        EnumType status = new EnumType(BasicType.STRING);
        status.addElement(new EnumElement("OPEN", "open"));
        status.addElement(new EnumElement("CLOSED", "closed"));
        Type statuses = new ArrayType("SET", status);
        var visitor = TreeTraverser.of(statuses);
        Processor observer = new Processor() {
            @Override
            public void enter(Type at, Object value, String path, VisitContext ctx) {
                assertTrue(ctx.constraints().isEmpty());
            }
        };
        assertTrue(visitor.visit(List.of("invalid", "invalid"), observer).isValid());
        var result = visitor.visit(List.of("invalid", "invalid"), observer, ValidateProcessor.validate());
        assertEquals(List.of("enum", "enum", "uniqueItems"), result.findings().stream().map(f -> ((Violation) f).keyword()).toList());
        assertTrue(visitor.visit(List.of("open", "closed"), ValidateProcessor.validate()).isValid());
    }

    @Test
    void eachValueIsCheckedBeforeTheNextSiblingAndCanReportSeveralViolations() {
        var schema = JsonSchemaProvider.read("""
                {"type":"array","items":{"x-range":true}}
                """);
        var events = new ArrayList<String>();
        Processor observer = new Processor() {
            @Override
            public void enter(Type at, Object value, String path, VisitContext ctx) {
                events.add("enter " + path);
            }
        };
        Validator range = (rule, ctx) -> {
            events.add("check " + ctx.path());
            ctx.reject(rule.getKind(), "first");
            ctx.reject(rule.getKind(), "second");
        };
        var validator = new ValidateProcessor(Map.of("x-range", range));
        var result = TreeTraverser.of(schema).visit(List.of(1, 2), observer, validator);
        assertEquals(List.of("enter ", "enter /0", "check /0", "enter /1", "check /1"), events);
        assertEquals(List.of("first", "second", "first", "second"), result.findings().stream().map(Finding::message).toList());
        assertEquals("#/items", ((Violation) result.findings().get(0)).schemaLocation());
    }

    @Test
    void replacementIsCheckedWithItsOwnSchemaAndDroppedItemsAreIgnored() {
        var schema = JsonSchemaProvider.read("""
                {"properties":{"x":{"properties":{"id":{"minimum":3}}},"y":{"type":"string"}}}
                """);
        Transformer transform = new Transformer() {
            @Override
            public void transform(Type at, Object value, String path, VisitContext ctx, Edits edits) {
                if (path.equals("/x")) {
                    edits.replace(Map.of("id", 1));
                } else if (path.equals("/y")) {
                    edits.drop();
                }
            }
        };
        var result = TreeTraverser.of(schema).visit(Map.of("x", 5, "y", 2), ValidateProcessor.validate(), transform);
        assertEquals(List.of("/x/id"), result.findings().stream().map(Finding::path).toList());
    }

    @Test
    void droppingAnItemShiftsTheTupleDeclarationForTheNextValue() {
        var schema = JsonSchemaProvider.read("""
                {"prefixItems":[{"type":"string"},{"type":"integer"}]}
                """);
        Transformer dropFirst = new Transformer() {
            @Override
            public void transform(Type at, Object value, String path, VisitContext ctx, Edits edits) {
                if (path.equals("/0")) {
                    edits.drop();
                }
            }
        };
        var visitor = TreeTraverser.of(schema);
        assertTrue(visitor.visit(List.of(1, "ok"), dropFirst, ValidateProcessor.validate()).isValid());
        var result = visitor.visit(List.of(1, 2), dropFirst, ValidateProcessor.validate());
        assertEquals(List.of("/1"), result.findings().stream().map(Finding::path).toList());
        assertEquals("#/prefixItems/0", ((Violation) result.findings().get(0)).schemaLocation());
    }

    @Test
    void replacingAnIntersectionExecutesItsRulesOnce() {
        BasicType code = new BasicType("Code", BasicType.STRING);
        code.addConstraint(new Constraint("x-code", true));
        var calls = new AtomicInteger();
        var validator = ValidateProcessor.validate(Map.of("x-code", (rule, ctx) -> calls.incrementAndGet()));
        Transformer replace = new Transformer() {
            @Override
            public void transform(Type at, Object value, String path, VisitContext ctx, Edits edits) {
                edits.replace("valid");
            }
        };
        var result = TreeTraverser.of(new IntersectionType(code, BasicType.STRING)).visit(1, validator, replace);
        assertTrue(result.isValid());
        assertEquals(1, calls.get());
    }
}
