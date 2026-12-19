---
slug: /guides/property-change
sidebar_position: 3
title: "监听属性变更 · NotifyDynamicProperty"
sidebar_label: "监听属性变更"
description: "在 Cobble 开发版中使用 NotifyDynamicProperty 监听状态变化，读取事件中的新旧值，移除监听器后再次写入，验证取消订阅后的属性值。"
keywords: ["Cobble", "Java 17", "动态代理", "类型扩展", "监听属性变更", "cobble-dynamic", "NotifyDynamicProperty", "addListener", "取消属性监听", "removeListener", "PropertyChangeListener"]
---

需要记录状态变化时，向 `NotifyDynamicProperty` 注册 `PropertyChangeListener`。保留监听器引用，便于在业务结束时调用 `removeListener`。

## 运行开发版示例 {#example}

正式版在写入不同值时会递归调用 `set` 并引发 `StackOverflowError`。本例需要[开发版依赖](../index.md#development)。

保存为 `src/main/java/PropertyChangeDemo.java`。

```java
import java.beans.PropertyChangeListener;
import net.hasor.cobble.dynamic.NotifyDynamicProperty;

public class PropertyChangeDemo {
    public static void main(String[] args) throws Exception {
        var prop = new NotifyDynamicProperty("draft");
        PropertyChangeListener listener = e ->
                System.out.println(e.getOldValue() + " -> " + e.getNewValue());
        prop.addListener(listener);
        Object target = new Object();
        prop.set(target, "sent");
        System.out.println(prop.get(target));
        prop.removeListener(listener);
        prop.set(target, "done");
        System.out.println(prop.get(target));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PropertyChangeDemo
```

## 结果说明 {#result}

```text
draft -> sent
sent
done
```

第一次写入产生 `draft -> sent` 事件，随后读取到 `sent`。移除监听器后再次写入，输出只有当前值 `done`，没有第二条事件记录。

## 监听器绑定在哪里 {#listener-lifecycle}

示例直接操作 `NotifyDynamicProperty` 实例，监听器注册在该实例上。仅用 `DynamicConfig.addProperty` 生成普通读写方法不会自动注册这里的监听器。

## 方法参考 {#api}

### 监听器生命周期 {#api-listeners}

在同一个属性实例上注册和移除监听器，使用不同的新值触发通知。请留意本页对开发版依赖的说明。

`net.hasor.cobble.dynamic.NotifyDynamicProperty`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NotifyDynamicProperty.addListener(PropertyChangeListener)` | `listener` | `void` |
| `NotifyDynamicProperty.removeListener(PropertyChangeListener)` | `listener` | `void` |
| `NotifyDynamicProperty.set(Object, Object)` | `target, newValue` | `void` |

## 延伸阅读 {#related}

- [添加接口](dynamic-interfaces.md)
- [添加动态属性](dynamic-properties.md)
- [对象代理](../dynamic-proxy.md)
