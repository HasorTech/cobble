---
slug: /guides/dynamic-proxy
sidebar_position: 2
title: "对象代理 · Proxy.newProxyInstance"
sidebar_label: "对象代理"
description: "使用 Cobble 的 Proxy.newProxyInstance 只拦截订单查询方法，通过 call.proceed 保留原返回值，对照直接调用、代理调用和未命中方法的输出。"
keywords: ["Cobble", "Java 17", "动态代理", "代理创建", "对象代理", "cobble-dynamic", "Proxy", "newProxyInstance", "proceed", "方法拦截", "Proxy.newProxyInstance", "DynamicObject", "getOriginalObject"]
---

已有一个初始化好的 `Orders` 实例，想给订单查询加上 `[found]` 前缀，同时保留直接调用的行为。用对象代理包装这个实例，调用方可以分别持有原对象和代理。

## 包装已有对象 {#intercept-find}

`Proxy.newProxyInstance` 接收目标对象、方法筛选条件和拦截器。拦截器调用一次 `call.proceed()` 取得原方法的返回值，再加上前缀。

把代码保存为 `src/main/java/ProxyDemo.java`。

```java
import net.hasor.cobble.dynamic.Proxy;

public class ProxyDemo {
    public static class Orders {
        public String region;

        public String find(int id) {
            return region + " order " + id;
        }

        public int count() {
            return 3;
        }
    }

    public static void main(String[] args) {
        Orders target = new Orders();
        target.region = "east";
        Orders proxy = Proxy.newProxyInstance(target,
                method -> method.getName().equals("find"),
                call -> "[found] " + call.proceed());

        System.out.println(target.find(12));
        System.out.println(proxy.find(12));
        System.out.println(proxy.count());
    }
}
```

## 对照三次调用 {#run}

```bash
mvn -q compile exec:java -Dexec.mainClass=ProxyDemo
```

```text
east order 12
[found] east order 12
3
```

前两行都包含原对象上设置的 `east`。只有通过代理调用 `find(12)` 时，结果才会带上 `[found]`。第三行的 `count()` 没有命中筛选条件，直接返回原值。

这种代理通过生成子类工作。示例把 `Orders` 声明为可继承的公开静态类，使用默认的无参构造方法。需要拦截的方法不能声明为 `final`。

## 同名重载如何区分 {#method-signature}

当前条件会选中所有名为 `find` 的可拦截方法。若还有 `find(String)`，请在条件中同时核对参数个数和参数类型，只保留接受一个 `int` 的签名。

## 方法参考 {#api}

### 对象包装 {#api-objects}

已有实例时由代理转发调用。通过 getOriginalObject 核对原对象身份，直接调用原对象会绕过包装层。

`net.hasor.cobble.dynamic.Proxy`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Proxy.newProxyInstance(T, Class<?>[], MethodInterceptor...)` | `instance, interfaces, interceptors` | `T` |
| `Proxy.newProxyInstance(T, Predicate<Method>, MethodInterceptor...)` | `instance, matchers, interceptors` | `T` |
| `Proxy.newProxyInstance(T)` | `instance` | `T` |
| `Proxy.buildInstanceClass(DynamicConfig)` | `config` | `Class<?>` |

`net.hasor.cobble.dynamic.DynamicObject`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DynamicObject.getOriginalObject()` | `—` | `Object` |

## 延伸阅读 {#related}

- [动态代理](proxy-class.md)
- [代理工厂](proxy-factory.md)
- [匹配目标方法](method-interception.md#match-methods)
