/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.bean.TestMetadataResolver.Description;
import net.hasor.cobble.schema.provider.bean.TestMetadataResolver.SchemaIgnore;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.*;
import net.hasor.cobble.schema.struct.types.Parameter;
import net.hasor.cobble.schema.traverse.JavaTarget;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.bean.BeanTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BeanMetadataResolverTest {
    @Test
    void everyResolverMethodIsAbstract() {
        assertTrue(BeanMetadataResolver.class.isInterface());
        for (Method method : BeanMetadataResolver.class.getDeclaredMethods()) {
            assertTrue(Modifier.isAbstract(method.getModifiers()), method.toString());
        }
    }

    @Description("Catalog item")
    public static class Product {
        @Size(max = 4)
        public String name;
        public String id;
        public String token;
        public Object count;
        @SchemaIgnore
        public String internal;
    }

    @Test
    void resolversComposeInRegistrationOrderAndDoNotChangeOtherOptions() {
        var defaults = BeanSemantics.Options.defaults();
        var first = defaults.addResolver(new TestMetadataResolver() {
            @Override
            public void resolveAccess(BeanProperty property) {
                super.resolveAccess(property);
                property.setName("first_" + property.getName());
            }
        });
        var second = first.addResolver(new TestMetadataResolver() {
            @Override
            public void resolveAccess(BeanProperty property) {
                property.setName("second_" + property.getName());
            }
        });
        var product = new Product();
        product.name = "Book";
        product.internal = "private";
        var both = BeanProvider.of(Product.class, second);
        assertEquals("Catalog item", both.getDescription());
        assertEquals(Map.of("second_first_name", "Book"), BeanTraverser.of(both, second).visit(product).data());
        assertEquals(Map.of("first_name", "Book"), BeanTraverser.of(BeanProvider.of(Product.class, first), first).visit(product).data());
        var plain = BeanProvider.of(Product.class, defaults);
        assertNull(plain.getDescription());
        assertEquals(Map.of("name", "Book", "internal", "private"), BeanTraverser.of(plain).visit(product).data());
    }

    @Test
    void duplicateExternalNamesAreRejected() {
        var options = BeanSemantics.Options.defaults().addResolver(new TestMetadataResolver() {
            @Override
            public void resolveAccess(BeanProperty property) {
                property.setName("same");
            }
        });
        assertThrows(IllegalArgumentException.class, () -> BeanProvider.of(Product.class, options));
    }

    private static class CatalogResolver extends TestMetadataResolver {
        @Override
        public String resolveName(AnnotatedElement source, String name) {
            return source == Product.class ? "Item" : name;
        }

        @Override
        public void resolveAccess(BeanProperty property) {
            super.resolveAccess(property);
            if (property.getOwner() == Product.class) {
                switch (property.getJavaName()) {
                    case "id" -> property.setAccess(BeanProperty.Access.READ_ONLY);
                    case "token" -> property.setAccess(BeanProperty.Access.WRITE_ONLY);
                    case "name" -> property.setName("label");
                    case "count" -> property.setType(Integer.class);
                }
            }
        }

        @Override
        public void resolveProperty(BeanProperty source, Property target) {
            if (source.getJavaName().equals("name")) {
                target.setRequired(true);
                target.setAttribute("role", "title");
                target.addConstraint(new Constraint("minLength", 2));
            } else if (source.getJavaName().equals("count")) {
                target.setDefaultValue(1);
            }
        }

        @Override
        public void resolveStructure(Class<?> source, Structure target) {
            super.resolveStructure(source, target);
            if (source == Product.class) {
                target.setAttribute("displayField", target.getProperty("label").getName());
            }
        }
    }

    @Test
    void schemaAppliesMetadataToTheRenamedPropertyAndCombinesItWithValidationAnnotations() {
        var options = BeanSemantics.Options.defaults().addResolver(new CatalogResolver());
        var model = (StructureType) BeanProvider.of(Product.class, options);
        var item = model.getStructure();
        assertEquals("Item", item.getName());
        assertEquals("Catalog item", item.getDescription());
        assertEquals("label", item.getAttribute("displayField"));
        assertNull(item.getProperty("internal"));
        assertNull(item.getProperty("name"));
        var label = item.getProperty("label");
        assertTrue(label.isRequired());
        assertEquals("title", label.getAttribute("role"));
        var count = item.getProperty("count");
        assertEquals(java.math.BigDecimal.ONE, count.getDefaultValue());
        assertSame(BasicType.INTEGER, ((BasicType) count.getType()).getPrimitive());

        var traverser = TreeTraverser.of(model);
        assertFalse(traverser.visit(Map.of(), ValidateProcessor.validate()).isValid());
        assertFalse(traverser.visit(Map.of("label", "X"), ValidateProcessor.validate()).isValid());
        assertFalse(traverser.visit(Map.of("label", "Books"), ValidateProcessor.validate()).isValid());
        assertTrue(traverser.visit(Map.of("label", "Book"), ValidateProcessor.validate()).isValid());
        var customOnly = TreeTraverser.of(BeanProvider.of(Product.class, options.withoutValidationAnnotations()));
        assertTrue(customOnly.visit(Map.of("label", "Books"), ValidateProcessor.validate()).isValid());
        assertFalse(customOnly.visit(Map.of("label", "X"), ValidateProcessor.validate()).isValid());
    }

    @Test
    void aSecondUpperBoundDoesNotRemoveTheFirstOne() {
        var options = BeanSemantics.Options.defaults().addResolver(new TestMetadataResolver() {
            @Override
            public void resolveProperty(BeanProperty source, Property target) {
                if (source.getName().equals("name")) {
                    target.getType().addConstraint(new Constraint("maxLength", 8));
                }
            }
        });
        var check = TreeTraverser.of(BeanProvider.of(Product.class, options));
        assertTrue(check.visit(Map.of("name", "Book"), ValidateProcessor.validate()).isValid());
        assertFalse(check.visit(Map.of("name", "Books"), ValidateProcessor.validate()).isValid());
    }

    public static class Cart {
        public List<Product> items;
    }

    @Test
    void nestedBeansUseTheSameNamesAndAccessRulesInBothDirections() {
        var options = BeanSemantics.Options.defaults().addResolver(new CatalogResolver());
        var input = Map.of("items", List.of(Map.of("label", "Book", "token", "secret")));
        var model = BeanProvider.of(Cart.class, options);
        var cart = TreeTraverser.of(model).visit(input).output().to(new JavaTarget<>(Cart.class, options));
        var product = cart.items.get(0);
        assertEquals("Book", product.name);
        assertEquals("secret", product.token);
        product.id = "42";
        product.internal = "private";
        var output = BeanTraverser.of(model, options).visit(cart).data();
        assertEquals(Map.of("items", List.of(Map.of("label", "Book", "id", "42"))), output);
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE_USE)
    @interface ItemLabel {
        String value();
    }

    @Description("Product lookup")
    List<@ItemLabel("Product name") String> search(@Description("Search term") String text, String... tags) {
        return List.of();
    }

    @Test
    void methodAndParameterMetadataStaySeparateFromTheAnnotatedReturnType() throws Exception {
        var method = getClass().getDeclaredMethod("search", String.class, String[].class);
        var options = BeanSemantics.Options.defaults().addResolver(new TestMetadataResolver() {
            @Override
            public String resolveName(AnnotatedElement source, String name) {
                if (source instanceof java.lang.reflect.Parameter parameter) {
                    return parameter.isVarArgs() ? "filters" : "query";
                }
                return source instanceof Method ? "find" : name;
            }

            @Override
            public void resolveParameter(java.lang.reflect.Parameter source, Parameter target) {
                super.resolveParameter(source, target);
                if (!source.isVarArgs()) {
                    target.setDefaultValue("all");
                }
            }

            @Override
            public void resolveType(AnnotatedElement source, Type target) {
                super.resolveType(source, target);
                if (source instanceof AnnotatedType && source.isAnnotationPresent(ItemLabel.class)) {
                    target.setDescription(source.getAnnotation(ItemLabel.class).value());
                }
            }
        });
        var function = BeanProvider.ofMethod(method, options);
        assertEquals("find", function.getName());
        assertEquals("Product lookup", function.getDescription());
        var signature = function.getType();
        assertTrue(signature.isVariableArguments());
        assertEquals(List.of("query", "filters"), signature.getParameters().stream().map(Parameter::getName).toList());
        var query = signature.getParameters().get(0);
        assertEquals("Search term", query.getDescription());
        assertEquals("all", query.getDefaultValue());
        var result = (ArrayType) signature.getReturnType();
        assertNull(result.getDescription());
        assertEquals("Product name", result.getElementType().getDescription());
        assertNull(BeanProvider.of(String.class).getDescription());
    }

    enum State {
        @Description("Awaiting payment") NEW,
        PAID
    }

    @Test
    void enumMetadataRoundTripsThroughJsonSchemaAndNestedJavaContainers() {
        var options = BeanSemantics.Options.defaults().addResolver(new TestMetadataResolver() {
            @Override
            public EnumElement resolveEnum(Field source, EnumElement target) {
                var element = source.getName().equals("NEW") ? new EnumElement("Pending", "N") : new EnumElement("Paid", "P");
                return super.resolveEnum(source, element);
            }
        });
        var model = (EnumType) BeanProvider.of(State.class, options);
        assertEquals("N", model.getElement("Pending").getValue());
        var json = JsonSchemaProvider.toMap(model);
        assertEquals(List.of("N", "P"), json.get("enum"));
        var restored = (EnumType) JsonSchemaProvider.read(json).getRootType();
        assertEquals("Awaiting payment", restored.getElement("Pending").getDescription());
        assertEquals("P", restored.getElement("Paid").getValue());

        var states = Map.of("items", List.of(State.NEW, State.PAID));
        var result = BeanTraverser.of(new AnyType(), options).visit(states);
        assertEquals(Map.of("items", List.of("N", "P")), result.data());
        assertEquals(states, result.output().to(new JavaTarget<>(State.class, options).list().map()));
        assertEquals("NEW", BeanTraverser.of(new AnyType()).visit(State.NEW).data());
    }

    @Test
    void numericValuesAreReversibleAndUnambiguousAfterJsonNormalization() {
        var options = BeanSemantics.Options.defaults().addResolver(new TestMetadataResolver() {
            @Override
            public EnumElement resolveEnum(Field source, EnumElement target) {
                return new EnumElement(target.getName(), source.getName().equals("NEW") ? 1 : 2);
            }
        });
        var model = BeanProvider.of(State.class, options);
        var result = BeanTraverser.of(model, options).visit(State.NEW, ValidateProcessor.validate());
        assertTrue(result.isValid());
        assertEquals(java.math.BigDecimal.ONE, result.data());
        assertSame(State.NEW, result.output().to(new JavaTarget<>(State.class, options)));
        var ambiguous = options.addResolver(new TestMetadataResolver() {
            @Override
            public EnumElement resolveEnum(Field source, EnumElement target) {
                return new EnumElement(target.getName(), source.getName().equals("NEW") ? java.math.BigDecimal.ONE : 1);
            }
        });
        assertThrows(IllegalArgumentException.class, () -> BeanProvider.of(State.class, ambiguous));
    }

    static class Limits {
        @Min(18)
        public  int                                               quantity;
        @Size(min = 2)
        private String                                            code;
        public  Map<@Size(min = 2) String, List<@Min(3) Integer>> items;
        public  Optional<@Size(max = 4) String>                   note;

        @Size(max = 4)
        @Pattern(regexp = "A.*")
        @Pattern(regexp = ".*B")
        public String getCode() {
            return code;
        }
    }

    @Test
    void builtinResolverCombinesBothDeclarationsAndConstrainsContainerElements() {
        var options = new BeanSemantics.Options(BeanSemantics.AccessorPolicy.GETTER_FIRST, true);
        var schema = BeanProvider.of(Limits.class, options);
        var check = TreeTraverser.of(JsonSchemaProvider.read(JsonSchemaProvider.toMap(schema)));
        var valid = Map.of("code", "A12B", "items", Map.of("ab", List.of(3)), "quantity", 18, "note", "test");
        assertTrue(check.visit(valid, ValidateProcessor.validate()).isValid());
        var disabled = TreeTraverser.of(BeanProvider.of(Limits.class, options.withoutValidationAnnotations()));
        for (var data : List.of(Map.of("quantity", 17), Map.of("code", "A123B"), Map.of("code", "AA"), Map.of("code", "BB"), Map.of("items", Map.of("a", List.of(3))), Map.of("items", Map.of("ab", List.of(2))), Map.of("note", "12345"))) {
            assertFalse(check.visit(data, ValidateProcessor.validate()).isValid(), data.toString());
            assertTrue(disabled.visit(data, ValidateProcessor.validate()).isValid(), data.toString());
        }
    }
}
