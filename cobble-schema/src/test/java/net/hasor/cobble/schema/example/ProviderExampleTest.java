/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.example;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.SchemaProvider;
import net.hasor.cobble.schema.provider.bean.BeanProvider;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.provider.openapi.OpenApiProvider;
import net.hasor.cobble.schema.provider.xsd.XsdProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.bean.BeanTraverser;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ProviderExampleTest {
    public static class Signup {
        @NotBlank
        public String name;
        @Min(18)
        public int    age;
    }

    /** 从 Java 类型产生声明，既能校验 Bean，也能校验请求正文。 */
    @Test
    void useBeanAnnotationsForBeanAndJson() {
        Type model = BeanProvider.of(Signup.class);
        Signup signup = new Signup();
        signup.name = "小林";
        signup.age = 16;
        var validate = ValidateProcessor.validate();
        var result = BeanTraverser.of(model).visit(signup, validate);
        assertEquals("/age", result.findings().get(0).path());

        String request = """
                {"name":"小林","age":18}
                """;
        assertTrue(JsonTraverser.of(model).visit(request, validate).isValid());

        Schema schema = new Schema("Signup");
        schema.setRootType(model);
        String document = new JsonSchemaProvider().encode(schema);
        assertTrue(document.contains("minimum"));
    }

    /** 将手工构建的同一份模型写成三种文件。目录由 JUnit 提供。 */
    @Test
    void writeSchemaFiles(@TempDir Path dir) throws IOException {
        Structure order = new Structure("Order");
        order.addProperty("id", BasicType.INTEGER).setRequired(true);
        order.addProperty("note", BasicType.STRING);
        Schema schema = new Schema("shop");
        schema.setRootType(order);
        schema.freeze();

        Files.writeString(dir.resolve("order.schema.json"), new JsonSchemaProvider().encode(schema));
        Files.writeString(dir.resolve("openapi.json"), new OpenApiProvider("Order").encode(schema));
        Files.writeString(dir.resolve("order.xsd"), new XsdProvider("Order").encode(schema));

        String document = Files.readString(dir.resolve("order.xsd"));
        Schema restored = new XsdProvider("Order").decode(document);
        assertTrue(restored.getProperty("id").isRequired());
    }

    /** 在三种规范之间转换。源格式负责读取，目标格式负责输出。 */
    @Test
    void convertBetweenFormats() {
        String source = """
                {"type":"object","properties":{"id":{"type":"integer"}},"required":["id"]}
                """;
        SchemaProvider json = new JsonSchemaProvider();
        SchemaProvider api = new OpenApiProvider("Order");
        SchemaProvider xsd = new XsdProvider("Order");
        String openApiDocument = api.encode(json.decode(source));
        String xsdDocument = xsd.encode(api.decode(openApiDocument));
        String jsonDocument = json.encode(xsd.decode(xsdDocument));

        for (Schema model : List.of(api.decode(openApiDocument), xsd.decode(xsdDocument), json.decode(jsonDocument))) {
            assertTrue(model.getProperty("id").isRequired());
            assertFalse(TreeTraverser.of(model).visit(Map.of(), ValidateProcessor.validate()).isValid());
        }
    }

    /** 目录没有根类型时，按名称选择本次要使用的结构。 */
    @Test
    void selectAnEntryFromACatalog() {
        Schema catalog = new Schema("requests");
        Structure lookup = new Structure("Lookup");
        lookup.addProperty("id", BasicType.INTEGER).setRequired(true);
        catalog.addStructure(lookup);
        catalog.addType("Token", BasicType.STRING);
        catalog.freeze();

        var visitor = TreeTraverser.of(catalog);
        var validate = ValidateProcessor.validate();
        assertTrue(visitor.visitAt("Lookup", Map.of("id", 12), validate).isValid());
        assertFalse(visitor.visitAt("Lookup", Map.of(), validate).isValid());
        assertTrue(visitor.visitAt("Token", "abc", validate).isValid());
    }
}
