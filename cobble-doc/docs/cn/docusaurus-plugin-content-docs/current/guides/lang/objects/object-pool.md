---
slug: /guides/object-pool
sidebar_position: 5
title: "对象池化 · RecycleObjectPool"
sidebar_label: "对象池化"
description: "Cobble RecycleObjectPool · 可重复使用的缓冲区在归还前应清空。用 finally 保证异常时也能归还，调用 recycle 后不要继续持有并修改对象。"
keywords: ["Cobble", "Java 17", "基础工具", "对象", "对象池化", "cobble-lang", "RecycleObjectPool", "setLength", "append", "recycle"]
---

## 运行示例 {#example}

保存为 `src/main/java/ObjectPoolDemo.java`。

```java
import net.hasor.cobble.ref.RecycleObjectPool;

public class ObjectPoolDemo {
    public static void main(String[] args) throws Exception {
        var pool = new RecycleObjectPool<StringBuilder>(StringBuilder::new, b -> b.setLength(0), b -> b.setLength(0));
        var buffer = pool.get();
        try {
            System.out.println(buffer.append("done"));
        } finally {
            pool.recycle(buffer);
        }
        var next = pool.get();
        System.out.println(next.length());
        pool.recycle(next);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ObjectPoolDemo
```

## 结果说明 {#result}

```text
done
0
```

用 finally 保证异常时也能归还，调用 recycle 后不要继续持有并修改对象。

## 方法参考 {#api}

### 借用周期 {#api-borrowing-period}

get 取得对象后，用 finally 配对 recycle。归还前清除上次请求的状态，归还后停止访问该实例。

`net.hasor.cobble.ref.RecycleObjectPool`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `RecycleObjectPool.get()` | — | `T` |
| `RecycleObjectPool.recycle(T)` | `object` | `void` |

## 延伸阅读 {#related}

- [选择实例作用域](providers.md)
- [LRU 缓存淘汰](cache.md)
- [处理空对象](values.md)
