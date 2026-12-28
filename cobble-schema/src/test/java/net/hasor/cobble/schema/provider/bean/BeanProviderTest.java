/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import javax.validation.constraints.*;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;
import net.hasor.cobble.schema.traverse.bean.BeanTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BeanProviderTest {
    static VisitResult validateBean(Type schema, Object bean) {
        return BeanTraverser.of(schema).visit(bean, ValidateProcessor.validate());
    }

    static VisitResult validateJson(Schema schema, Object data) {
        return TreeTraverser.of(schema).visit(data, ValidateProcessor.validate());
    }

    static class Node<T> {
        @NotNull
        private T             value;
        private List<Node<T>> children;

        public T getValue() {
            return value;
        }

        public List<Node<T>> getChildren() {
            return children;
        }
    }

    static class User {
        @NotNull
        @Size(min = 2, max = 5)
        private final String                    name;
        @Min(18)
        @Max(120)
        private final int                       age;
        private final Node<Integer>             node;
        private final Map<String, List<String>> labels;

        public User(String name, int age, Node<Integer> node, Map<String, List<String>> labels) {
            this.name = name;
            this.age = age;
            this.node = node;
            this.labels = labels;
        }

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }

        public Node<Integer> getNode() {
            return node;
        }

        public Map<String, List<String>> getLabels() {
            return labels;
        }
    }

    record Point(int x, int y) {
    }

    static class Extras {
        @Pattern(regexp = "[a-z]+")
        private final String           code;
        private final Optional<String> nickname;
        private final byte[]           avatar;
        private final UUID             id;
        private final LocalDate        birthday;
        private final Instant          createdAt;

        public Extras(String code, Optional<String> nickname, byte[] avatar, UUID id, LocalDate birthday, Instant createdAt) {
            this.code = code;
            this.nickname = nickname;
            this.avatar = avatar;
            this.id = id;
            this.birthday = birthday;
            this.createdAt = createdAt;
        }

        public String getCode() {
            return code;
        }

        public Optional<String> getNickname() {
            return nickname;
        }

        public byte[] getAvatar() {
            return avatar;
        }

        public UUID getId() {
            return id;
        }

        public LocalDate getBirthday() {
            return birthday;
        }

        public Instant getCreatedAt() {
            return createdAt;
        }
    }

    @Test
    void beanDescribesPropertiesFromGettersWithConstraints() {
        Type schema = BeanProvider.of(User.class);
        var properties = JsonSchemaProvider.toMap(schema).get("properties");
        assertEquals("string", ((Map<?, ?>) ((Map<?, ?>) properties).get("name")).get("type"));
        assertEquals(new java.math.BigDecimal(18), ((Map<?, ?>) ((Map<?, ?>) properties).get("age")).get("minimum"));
        assertTrue(((List<?>) JsonSchemaProvider.toMap(schema).get("required")).contains("name"));
        assertTrue(JsonSchemaProvider.toMap(schema).containsKey("$defs"));
    }

    @Test
    void recursiveGenericBeanRoundTripsThroughJsonAndBeanTraversal() {
        Type schema = BeanProvider.of(User.class);
        assertTrue(validateBean(schema, new User("A😀", 18, node(1, null), Map.of("a", List.of("abc")))).isValid());
        var result = net.hasor.cobble.schema.traverse.json.JsonTraverser.of(JsonSchemaRoundTrip.of(schema)).visit("""
                {"name":"😀","age":121,"node":{"value":1,"children":[{"value":"bad"}]},"labels":{"a/b~":["x",2]}}
                """, ValidateProcessor.validate());
        assertEquals(List.of("/name", "/age", "/node/children/0/value", "/labels/a~1b~0/1"), result.findings().stream().map(f -> f.path()).toList());
        assertFalse(validateBean(schema, new User("x", 18, null, null)).isValid());
        assertFalse(validateJson(JsonSchemaRoundTrip.of(schema), Map.of()).isValid());
    }

    static class JsonSchemaRoundTrip {
        static Schema of(Type structure) {
            return net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider.read(JsonSchemaProvider.write(structure));
        }
    }

    static Node<Integer> node(Integer value, List<Node<Integer>> children) {
        Node<Integer> instance = new Node<>();
        instance.value = value;
        instance.children = children;
        return instance;
    }

    @Test
    void recordsMapFromComponents() {
        Type schema = BeanProvider.of(Point.class);
        assertEquals(Map.of("type", "object", "properties", Map.of("x", Map.of("type", "integer"), "y", Map.of("type", "integer"))), JsonSchemaProvider.toMap(schema));
        assertTrue(validateBean(schema, new Point(1, 2)).isValid());
        assertTrue(validateBean(schema, new Point(1, -2)).isValid());
    }

    @Test
    void specialJavaTypesMapWithFormatsAndEncodings() {
        Type schema = BeanProvider.of(Extras.class);
        var properties = (Map<?, ?>) JsonSchemaProvider.toMap(schema).get("properties");
        assertEquals("string", ((Map<?, ?>) properties.get("avatar")).get("type"));
        assertEquals("base64", ((Map<?, ?>) properties.get("avatar")).get("contentEncoding"));
        assertEquals("date", ((Map<?, ?>) properties.get("birthday")).get("format"));
        assertEquals("date-time", ((Map<?, ?>) properties.get("createdAt")).get("format"));
        var pattern = java.util.regex.Pattern.compile((String) ((Map<?, ?>) properties.get("code")).get("pattern"));
        assertTrue(pattern.matcher("abc").find());
        assertFalse(pattern.matcher("abc\n").find());
        assertFalse(pattern.matcher("1abc").find());
        assertTrue(((Map<?, ?>) properties.get("nickname")).containsKey("anyOf"));

        Extras extras = new Extras("abc", Optional.of("nick"), new byte[] { 1, 2, 3 }, UUID.fromString("00000000-0000-0000-0000-000000000001"), LocalDate.of(2020, 1, 1), Instant.parse("2020-01-01T00:00:00Z"));
        assertTrue(validateBean(schema, extras).isValid());
        var normalized = (Map<?, ?>) BeanTraverser.of(schema).visit(extras).data();
        assertEquals("AQID", normalized.get("avatar"));
        assertEquals("2020-01-01", normalized.get("birthday"));
        assertFalse(validateBean(schema, new Extras("ABC", Optional.empty(), new byte[0], UUID.randomUUID(), LocalDate.of(2020, 1, 1), Instant.now())).isValid());
    }

    @Test
    void numericRangesDeriveOnDemand() {
        Type plain = BeanProvider.of(Point.class);
        assertFalse(((Map<?, ?>) ((Map<?, ?>) JsonSchemaProvider.toMap(plain).get("properties")).get("x")).containsKey("minimum"));
        Type ranged = BeanProvider.of(Point.class, new BeanSemantics.Options(BeanSemantics.AccessorPolicy.GETTER_FIRST, true));
        assertEquals(new java.math.BigDecimal(-2147483648), ((Map<?, ?>) ((Map<?, ?>) JsonSchemaProvider.toMap(ranged).get("properties")).get("x")).get("minimum"));
    }

    static void endpoint(@Min(18) @NotNull int age, @Size(min = 2) String name) {
    }

    @Test
    void parameterConstraintsApplyToTheCompiledSchema() throws NoSuchMethodException {
        var parameters = getClass().getDeclaredMethod("endpoint", int.class, String.class).getParameters();
        Type ageSchema = BeanProvider.of(parameters[0]);
        assertEquals(new java.math.BigDecimal(18), JsonSchemaProvider.toMap(ageSchema).get("minimum"));
        Type nameSchema = BeanProvider.of(parameters[1]);
        assertEquals(new java.math.BigDecimal(2), JsonSchemaProvider.toMap(nameSchema).get("minLength"));
    }

    @Test
    void skipAnnotationProjectionForTypesFieldsAndParameters() throws ReflectiveOperationException {
        BeanSemantics.Options options = BeanSemantics.Options.defaults().withoutValidationAnnotations();
        Type model = BeanProvider.of(AnnotatedInput.class, options);
        assertTrue(validateBean(model, new AnnotatedInput()).isValid());
        var field = AnnotatedInput.class.getField("comments");
        assertTrue(validateBean(BeanProvider.of(field, options), List.of(" ")).isValid());
        assertFalse(validateBean(BeanProvider.of(field), List.of(" ")).isValid());
        var parameter = getClass().getDeclaredMethod("endpoint", int.class, String.class).getParameters()[0];
        assertTrue(validateBean(BeanProvider.of(parameter, options), 10).isValid());
        assertFalse(TreeTraverser.of(BeanProvider.of(parameter, options)).visit("10", new ValidateProcessor()).isValid());
    }

    static class Unrelated {
        @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
        @interface NotNull {
        }

        @NotNull
        public String name;
    }

    @Test
    void unrelatedAnnotationNamesAreIgnored() {
        assertTrue(validateBean(BeanProvider.of(Unrelated.class), new Unrelated()).isValid());
    }

    public static class Parent {
        @NotNull
        public String id = "ok";
    }

    public static class AnnotatedInput extends Parent {
        @NotNull
        public String getName() {
            return null;
        }

        @NotBlank
        public String                 blank;
        @NotEmpty
        public Map<String, String>    labels   = Map.of();
        @Size(min = 2)
        public Map<String, String>    tags     = Map.of("a", "a");
        public List<@NotBlank String> comments = List.of("  ");
        @Pattern(regexp = "[A-Z]+")
        public String                 code     = "1A2";
        @Null
        public String                 removed  = "a";
        @Min(18)
        public int                    age      = 15;
    }

    @Test
    void inheritedMembersGettersAndContainerElementsFollowTheSameRules() {
        VisitResult result = validateBean(BeanProvider.of(AnnotatedInput.class), new AnnotatedInput());
        assertEquals(List.of("/age", "/blank", "/code", "/comments/0", "/labels", "/name", "/removed", "/tags"), result.findings().stream().map(f -> f.path()).sorted().toList());
    }

    public static class FieldInput {
        public int age = 18;

        public int getAge() {
            return -1;
        }
    }

    @Test
    void fieldPolicyAppliesToBothCompilationAndReading() {
        var fields = new BeanSemantics.Options(BeanSemantics.AccessorPolicy.FIELDS_ONLY, false);
        var type = BeanProvider.of(FieldInput.class, fields);
        assertEquals(Map.of("age", new java.math.BigDecimal(18)), BeanTraverser.of(type, fields.fieldsOnly()).visit(new FieldInput()).data());
    }

    static class Base<T> {
        public String hidden = "base";

        public T getData() {
            return null;
        }

        public String getCode() {
            return "base";
        }
    }

    static class Child extends Base<Integer> {
        private final String hidden = "child";
        protected     int    code   = 7;
    }

    @Test
    void eachClassSelectsItsOwnMembersBeforeInheritedPropertiesAreMerged() {
        Type type = BeanProvider.of(Child.class);
        Map<?, ?> properties = (Map<?, ?>) JsonSchemaProvider.toMap(type).get("properties");
        assertEquals("integer", ((Map<?, ?>) properties.get("data")).get("type"));
        assertEquals("integer", ((Map<?, ?>) properties.get("code")).get("type"));
        assertEquals(Map.of("hidden", "base", "code", new java.math.BigDecimal(7)), BeanTraverser.of(type).visit(new Child()).data());
    }
}
