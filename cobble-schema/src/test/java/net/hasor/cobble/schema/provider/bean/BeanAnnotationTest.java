/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.bean.TestMetadataResolver.Description;
import net.hasor.cobble.schema.provider.bean.TestMetadataResolver.SchemaIgnore;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.provider.openapi.OpenApiProvider;
import net.hasor.cobble.schema.struct.types.AnyType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.DataMappingException;
import net.hasor.cobble.schema.traverse.JavaTarget;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.bean.BeanTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BeanAnnotationTest {
    private final BeanSemantics.Options metadata = TestMetadataResolver.options();

    @Description("${address:Address}")
    static class Address {
        @Description("City")
        @NotNull
        public String city = "Guangzhou";
        @SchemaIgnore
        @NotNull
        public String secret;
    }

    static class Delivery {
        @Description("Send to")
        public Address destination;
        @Description("Invoice to")
        public Address billing;
    }

    @Description("Find address")
    Address lookup(@Description("Search area") Address address) {
        return address;
    }

    @Description("List cities")
    @Size(min = 1)
    List<@Size(min = 2) String> cities() {
        return List.of("Guangzhou");
    }

    void clear() {
    }

    @Test
    void descriptionsStayLocalToEachReferenceAndReachOpenApi() {
        var model = (StructureType) BeanProvider.of(Delivery.class, metadata);
        var destination = model.getStructure().getProperty("destination");
        var billing = model.getStructure().getProperty("billing");
        assertEquals("Send to", destination.getDescription());
        assertEquals("Invoice to", billing.getDescription());
        var json = JsonSchemaProvider.toMap(model);
        var definition = (Map<?, ?>) ((Map<?, ?>) json.get("$defs")).values().iterator().next();
        assertEquals("${address:Address}", definition.get("description"));
        assertEquals(List.of("city"), definition.get("required"));
        assertEquals(Map.of("city", Map.of("type", "string", "description", "City")), definition.get("properties"));
        for (var format : List.of(json, (Map<?, ?>) OpenApiProvider.toComponent("Delivery", model))) {
            var properties = (Map<?, ?>) format.get("properties");
            var to = (Map<?, ?>) properties.get("destination");
            var bill = (Map<?, ?>) properties.get("billing");
            assertEquals("Send to", to.get("description"));
            assertEquals("Invoice to", bill.get("description"));
            assertNotNull(to.get("$ref"));
            assertEquals(to.get("$ref"), bill.get("$ref"));
        }
    }

    @Test
    void explicitMemberDescriptionOverridesTheTypeEvenWithoutValidationAnnotations() throws Exception {
        var options = metadata.withoutValidationAnnotations();
        var method = getClass().getDeclaredMethod("lookup", Address.class);
        assertEquals("Find address", method.getAnnotation(Description.class).value());
        var schema = BeanProvider.of(method.getParameters()[0], options);
        assertEquals("Search area", schema.getDescription());
        assertFalse(JsonSchemaProvider.toMap(schema).containsKey("required"));
        assertEquals(Map.of("city", Map.of("type", "string", "description", "City")), JsonSchemaProvider.toMap(schema).get("properties"));
        assertEquals("Invoice to", BeanProvider.of(Delivery.class.getField("billing"), metadata).getDescription());
        assertEquals("${address:Address}", BeanProvider.of(Address.class, metadata).getDescription());
    }

    @Test
    void returnTypeKeepsItsOwnDescriptionAndConstraints() throws Exception {
        var lookup = getClass().getDeclaredMethod("lookup", Address.class);
        var result = BeanProvider.ofReturnType(lookup, metadata);
        assertEquals("${address:Address}", result.getDescription());
        assertEquals(JsonSchemaProvider.toMap(BeanProvider.of(Address.class, metadata)), JsonSchemaProvider.toMap(result));
        var clear = getClass().getDeclaredMethod("clear");
        assertEquals(Map.of("type", "null"), JsonSchemaProvider.toMap(BeanProvider.ofReturnType(clear, metadata)));
    }

    @Test
    void returnTypeProjectsMethodAndElementConstraintsTogether() throws Exception {
        var method = getClass().getDeclaredMethod("cities");
        var result = BeanProvider.ofReturnType(method, metadata);
        var traverser = BeanTraverser.of(result, metadata);
        assertTrue(traverser.visit(cities(), ValidateProcessor.validate()).isValid());
        assertFalse(traverser.visit(List.of(), ValidateProcessor.validate()).isValid());
        assertFalse(traverser.visit(List.of("X"), ValidateProcessor.validate()).isValid());
        var options = metadata.withoutValidationAnnotations();
        var unvalidated = BeanProvider.ofReturnType(method, options);
        assertEquals(Map.of("type", "array", "items", Map.of("type", "string")), JsonSchemaProvider.toMap(unvalidated));
    }

    interface Session {
        @SchemaIgnore
        String getToken();
    }

    static class Parent {
        @SchemaIgnore
        private final String password = "secret";
        public        String internal = "private";

        public String getPassword() {
            return password;
        }
    }

    static class User extends Parent implements Session {
        @Description("Name")
        public String  name     = "field";
        public String  token    = "secret";
        @SchemaIgnore
        public String  internal = "private";
        public boolean enabled;

        @Override
        public String getPassword() {
            throw new AssertionError("An ignored property must never be read");
        }

        @Override
        public String getToken() {
            throw new AssertionError("Ignored on interface");
        }

        @SchemaIgnore
        public boolean isEnabled() {
            throw new AssertionError("Ignored on getter");
        }

        @Description("Display name")
        public String getName() {
            return "getter";
        }
    }

    @Test
    void exclusionsApplyBeforeReadingAcrossAccessPoliciesAndInheritance() {
        for (var policy : BeanSemantics.AccessorPolicy.values()) {
            var options = new BeanSemantics.Options(policy, false).addResolver(new TestMetadataResolver());
            var model = BeanProvider.of(User.class, options);
            String label = options.fieldsOnly() ? "Name" : "Display name";
            String value = options.fieldsOnly() ? "field" : "getter";
            assertEquals(Map.of("name", Map.of("type", "string", "description", label)), JsonSchemaProvider.toMap(model).get("properties"));
            assertEquals(Map.of("name", value), BeanTraverser.of(model, options).visit(new User()).data());
            assertEquals(List.of(Map.of("name", value)), BeanTraverser.of(new AnyType(), options).visit(List.of(new User())).data());
        }
    }

    record Entry(@Description("Public address") Address address, @SchemaIgnore @NotNull String key) {
    }

    @Test
    void recordAndNestedBeanExcludeIgnoredMembersFromBothDataAndConstraints() {
        var model = BeanProvider.of(Entry.class, metadata);
        var fields = (Map<?, ?>) JsonSchemaProvider.toMap(model).get("properties");
        assertEquals(Set.of("address"), fields.keySet());
        assertEquals("Public address", ((Map<?, ?>) fields.get("address")).get("description"));
        var result = BeanTraverser.of(model, metadata).visit(new Entry(new Address(), "secret"), ValidateProcessor.validate());
        assertTrue(result.isValid());
        assertEquals(Map.of("address", Map.of("city", "Guangzhou")), result.data());
    }

    @Description("Tree")
    static class Node {
        @Description("Next")
        public Node   next;
        public String token;

        @SchemaIgnore
        public void setToken(String token) {
            this.token = token;
        }
    }

    @Test
    void recursiveReferencesKeepTheDescriptionOfEachProperty() {
        var tree = BeanProvider.of(Node.class, metadata);
        assertEquals("Tree", tree.getDescription());
        var json = JsonSchemaProvider.toMap(tree);
        var definition = (Map<?, ?>) ((Map<?, ?>) json.get("$defs")).values().iterator().next();
        assertEquals("Tree", definition.get("description"));
        assertEquals(Map.of("next", Map.of("$ref", json.get("$ref"), "description", "Next")), definition.get("properties"));
    }

    static class Credentials {
        @SchemaIgnore
        private String  URL;
        @SchemaIgnore
        private boolean isAdmin;
        public  String  name = "guest";

        public String getURL() {
            throw new AssertionError("Ignored URL");
        }

        public void setURL(String URL) {
            this.URL = URL;
        }

        public boolean isAdmin() {
            throw new AssertionError("Ignored flag");
        }

        public void setAdmin(boolean admin) {
            this.isAdmin = admin;
        }
    }

    @Test
    void exclusionsFollowTheActualGetterAndSetterNames() {
        var model = BeanProvider.of(Credentials.class, metadata);
        assertEquals(Set.of("name"), ((Map<?, ?>) JsonSchemaProvider.toMap(model).get("properties")).keySet());
        assertEquals(Map.of("name", "guest"), BeanTraverser.of(model, metadata).visit(new Credentials()).data());
        for (String name : List.of("admin", "Admin", "uRL", "URL")) {
            var tree = TreeTraverser.of(new AnyType()).visit(Map.of(name, name.endsWith("RL") ? "private" : true)).output();
            assertThrows(DataMappingException.class, () -> tree.to(new JavaTarget<>(Credentials.class, metadata)));
        }
    }

    static class Query<T> {
        public T value;
    }

    void query(Query<Long> request) {
    }

    @Test
    void bindingUsesTheSameParameterizedTypeAsTheSchema() throws Exception {
        var parameter = getClass().getDeclaredMethod("query", Query.class).getParameters()[0];
        var tree = TreeTraverser.of(BeanProvider.of(parameter, metadata)).visit(Map.of("value", 3)).output();
        var query = (Query<?>) tree.to(JavaTarget.forParameter(parameter, metadata));
        assertEquals(3L, query.value);
    }
}
