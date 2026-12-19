---
slug: /guides/ratio
sidebar_position: 11
title: "按权重抽取 · RandomRatio"
sidebar_label: "按权重抽取"
description: "Cobble RandomRatio · 给两个候选项设置 3 比 1 的相对权重。getByRandom 每次抽取一个值，四次抽取并不保证恰好命中一次绿色。"
keywords: ["Cobble", "Java 17", "基础工具", "数值", "按权重抽取", "cobble-lang", "RandomRatio", "addRatio", "getFirst", "getLast", "按位置核对权重"]
---

## 运行示例 {#example}

保存为 `src/main/java/RatioDemo.java`。

```java
import java.util.List;
import net.hasor.cobble.ref.RandomRatio;

public class RatioDemo {
    public static void main(String[] args) throws Exception {
        var pool = new RandomRatio<String>();
        pool.addRatio(3, "blue");
        pool.addRatio(1, "green");
        System.out.println(pool.getFirst());
        System.out.println(pool.getLast());
        System.out.println(List.of("blue", "green").contains(pool.getByRandom()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RatioDemo
```

## 结果说明 {#result}

```text
blue
green
true
```

getByRandom 每次抽取一个值，四次抽取并不保证恰好命中一次绿色。

## 按位置核对权重 {#weighted-slots}

对照候选下标和权重边界。清空后再检查候选池。

保存为 `src/main/java/WeightedSlots.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ref.RandomRatio;

public class WeightedSlots {
    public static void main(String[] args) throws Exception {
        var pool = new RandomRatio<String>();
        pool.addRatio(2, "A");
        pool.addRatio(3, "B");
        pool.forEach(System.out::println);
        System.out.println(Arrays.asList(
                pool.getBoundaryCount(), pool.getByIndex(1), pool.getByBoundary(1)));
        pool.clearRatio();
        System.out.println(pool.isEmpty());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WeightedSlots
```

```text
A
B
[2, B, A]
true
```

## 方法参考 {#api}

### 权重和定位 {#api-weights-and-positions}

通过 addRatio 建立候选集。getByIndex 按序号选择，getByBoundary 按累计边界定位，getByRandom 按权重抽取。先排除空候选集。

`net.hasor.cobble.ref.RandomRatio`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `RandomRatio.addRatio(int, T)` | `ratio, value` | `void` |
| `RandomRatio.clearRatio()` | — | `void` |
| `RandomRatio.forEach(Consumer<T>)` | `action` | `void` |
| `RandomRatio.getBoundaryCount()` | — | `int` |
| `RandomRatio.getByBoundary(long)` | `boundaryNumber` | `T` |
| `RandomRatio.getByIndex(int)` | `index` | `T` |
| `RandomRatio.getByRandom()` | — | `T` |
| `RandomRatio.getFirst()` | — | `T` |
| `RandomRatio.getLast()` | — | `T` |
| `RandomRatio.isEmpty()` | — | `boolean` |

## 延伸阅读 {#related}

- [生成随机数](random.md)
- [判断数字文本](numcheck.md)
- [创建数值对象](numparse.md)
