---
slug: /guides/dynamic-proxy
sidebar_position: 2
title: "Object proxy · Proxy.newProxyInstance"
sidebar_label: "Object proxy"
description: "Intercept one order lookup with Cobble Proxy.newProxyInstance, preserve its result through call.proceed and compare direct, proxied and unmatched calls."
keywords: ["Cobble", "Java 17", "Dynamic proxies", "Creation", "Object proxy", "cobble-dynamic", "Proxy", "newProxyInstance", "proceed", "method interception", "Proxy.newProxyInstance", "DynamicObject", "getOriginalObject"]
---

Start with an initialized `Orders` instance. An object proxy lets you prefix order lookups with `[found]` while direct calls on the original instance keep their existing behavior.

## Wrap an existing object {#intercept-find}

Pass the target, a method filter and an interceptor to `Proxy.newProxyInstance`. The interceptor calls `call.proceed()` once to get the original result and then adds the prefix.

Save this as `src/main/java/ProxyDemo.java`.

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

## Compare three calls {#run}

```bash
mvn -q compile exec:java -Dexec.mainClass=ProxyDemo
```

```text
east order 12
[found] east order 12
3
```

Both lookups read `east` from the original target. Only the call through the proxy adds `[found]`. The third call, `count()`, falls outside the filter and returns its original value.

This proxy works by generating a subclass. The example uses a public, extendable static nested class with a default no-argument constructor. Methods marked `final` cannot be intercepted.

## Distinguish overloads {#method-signature}

This condition selects every interceptable method named `find`. If a `find(String)` overload exists, also check the parameter count and types to select only the single-`int` signature.

## Method reference {#api}

### Wrapping objects {#api-objects}

Forward calls to an existing instance. Check its identity with getOriginalObject. Calling that instance directly bypasses the wrapper.

`net.hasor.cobble.dynamic.Proxy`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Proxy.newProxyInstance(T, Class<?>[], MethodInterceptor...)` | `instance, interfaces, interceptors` | `T` |
| `Proxy.newProxyInstance(T, Predicate<Method>, MethodInterceptor...)` | `instance, matchers, interceptors` | `T` |
| `Proxy.newProxyInstance(T)` | `instance` | `T` |
| `Proxy.buildInstanceClass(DynamicConfig)` | `config` | `Class<?>` |

`net.hasor.cobble.dynamic.DynamicObject`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DynamicObject.getOriginalObject()` | `—` | `Object` |

## Related guides {#related}

- [Dynamic proxy](proxy-class.md)
- [Proxy factory](proxy-factory.md)
- [Match target methods](method-interception.md#match-methods)
