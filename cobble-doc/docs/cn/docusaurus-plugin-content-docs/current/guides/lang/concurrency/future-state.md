---
slug: /guides/future-state
sidebar_position: 4
title: "预先完成的异步结果 · Futures"
sidebar_label: "预先完成的异步结果"
description: "命中缓存时可以直接构造已完成的 Future，无需再启动工作线程。构造失败结果时保留原始异常，供调用方读取原因。"
keywords: ["Cobble", "Java 17", "cobble-lang", "并发", "预先完成的异步结果", "Futures", "buildCompleted", "buildFailed"]
---

## 运行示例 {#example}

保存为 `src/main/java/FutureStateGuide.java`。

```java
import net.hasor.cobble.concurrent.future.Futures;

public class FutureStateGuide {
    public static void main(String[] args) throws Exception {
        var ok = Futures.buildCompleted("cached");
        var fail = Futures.buildFailed(new IllegalStateException("missing"));
        System.out.println(ok.getResult());
        System.out.println(fail.getCause().getMessage());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FutureStateGuide
```

## 运行结果 {#result}

```text
cached
missing
```

## 方法参考 {#api}

### 立即可用的结果 {#api-ready-made-outcomes}

根据已有结果选择完成、失败或取消状态。没有工作需要安排时可使用空操作实例，失败对象应保留原始原因。

`net.hasor.cobble.concurrent.future.Futures`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Futures.buildCancel()` | — | `Future<T>` |
| `Futures.buildCompleted(T)` | `result` | `Future<T>` |
| `Futures.buildFailed(Throwable)` | `e` | `Future<T>` |
| `Futures.buildNoop()` | — | `Future<T>` |

## 延伸阅读 {#related}

- [等待异步结果](concurrency.md)
- [并发](index.md)
