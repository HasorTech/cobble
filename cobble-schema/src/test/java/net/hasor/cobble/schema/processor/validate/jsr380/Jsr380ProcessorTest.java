/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate.jsr380;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;
import java.util.Map;
import javax.validation.*;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.processor.validate.Violation;
import net.hasor.cobble.schema.provider.bean.BeanProvider;
import net.hasor.cobble.schema.provider.bean.BeanSemantics;
import net.hasor.cobble.schema.traverse.Finding;
import net.hasor.cobble.schema.traverse.Transformer;
import net.hasor.cobble.schema.traverse.VisitResult;
import net.hasor.cobble.schema.traverse.bean.BeanTraverser;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class Jsr380ProcessorTest {
    private final ValidatorFactory factory   = Validation.buildDefaultValidatorFactory();
    private final Jsr380Processor  processor = new Jsr380Processor(factory.getValidator());

    @AfterAll
    void close() {
        factory.close();
    }

    interface Update {
    }

    static class User {
        @NotNull(groups = Update.class, message = "Missing identifier")
        private String id;
        @Pattern(regexp = "abc", flags = Pattern.Flag.CASE_INSENSITIVE)
        public  String code = "ABC";
        @Min(value = 18, message = "Expected at least {value}")
        public  int    age  = 12;
    }

    @Test
    void originalBeanIsValidatedEvenWhenTheRootIsReplaced() {
        var options = BeanSemantics.Options.defaults().withoutValidationAnnotations();
        var traverser = BeanTraverser.of(BeanProvider.of(User.class, options));
        User user = new User();
        Transformer replace = (at, value, path, ctx, edits) -> {
            assertSame(user, ctx.rootInput());
            edits.replace(Map.of("age", 22));
        };
        VisitResult result = traverser.visit(user, processor, replace, new ValidateProcessor());
        assertEquals(22, ((Number) ((Map<?, ?>) result.data()).get("age")).intValue());
        assertEquals(12, user.age);
        assertEquals(1, result.findings().size());
        Violation failure = assertInstanceOf(Violation.class, result.firstError());
        assertEquals("Min", failure.keyword());
        assertEquals("Expected at least 18", failure.text());
        assertEquals("/age", failure.path());
        user.age = 18;
        assertTrue(traverser.visit(user, processor, new ValidateProcessor()).isValid());
    }

    @Test
    void suppliedGroupsAreIsolatedAndPrivateFieldsAreValidated() {
        Class<?>[] groups = { Update.class };
        Jsr380Processor update = new Jsr380Processor(factory.getValidator(), groups);
        groups[0] = javax.validation.groups.Default.class;
        User user = new User();
        var traverser = BeanTraverser.of(BeanProvider.of(User.class));
        VisitResult result = traverser.visit(user, update);
        assertEquals(1, result.findings().size());
        assertEquals("/id", result.firstError().path());
        assertEquals("Missing identifier", result.firstError().message());
        assertEquals("/age", traverser.visit(user, processor).firstError().path());
        assertTrue(traverser.visit(null, update).isValid());
    }

    static class Order {
        public User                                          ignored = new User();
        public List<@Valid User>                             users   = List.of(new User());
        public Map<String, @Valid User>                      byKey   = Map.of("a/b~", new User());
        public Map<@NotBlank String, List<@NotBlank String>> labels  = Map.of("", List.of(" "));
    }

    @Test
    void cascadesContainerElementsAndKeysUseEscapedDataPointers() {
        Order order = new Order();
        var traverser = BeanTraverser.of(BeanProvider.of(Order.class));
        VisitResult result = traverser.visit(order, processor);
        assertEquals(List.of("/byKey/a~1b~0/age", "/labels/", "/labels//0", "/users/0/age"), result.findings().stream().map(Finding::path).sorted().toList());
        assertEquals(java.util.Set.copyOf(processor.validate(order)), java.util.Set.copyOf(result.findings()));
    }

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Constraint(validatedBy = RangeValidator.class)
    public @interface Ordered {
        String message() default "Invalid range";

        Class<?>[] groups() default {};

        Class<? extends Payload>[] payload() default {};
    }

    @Ordered
    public static class Range {
        public int start = 2;
        public int end   = 1;
    }

    public static class RangeValidator implements ConstraintValidator<Ordered, Range> {
        @Override
        public boolean isValid(Range range, ConstraintValidatorContext context) {
            return range.start <= range.end;
        }
    }

    @Test
    void classLevelConstraintUsesTheBeanRoot() {
        Range range = new Range();
        VisitResult result = BeanTraverser.of(BeanProvider.of(Range.class)).visit(range, processor);
        assertEquals(new Violation("", null, "Ordered", "Invalid range"), result.firstError());
        range.end = 3;
        assertTrue(processor.validate(range).isEmpty());
    }

    static class Node {
        @Valid
        public Node   next;
        @NotBlank
        public String name;
    }

    @Test
    void directValidationNeedsNoSchemaOrTreeConversionForCycles() {
        Node node = new Node();
        node.next = node;
        List<Violation> violations = processor.validate(node);
        assertEquals(1, violations.size());
        assertEquals("/name", violations.get(0).path());
    }
}
