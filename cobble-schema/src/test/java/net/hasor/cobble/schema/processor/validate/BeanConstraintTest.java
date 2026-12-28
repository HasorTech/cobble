/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import java.util.Map;
import javax.validation.constraints.*;
import net.hasor.cobble.schema.provider.bean.BeanProvider;
import net.hasor.cobble.schema.provider.bean.BeanSemantics;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.traverse.Finding;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;
import net.hasor.cobble.schema.traverse.bean.BeanTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BeanConstraintTest {
    private VisitResult check(Object bean) {
        return BeanTraverser.of(BeanProvider.of(bean.getClass())).visit(bean, ValidateProcessor.validate());
    }

    static class Ranges {
        @Min(18)
        public int  age      = 12;
        @Max(10)
        public int  quantity = 50;
        @Min(-200)
        public byte small    = 0;
    }

    @Test
    void derivedJavaBoundsCannotMaskAnnotationsOrBeRelaxedByThem() {
        var options = new BeanSemantics.Options(BeanSemantics.AccessorPolicy.GETTER_FIRST, true);
        var model = BeanProvider.of(Ranges.class, options);
        var result = BeanTraverser.of(model, options.fieldsOnly()).visit(new Ranges(), ValidateProcessor.validate());
        assertEquals(List.of("/age", "/quantity"), result.findings().stream().map(Finding::path).sorted().toList());
        assertFalse(TreeTraverser.of(model).visit(Map.of("age", 18, "quantity", 10, "small", -129), ValidateProcessor.validate()).isValid());
    }

    static class MixedBounds {
        @PositiveOrZero
        @Min(18)
        public int        first  = 12;
        @Min(18)
        @PositiveOrZero
        public int        second = 12;
        @Negative
        @DecimalMax(value = "-1.00000000000000001", inclusive = false)
        public BigDecimal amount = new BigDecimal("-1.00000000000000001");
        @Size(min = 3, max = 4)
        public String     code   = "ab";

        @Size(min = 1, max = 5)
        public String getCode() {
            return code;
        }
    }

    @Test
    void fieldAndGetterBoundsAreIntersectedRegardlessOfDeclarationOrder() {
        var input = new MixedBounds();
        assertEquals(List.of("/amount", "/code", "/first", "/second"), check(input).findings().stream().map(Finding::path).sorted().toList());
        input.first = input.second = 18;
        input.amount = new BigDecimal("-1.00000000000000002");
        input.code = "12345";
        assertEquals(List.of("/code"), check(input).findings().stream().map(Finding::path).toList());
        input.code = "1234";
        assertTrue(check(input).isValid());
    }

    static class Price {
        @Digits(integer = 2, fraction = 2)
        public BigDecimal amount;
    }

    @Test
    void wholeAndFractionalPartsHaveIndependentDigitBudgets() {
        var price = new Price();
        for (String valid : List.of("0", "-99.99", "1E+1", "0.01")) {
            price.amount = new BigDecimal(valid);
            assertTrue(check(price).isValid(), valid);
        }
        for (String invalid : List.of("123", "-100", "1E+2", "0.001", "1.230")) {
            price.amount = new BigDecimal(invalid);
            assertFalse(check(price).isValid(), invalid);
        }
    }

    static class Code {
        @Pattern(regexp = "[a-z]+")
        public String value = "abc\n";
    }

    @Test
    void beanPatternMustConsumeTheWholeStringButJsonPatternCanMatchASubstring() {
        assertFalse(check(new Code()).isValid());
        var json = JsonSchemaProvider.read(Map.of("pattern", "[a-z]+"));
        assertTrue(TreeTraverser.of(json).visit("123abc\n", ValidateProcessor.validate()).isValid());
    }

    static class Dates {
        @Past
        public LocalDate earlier = LocalDate.now();
        @FutureOrPresent
        public LocalDate today   = earlier;
        @Future
        public LocalTime later   = LocalTime.MAX;
    }

    @Test
    void dateOnlyAndTimeOnlyValuesKeepTheirOwnPrecision() {
        assertEquals(List.of("/earlier"), check(new Dates()).findings().stream().map(Finding::path).toList());
    }

    @Test
    void malformedTemporalDataReportsTheDeclaredKeyword() {
        for (String keyword : List.of("past", "pastOrPresent", "future", "futureOrPresent")) {
            var schema = JsonSchemaProvider.read(Map.of(keyword, true));
            var result = TreeTraverser.of(schema).visit("oops", ValidateProcessor.validate());
            assertEquals(keyword, ((Violation) result.findings().get(0)).keyword());
        }
    }

    @Test
    void localAndAbsoluteTimesAreComparedAtTheClockZone() {
        Instant instant = Instant.parse("2026-12-31T18:00:00Z");
        var rule = new TemporalRule(Clock.fixed(instant, ZoneId.of("Asia/Shanghai")));
        for (Object now : List.of("2027-01-01", "02:00", "2027-01-01T02:00", "2026-12-31T18:00:00Z", "2026-12-31T13:00:00-05:00", "13:00-05:00", instant.toEpochMilli())) {
            for (String keyword : List.of("past", "future", "pastOrPresent", "futureOrPresent")) {
                var schema = JsonSchemaProvider.read(Map.of(keyword, true));
                var validator = new ValidateProcessor().with(keyword, rule);
                assertEquals(keyword.endsWith("OrPresent"), TreeTraverser.of(schema).visit(now, validator).isValid(), keyword + " " + now);
            }
        }
    }

    @Test
    void digitsDoesNotChangeTheXsdValueSpace() {
        var schema = JsonSchemaProvider.read(Map.of("totalDigits", 4, "fractionDigits", 2));
        for (String value : List.of("123", "1.230", "1E+3")) {
            assertTrue(TreeTraverser.of(schema).visit(new BigDecimal(value), ValidateProcessor.validate()).isValid());
        }
        assertFalse(TreeTraverser.of(schema).visit(new BigDecimal("1E+10000"), ValidateProcessor.validate()).isValid());
    }
}
