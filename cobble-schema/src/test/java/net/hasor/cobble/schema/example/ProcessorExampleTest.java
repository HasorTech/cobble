/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.example;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.processor.defaults.DefaultProcessor;
import net.hasor.cobble.schema.processor.defaults.Defaulted;
import net.hasor.cobble.schema.processor.prune.PruneProcessor;
import net.hasor.cobble.schema.processor.prune.Pruned;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.processor.validate.Validator;
import net.hasor.cobble.schema.processor.validate.Violation;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.*;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProcessorExampleTest {
    /** 错误同时指向输入中的值和定义中的位置。 */
    @Test
    void locateAnInvalidArrayItem() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"array","items":{"type":"object",
                  "properties":{"qty":{"type":"integer","minimum":1}},"required":["qty"]}}
                """);
        var result = JsonTraverser.of(schema).visit("""
                [{"qty":2},{"qty":0}]
                """, ValidateProcessor.validate());

        assertFalse(result.isValid());
        Violation error = (Violation) result.findings().get(0);
        assertEquals("/1/qty", error.path());
        assertEquals("#/items/properties/qty", error.schemaLocation());
        assertEquals("minimum", error.keyword());
    }

    /** 先补缺失的必填字段、删除禁止的字段，再校验保留的数据。 */
    @Test
    void applyDefaultsAndRemoveUnknownFields() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","additionalProperties":false,"required":["name","role"],
                 "properties":{"name":{"type":"string"},"role":{"type":"string","default":"guest"}}}
                """);
        var input = Map.of("name", "小林", "debug", true);
        var visitor = TreeTraverser.of(schema);
        var validate = ValidateProcessor.validate();
        assertFalse(visitor.visit(input, validate).isValid());

        var result = visitor.visit(input, PruneProcessor.prune(), new DefaultProcessor(), validate);
        assertTrue(result.isValid());
        assertEquals(Map.of("name", "小林", "role", "guest"), result.data());
        assertEquals(List.of(Pruned.DROPPED, Defaulted.FILLED), result.findings().stream().map(Finding::kind).toList());
        assertTrue(input.containsKey("debug"));
    }

    /** 只在写入请求中启用只读字段检查。 */
    @Test
    void enforceReadOnlyOnWrite() {
        Structure user = new Structure("User");
        user.addProperty("id", BasicType.INTEGER).addConstraint(new Constraint("readOnly", true));
        user.addProperty("name", BasicType.STRING);
        var visitor = TreeTraverser.of(new StructureType(user));
        var data = Map.of("id", 7, "name", "小林");

        Validator readOnly = (rule, ctx) -> {
            if (Boolean.TRUE.equals(rule.getValue())) {
                ctx.reject(rule.getKind(), "写入请求不能包含只读字段");
            }
        };
        var write = ValidateProcessor.validate(Map.of("readOnly", readOnly));

        assertTrue(visitor.visit(data, ValidateProcessor.validate()).isValid());
        assertEquals("/id", visitor.visit(data, write).findings().get(0).path());
        assertTrue(visitor.visit(Map.of("name", "小林"), write).isValid());
    }

    /** 一条自定义规则可以返回多条错误。 */
    @Test
    void checkProductCode() {
        BasicType sku = new BasicType("SKU", BasicType.STRING);
        sku.addConstraint(new Constraint("x-sku", "SKU-"));
        Validator check = (rule, ctx) -> {
            if (!(ctx.value() instanceof String text)) {
                return;
            }
            if (!text.startsWith((String) rule.getValue())) {
                ctx.reject(rule.getKind(), "编码必须以 {0} 开头", rule.getValue());
            }
            if (text.contains(" ")) {
                ctx.reject(rule.getKind(), "编码不能包含空格");
            }
        };
        var validate = new ValidateProcessor(Map.of("x-sku", check));
        var visitor = TreeTraverser.of(sku);
        assertTrue(visitor.visit("SKU-123", validate).isValid());
        var result = visitor.visit("A 1", validate);
        assertEquals(List.of("编码必须以 SKU- 开头", "编码不能包含空格"), result.findings().stream().map(Finding::text).toList());
    }

    /** 根据字段的属性袋决定如何处理值，校验器收到转换后的数据。 */
    @Test
    void trimMarkedFieldsBeforeValidation() {
        Structure user = new Structure("User");
        Property name = user.addProperty("name", BasicType.STRING);
        name.setAttribute("trim", true);
        name.addConstraint(new Constraint("maxLength", 2));
        user.addProperty("note", BasicType.STRING);

        Transformer trim = new Transformer() {
            @Override
            public void transform(Type type, Object value, String path, VisitContext ctx, Edits edits) {
                Property field = ctx.property();
                if (field != null && Boolean.TRUE.equals(field.getAttribute("trim")) && value instanceof String text) {
                    edits.replace(text.strip());
                }
            }
        };
        var input = Map.of("name", "  小林  ", "note", "  原样保留  ");
        var result = TreeTraverser.of(new StructureType(user)).visit(input, trim, ValidateProcessor.validate());
        assertTrue(result.isValid());
        assertEquals(Map.of("name", "小林", "note", "  原样保留  "), result.data());
    }

    /** 三个处理器分别负责裁剪、补值和业务校验。 */
    @Test
    void processOrder() {
        Structure order = new Structure("Order");
        Property currency = order.addProperty("currency", BasicType.STRING);
        currency.setDefaultValue("CNY");
        currency.addConstraint(new Constraint("order:currency", List.of("CNY", "USD")));

        ValidateProcessor validate = new ValidateProcessor().with("order:currency", (rule, ctx) -> {
            if (!((List<?>) rule.getValue()).contains(ctx.value())) {
                ctx.reject(rule.getKind(), "不支持该币种");
            }
        });
        TreeTraverser visitor = TreeTraverser.of(new StructureType(order));
        VisitResult result = visitor.visit(Map.of("internalId", 7), new PruneProcessor(), new DefaultProcessor(), validate);
        assertTrue(result.isValid());
        assertEquals(Map.of("currency", "CNY"), result.data());
        assertFalse(visitor.visit(Map.of("currency", "EUR"), validate).isValid());
    }
}
