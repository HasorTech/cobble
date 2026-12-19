---
slug: /guides/proxy-class
sidebar_position: 1
title: "Dynamic proxy · Implement an interface or generate a subclass"
sidebar_label: "Dynamic proxy"
description: "Build a dynamic proxy without an existing target. Implement Orders with InvocationHandler or generate a subclass with Proxy.newProxyClass and construct two instances."
keywords: ["Cobble", "Java 17", "cobble-dynamic", "Dynamic proxy", "InvocationHandler", "Proxy.newProxyInstance", "Proxy.newProxyClass", "Class.asSubclass", "getConstructor", "Proxy", "newProxyInstance"]
---

Start from an interface or a base class when no target exists. Supply a handler if you need an interface implementation immediately. Generate a class first if you need to control construction.

Run either example independently.

## Create an instance from an interface {#interface-proxy}

Pass `Orders` and an `InvocationHandler` to `Proxy.newProxyInstance`. With no target to call, the handler supplies the result. Save the class as `src/main/java/InterfaceProxyDemo.java`.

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

The argument to `find(12)` arrives in `values[0]`. The handler only implements `find` and throws for other methods.

## Generate a subclass {#example}

Here `Orders` is a class with a working lookup method. `Proxy.newProxyClass` returns a subclass, and `call.proceed()` invokes the superclass implementation. Save the class as `src/main/java/ProxyClassDemo.java`.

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

`asSubclass` checks compatibility with `Orders`. Both calls use the same public no-argument constructor and both lookups receive the prefix. The final `true` confirms that the objects are distinct.

## Method reference {#api}

### Generating proxy types {#api-generation}

Use an InvocationHandler for interfaces and interceptors for inherited methods. Keep the generated class for subsequent construction.

`net.hasor.cobble.dynamic.Proxy`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Proxy.newProxyInstance(Class<?>[], InvocationHandler)` | `interfaces, handler` | `Object` |
| `Proxy.newProxyClass(Class<?>[], InvocationHandler)` | `interfaces, handler` | `Class<?>` |
| `Proxy.newProxyClass(Class<?>, Class<?>[], MethodInterceptor...)` | `superType, interfaces, interceptors` | `Class<?>` |
| `Proxy.newProxyClass(Class<?>, Predicate<Method>, MethodInterceptor...)` | `superType, methodMatcher, interceptors` | `Class<?>` |
| `Proxy.newProxyClass(Class<?>)` | `superType` | `Class<?>` |
| `Proxy.buildProxyClass(DynamicConfig)` | `config` | `Class<?>` |

## Related guides {#related}

- [Add an interface](extensions/dynamic-interfaces.md)
- [Proxy diagnostics](proxy-diagnostics.md)
