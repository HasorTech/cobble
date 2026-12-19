---
slug: /guides/cache
sidebar_position: 6
title: "LRU 缓存淘汰 · SimpleLRU"
sidebar_label: "LRU 缓存淘汰"
description: "容量为二的 SimpleLRU 在插入第三项时淘汰最近最少访问的条目。读取 A 改变访问顺序，因此 B 先离开缓存。"
keywords: ["Cobble", "Java 17", "基础工具", "对象", "LRU 缓存淘汰", "cobble-lang", "SimpleLRU", "keySet"]
---

## 运行示例 {#example}

保存为 `src/main/java/CacheDemo.java`。

```java
import net.hasor.cobble.ref.SimpleLRU;

public class CacheDemo {
    public static void main(String[] args) throws Exception {
        var cache = new SimpleLRU<String, Integer>(2);
        cache.put("A", 1);
        cache.put("B", 2);
        cache.get("A");
        cache.put("C", 3);
        System.out.println(cache.keySet());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CacheDemo
```

## 结果说明 {#result}

```text
[A, C]
```

读取 A 改变访问顺序，因此 B 先离开缓存。

## 延伸阅读 {#related}

- [选择实例作用域](providers.md)
- [对象池化](object-pool.md)
- [处理空对象](values.md)
