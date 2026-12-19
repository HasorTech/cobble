---
slug: /guides/dynamic-interfaces
sidebar_position: 1
title: "Add an interface · DynamicConfig"
sidebar_label: "Add an interface"
description: "Add an interface with DynamicConfig.addImplements and compare the receiver, arguments and results of direct and forwarded interface calls."
keywords: ["Cobble", "Java 17", "Dynamic proxies", "Type extensions", "Add an interface", "cobble-dynamic", "DynamicConfig", "Proxy", "addImplements", "buildProxyClass", "runtime interface", "InvocationHandler", "Forward an interface invocation", "InvokerImplementInvocation", "isProxy"]
---

Pass an interface and handler to `addImplements`. Generate the extended type with `Proxy.buildProxyClass` and create an instance through its no-argument constructor.

## Run the example {#example}

Save the class as `src/main/java/DynamicInterfacesDemo.java`.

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

## Reading the result {#result}

```text
orders
true
added
```

The inherited `name()` returns `orders` and the same object passes `instanceof Label`. After the cast, the handler supplies `added` for `label()`.

## Handle a larger interface {#interface-handler}

The example has one interface method. For several methods, inspect the signature in `method`, read arguments from `values` and return a value compatible with the declared return type.

## Forward an interface invocation {#interface-dispatch}

Register an implementation with addImplements. Construct a single interface invocation explicitly to inspect how proceed forwards the receiver, method and arguments to that handler.

Save as `src/main/java/InterfaceDispatch.java`.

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

## Method reference {#api}

### Added interface calls {#api-dispatch}

Associate the interface with its handler through addImplements. The invocation passes the receiver, method and arguments to that handler.

`net.hasor.cobble.dynamic.DynamicConfig`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DynamicConfig.addImplements(Class<?>, InvocationHandler)` | `interfaceType, handler` | `void` |

`net.hasor.cobble.dynamic.InvokerImplementInvocation`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `InvokerImplementInvocation.isProxy()` | `—` | `boolean` |
| `InvokerImplementInvocation.getMethod()` | `—` | `Method` |
| `InvokerImplementInvocation.getArguments()` | `—` | `Object[]` |
| `InvokerImplementInvocation.proceed()` | `—` | `Object` |
| `InvokerImplementInvocation.getThis()` | `—` | `Object` |

## Related guides {#related}

- [Add dynamic properties](dynamic-properties.md)
- [Observe property changes](property-change.md)
- [Object proxy](../dynamic-proxy.md)
