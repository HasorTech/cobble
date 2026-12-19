---
slug: /guides/providers
sidebar_position: 4
title: "选择实例作用域 · Provider"
sidebar_label: "选择实例作用域"
description: "Cobble Provider · 直接调用创建器每次都会构造对象。保存 asSingle 返回的提供者并重复调用它，才能在调用之间共享实例。"
keywords: ["Cobble", "Java 17", "基础工具", "对象", "选择实例作用域", "cobble-lang", "Provider", "asSingle", "实例和缓存范围", "InstanceProvider", "按键共享实例", "PrototypeScope", "Scope"]
---

## 运行示例 {#example}

保存为 `src/main/java/ProvidersDemo.java`。

```java
import net.hasor.cobble.provider.Provider;

public class ProvidersDemo {
    public static void main(String[] args) throws Exception {
        Provider<Object> create = Object::new;
        var shared = create.asSingle();
        System.out.println(create.get() == create.get());
        System.out.println(shared.get() == shared.get());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ProvidersDemo
```

## 结果说明 {#result}

```text
false
true
```

保存 asSingle 返回的提供者并重复调用它，才能在调用之间共享实例。

## 实例和缓存范围 {#provider-cache}

替换固定实例后，使用递增工厂比较单例、线程和类加载器范围内的重复调用。

保存为 `src/main/java/ProviderCache.java`。

```java
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.hasor.cobble.provider.InstanceProvider;
import net.hasor.cobble.provider.Provider;

public class ProviderCache {
    public static void main(String[] args) throws Exception {
        var fixed = new InstanceProvider<>("a");
        fixed.set("b");
        System.out.println(Arrays.asList(fixed.call(), Provider.of("a").call(), Provider.wrap("b").call()));
        AtomicInteger seq = new AtomicInteger();
        java.util.function.Supplier<Integer> next = seq::incrementAndGet;
        Provider<Integer> p = Provider.of(next);
        for (var item : List.of(p.asThread(), p.asLoader(), Provider.toSingle(next),
                Provider.toThread(next), Provider.toLoader(next))) {
            System.out.println(Arrays.asList(item.call(), item.call(), !item.toString().isEmpty()));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ProviderCache
```

```text
[b, a, b]
[1, 1, true]
[2, 2, true]
[3, 3, true]
[4, 4, true]
[5, 5, true]
```

## 按键共享实例 {#scope-keys}

原型作用域每次创建对象。串联单例后观察缓存的键数量，并在结束时清空缓存和加载器局部值。

保存为 `src/main/java/ScopeKeys.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.provider.PrototypeScope;
import net.hasor.cobble.provider.Scope;
import net.hasor.cobble.provider.SingletonScope;
import net.hasor.cobble.ref.ContextClassLoaderLocal;

public class ScopeKeys {
    public static void main(String[] args) throws Exception {
        Scope fresh = new PrototypeScope();
        var one = new SingletonScope();
        var create = fresh.scope("raw", Object::new);
        var shared = fresh.chainScope("key", one, Object::new);
        System.out.println(Arrays.asList(create.get() == create.get(), shared.get() == shared.get()));
        System.out.println(one.getSingletonData().size());
        one.clean();
        var local = new ContextClassLoaderLocal<String>();
        local.set("sample");
        System.out.println(local.get());
        local.unset();
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ScopeKeys
```

```text
[false, true]
1
sample
```

## 方法参考 {#api}

### 创建和包装 {#api-factories-and-wrappers}

区分包装现有值和每次调用创建器。需要复用时保留转换后返回的提供者，多次重新包装可能产生不同的共享范围。

<details>
<summary>Provider 的 17 个方法签名</summary>

`net.hasor.cobble.provider.Provider`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Provider.asLoader()` | — | `Provider<T>` |
| `Provider.asLoader(T)` | `target` | `Provider<T>` |
| `Provider.asSingle()` | — | `Provider<T>` |
| `Provider.asThread()` | — | `Provider<T>` |
| `Provider.asThread(T)` | `target` | `Provider<T>` |
| `Provider.call()` | — | `T` |
| `Provider.get()` | — | `T` |
| `Provider.of(Callable<T>)` | `callable` | `Provider<T>` |
| `Provider.of(Supplier<T>)` | `supplier` | `Provider<T>` |
| `Provider.of(T)` | `instance` | `Provider<T>` |
| `Provider.toLoader(Callable<T>)` | `callable` | `Provider<T>` |
| `Provider.toLoader(Supplier<T>)` | `supplier` | `Provider<T>` |
| `Provider.toSingle(Callable<T>)` | `callable` | `Provider<T>` |
| `Provider.toSingle(Supplier<T>)` | `supplier` | `Provider<T>` |
| `Provider.toThread(Callable<T>)` | `callable` | `Provider<T>` |
| `Provider.toThread(Supplier<T>)` | `supplier` | `Provider<T>` |
| `Provider.wrap(T)` | `target` | `Provider<T>` |

</details>

`net.hasor.cobble.provider.InstanceProvider`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `InstanceProvider.call()` | — | `T` |
| `InstanceProvider.set(T)` | `instance` | `void` |

### 作用域和清理 {#api-scope-and-cleanup}

按线程或类加载器复用时要考虑线程池和应用重载。清理共享对象前确认没有活跃调用方，替换上下文值时记住撤销旧绑定。

`net.hasor.cobble.provider.Scope`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Scope.chainScope(Object, Scope, Supplier<T>)` | `key, secondScope, provider` | `Supplier<T>` |
| `Scope.chainScope(Object, Scope[], Supplier<T>)` | `key, scopeChain, provider` | `Supplier<T>` |
| `Scope.chainScope(Object, Scope[], int, int, Supplier<T>)` | `key, scopeChain, start, end, provider` | `Supplier<T>` |
| `Scope.scope(Object, Supplier<T>)` | `key, provider` | `Supplier<T>` |

`net.hasor.cobble.ref.ContextClassLoaderLocal`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ContextClassLoaderLocal.get()` | — | `T` |
| `ContextClassLoaderLocal.set(T)` | `value` | `void` |
| `ContextClassLoaderLocal.unset()` | — | `void` |
| `ContextClassLoaderLocal.unset(ClassLoader)` | `classLoader` | `void` |

`net.hasor.cobble.provider.SingletonScope`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SingletonScope.clean()` | — | `void` |
| `SingletonScope.getSingletonData()` | — | `Map<Object, Supplier<?>>` |
| `SingletonScope.scope(Object, Supplier<T>)` | `key, provider` | `Supplier<T>` |

`net.hasor.cobble.provider.LoaderSingleProvider`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `LoaderSingleProvider.call()` | — | `T` |
| `LoaderSingleProvider.toString()` | — | `String` |

`net.hasor.cobble.provider.SingleProvider`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SingleProvider.call()` | — | `T` |
| `SingleProvider.toString()` | — | `String` |

`net.hasor.cobble.provider.ThreadSingleProvider`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ThreadSingleProvider.call()` | — | `T` |
| `ThreadSingleProvider.toString()` | — | `String` |

`net.hasor.cobble.provider.PrototypeScope`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `PrototypeScope.scope(Object, Supplier<T>)` | `key, provider` | `Supplier<T>` |

## 延伸阅读 {#related}

- [对象池化](object-pool.md)
- [LRU 缓存淘汰](cache.md)
- [处理空对象](values.md)
