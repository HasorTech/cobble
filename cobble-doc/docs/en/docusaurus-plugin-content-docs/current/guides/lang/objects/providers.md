---
slug: /guides/providers
sidebar_position: 4
title: "Choose a provider scope · Provider"
sidebar_label: "Choose a provider scope"
description: "Cobble Provider · The original factory creates a fresh object per call. Keep the provider returned by asSingle and reuse that provider to share one instance."
keywords: ["Cobble", "Java 17", "Basic utilities", "Objects", "Choose a provider scope", "cobble-lang", "Provider", "asSingle", "Instances and cache scope", "InstanceProvider", "Sharing by key", "PrototypeScope", "Scope"]
---

## Run the example {#example}

Save the class as `src/main/java/ProvidersDemo.java`.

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

## Reading the result {#result}

```text
false
true
```

Keep the provider returned by asSingle and reuse that provider to share one instance.

## Instances and cache scope {#provider-cache}

Replace a fixed instance. Use a counter to compare repeated calls in singleton, thread and class loader scopes.

Save as `src/main/java/ProviderCache.java`.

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

## Sharing by key {#scope-keys}

The prototype creates a fresh object per request. Chain a singleton and inspect its cache, then clear both the cache and loader-local state.

Save as `src/main/java/ScopeKeys.java`.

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

## Method reference {#api}

### Factories and wrappers {#api-factories-and-wrappers}

Distinguish wrapping a value from invoking a factory each time. Retain the scoped provider returned by conversion instead of creating a new scope on each call.

<details>
<summary>Provider · 17 signatures</summary>

`net.hasor.cobble.provider.Provider`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `InstanceProvider.call()` | — | `T` |
| `InstanceProvider.set(T)` | `instance` | `void` |

### Scope and cleanup {#api-scope-and-cleanup}

Account for pooled threads and reloads when scoping to a thread or loader. Check active users before clearing a shared value and release stale bindings.

`net.hasor.cobble.provider.Scope`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Scope.chainScope(Object, Scope, Supplier<T>)` | `key, secondScope, provider` | `Supplier<T>` |
| `Scope.chainScope(Object, Scope[], Supplier<T>)` | `key, scopeChain, provider` | `Supplier<T>` |
| `Scope.chainScope(Object, Scope[], int, int, Supplier<T>)` | `key, scopeChain, start, end, provider` | `Supplier<T>` |
| `Scope.scope(Object, Supplier<T>)` | `key, provider` | `Supplier<T>` |

`net.hasor.cobble.ref.ContextClassLoaderLocal`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ContextClassLoaderLocal.get()` | — | `T` |
| `ContextClassLoaderLocal.set(T)` | `value` | `void` |
| `ContextClassLoaderLocal.unset()` | — | `void` |
| `ContextClassLoaderLocal.unset(ClassLoader)` | `classLoader` | `void` |

`net.hasor.cobble.provider.SingletonScope`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SingletonScope.clean()` | — | `void` |
| `SingletonScope.getSingletonData()` | — | `Map<Object, Supplier<?>>` |
| `SingletonScope.scope(Object, Supplier<T>)` | `key, provider` | `Supplier<T>` |

`net.hasor.cobble.provider.LoaderSingleProvider`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `LoaderSingleProvider.call()` | — | `T` |
| `LoaderSingleProvider.toString()` | — | `String` |

`net.hasor.cobble.provider.SingleProvider`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SingleProvider.call()` | — | `T` |
| `SingleProvider.toString()` | — | `String` |

`net.hasor.cobble.provider.ThreadSingleProvider`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ThreadSingleProvider.call()` | — | `T` |
| `ThreadSingleProvider.toString()` | — | `String` |

`net.hasor.cobble.provider.PrototypeScope`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `PrototypeScope.scope(Object, Supplier<T>)` | `key, provider` | `Supplier<T>` |

## Related guides {#related}

- [Object pooling](object-pool.md)
- [Evict LRU entries](cache.md)
- [Handle null objects](values.md)
