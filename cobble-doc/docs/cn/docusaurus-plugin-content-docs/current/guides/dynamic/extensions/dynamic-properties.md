---
slug: /guides/dynamic-properties
sidebar_position: 2
title: "添加动态属性 · DynamicConfig"
sidebar_label: "添加动态属性"
description: "使用 DynamicConfig.addProperty 生成可读写的 String 属性，反射核对 getTitle 的返回类型，再通过 BeanUtils 按 JavaBean 属性名写入和读回数据。"
keywords: ["Cobble", "Java 17", "动态代理", "类型扩展", "添加动态属性", "cobble-dynamic", "BeanUtils", "DynamicConfig", "Proxy", "ReadWriteType", "addProperty", "buildProxyClass", "writeProperty", "readProperty", "动态 JavaBean", "getTitle", "setTitle", "属性初始值和写回", "SimpleDynamicProperty", "getValue", "DynamicProperty", "InvokerDynamicProperty"]
---

运行时才能确定属性名时，在生成类之前调用 `addProperty`，指定名称、类型和读写方式。示例用 `ReadWriteType.ReadWrite` 为 `title` 生成读写方法。

## 运行示例 {#example}

保存为 `src/main/java/DynamicPropertiesDemo.java`。

```java
import net.hasor.cobble.BeanUtils;
import net.hasor.cobble.dynamic.DynamicConfig;
import net.hasor.cobble.dynamic.Proxy;
import net.hasor.cobble.dynamic.ReadWriteType;

public class DynamicPropertiesDemo {
    public static void main(String[] args) throws Exception {
        var config = new DynamicConfig();
        config.addProperty("title", String.class, ReadWriteType.ReadWrite);
        var type = Proxy.buildProxyClass(config);
        var obj = type.getConstructor().newInstance();
        System.out.println(type.getMethod("getTitle").getReturnType().getSimpleName());
        BeanUtils.writeProperty(obj, "title", "book");
        System.out.println(BeanUtils.readProperty(obj, "title"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DynamicPropertiesDemo
```

## 结果说明 {#result}

```text
String
book
```

反射显示 `getTitle()` 返回 `String`。`BeanUtils.writeProperty` 写入 `book` 后，`readProperty` 从同一个对象读回该值。

## 区分属性名和方法名 {#property-contract}

传给 `BeanUtils` 的名称是 `title`。反射查询方法时才使用 `getTitle` 或 `setTitle`，查询写方法时还要指定参数类型 `String.class`。

## 属性初始值和写回 {#property-slot}

同一个 SimpleDynamicProperty 实例保存一份值。这里让委托工厂总是返回同一实例，依次通过属性接口和 InvokerDynamicProperty 写入，观察同一份状态。多个对象需要独立状态时不要共用这个实例。

保存为 `src/main/java/PropertySlot.java`。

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

## 方法参考 {#api}

### 属性存储和访问 {#api-properties}

声明属性时选择读写方式和委托工厂。生成的访问器经由 InvokerDynamicProperty 转发，业务代码可使用普通的读写方法。

`net.hasor.cobble.dynamic.DynamicConfig`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DynamicConfig.addProperty(String, Class<?>)` | `propertyName, propertyType` | `void` |
| `DynamicConfig.addProperty(String, Class<?>, ReadWriteType)` | `propertyName, propertyType, rwType` | `void` |
| `DynamicConfig.addProperty(String, Class<?>, Supplier<? extends DynamicProperty>)` | `propertyName, propertyType, delegate` | `void` |
| `DynamicConfig.addProperty(String, Class<?>, Supplier<? extends DynamicProperty>, ReadWriteType)` | `propertyName, propertyType, delegate, rwType` | `void` |

`net.hasor.cobble.dynamic.SimpleDynamicProperty`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SimpleDynamicProperty.getValue()` | `—` | `Object` |
| `SimpleDynamicProperty.setValue(Object)` | `value` | `void` |
| `SimpleDynamicProperty.get(Object)` | `target` | `Object` |
| `SimpleDynamicProperty.set(Object, Object)` | `target, newValue` | `void` |

`net.hasor.cobble.dynamic.DynamicProperty`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DynamicProperty.get(Object)` | `target` | `Object` |
| `DynamicProperty.set(Object, Object)` | `target, newValue` | `void` |

`net.hasor.cobble.dynamic.InvokerDynamicProperty`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `InvokerDynamicProperty.setProperty(boolean, DynamicConfig, String, Object, String, Object)` | `isProxy, dynamicConfig, cacheKey, target, name, newValue` | `void` |
| `InvokerDynamicProperty.getProperty(boolean, DynamicConfig, String, Object, String)` | `isProxy, dynamicConfig, cacheKey, target, name` | `Object` |

## 延伸阅读 {#related}

- [添加接口](dynamic-interfaces.md)
- [监听属性变更](property-change.md)
- [对象代理](../dynamic-proxy.md)
