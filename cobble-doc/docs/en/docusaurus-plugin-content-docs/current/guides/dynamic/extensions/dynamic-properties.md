---
slug: /guides/dynamic-properties
sidebar_position: 2
title: "Add dynamic properties · DynamicConfig"
sidebar_label: "Add dynamic properties"
description: "Generate a writable String property with DynamicConfig.addProperty, inspect getTitle through reflection and read back a value by name with BeanUtils."
keywords: ["Cobble", "Java 17", "Dynamic proxies", "Type extensions", "Add dynamic properties", "cobble-dynamic", "BeanUtils", "DynamicConfig", "Proxy", "ReadWriteType", "addProperty", "buildProxyClass", "writeProperty", "readProperty", "dynamic JavaBean", "getTitle", "setTitle", "Initial value and write-back", "SimpleDynamicProperty", "getValue", "DynamicProperty", "InvokerDynamicProperty"]
---

When property names become known at runtime, specify the name, type and access mode with `addProperty` before generating the class. Omitting the access mode selects `ReadWriteType.ReadWrite` and generates both accessors for `title`.

## Run the example {#example}

Save the class as `src/main/java/DynamicPropertiesDemo.java`.

```java
import net.hasor.cobble.BeanUtils;
import net.hasor.cobble.dynamic.DynamicConfig;
import net.hasor.cobble.dynamic.Proxy;

public class DynamicPropertiesDemo {
    public static void main(String[] args) throws Exception {
        var config = new DynamicConfig();
        config.addProperty("title", String.class);
        var type = Proxy.buildProxyClass(config);
        var book = type.getConstructor().newInstance();

        System.out.println(type.getMethod("getTitle").getReturnType().getSimpleName());
        BeanUtils.writeProperty(book, "title", "Cobble");
        var title = BeanUtils.readProperty(book, "title");
        System.out.println(title);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DynamicPropertiesDemo
```

## Reading the result {#result}

```text
String
Cobble
```

Reflection shows that `getTitle()` returns `String`. After `BeanUtils.writeProperty` writes `Cobble`, `readProperty` retrieves it from the same object.

## Property names and method names {#property-contract}

Pass `title` to `BeanUtils`. Use `getTitle` or `setTitle` for reflective method lookup and include `String.class` as the parameter type when looking up the setter.

## Initial value and write-back {#property-slot}

One SimpleDynamicProperty instance holds one value. The supplier returns that same instance for both reads and writes. Compare the property interface with InvokerDynamicProperty. Avoid sharing this slot if each target needs separate state.

Save as `src/main/java/PropertySlot.java`.

```java
import net.hasor.cobble.dynamic.DynamicConfig;
import net.hasor.cobble.dynamic.DynamicProperty;
import net.hasor.cobble.dynamic.InvokerDynamicProperty;
import net.hasor.cobble.dynamic.SimpleDynamicProperty;

public class PropertySlot {
    public static void main(String[] args) throws Throwable {
        var slot = new SimpleDynamicProperty("draft");
        DynamicProperty property = slot;
        Object owner = new Object();
        System.out.println(slot.getValue());
        slot.setValue("ready");
        System.out.println(property.get(owner));
        property.set(owner, "sent");
        System.out.println(slot.getValue());
        var config = new DynamicConfig();
        config.addProperty("status", String.class, () -> slot);
        InvokerDynamicProperty.setProperty(false, config, "status", owner, "status", "done");
        System.out.println(InvokerDynamicProperty.getProperty(false, config, "status", owner, "status"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PropertySlot
```

```text
draft
ready
sent
done
```

## Method reference {#api}

### Property storage and access {#api-properties}

Choose access mode and delegate supplier when declaring a property. Generated accessors forward through InvokerDynamicProperty. Applications can call ordinary getters and setters.

`net.hasor.cobble.dynamic.DynamicConfig`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DynamicConfig.addProperty(String, Class<?>)` | `propertyName, propertyType` | `void` |
| `DynamicConfig.addProperty(String, Class<?>, ReadWriteType)` | `propertyName, propertyType, rwType` | `void` |
| `DynamicConfig.addProperty(String, Class<?>, Supplier<? extends DynamicProperty>)` | `propertyName, propertyType, delegate` | `void` |
| `DynamicConfig.addProperty(String, Class<?>, Supplier<? extends DynamicProperty>, ReadWriteType)` | `propertyName, propertyType, delegate, rwType` | `void` |

`net.hasor.cobble.dynamic.SimpleDynamicProperty`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SimpleDynamicProperty.getValue()` | `—` | `Object` |
| `SimpleDynamicProperty.setValue(Object)` | `value` | `void` |
| `SimpleDynamicProperty.get(Object)` | `target` | `Object` |
| `SimpleDynamicProperty.set(Object, Object)` | `target, newValue` | `void` |

`net.hasor.cobble.dynamic.DynamicProperty`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DynamicProperty.get(Object)` | `target` | `Object` |
| `DynamicProperty.set(Object, Object)` | `target, newValue` | `void` |

`net.hasor.cobble.dynamic.InvokerDynamicProperty`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `InvokerDynamicProperty.setProperty(boolean, DynamicConfig, String, Object, String, Object)` | `isProxy, dynamicConfig, cacheKey, target, name, newValue` | `void` |
| `InvokerDynamicProperty.getProperty(boolean, DynamicConfig, String, Object, String)` | `isProxy, dynamicConfig, cacheKey, target, name` | `Object` |

## Related guides {#related}

- [Add an interface](dynamic-interfaces.md)
- [Observe property changes](property-change.md)
- [Object proxy](../dynamic-proxy.md)
