---
slug: /guides/tuple
sidebar_position: 3
title: "元组类型（Tuple）"
sidebar_label: "元组类型（Tuple）"
description: "用 Tuple.of 将不同类型的值组合成一个元组，通过 getArg0 和 getArg1 按位置读取名称和数量。"
keywords: ["Cobble", "Java 17", "基础工具", "对象", "元组类型", "cobble-lang", "Tuple", "getArg0", "getArg1", "固定位置和批量读取", "getArg2"]
---

`Tuple` 是按位置存放多个值的元组类型。下面用 `Tuple.of("orders", 12)` 把字符串和整数放在同一个元组里。

## 运行示例 {#example}

保存为 `src/main/java/TupleDemo.java`。

```java
import net.hasor.cobble.ref.Tuple;

public class TupleDemo {
    public static void main(String[] args) throws Exception {
        Tuple page = Tuple.of("orders", 12);
        String name = page.getArg0();
        int count = page.getArg1();
        System.out.println(name + "=" + count);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TupleDemo
```

## 结果说明 {#result}

```text
orders=12
```

取值时位置从零开始，调用双方需约定每个位置的类型，长期接口适合用具名字段。

## 固定位置和批量读取 {#tuple-positions}

位置从零开始。对照逐项访问与列表视图，再把数组传回工厂检查相等性。

保存为 `src/main/java/TuplePositions.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ref.Tuple;

public class TuplePositions {
    public static void main(String[] args) throws Exception {
        var t = Tuple.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9);
        System.out.println(Arrays.asList(t.getArg2(), t.getArg3(), t.getArg4(), t.getArg5()));
        System.out.println(Arrays.asList(t.getArg6(), t.getArg7(), t.getArg8(), t.getArg9()));
        var copy = Tuple.of(t.toArray());
        System.out.println(Arrays.asList(t.toString(), t.toList()));
        System.out.println(Arrays.asList(t.equals(copy), t.hashCode() == copy.hashCode()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TuplePositions
```

```text
[2, 3, 4, 5]
[6, 7, 8, 9]
[Tuple[0, 1, 2, 3, 4, 5, 6, 7, 8, 9], [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]]
[true, true]
```

## 方法参考 {#api}

### 位置和转换 {#api-positions-and-conversion}

of 按参数顺序保存元素，下标从零开始。使用与实际元组长度匹配的访问器，也可转成列表或数组后顺序处理。

<details>
<summary>Tuple 的 16 个方法签名</summary>

`net.hasor.cobble.ref.Tuple`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Tuple.equals(Object)` | `obj` | `boolean` |
| `Tuple.getArg0()` | — | `T` |
| `Tuple.getArg1()` | — | `T` |
| `Tuple.getArg2()` | — | `T` |
| `Tuple.getArg3()` | — | `T` |
| `Tuple.getArg4()` | — | `T` |
| `Tuple.getArg5()` | — | `T` |
| `Tuple.getArg6()` | — | `T` |
| `Tuple.getArg7()` | — | `T` |
| `Tuple.getArg8()` | — | `T` |
| `Tuple.getArg9()` | — | `T` |
| `Tuple.hashCode()` | — | `int` |
| `Tuple.of(Object...)` | `values` | `Tuple` |
| `Tuple.toArray()` | — | `Object[]` |
| `Tuple.toList()` | — | `List<T>` |
| `Tuple.toString()` | — | `String` |

</details>

## 延伸阅读 {#related}

- [处理空对象](values.md)
- [选择实例作用域](providers.md)
- [对象池化](object-pool.md)
