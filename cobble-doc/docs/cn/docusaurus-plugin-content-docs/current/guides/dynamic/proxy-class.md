---
slug: /guides/proxy-class
sidebar_position: 1
title: "动态代理 · 接口实现和子类生成"
sidebar_label: "动态代理"
description: "没有现成对象时，用 InvocationHandler 为 Orders 接口提供实现，或用 Proxy.newProxyClass 生成可实例化的子类。比较直接取得代理实例与通过构造方法创建对象。"
keywords: ["Cobble", "Java 17", "cobble-dynamic", "动态代理", "InvocationHandler", "Proxy.newProxyInstance", "Proxy.newProxyClass", "Class.asSubclass", "getConstructor", "Proxy", "newProxyInstance"]
---

没有现成的目标对象时，可以从接口或父类出发。需要立即调用接口，就提供方法实现。需要控制对象何时创建，就先取得代理类。

下面两个程序可以独立运行。

## 从接口创建代理实例 {#interface-proxy}

将 `Orders` 和 `InvocationHandler` 传给 `Proxy.newProxyInstance`。这里没有原对象可供调用，处理器负责给出查询结果。保存为 `src/main/java/InterfaceProxyDemo.java`。

```java
import java.lang.reflect.InvocationHandler;
import net.hasor.cobble.dynamic.Proxy;

public class InterfaceProxyDemo {
    public interface Orders {
        String find(int id);
    }

    public static void main(String[] args) {
        InvocationHandler handler = (proxy, method, values) -> {
            if (method.getName().equals("find")) {
                return "order " + values[0];
            }
            throw new UnsupportedOperationException(method.getName());
        };
        Orders orders = (Orders) Proxy.newProxyInstance(new Class<?>[]{Orders.class}, handler);
        System.out.println(orders.find(12));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=InterfaceProxyDemo
```

```text
order 12
```

`find(12)` 把订单号放在 `values[0]`。处理器只实现 `find`，遇到其他方法会抛出异常。

## 从父类生成代理类型 {#example}

下面的 `Orders` 是有查询实现的类。`Proxy.newProxyClass` 返回一个子类，拦截器通过 `call.proceed()` 调用父类实现。保存为 `src/main/java/ProxyClassDemo.java`。

```java
import net.hasor.cobble.dynamic.Proxy;

public class ProxyClassDemo {
    public static class Orders {
        public String find(int id) {
            return "order " + id;
        }
    }

    public static void main(String[] args) throws Exception {
        var type = Proxy.newProxyClass(Orders.class,
                method -> method.getName().equals("find"),
                call -> "[found] " + call.proceed());
        var constructor = type.asSubclass(Orders.class).getConstructor();
        Orders first = constructor.newInstance();
        Orders second = constructor.newInstance();
        System.out.println(first.find(12));
        System.out.println(second.find(15));
        System.out.println(first != second);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ProxyClassDemo
```

```text
[found] order 12
[found] order 15
true
```

`asSubclass` 检查生成的类型能否赋给 `Orders`。两次调用同一个公开无参构造方法，查询结果都有前缀，最后的 `true` 表示两次创建了不同对象。

## 方法参考 {#api}

### 生成代理类 {#api-generation}

接口数组配合 InvocationHandler 提供实现，父类配合拦截器复用既有方法。需要后续多次构造时保留生成的类型。

`net.hasor.cobble.dynamic.Proxy`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Proxy.newProxyInstance(Class<?>[], InvocationHandler)` | `interfaces, handler` | `Object` |
| `Proxy.newProxyClass(Class<?>[], InvocationHandler)` | `interfaces, handler` | `Class<?>` |
| `Proxy.newProxyClass(Class<?>, Class<?>[], MethodInterceptor...)` | `superType, interfaces, interceptors` | `Class<?>` |
| `Proxy.newProxyClass(Class<?>, Predicate<Method>, MethodInterceptor...)` | `superType, methodMatcher, interceptors` | `Class<?>` |
| `Proxy.newProxyClass(Class<?>)` | `superType` | `Class<?>` |
| `Proxy.buildProxyClass(DynamicConfig)` | `config` | `Class<?>` |

## 延伸阅读 {#related}

- [添加接口](extensions/dynamic-interfaces.md)
- [代理诊断](proxy-diagnostics.md)
