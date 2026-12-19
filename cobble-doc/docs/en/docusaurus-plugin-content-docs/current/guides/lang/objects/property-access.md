---
slug: /guides/property-access
sidebar_position: 10
title: "Reuse property accessors · BeanUtils"
sidebar_label: "Reuse property accessors"
description: "Resolve a Property once with getFieldFunc and apply it to several targets. Each call receives the target explicitly so two instances can share an accessor."
keywords: ["Cobble", "Java 17", "cobble-lang", "Objects", "Reuse property accessors", "BeanUtils", "Property", "getFieldFunc", "set", "get"]
---

## Run the example {#example}

Save as `src/main/java/PropertyAccessGuide.java`.

```java
import net.hasor.cobble.BeanUtils;
import net.hasor.cobble.function.Property;

public class PropertyAccessGuide {
    public static class Item {
        public int count;
    }

    public static void main(String[] args) throws Exception {
        Property count = BeanUtils.getFieldFunc(Item.class, "count");
        var first = new Item();
        var second = new Item();
        count.set(first, 7);
        System.out.println(count.get(first));
        System.out.println(count.get(second));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PropertyAccessGuide
```

## Output {#result}

```text
7
0
```

## Method reference {#api}

### Field and property handles {#api-field-and-property-handles}

Field accessors address fields directly. Property accessors follow bean methods. Select a map accessor for dynamic keys and supply compatible targets on reuse.

`net.hasor.cobble.BeanUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanUtils.createMapPropertyFunc(String)` | `property` | `Property` |
| `BeanUtils.getFieldFunc(Class<?>)` | `target` | `Map<String, Property>` |
| `BeanUtils.getFieldFunc(Class<?>, String)` | `target, property` | `Property` |
| `BeanUtils.getPropertyFunc(Class<?>)` | `target` | `Map<String, Property>` |
| `BeanUtils.getPropertyFunc(Class<?>, String)` | `target, property` | `Property` |

### Invoking property handles {#api-invoking-property-handles}

Pass a target for reads and check isReadOnly before writes. Verify that a backing field exists before relying on reflection.

`net.hasor.cobble.function.Property`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Property.get(Object)` | `instance` | `Object` |
| `Property.getField()` | — | `Field` |
| `Property.isReadOnly()` | — | `boolean` |
| `Property.set(Object, Object)` | `instance, value` | `void` |

## Related guides {#related}

- [Access fields by name](bean-field.md)
- [Objects](index.md)
