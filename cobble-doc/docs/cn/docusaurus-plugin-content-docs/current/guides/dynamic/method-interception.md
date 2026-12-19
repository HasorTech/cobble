---
slug: /guides/method-interception
sidebar_position: 4
title: "方法拦截"
sidebar_label: "方法拦截"
description: "用 Matchers 区分类、方法和重载，读取 MethodInvocation 参数，观察拦截器链执行顺序，并通过 AopSet 检查重复的 @Aop 注解。"
keywords: ["Cobble", "Java 17", "cobble-dynamic", "动态代理", "方法拦截", "Matchers.annotatedWithMethod", "MethodInterceptor", "MethodInvocation", "call.proceed", "@Aop", "Proxy.newProxyInstance", "限定拦截的类", "区分同名重载", "读取调用上下文", "读取重复注解", "Matchers"]
---

匹配条件决定哪些方法进入拦截器链，拦截器决定何时调用下一层。需要把规则写在业务方法上时，可以用 `@Aop` 指定拦截器。

下面三个示例可以独立运行。

## 匹配目标方法 {#match-methods}

多个旧方法需要统一提示时，用 `Matchers.annotatedWithMethod(Deprecated.class)` 按注解匹配。新增旧接口标记时无需维护方法名列表。

保存为 `src/main/java/ProxyMatchersDemo.java`。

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

`old()` 声明了 `@Deprecated`，代理给原值 `v1` 加上 `legacy` 前缀。`name()` 没有该注解，返回 `v2`。

确保注解使用 `RetentionPolicy.RUNTIME`，并标在匹配器检查的方法上。只标在类上的注解无法通过这个方法注解条件。

### 限定拦截的类 {#class-rules}

先用父类型、注解或类名模式选择候选类型，再用包含和排除集合缩小范围。集合检查与继承关系检查分开验证。

保存为 `src/main/java/ClassRules.java`。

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

### 区分同名重载 {#overload-rules}

精确方法匹配只选一个签名。方法表达式匹配包含返回类型和参数的描述文本，名称两侧的通配符可以同时选中两个重载。

保存为 `src/main/java/OverloadRules.java`。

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

## 执行拦截器链 {#interceptor-chain}

同一次调用需要计时和结果包装时，可以串联多个拦截器。`call.proceed()` 把调用传给下一层，最后一层再进入目标方法。

方法过滤条件先决定是否进入拦截器链。示例只匹配 `name`，命中后按注册顺序执行 A 和 B。`count` 未命中，直接返回 `3`。

保存为 `src/main/java/InterceptorChainDemo.java`。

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

先进入 A，再进入 B。方法返回 `orders` 后，B 先生成 `B(orders)`，A 最后生成 `A(B(orders))`。最外层最先进入、最后返回。

若 A 直接返回缓存值，B 和目标方法都不会运行。需要统计缓存命中次数时，把统计逻辑放在缓存判断之前。

### 读取调用上下文 {#call-details}

在对象代理的拦截器中读取方法、实参和接收对象，再调用一次 proceed。分别核对接收对象与原对象的身份和业务返回值。

保存为 `src/main/java/CallDetails.java`。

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

这里 getThis 返回原对象。getArguments 的第一项是 7，继续调用后业务方法返回 order-7。

## @Aop 注解 {#aop-annotation}

如果拦截规则随业务方法一起维护，可以把 `@Aop` 写在方法上。调用 `Proxy.newProxyInstance(target)` 时，Cobble 读取注解并创建对应的拦截器。

保存为 `src/main/java/AnnotationProxyDemo.java`。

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

直接调用 `target.find` 得到原值。通过代理调用 `find` 时，`Tag` 在原结果前加上标记。`count` 没有标注，返回原值。

这里的 `Tag` 是公开静态类，提供隐式的公开无参构造方法。`@Aop` 也可声明在类上。若需要先得到增强类型，可调用 `Proxy.newProxyClass(Orders.class)`。

### 读取重复注解 {#repeated-advice}

先让 DynamicConfig 扫描注解，再用 AopSet 查看重复声明的拦截器类型。这里只读取规则，不执行业务方法。

保存为 `src/main/java/RepeatedAdvice.java`。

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

## 方法参考 {#api}

### 类匹配和方法匹配 {#api-matchers}

类谓词筛选类型，方法谓词筛选成员。选定重载时使用具体 Method，表达式适合批量选择。

<details>
<summary>Matchers 的 11 个方法签名</summary>

`net.hasor.cobble.dynamic.Matchers`

| 方法签名 | 参数名 | 返回类型 |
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

### 注册拦截器 {#api-advice}

注解保存拦截器类型，编程式配置接收拦截器实例。每个拦截器决定是否继续调用下一层。

`net.hasor.cobble.dynamic.Aop`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Aop.value()` | `—` | `Class<? extends MethodInterceptor>[]` |

`net.hasor.cobble.dynamic.AopSet`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AopSet.value()` | `—` | `Aop[]` |

`net.hasor.cobble.dynamic.DynamicConfig`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DynamicConfig.addAopInterceptor(Predicate<Method>, MethodInterceptor...)` | `matcher, interceptors` | `void` |
| `DynamicConfig.loadAnnotation()` | `—` | `void` |

`net.hasor.cobble.dynamic.MethodInterceptor`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `MethodInterceptor.invoke(MethodInvocation)` | `invocation` | `Object` |

### 方法调用链 {#api-invocation}

优先通过 MethodInvocation 获取接收对象和参数。调用 proceed 会推进链条，链尾执行实际方法。

`net.hasor.cobble.dynamic.MethodInvocation`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `MethodInvocation.isProxy()` | `—` | `boolean` |
| `MethodInvocation.getMethod()` | `—` | `Method` |
| `MethodInvocation.getArguments()` | `—` | `Object[]` |
| `MethodInvocation.proceed()` | `—` | `Object` |
| `MethodInvocation.getThis()` | `—` | `Object` |

`net.hasor.cobble.dynamic.InvokerMethodInvocation`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `InvokerMethodInvocation.isProxy()` | `—` | `boolean` |
| `InvokerMethodInvocation.getMethod()` | `—` | `Method` |
| `InvokerMethodInvocation.getArguments()` | `—` | `Object[]` |
| `InvokerMethodInvocation.proceed()` | `—` | `Object` |
| `InvokerMethodInvocation.getThis()` | `—` | `Object` |

**延伸阅读**　[添加接口](extensions/dynamic-interfaces.md) · [代理诊断](proxy-diagnostics.md)
