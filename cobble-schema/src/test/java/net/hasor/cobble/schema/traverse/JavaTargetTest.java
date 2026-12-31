/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.IntStream;
import net.hasor.cobble.schema.provider.bean.BeanProperty;
import net.hasor.cobble.schema.provider.bean.BeanSemantics;
import net.hasor.cobble.schema.provider.bean.TestMetadataResolver;
import net.hasor.cobble.schema.provider.bean.TestMetadataResolver.SchemaIgnore;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.types.AnyType;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.EnumElement;
import net.hasor.cobble.schema.traverse.bean.BeanTraverser;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JavaTargetTest {
    private final JsonTraverser reader = JsonTraverser.of(new AnyType());

    public static class User {
        public        int          id;
        public        String       name  = "anonymous";
        public        List<String> roles;
        public final  int          fixed = 3;
        public static int          shared;

        public void setName(String name) {
            this.name = name == null ? null : name.strip();
        }

        public void setInvalid(String name) {
            throw new IllegalArgumentException("property rejected");
        }
    }

    private enum State {
        PAID,
        PENDING
    }

    private static class Order {
        public    State  state;
        private   String label;
        private   String internal;
        protected String hidden;
        @SchemaIgnore
        public    String secret;

        private Order() {
        }

        public void setLabel(String label) {
            this.label = label;
        }

        private void setInternal(String internal) {
            this.internal = internal;
        }

        @SchemaIgnore
        public String getToken() {
            return internal;
        }

        public void setToken(String token) {
            this.internal = token;
        }

        @SchemaIgnore
        public void setCredential(String credential) {
            this.internal = credential;
        }
    }

    @Test
    void nonPublicBeansAcceptOnlyPublicWritableMembers() {
        JavaTarget<Order> target = new JavaTarget<>(Order.class, TestMetadataResolver.options());
        Order order = reader.visit("""
                {"state":"PAID","label":"paid"}
                """).output().to(target);
        assertEquals(State.PAID, order.state);
        assertEquals("paid", order.label);
        for (String name : List.of("internal", "hidden", "secret", "token", "Token", "credential")) {
            DataTree input = reader.visit(Map.of(name, "x")).output();
            assertEquals("/" + name, assertThrows(DataMappingException.class, () -> input.to(target)).path());
        }
    }

    @Test
    void bindingsCannotOverrideIgnoredProperties() {
        var target = new JavaTarget<>(Order.class, TestMetadataResolver.options()).bind("key/id", "token").list();
        DataTree input = reader.visit(List.of(Map.of("key/id", "x"))).output();
        DataMappingException failure = assertThrows(DataMappingException.class, () -> input.to(target));
        assertEquals("/0/key~1id", failure.path());
        assertEquals(Order.class, failure.targetType());
    }

    @Test
    void explicitBindingsUseJavaNamesAndRespectReadOnlyAccess() {
        var options = BeanSemantics.Options.defaults().addResolver(new TestMetadataResolver() {
            @Override
            public void resolveAccess(BeanProperty property) {
                if ("id".equals(property.getJavaName())) {
                    property.setAccess(BeanProperty.Access.READ_ONLY);
                } else if ("name".equals(property.getJavaName())) {
                    property.setName("display");
                }
            }
        });
        var target = new JavaTarget<>(User.class, options).bind("alias", "name").bind("key", "id");
        assertEquals("Ada", reader.visit(Map.of("display", "Ada")).output().to(target).name);
        assertEquals("Ada", reader.visit(Map.of("alias", "Ada")).output().to(target).name);
        for (String name : List.of("id", "key", "name")) {
            DataTree input = reader.visit(Map.of(name, name.equals("name") ? "Ada" : 1)).output();
            assertEquals("/" + name, assertThrows(DataMappingException.class, () -> input.to(target)).path());
        }
    }

    private static class Counts extends Owner<Object> {
        public List<Integer> totals;
    }

    @Test
    void metadataCanNarrowTheWriteTypeButCannotBreakGenericAssignments() throws NoSuchFieldException {
        var strings = User.class.getField("roles").getGenericType();
        var options = BeanSemantics.Options.defaults().addResolver(new TestMetadataResolver() {
            @Override
            public void resolveAccess(BeanProperty property) {
                property.setType(property.getJavaName().equals("value") ? Integer.class : strings);
            }
        });
        var target = new JavaTarget<>(Counts.class, options);
        assertEquals(3, reader.visit(Map.of("value", 3)).output().to(target).getValue());
        DataTree invalid = reader.visit(Map.of("totals", List.of("text"))).output();
        assertEquals("/totals", assertThrows(DataMappingException.class, () -> invalid.to(target)).path());
    }

    @Test
    void selectedEntryRetainsDeclarationsEvenForEmptyOrReplacedValues() {
        Schema document = new Schema("entries");
        ArrayType ids = new ArrayType(BasicType.INTEGER);
        document.addType("ids", ids);
        document.setRootType(BasicType.STRING);
        JsonTraverser catalog = JsonTraverser.of(document);
        DataTree empty = catalog.visitAt("ids", "[]").output();
        assertSame(ids, empty.type());
        assertEquals(List.of(), empty.to(new JavaTarget<>(Integer.class).list()));
        DataTree numbers = catalog.visitAt("ids", "[10]").output();
        assertEquals(List.of(BigInteger.TEN), numbers.to(new JavaTarget<>(Number.class).list()));
        assertInstanceOf(AnyType.class, new VisitResult(Map.of(), List.of(), false).output().type());
        DataTree replaced = catalog.visitAt("ids", "[1]", (Transformer) (at, v, p, c, edit) -> edit.replace("done")).output();
        assertSame(ids, replaced.type());
        assertEquals("done", replaced.to(new JavaTarget<>(String.class)));
        assertThrows(DataMappingException.class, () -> replaced.to(new JavaTarget<>(Integer.class).list()));
    }

    @Test
    void aliasesAreReusableAcrossNestedCollectionsMapsAndBeanArrays() {
        JavaTarget<User> plain = new JavaTarget<>(User.class);
        JavaTarget<User> renamed = plain.bind("@id", "id");
        DataTree one = reader.visit("{\"@id\":1,\"name\":\" Ada \"}").output();
        assertThrows(DataMappingException.class, () -> one.to(plain));
        assertEquals("Ada", one.to(renamed).name);
        String value = one.to(new JsonTarget());
        DataTree rows = reader.visit("[" + value + "]").output();
        User[] array = rows.to(new JavaTarget<>(User[].class).bind("@id", "id"));
        assertEquals(1, array[0].id);
        List<User> list = rows.to(renamed.list());
        list.get(0).id = 9;
        assertEquals(1, rows.to(renamed.list()).get(0).id);
        DataTree groups = reader.visit("{\"a\":[" + value + "],\"b\":[],\"c\":[null]}").output();
        Map<String, List<User>> result = groups.to(renamed.list().map());
        assertEquals(List.of("a", "b", "c"), new ArrayList<>(result.keySet()));
        assertEquals("Ada", result.get("a").get(0).name);
        assertTrue(result.get("b").isEmpty());
        assertNull(result.get("c").get(0));
        List<Map<String, User>> reverse = reader.visit("[{\"key\":" + value + "}]").output().to(renamed.map().list());
        assertEquals(1, reverse.get(0).get("key").id);
        assertThrows(IllegalArgumentException.class, () -> new JavaTarget<>(List.class));
        assertThrows(IllegalArgumentException.class, () -> new JavaTarget<>(Map.class));
    }

    public static class Owner<T> {
        private T value;

        public void setValue(T value) {
            this.value = value;
        }

        public T getValue() {
            return value;
        }
    }

    public static class Group extends Owner<User> {
        public List<Map<String, List<User>>> groups;
        public Owner<User>                   nested;
        public int[]                         ages;
        public Set<String>                   names;
    }

    private void receive(Owner<Map<String, List<Order[]>>> orders) {
    }

    @Test
    void parameterTargetAppliesMetadataThroughGenericPropertiesAndContainers() throws NoSuchMethodException {
        var parameter = JavaTargetTest.class.getDeclaredMethod("receive", Owner.class).getParameters()[0];
        var target = JavaTarget.forParameter(parameter, TestMetadataResolver.options());
        DataTree data = reader.visit("""
                {"value":{"orders":[[{"state":"PAID"}]]}}
                """).output();
        Owner<?> owner = assertInstanceOf(Owner.class, data.to(target));
        List<?> orders = (List<?>) ((Map<?, ?>) owner.getValue()).get("orders");
        assertEquals(State.PAID, assertInstanceOf(Order[].class, orders.get(0))[0].state);
        DataTree hidden = reader.visit("""
                {"value":{"orders":[[{"secret":"private"}]]}}
                """).output();
        assertEquals("/value/orders/0/0/secret", assertThrows(DataMappingException.class, () -> hidden.to(target)).path());
        DataTree invalid = reader.visit("""
                {"value":{"orders":[[{"state":"UNKNOWN"}]]}}
                """).output();
        assertEquals("/value/orders/0/0/state", assertThrows(DataMappingException.class, () -> invalid.to(target)).path());
    }

    @Test
    void bindsNestedAndInheritedGenericProperties() {
        DataTree tree = reader.visit("""
                {"value":{"id":1}, "nested":{"value":{"name":"Ada"}},
                 "groups":[{"users":[{"roles":["admin"]}]}],"ages":[2,3],"names":["A","B","A"]}
                """).output();
        Group group = tree.to(new JavaTarget<>(Group.class));
        assertEquals(1, group.getValue().id);
        assertEquals("Ada", group.nested.getValue().name);
        assertEquals(List.of("admin"), group.groups.get(0).get("users").get(0).roles);
        assertArrayEquals(new int[] { 2, 3 }, group.ages);
        assertEquals(List.of("A", "B"), new ArrayList<>(group.names));
    }

    @Test
    void distinguishesMissingNullAndUnwritableProperties() {
        JavaTarget<User> user = new JavaTarget<>(User.class);
        assertEquals("anonymous", reader.visit("{}").output().to(user).name);
        assertNull(reader.visit("{\"name\":null}").output().to(user).name);
        assertNull(reader.visit("null").output().to(user));
        for (String key : List.of("fixed", "shared", "missing", "invalid")) {
            DataTree data = reader.visit("{\"" + key + "\":\"text\"}").output();
            assertEquals("/" + key, assertThrows(DataMappingException.class, () -> data.to(user)).path());
        }
        DataTree twice = reader.visit("{\"id\":1,\"@id\":2}").output();
        DataMappingException clash = assertThrows(DataMappingException.class, () -> twice.to(user.bind("@id", "id")));
        assertEquals("/@id", clash.path());
        assertEquals(User.class, clash.targetType());
        assertTrue(clash.getMessage().contains("Multiple fields"));
    }

    @Test
    void errorsIncludeTheEscapedDataPointerAndTheJavaType() {
        JavaTarget<Map<String, List<User>>> groups = new JavaTarget<>(User.class).bind("@id", "id").list().map();
        for (String bad : List.of("2147483648", "1.2", "null", "\"7\"", "true", "[]")) {
            DataTree input = reader.visit("{\"a/b~c\":[{\"@id\":" + bad + "}]}").output();
            DataMappingException error = assertThrows(DataMappingException.class, () -> input.to(groups));
            assertEquals("/a~1b~0c/0/@id", error.path());
            assertTrue(error.getMessage().contains("#/a~1b~0c/0/@id"));
            assertEquals(int.class, error.targetType());
            assertTrue(input.to(new JsonTarget()).contains("@id"));
        }
    }

    @Test
    void scalarTargetsAndPrimitiveArraysPreserveValuesAndCheckRange() {
        assertEquals(7, reader.visit("7").output().to(new JavaTarget<>(int.class)));
        assertEquals(7L, reader.visit("7").output().to(new JavaTarget<>(Long.class)));
        assertEquals(new BigDecimal("7.50"), reader.visit("7.50").output().to(new JavaTarget<>(BigDecimal.class)));
        assertThrows(DataMappingException.class, () -> reader.visit("1e999").output().to(new JavaTarget<>(Double.class)));
        assertThrows(DataMappingException.class, () -> reader.visit("1e-999").output().to(new JavaTarget<>(Float.class)));
        assertArrayEquals(new int[] { 1, 2 }, reader.visit("[1,2]").output().to(new JavaTarget<>(int[].class)));
        assertArrayEquals(new String[] { "a", null }, reader.visit("[\"a\",null]").output().to(new JavaTarget<>(String[].class)));
        assertArrayEquals(new int[] { 3 }, reader.visit("[[3]]").output().to(new JavaTarget<>(int[][].class))[0]);
        assertThrows(DataMappingException.class, () -> reader.visit("[1,null]").output().to(new JavaTarget<>(int[].class)));
        BeanTraverser beans = BeanTraverser.of(new AnyType());
        assertArrayEquals(new byte[] { 1, 2, 3 }, beans.visit(new byte[] { 1, 2, 3 }).output().to(new JavaTarget<>(byte[].class)));
        LocalDate day = LocalDate.of(2026, 12, 30);
        assertEquals(day, beans.visit(day).output().to(new JavaTarget<>(LocalDate.class)));
    }

    @Test
    void typedValuesRoundTripThroughBeanTraversal() {
        BeanTraverser beans = BeanTraverser.of(new AnyType());
        for (Object value : List.of('x', UUID.randomUUID(), java.time.DayOfWeek.MONDAY, new Date(12345), java.time.Instant.EPOCH, java.time.OffsetDateTime.parse("2026-12-30T12:30:00+08:00"))) {
            assertEquals(value, beans.visit(value).output().to(new JavaTarget<>(value.getClass())));
        }
        assertTrue(reader.visit("true").output().to(new JavaTarget<>(boolean.class)));
        assertThrows(DataMappingException.class, () -> reader.visit("{}").output().to(new JavaTarget<>(Date.class)));
        assertThrows(DataMappingException.class, () -> reader.visit("\"not-a-day\"").output().to(new JavaTarget<>(java.time.DayOfWeek.class)));
    }

    @Test
    void numericEnumValuesRoundTripWithoutFallingBackToTheJavaName() {
        var options = BeanSemantics.Options.defaults().addResolver(new TestMetadataResolver() {
            @Override
            public EnumElement resolveEnum(Field source, EnumElement target) {
                return new EnumElement(target.getName(), source.getName().equals("PAID") ? 1 : 0);
            }
        });
        JavaTarget<State> target = new JavaTarget<>(State.class, options);
        DataTree data = BeanTraverser.of(new AnyType(), options).visit(State.PAID).output();
        assertEquals(BigDecimal.ONE, data.root());
        assertEquals(State.PAID, data.to(target));
        assertEquals(State.PENDING, reader.visit("0").output().to(target));
        assertThrows(DataMappingException.class, () -> reader.visit("\"PAID\"").output().to(target));
    }

    @Test
    void oneTargetAndTreeCanBeUsedConcurrently() {
        DataTree tree = reader.visit("[[{\"id\":7}]]").output();
        JavaTarget<List<List<User>>> target = new JavaTarget<>(User.class).list().list();
        IntStream.range(0, 32).parallel().forEach(i -> assertEquals(7, tree.to(target).get(0).get(0).id));
    }
}
