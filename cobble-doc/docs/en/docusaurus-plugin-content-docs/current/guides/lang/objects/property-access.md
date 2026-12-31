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
        System.out.println(BeanUtils.getDeclaredReadableProperties(Item.class, true).keySet());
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
[count]
7
0
```

Passing `true` lists only readable fields declared by this class. Both objects share the `count` accessor. Updating the first leaves the second unchanged.

## Method reference {#api}

### Field and property handles {#api-field-and-property-handles}

Field accessors address fields directly. Property accessors follow bean methods. Select a map accessor for dynamic keys and supply compatible targets on reuse.

`net.hasor.cobble.BeanUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanUtils.createMapPropertyFunc(String)` | `property` | `Property` |
| `BeanUtils.getDeclaredReadableProperties(Class<?>, boolean)` | `target, fieldsOnly` | `Map<String, Property>` |
| `BeanUtils.getFieldFunc(Class<?>)` | `target` | `Map<String, Property>` |
| `BeanUtils.getFieldFunc(Class<?>, String)` | `target, property` | `Property` |
| `BeanUtils.getPropertyFunc(Class<?>)` | `target` | `Map<String, Property>` |
| `BeanUtils.getPropertyFunc(Class<?>, String)` | `target, property` | `Property` |

`getDeclaredReadableProperties(Item.class, false)` returns readable properties declared by the class. It selects getters first, then public and protected instance fields. Pass `true` for fields only. Both modes exclude standalone static and transient fields and read records in component order. For inherited properties, walk the superclasses and keep the first occurrence of each name.

### Invoking property handles {#api-invoking-property-handles}

A `Property` instance can be reused across objects. `getReaderHandler()` and `getWriterHandler()` return the corresponding method or fall back to the field. A final field cannot serve as a writer. Both handlers return `null` for Map keys, which still support `get` and `set`.

`net.hasor.cobble.function.Property`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Property.get(Object)` | `instance` | `Object` |
| `Property.getField()` | — | `Field` |
| `Property.getReaderHandler()` | — | `AccessibleObject` |
| `Property.getWriterHandler()` | — | `AccessibleObject` |
| `Property.isReadOnly()` | — | `boolean` |
| `Property.set(Object, Object)` | `instance, value` | `void` |
| `Property.setField(Field)` | `field` | `void` |
| `Property.setReader(Method)` | `readerMethod` | `void` |
| `Property.setWriter(Method)` | `writerMethod` | `void` |

## Related guides {#related}

- [Access fields by name](bean-field.md)
- [Objects](index.md)
