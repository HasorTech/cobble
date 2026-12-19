---
slug: /guides/bean-model
sidebar_position: 8
title: "检查属性元数据 · BeanUtils"
sidebar_label: "检查属性元数据"
description: "在绑定请求数据前先检查属性名、类型和读写方法。只提供 getter 的属性可以用于展示，不能通过 setter 写入。"
keywords: ["Cobble", "Java 17", "cobble-lang", "对象", "检查属性元数据", "BeanUtils", "getProperties", "getPropertyType", "getReadMethod", "字段和属性视图", "SFunction", "canReadField", "canReadProperty"]
---

## 运行示例 {#example}

保存为 `src/main/java/BeanModelGuide.java`。

```java
import net.hasor.cobble.BeanUtils;

public class BeanModelGuide {
    public static class Item {
        public String getCode() {
            return "A1";
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println(BeanUtils.getProperties(Item.class).contains("code"));
        System.out.println(BeanUtils.getPropertyType(Item.class, "code").getSimpleName());
        System.out.println(BeanUtils.getReadMethod(Item.class, "code").getName());
        System.out.println(BeanUtils.canWriteProperty(Item.class, "code"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BeanModelGuide
```

## 运行结果 {#result}

```text
true
String
getCode
false
```

## 字段和属性视图 {#model-members}

同一个模型分别从字段、方法和属性描述符查看。公开字段可以直接读，属性访问还要检查对应方法。

保存为 `src/main/java/ModelMembers.java`。

```java
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.hasor.cobble.BeanUtils;
import net.hasor.cobble.reflect.SFunction;

public class ModelMembers {
    public static void main(String[] args) throws Exception {
        var c = User.class;
        System.out.println(Arrays.asList(
                BeanUtils.canReadField(c, "id"), BeanUtils.canReadProperty(c, "id"),
                BeanUtils.hasProperty(c, "id")));
        System.out.println(Arrays.asList(
                BeanUtils.getField(c, "id").getName(), BeanUtils.getFieldMap(c, "id").containsKey("id")));
        System.out.println(Arrays.asList(
                BeanUtils.getFields(c).size(), BeanUtils.getALLFieldToList(c).size(),
                BeanUtils.getALLFieldToMap(c).keySet()));
        System.out.println(Arrays.asList(
                BeanUtils.getMethods(c).size() > 0, BeanUtils.getAllMethodToList(c).size() > 0));
        System.out.println(Arrays.asList(
                BeanUtils.getMethod(c, "getId", new Class<?>[0]).getName(), BeanUtils.getWriteMethod(c,
                "id").getName()));
        System.out.println(Arrays.asList(
                BeanUtils.invokeMethod(new User(), "getId"),
                BeanUtils.getPropertyDescriptors(c).length > 0));
        System.out.println(Arrays.asList(
                BeanUtils.toProperty((SFunction<User>) User::getId), BeanUtils.getPropertyAnnotation(c,
                "id").length));
        var p = BeanUtils.getPropertyFunc(c).get("id");
        System.out.println(Arrays.asList(p.isReadOnly(), p.getField() != null));
        var entry = BeanUtils.createMapPropertyFunc("id");
        Map<String, Object> row = new HashMap<>();
        entry.set(row, 5);
        System.out.println(entry.get(row));
    }

    public static class User {
        public int id = 4;
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ModelMembers
```

```text
[true, true, true]
[id, true]
[1, 1, [id]]
[true, true]
[getId, setId]
[4, true]
[id, 0]
[false, true]
5
```

## 方法参考 {#api}

### 描述符和注解 {#api-descriptors-and-annotations}

描述符将属性名和访问器关联。读取属性类型和注解时先确认属性存在，只读属性可能缺少写方法。

`net.hasor.cobble.BeanUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BeanUtils.getProperties(Class<?>)` | `target` | `List<String>` |
| `BeanUtils.getPropertyAnnotation(Class<?>)` | `target` | `Map<String, Annotation[]>` |
| `BeanUtils.getPropertyAnnotation(Property)` | `property` | `Annotation[]` |
| `BeanUtils.getPropertyAnnotation(Class<?>, String)` | `target, property` | `Annotation[]` |
| `BeanUtils.getPropertyDescriptors(Class<?>)` | `defineType` | `PropertyDescriptor[]` |
| `BeanUtils.getPropertyType(Class<?>)` | `target` | `Map<String, Class<?>>` |
| `BeanUtils.getPropertyType(Property)` | `property` | `Class<?>` |
| `BeanUtils.getPropertyType(Class<?>, String)` | `target, property` | `Class<?>` |
| `BeanUtils.getReadMethod(Class<?>, String)` | `target, property` | `Method` |
| `BeanUtils.getWriteMethod(Class<?>, String)` | `target, property` | `Method` |
| `BeanUtils.hasProperty(Class<?>, String)` | `target, property` | `boolean` |
| `BeanUtils.toProperty(SFunction<?>)` | `property` | `String` |

### 方法和默认参数 {#api-methods-and-defaults}

按名称和参数类型定位方法，调用时按声明顺序传实参。getDefaultValue 为基本类型生成初始值，引用类型返回 null。

`net.hasor.cobble.BeanUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BeanUtils.getAllMethodToList(Class<?>)` | `target` | `List<Method>` |
| `BeanUtils.getDefaultValue(Class<?>)` | `returnType` | `Object` |
| `BeanUtils.getDefaultValues(Class<?>[])` | `paramArray` | `Object[]` |
| `BeanUtils.getMethod(Class<?>, String, Class<?>[])` | `target, name, paramType` | `Method` |
| `BeanUtils.getMethods(Class<?>)` | `type` | `List<Method>` |
| `BeanUtils.invokeMethod(Object, String, Object...)` | `target, name, objects` | `Object` |

## 延伸阅读 {#related}

- [读写属性](beans.md)
- [对象](index.md)
