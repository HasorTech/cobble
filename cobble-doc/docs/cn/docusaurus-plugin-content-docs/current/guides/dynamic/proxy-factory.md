---
slug: /guides/proxy-factory
sidebar_position: 3
title: "代理工厂 · ProxyFactory"
sidebar_label: "代理工厂"
description: "用 DynamicConfig 配置方法拦截规则，通过 Proxy.newProxyFactory 创建可复用的工厂，分别包装订单和账单服务并核对每个实例的返回值。"
keywords: ["Cobble", "Java 17", "动态代理", "代理创建", "代理工厂", "cobble-dynamic", "DynamicConfig", "Proxy", "ProxyFactory", "addAopInterceptor", "proceed", "newProxyFactory", "apply", "批量创建代理", "Proxy.newProxyFactory"]
---

同一服务类型有多个实例时，先在 `DynamicConfig` 中注册一次规则，再用 `ProxyFactory.apply` 为每个目标创建代理。

## 运行示例 {#example}

保存为 `src/main/java/ProxyFactoryDemo.java`。

```java
import net.hasor.cobble.dynamic.DynamicConfig;
import net.hasor.cobble.dynamic.Proxy;
import net.hasor.cobble.dynamic.ProxyFactory;

public class ProxyFactoryDemo {
    public static class Service {
        public String value = "orders";

        public String name() {
            return value;
        }
    }

    public static void main(String[] args) throws Exception {
        var config = new DynamicConfig(Service.class);
        config.addAopInterceptor(m -> m.getName().equals("name"), call -> "[" + call.proceed() + "]");
        ProxyFactory<Service> factory = Proxy.newProxyFactory(config);
        Service billing = new Service();
        billing.value = "billing";
        System.out.println(factory.apply(new Service()).name());
        System.out.println(factory.apply(billing).name());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ProxyFactoryDemo
```

## 结果说明 {#result}

```text
[orders]
[billing]
```

两个结果都有方括号，说明同一套规则生效。括号内分别是 `orders` 和 `billing`，来自传给工厂的不同目标对象。

## 哪些状态可以共享 {#factory-scope}

把方法匹配条件放在工厂配置中。若拦截器需要保存单次调用的起始时间，把它放在拦截器的局部变量中，避免并发请求互相覆盖。

## 方法参考 {#api}

### 复用创建规则 {#api-factory}

为一套配置建立工厂，再把不同原对象交给 apply。避免将某一次调用的状态留在共享拦截器中。

`net.hasor.cobble.dynamic.Proxy`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Proxy.newProxyFactory(DynamicConfig)` | `config` | `ProxyFactory<T>` |

`net.hasor.cobble.dynamic.ProxyFactory`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ProxyFactory.apply(T)` | `original` | `T` |

## 延伸阅读 {#related}

- [对象代理](dynamic-proxy.md)
- [方法拦截](method-interception.md)
