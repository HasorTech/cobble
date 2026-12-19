---
slug: /guides/bean-model
sidebar_position: 8
title: "Inspect bean metadata · BeanUtils"
sidebar_label: "Inspect bean metadata"
description: "Inspect names, types and accessors before binding input. A getter-only property can be displayed but has no setter to receive a value."
keywords: ["Cobble", "Java 17", "cobble-lang", "Objects", "Inspect bean metadata", "BeanUtils", "getProperties", "getPropertyType", "getReadMethod", "Field and property views", "SFunction", "canReadField", "canReadProperty"]
---

## Run the example {#example}

Save as `src/main/java/BeanModelGuide.java`.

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

## Output {#result}

```text
true
String
getCode
false
```

## Field and property views {#model-members}

Inspect the model through fields, methods and property descriptors. Check direct field access and accessor availability separately.

Save as `src/main/java/ModelMembers.java`.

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

## Method reference {#api}

### Descriptors and annotations {#api-descriptors-and-annotations}

Descriptors associate property names with accessors. Check existence before reading types and annotations. Read-only properties may lack a write method.

`net.hasor.cobble.BeanUtils`

| Signature | Parameters | Returns |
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

### Methods and defaults {#api-methods-and-defaults}

Locate a method by name and parameter types. Supply arguments in declaration order. Default values follow primitive initialization and use null for references.

`net.hasor.cobble.BeanUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanUtils.getAllMethodToList(Class<?>)` | `target` | `List<Method>` |
| `BeanUtils.getDefaultValue(Class<?>)` | `returnType` | `Object` |
| `BeanUtils.getDefaultValues(Class<?>[])` | `paramArray` | `Object[]` |
| `BeanUtils.getMethod(Class<?>, String, Class<?>[])` | `target, name, paramType` | `Method` |
| `BeanUtils.getMethods(Class<?>)` | `type` | `List<Method>` |
| `BeanUtils.invokeMethod(Object, String, Object...)` | `target, name, objects` | `Object` |

## Related guides {#related}

- [Access bean properties](beans.md)
- [Objects](index.md)
