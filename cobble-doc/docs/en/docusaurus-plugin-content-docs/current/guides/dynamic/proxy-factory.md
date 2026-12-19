---
slug: /guides/proxy-factory
sidebar_position: 3
title: "Proxy factory · ProxyFactory"
sidebar_label: "Proxy factory"
description: "Configure one DynamicConfig rule and use Proxy.newProxyFactory to wrap orders and billing services while preserving each instance’s return value."
keywords: ["Cobble", "Java 17", "Dynamic proxies", "Creation", "Proxy factory", "cobble-dynamic", "DynamicConfig", "Proxy", "ProxyFactory", "addAopInterceptor", "proceed", "newProxyFactory", "apply", "proxy reuse", "Proxy.newProxyFactory"]
---

Register the interception rule once on `DynamicConfig`. Use `ProxyFactory.apply` to create a proxy for each target of the same service type.

## Run the example {#example}

Save the class as `src/main/java/ProxyFactoryDemo.java`.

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

## Reading the result {#result}

```text
[orders]
[billing]
```

Both values have brackets because they share a rule. The values inside, `orders` and `billing`, come from the two distinct targets passed to the factory.

## What to share {#factory-scope}

Keep method matching rules in the factory configuration. Store per-call data such as a start time in a local variable inside the interceptor so concurrent calls cannot overwrite it.

## Method reference {#api}

### Reusing creation rules {#api-factory}

Construct a factory from one configuration and pass each target to apply. Keep per-call state out of shared interceptors.

`net.hasor.cobble.dynamic.Proxy`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Proxy.newProxyFactory(DynamicConfig)` | `config` | `ProxyFactory<T>` |

`net.hasor.cobble.dynamic.ProxyFactory`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ProxyFactory.apply(T)` | `original` | `T` |

## Related guides {#related}

- [Object proxy](dynamic-proxy.md)
- [Method interception](method-interception.md)
