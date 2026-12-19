---
slug: /guides/dynamic-interfaces
sidebar_position: 1
title: "添加接口 · DynamicConfig"
sidebar_label: "添加接口"
description: "用 DynamicConfig.addImplements 向生成类添加接口，通过 InvokerImplementInvocation 检查方法、实参和处理器返回值。"
keywords: ["Cobble", "Java 17", "动态代理", "类型扩展", "添加接口", "cobble-dynamic", "DynamicConfig", "Proxy", "addImplements", "buildProxyClass", "动态实现接口", "InvocationHandler", "接口调用的转发", "InvokerImplementInvocation", "isProxy"]
---

需要为既有类增加一种调用方式时，将接口和处理函数传给 `addImplements`。`Proxy.buildProxyClass` 生成扩展类型，再通过无参构造方法创建实例。

## 运行示例 {#example}

保存为 `src/main/java/DynamicInterfacesDemo.java`。

```java
import net.hasor.cobble.dynamic.DynamicConfig;
import net.hasor.cobble.dynamic.Proxy;

public class DynamicInterfacesDemo {
    public interface Label {
        String label();
    }
    public static class Service {
        public String name() {
            return "orders";
        }
    }

    public static void main(String[] args) throws Exception {
        var config = new DynamicConfig(Service.class);
        config.addImplements(Label.class, (proxy, method, values) -> "added");
        Service service = (Service) Proxy.buildProxyClass(config).getConstructor().newInstance();
        System.out.println(service.name());
        System.out.println(service instanceof Label);
        System.out.println(((Label) service).label());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DynamicInterfacesDemo
```

## 结果说明 {#result}

```text
orders
true
added
```

同一个对象既能调用继承来的 `name()` 得到 `orders`，也通过了 `instanceof Label` 检查。转换为 `Label` 后，`label()` 的返回值 `added` 由处理函数提供。

## 接口有多个方法时 {#interface-handler}

本例只有一个接口方法。扩展为多个方法时，使用处理函数收到的 `method` 区分签名，从 `values` 读取实参，并返回符合方法声明的值。

## 接口调用的转发 {#interface-dispatch}

正常扩展接口使用 addImplements。这里单独构造一次接口调用上下文，观察 proceed 如何把对象、方法和参数转发给已注册的处理器。

保存为 `src/main/java/InterfaceDispatch.java`。

```java
import java.lang.reflect.Method;
import java.util.Arrays;
import net.hasor.cobble.dynamic.DynamicConfig;
import net.hasor.cobble.dynamic.InvokerImplementInvocation;
import net.hasor.cobble.dynamic.MethodInvocation;
import net.hasor.cobble.dynamic.Proxy;

public class InterfaceDispatch {
    public static void main(String[] args) throws Throwable {
        var config = new DynamicConfig();
        config.addImplements(Label.class, (target, method, values) -> "item-" + values[0]);
        var instance = Proxy.buildProxyClass(config).getConstructor().newInstance();
        Method method = Label.class.getMethod("format", int.class);
        MethodInvocation call = new InvokerImplementInvocation(false, Label.class,
                method, method, config, instance, new Object[]{7});
        System.out.println(Arrays.asList(
                call.isProxy(), call.getThis() == instance, call.getMethod().getName()));
        System.out.println(Arrays.asList(
                Arrays.toString(call.getArguments()), call.proceed(), ((Label) instance).format(7)));
    }

    public interface Label { String format(int id); }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=InterfaceDispatch
```

```text
[false, true, format]
[[7], item-7, item-7]
```

## 方法参考 {#api}

### 新增接口的调用 {#api-dispatch}

addImplements 把接口和处理器关联。接口调用上下文将接收对象、方法和参数交给对应处理器。

`net.hasor.cobble.dynamic.DynamicConfig`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DynamicConfig.addImplements(Class<?>, InvocationHandler)` | `interfaceType, handler` | `void` |

`net.hasor.cobble.dynamic.InvokerImplementInvocation`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `InvokerImplementInvocation.isProxy()` | `—` | `boolean` |
| `InvokerImplementInvocation.getMethod()` | `—` | `Method` |
| `InvokerImplementInvocation.getArguments()` | `—` | `Object[]` |
| `InvokerImplementInvocation.proceed()` | `—` | `Object` |
| `InvokerImplementInvocation.getThis()` | `—` | `Object` |

## 延伸阅读 {#related}

- [添加动态属性](dynamic-properties.md)
- [监听属性变更](property-change.md)
- [对象代理](../dynamic-proxy.md)
