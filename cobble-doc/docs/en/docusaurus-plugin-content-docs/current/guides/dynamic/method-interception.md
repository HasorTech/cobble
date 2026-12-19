---
slug: /guides/method-interception
sidebar_position: 4
title: "Method interception"
sidebar_label: "Method interception"
description: "Select classes and overloads with Matchers, inspect MethodInvocation arguments, trace the interceptor chain and read repeated @Aop declarations."
keywords: ["Cobble", "Java 17", "cobble-dynamic", "Dynamic proxies", "Method interception", "Matchers.annotatedWithMethod", "MethodInterceptor", "MethodInvocation", "call.proceed", "@Aop", "Proxy.newProxyInstance", "Restrict the target classes", "Distinguish overloads", "Inspect the invocation", "Inspect repeated annotations", "Matchers"]
---

A matcher selects which calls enter the chain. Each interceptor decides whether to continue. Use `@Aop` to declare an interceptor on a business method.

Each example runs independently.

## Match target methods {#match-methods}

Use `Matchers.annotatedWithMethod(Deprecated.class)` to flag legacy calls. Marking another method with the annotation keeps the rule independent of method names.

Save the class as `src/main/java/ProxyMatchersDemo.java`.

```java
import net.hasor.cobble.dynamic.Matchers;
import net.hasor.cobble.dynamic.Proxy;

public class ProxyMatchersDemo {
    public static class Service {
        @Deprecated public String old() {
            return "v1";
        }
        public String name() {
            return "v2";
        }
    }

    public static void main(String[] args) throws Exception {
        Service proxy = Proxy.newProxyInstance(new Service(),
                Matchers.annotatedWithMethod(Deprecated.class),
                call -> "legacy " + call.proceed());
        System.out.println(proxy.old());
        System.out.println(proxy.name());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ProxyMatchersDemo
```

```text
legacy v1
v2
```

The `@Deprecated` annotation on `old()` triggers the `legacy` prefix on `v1`. The unmarked `name()` returns `v2` unchanged.

Use `RetentionPolicy.RUNTIME` and annotate the method inspected by the matcher. An annotation placed only on the class will not satisfy this method rule.

### Restrict the target classes {#class-rules}

Select candidate classes by parent, annotation or name pattern. Compare explicit inclusion and exclusion with inheritance checks.

Save as `src/main/java/ClassRules.java`.

```java
import java.util.Arrays;
import java.util.Set;
import net.hasor.cobble.dynamic.Matchers;

public class ClassRules {
    public static void main(String[] args) throws Throwable {
        Class<?> type = Orders.class;
        System.out.println(Arrays.asList(
                Matchers.anyClass().test(type), Matchers.subClassesOf(Service.class).test(type)));
        System.out.println(Matchers.annotatedWithClass(Deprecated.class).test(type));
        System.out.println(Matchers.expressionClass("*Orders").test(type));
        System.out.println(Matchers.anyClassInclude(Set.of(Orders.class)).test(type));
        System.out.println(Matchers.anyClassExcludes(Set.of(Orders.class)).test(type));
    }

    public static class Service {}
    @Deprecated public static class Orders extends Service {}
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClassRules
```

```text
[true, true]
true
true
true
false
```

### Distinguish overloads {#overload-rules}

An exact method rule selects one signature. A method expression tests a description including the return and parameter types. Wildcards around the name can match both overloads.

Save as `src/main/java/OverloadRules.java`.

```java
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.dynamic.Matchers;

public class OverloadRules {
    public static void main(String[] args) throws Throwable {
        var first = OverloadRules.class.getMethod("find", int.class);
        var second = OverloadRules.class.getMethod("find", String.class);
        for (Method m : List.of(first, second)) {
            System.out.println(Arrays.asList(
                    Matchers.anyMethod().test(m), Matchers.withMethod(first).test(m)));
            System.out.println(Arrays.asList(
                    Matchers.annotatedWithMethod(Deprecated.class).test(m),
                    Matchers.expressionMethod("*find*").test(m)));
        }
    }

    @Deprecated public void find(int id) {}
    public void find(String code) {}
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=OverloadRules
```

```text
[true, true]
[true, true]
[true, false]
[false, true]
```

## Run an interceptor chain {#interceptor-chain}

Chain interceptors to time a call and wrap its result. `call.proceed()` advances to the next interceptor. The last interceptor proceeds to the target method.

The method filter decides whether a call enters the interceptor chain. Only `name` matches, so A and B run in registration order for that call. The unmatched `count` returns `3` directly.

Save the class as `src/main/java/InterceptorChainDemo.java`.

```java
import net.hasor.cobble.dynamic.Proxy;

public class InterceptorChainDemo {
    public static class Service {
        public String name() {
            return "orders";
        }

        public int count() {
            return 3;
        }
    }

    public static void main(String[] args) throws Exception {
        Service proxy = Proxy.newProxyInstance(new Service(),
                m -> m.getName().equals("name"),
                call -> "A(" + call.proceed() + ")",
                call -> "B(" + call.proceed() + ")");
        System.out.println(proxy.name());
        System.out.println(proxy.count());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=InterceptorChainDemo
```

```text
A(B(orders))
3
```

A enters before B. The method returns `orders`, B produces `B(orders)`, then A produces `A(B(orders))`. The outer layer enters first and returns last.

If A returns a cached value immediately, neither B nor the target runs. Place any logic that counts cache hits before the cache decision.

### Inspect the invocation {#call-details}

Inspect the method, arguments and receiver in an object proxy interceptor. Call proceed once and compare receiver identity and the business result.

Save as `src/main/java/CallDetails.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.dynamic.Proxy;

public class CallDetails {
    public static void main(String[] args) throws Throwable {
        Orders target = new Orders();
        Orders proxy = Proxy.newProxyInstance(target, m -> m.getName().equals("find"), call -> {
            System.out.println(Arrays.asList(
                    call.isProxy(), call.getMethod().getName(), Arrays.toString(call.getArguments())));
            System.out.println(call.getThis() == target);
            return call.proceed();
        });
        System.out.println(proxy.find(7));
    }

    public static class Orders {
        public String find(int id) { return "order-" + id; }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CallDetails
```

```text
[true, find, [7]]
true
order-7
```

Here getThis returns the original target. The first argument is 7 and proceeding returns order-7.

## @Aop annotations {#aop-annotation}

Use `@Aop` to keep a rule next to the business method it affects. When you call `Proxy.newProxyInstance(target)`, Cobble reads the annotations and creates the interceptors.

Save the class as `src/main/java/AnnotationProxyDemo.java`.

```java
import net.hasor.cobble.dynamic.Aop;
import net.hasor.cobble.dynamic.MethodInterceptor;
import net.hasor.cobble.dynamic.MethodInvocation;
import net.hasor.cobble.dynamic.Proxy;

public class AnnotationProxyDemo {
    public static class Tag implements MethodInterceptor {
        @Override
        public Object invoke(MethodInvocation call) throws Throwable {
            return "[found] " + call.proceed();
        }
    }

    public static class Orders {
        @Aop(Tag.class)
        public String find(int id) {
            return "order " + id;
        }

        public int count() {
            return 3;
        }
    }

    public static void main(String[] args) {
        Orders target = new Orders();
        Orders proxy = Proxy.newProxyInstance(target);
        System.out.println(target.find(12));
        System.out.println(proxy.find(12));
        System.out.println(proxy.count());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=AnnotationProxyDemo
```

```text
order 12
[found] order 12
3
```

Calling `target.find` directly returns the original value. Calling `find` on the proxy lets `Tag` prefix the result. The unannotated `count` returns the original number.

`Tag` is a public static class with an implicit public no-argument constructor. You can also apply `@Aop` at class level. To obtain the enhanced type first, call `Proxy.newProxyClass(Orders.class)`.

### Inspect repeated annotations {#repeated-advice}

Load annotation metadata into DynamicConfig, then inspect repeated interceptor declarations through AopSet without invoking the business method.

Save as `src/main/java/RepeatedAdvice.java`.

```java
import net.hasor.cobble.dynamic.Aop;
import net.hasor.cobble.dynamic.AopSet;
import net.hasor.cobble.dynamic.DynamicConfig;
import net.hasor.cobble.dynamic.MethodInterceptor;
import net.hasor.cobble.dynamic.MethodInvocation;

public class RepeatedAdvice {
    public static void main(String[] args) throws Throwable {
        var config = new DynamicConfig(RepeatedAdvice.class);
        config.loadAnnotation();
        System.out.println(config.hasChange());
        var method = RepeatedAdvice.class.getMethod("save");
        for (Aop group : method.getAnnotation(AopSet.class).value()) {
            System.out.println(group.value()[0].getSimpleName());
        }
    }

    @Aop(Trace.class)
    @Aop(Audit.class)
    public void save() {}
    public static class Trace implements MethodInterceptor {
        public Object invoke(MethodInvocation call) throws Throwable { return call.proceed(); }
    }
    public static class Audit extends Trace {}
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RepeatedAdvice
```

```text
true
Trace
Audit
```

## Method reference {#api}

### Class and method predicates {#api-matchers}

Use class predicates for types and method predicates for members. A Method identifies a specific overload. Expressions can match several methods.

<details>
<summary>Matchers · 11 signatures</summary>

`net.hasor.cobble.dynamic.Matchers`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Matchers.anyClass()` | `—` | `Predicate<Class<?>>` |
| `Matchers.anyMethod()` | `—` | `Predicate<Method>` |
| `Matchers.withMethod(Method)` | `method` | `Predicate<Method>` |
| `Matchers.annotatedWithClass(Class<? extends Annotation>)` | `annotationType` | `Predicate<Class<?>>` |
| `Matchers.annotatedWithMethod(Class<? extends Annotation>)` | `annotationType` | `Predicate<Method>` |
| `Matchers.subClassesOf(Class<?>)` | `superclass` | `Predicate<Class<?>>` |
| `Matchers.expressionClass(String)` | `matcherExpression` | `Predicate<Class<?>>` |
| `Matchers.expressionMethod(String)` | `matcherExpression` | `Predicate<Method>` |
| `Matchers.anyClassInclude(Set<Class<?>>)` | `checkTypes` | `Predicate<Class<?>>` |
| `Matchers.anyClassExcludes(Set<Class<?>>)` | `checkTypes` | `Predicate<Class<?>>` |
| `Matchers.anyMethod(Class<?>)` | `face` | `Predicate<Method>` |

</details>

### Registering interceptors {#api-advice}

Annotations hold interceptor classes while programmatic registration takes instances. Each interceptor decides whether to continue.

`net.hasor.cobble.dynamic.Aop`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Aop.value()` | `—` | `Class<? extends MethodInterceptor>[]` |

`net.hasor.cobble.dynamic.AopSet`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AopSet.value()` | `—` | `Aop[]` |

`net.hasor.cobble.dynamic.DynamicConfig`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DynamicConfig.addAopInterceptor(Predicate<Method>, MethodInterceptor...)` | `matcher, interceptors` | `void` |
| `DynamicConfig.loadAnnotation()` | `—` | `void` |

`net.hasor.cobble.dynamic.MethodInterceptor`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `MethodInterceptor.invoke(MethodInvocation)` | `invocation` | `Object` |

### Method invocation chain {#api-invocation}

Inspect the receiver and arguments through MethodInvocation. Calling proceed advances the chain and ultimately executes the method.

`net.hasor.cobble.dynamic.MethodInvocation`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `MethodInvocation.isProxy()` | `—` | `boolean` |
| `MethodInvocation.getMethod()` | `—` | `Method` |
| `MethodInvocation.getArguments()` | `—` | `Object[]` |
| `MethodInvocation.proceed()` | `—` | `Object` |
| `MethodInvocation.getThis()` | `—` | `Object` |

`net.hasor.cobble.dynamic.InvokerMethodInvocation`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `InvokerMethodInvocation.isProxy()` | `—` | `boolean` |
| `InvokerMethodInvocation.getMethod()` | `—` | `Method` |
| `InvokerMethodInvocation.getArguments()` | `—` | `Object[]` |
| `InvokerMethodInvocation.proceed()` | `—` | `Object` |
| `InvokerMethodInvocation.getThis()` | `—` | `Object` |

**Related guides**  [Add an interface](extensions/dynamic-interfaces.md) · [Proxy diagnostics](proxy-diagnostics.md)
