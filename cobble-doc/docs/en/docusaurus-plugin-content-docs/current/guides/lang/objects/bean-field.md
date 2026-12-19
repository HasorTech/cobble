---
slug: /guides/bean-field
sidebar_position: 9
title: "Access fields by name · BeanUtils"
sidebar_label: "Access fields by name"
description: "Use the BeanUtils field API on objects with public fields. Check field existence, writability and the declared Java type before binding."
keywords: ["Cobble", "Java 17", "cobble-lang", "Objects", "Access fields by name", "BeanUtils", "hasField", "getFieldType", "canWriteField", "writeField", "readField"]
---

## Run the example {#example}

Save as `src/main/java/BeanFieldGuide.java`.

```java
import net.hasor.cobble.BeanUtils;

public class BeanFieldGuide {
    public static class Item {
        public int count;
    }

    public static void main(String[] args) throws Exception {
        var item = new Item();
        System.out.println(BeanUtils.hasField(Item.class, "count"));
        System.out.println(BeanUtils.getFieldType(Item.class, "count").getName());
        System.out.println(BeanUtils.canWriteField(Item.class, "count"));
        BeanUtils.writeField(item, "count", 4);
        System.out.println(BeanUtils.readField(item, "count"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BeanFieldGuide
```

## Output {#result}

```text
true
int
true
4
```

## Method reference {#api}

### Finding fields {#api-finding-fields}

Check existence, type and writability. For shadowed fields in a hierarchy, verify the declaring class after lookup.

`net.hasor.cobble.BeanUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanUtils.canReadField(Class<?>, String)` | `target, property` | `boolean` |
| `BeanUtils.canWriteField(Class<?>, String)` | `target, property` | `boolean` |
| `BeanUtils.getALLFieldToList(Class<?>)` | `target` | `List<Field>` |
| `BeanUtils.getALLFieldToMap(Class<?>)` | `target` | `Map<String, Field>` |
| `BeanUtils.getField(Class<?>, String)` | `target, field` | `Field` |
| `BeanUtils.getFieldMap(Class<?>, String)` | `target, field` | `Map<String, Field>` |
| `BeanUtils.getFields(Class<?>)` | `type` | `List<Field>` |
| `BeanUtils.getFieldType(Class<?>, String)` | `target, property` | `Class<?>` |
| `BeanUtils.hasField(Class<?>, String)` | `target, property` | `boolean` |
| `BeanUtils.readField(Object, String)` | `object, property` | `Object` |
| `BeanUtils.writeField(Object, String, Object)` | `object, property, value` | `boolean` |

## Related guides {#related}

- [Inspect bean metadata](bean-model.md)
- [Objects](index.md)
