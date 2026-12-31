---
slug: /guides/schema-bean-output
sidebar_position: 5
title: "对象映射"
description: "用 JSON Schema 解释 XML 中的属性和重复元素，将同一份数据映射到 Java Bean 并输出 JSON。"
keywords: ["Cobble", "Java 17", "cobble-schema", "映射为 Java Bean", "DataTree", "JavaTarget"]
---

## 输入 {#input}

```xml
<user id="7"><name>Ada</name><roles>reader</roles></user>
```

## 输出 {#result}

```text
7 Ada [reader]
{"@id":7,"name":"Ada","roles":["reader"]}
```

`XmlTraverser` 把属性 `id` 读为 `@id`。JSON Schema 声明 `roles` 为数组，单个元素也会保留为列表。`bind("@id", "id")` 只影响 Java 属性赋值，JSON 仍使用 `@id`。

## 处理 {#example}

`DataTree.to(target)` 的返回类型由 `DataTarget<T>` 的 `T` 决定。`JavaTarget<User>` 返回 `User`，`JsonTarget` 返回 `String`。两次转换共用一次遍历的结果。

保存为 `src/main/java/ReadUser.java`。

```java
import java.util.List;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.traverse.*;
import net.hasor.cobble.schema.traverse.xml.XmlTraverser;

public class ReadUser {
    public static class User {
        public int id;
        public String name;
        public List<String> roles;
    }

    public static void main(String[] args) {
        // 输入
        String xml = """
                <user id="7"><name>Ada</name><roles>reader</roles></user>
                """;
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","required":["@id","name"],"properties":{
                  "@id":{"type":"integer"},"name":{"type":"string"},
                  "roles":{"type":"array","items":{"type":"string"}}}}
                """);

        // 处理
        VisitResult result = XmlTraverser.of(schema).visit(xml, ValidateProcessor.validate());
        if (!result.isValid()) {
            throw new IllegalArgumentException(result.firstError().text());
        }
        DataTree tree = result.output();
        JavaTarget<User> target = new JavaTarget<>(User.class).bind("@id", "id");

        // 输出
        User user = tree.to(target);
        System.out.println(user.id + " " + user.name + " " + user.roles);
        System.out.println(tree.to(new JsonTarget()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReadUser
```

Bean 需要可访问的无参构造方法。映射优先调用同名的公开 setter，也可写入公开的非静态、非 `final` 字段。缺少字段时保留初始值。显式 `null` 可以赋给引用类型，赋给基本类型时会引发[映射错误](/docs/guides/schema-mapping-errors/)。

目标类型来自方法参数时，把反射取得的 `java.lang.reflect.Parameter` 交给 `JavaTarget.forParameter(parameter)`，即可保留 `List<User>` 中的元素类型 `User`。

<details>
<summary>按方法参数映射用户列表</summary>

同一个参数为 `BeanProvider.of` 提供输入模型，为 `JavaTarget.forParameter` 指定输出类型。保存为 `src/main/java/ImportUsers.java`。

```java
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.List;
import net.hasor.cobble.schema.provider.bean.BeanProvider;
import net.hasor.cobble.schema.provider.bean.BeanSemantics;
import net.hasor.cobble.schema.traverse.DataTree;
import net.hasor.cobble.schema.traverse.JavaTarget;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;

public class ImportUsers {
    public static class User {
        public String name;
    }

    public void accept(List<User> users) {
        users.forEach(user -> System.out.println(user.name));
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        String input = """
                [{"name":"Ada"},{"name":"Lin"}]
                """;
        Method method = ImportUsers.class.getMethod("accept", List.class);
        Parameter parameter = method.getParameters()[0];
        BeanSemantics.Options options = BeanSemantics.Options.defaults();
        DataTree tree = JsonTraverser.of(BeanProvider.of(parameter, options)).visit(input).output();
        Object users = tree.to(JavaTarget.forParameter(parameter, options));
        method.invoke(new ImportUsers(), users);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ImportUsers
```

```text
Ada
Lin
```

</details>

使用[元数据解析器](../construction/bean.md#annotations)时，向 `new JavaTarget<>(User.class, options)` 或 `JavaTarget.forParameter(parameter, options)` 传入与建模相同的配置。默认按外部属性名匹配，`bind` 的第二个参数指定 Java 属性名。向 `IGNORE` 或 `READ_ONLY` 属性写入数据会抛出 `DataMappingException`。

下一步可以查看[集合与数组](/docs/guides/schema-collection-output/)。

## 方法参考 {#api}

### JavaTarget {#api-java-target}

`net.hasor.cobble.schema.traverse.JavaTarget`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `JavaTarget.forParameter(Parameter)` | `parameter` | `JavaTarget<?>` |
| `JavaTarget.forParameter(Parameter, BeanSemantics.Options)` | `parameter, options` | `JavaTarget<?>` |
| `JavaTarget.bind(String, String)` | `sourceName, propertyName` | `JavaTarget<T>` |
| `JavaTarget.convert(DataTree)` | `tree` | `T` |
