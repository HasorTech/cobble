/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.example;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.provider.openapi.OpenApiAttribute;
import net.hasor.cobble.schema.provider.xsd.XsdAttribute;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.*;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ModelExampleTest {
    /** 同一个地址定义可以出现在普通字段、数组元素和映射值中。 */
    @Test
    void findAllUsesOfCity() {
        Structure address = new Structure("Address");
        Property city = address.addProperty("city", BasicType.STRING);
        city.setRequired(true);

        Structure customer = new Structure("Customer");
        customer.addProperty("home", address);
        customer.addProperty("history", new ArrayType("LIST", new StructureType(address)));
        customer.addProperty("offices", new MapType(BasicType.STRING, new StructureType(address)));

        Schema schema = new Schema("shop");
        schema.addStructure(address);
        schema.setRootType(customer);
        schema.freeze();

        var paths = schema.findProperty("city").stream().map(hit -> hit.getPath().toString()).toList();
        assertEquals(List.of("home.city", "history[].city", "offices{}.city"), paths);
        assertSame(city, schema.getProperty("history[].city"));
        assertSame(city, schema.getProperty("offices{}.city"));
        assertEquals(3, schema.findPaths(city).size());

        var data = Map.of("history", List.of(Map.of("city", "杭州"), Map.of()));
        var result = TreeTraverser.of(schema).visit(data, ValidateProcessor.validate());
        assertEquals("/history/1/city", result.findings().get(0).path());
    }

    /** 约束放在派生类型上，供多个字段共享。枚举值使用业务编码。 */
    @Test
    void defineMoneyStatusAndNullableRemark() {
        BasicType money = new BasicType("Money", BasicType.DECIMAL);
        money.addConstraint(new Constraint("minimum", BigDecimal.ZERO));
        money.addConstraint(new Constraint("fractionDigits", 2));

        EnumType status = new EnumType(BasicType.STRING);
        status.addElement(new EnumElement("PENDING", "P"));
        status.addElement(new EnumElement("PAID", "Y"));

        Structure order = new Structure("Order");
        order.addProperty("price", money).setRequired(true);
        order.addProperty("discount", money);
        order.addProperty("status", status).setRequired(true);
        Schema remark = JsonSchemaProvider.read("""
                {"type":["string","null"]}
                """);
        order.addProperty("remark", remark.getRootType());

        var visitor = TreeTraverser.of(new StructureType(order));
        var validate = ValidateProcessor.validate();
        assertTrue(visitor.visit(Map.of("price", new BigDecimal("19.90"), "status", "Y"), validate).isValid());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("price", 1);
        data.put("status", "Y");
        data.put("remark", null);
        assertTrue(visitor.visit(data, validate).isValid());
        data.put("remark", 1);
        assertFalse(visitor.visit(data, validate).isValid());
        var bad = visitor.visit(Map.of("price", -1, "discount", new BigDecimal("0.001"), "status", "X"), validate);
        assertEquals(List.of("/discount", "/price", "/status"), bad.findings().stream().map(f -> f.path()).sorted().toList());
    }

    /** 同一个字段同时存放数据库列名和两套规范各自的扩展信息。 */
    @Test
    void readFieldAttributes() {
        Structure user = new Structure("User");
        Property id = user.addProperty("id", BasicType.INTEGER);
        id.setAttribute("db:column", "user_id");
        var apiName = new OpenApiAttribute<>("name", String.class);
        var xmlName = new XsdAttribute<>("name", String.class);
        apiName.set(id, "userId");
        xmlName.set(id, "UserID");

        Schema schema = new Schema("accounts");
        schema.setRootType(user);
        schema.freeze();

        assertEquals("user_id", id.getAttribute("db:column"));
        assertEquals("userId", apiName.get(id));
        assertEquals("UserID", xmlName.get(id));
        assertThrows(IllegalStateException.class, () -> id.setRequired(true));
    }

    /** 递归引用只声明一次，查询时可沿明确路径进入任意层。 */
    @Test
    void describeAnEmployeeHierarchy() {
        Structure employee = new Structure("Employee");
        Property name = employee.addProperty("name", BasicType.STRING);
        employee.addProperty("manager", employee);
        Schema schema = new Schema("company");
        schema.setRootType(employee);
        schema.freeze();

        assertSame(name, schema.getProperty("manager.manager.name"));
        assertEquals(3, schema.findProperty("name", 3).size());
    }

    /** 结构方法和独立存储过程都通过函数签名描述。 */
    @Test
    void describeMethodAndStoredProcedure() {
        Structure account = new Structure("Account");
        FunctionType quote = new FunctionType(BasicType.DECIMAL);
        quote.addParameter(new Parameter("currency", BasicType.STRING));
        account.addFunction(new Function("balance", quote));

        FunctionType transfer = new FunctionType(BasicType.VOID);
        transfer.addParameter(new Parameter("accountId", BasicType.INTEGER));
        transfer.addParameter(new Parameter("amount", BasicType.DECIMAL, ParameterMode.INOUT));
        transfer.addParameter(new Parameter("receipt", BasicType.STRING, ParameterMode.OUT));
        Schema schema = new Schema("bank");
        schema.setRootType(account);
        schema.addFunction(new Function("transfer", transfer));
        schema.freeze();

        assertSame(BasicType.DECIMAL, account.getFunctions("balance").get(0).getType().getReturnType());
        var signature = schema.getFunctions("transfer").get(0).getType();
        assertSame(BasicType.VOID, signature.getReturnType());
        assertEquals(ParameterMode.OUT, signature.getParameters().get(2).getMode());
    }
}
