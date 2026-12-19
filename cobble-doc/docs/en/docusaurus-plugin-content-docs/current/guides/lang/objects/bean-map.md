---
slug: /guides/bean-map
sidebar_position: 11
title: "Expose a bean as a map · BeanMap"
sidebar_label: "Expose a bean as a map"
description: "BeanMap provides a live property view. A map write invokes the setter and a later change to the bean is visible through the map."
keywords: ["Cobble", "Java 17", "Basic utilities", "Objects", "JavaBean", "Expose a bean as a map", "cobble-lang", "BeanMap", "Copying writable properties", "setBean"]
---

## Run the example {#example}

Save the class as `src/main/java/BeanMapDemo.java`.

```java
import net.hasor.cobble.ref.BeanMap;

public class BeanMapDemo {
    public static class User {
        private String name;
        public String getName() {
            return name;
        }
        public void setName(String value) {
            name = value;
        }
    }

    public static void main(String[] args) throws Exception {
        var user = new User();
        var view = new BeanMap(user);
        view.put("name", "Ada");
        System.out.println(user.getName());
        user.setName("Bo");
        System.out.println(view.get("name"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BeanMapDemo
```

## Reading the result {#result}

```text
Ada
Bo
```

A map write invokes the setter and a later change to the bean is visible through the map.

## Copying writable properties {#mapped-user}

Copy writable properties between beans. Compare key, value and entry views and inspect the cloned bean's identity.

Save as `src/main/java/MappedUser.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ref.BeanMap;

public class MappedUser {
    public static void main(String[] args) throws Exception {
        var src = new BeanMap(new User());
        src.put("id", 7);
        var dst = new BeanMap();
        dst.setBean(new User());
        dst.setTransformConvert(src.getTransformConvert());
        dst.putAllWriteable(src);
        System.out.println(Arrays.asList(
                dst.getType("id"), dst.getReadMethod("id").getName(), dst.getWriteMethod("id").getName()));
        System.out.println(Arrays.asList(dst.containsKey("id"), dst.containsValue(7), dst.size()));
        System.out.println(Arrays.asList(dst.keySet().size(), dst.values().size(), dst.entrySet().size()));
        System.out.println(Arrays.asList(
                dst.keyIterator().hasNext(), dst.valueIterator().hasNext(), dst.entryIterator().hasNext()));
        var copy = (BeanMap) dst.clone();
        System.out.println(Arrays.asList(copy.getBean() == dst.getBean(), dst.toString().isEmpty()));
        dst.clear();
        System.out.println(dst.get("id"));
    }

    public static class User {
        private int id;
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MappedUser
```

```text
[int, getId, setId]
[true, true, 2]
[2, 2, 2]
[true, true, true]
[false, false]
0
```

## Method reference {#api}

### Iterating a view {#api-iterating-a-view}

Keys represent property names and values come from the bound bean. Ensure a target is bound before traversal and account for accessor calls.

`net.hasor.cobble.ref.BeanMap`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanMap.containsKey(Object)` | `name` | `boolean` |
| `BeanMap.containsValue(Object)` | `value` | `boolean` |
| `BeanMap.entryIterator()` | — | `Iterator<Map.Entry<String, Object>>` |
| `BeanMap.entrySet()` | — | `Set<Map.Entry<String, Object>>` |
| `BeanMap.keyIterator()` | — | `Iterator<String>` |
| `BeanMap.keySet()` | — | `Set<String>` |
| `BeanMap.size()` | — | `int` |
| `BeanMap.valueIterator()` | — | `Iterator<Object>` |
| `BeanMap.values()` | — | `Collection<Object>` |

### Binding a view {#api-binding-a-view}

Rebinding changes the target for later access. clear can recreate the bound object, so check construction requirements. Bulk writes target writable properties.

<details>
<summary>BeanMap · 13 signatures</summary>

`net.hasor.cobble.ref.BeanMap`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanMap.clear()` | — | `void` |
| `BeanMap.clone()` | — | `Object` |
| `BeanMap.get(Object)` | `name` | `Object` |
| `BeanMap.getBean()` | — | `Object` |
| `BeanMap.getReadMethod(String)` | `name` | `Method` |
| `BeanMap.getTransformConvert()` | — | `ConverterBean` |
| `BeanMap.getType(String)` | `name` | `Class<?>` |
| `BeanMap.getWriteMethod(String)` | `name` | `Method` |
| `BeanMap.put(String, Object)` | `name, value` | `Object` |
| `BeanMap.putAllWriteable(BeanMap)` | `map` | `void` |
| `BeanMap.setBean(Object)` | `newBean` | `void` |
| `BeanMap.setTransformConvert(ConverterBean)` | `transformConvert` | `void` |
| `BeanMap.toString()` | — | `String` |

</details>

## Related guides {#related}

- [Access bean properties](beans.md)
- [Copy one property](copy-one.md)
- [Copy bean properties](copy-all.md)
