---
slug: /guides/enumerations
sidebar_position: 7
title: "适配 Enumeration · CollectionUtils"
sidebar_label: "适配 Enumeration"
description: "对接旧式接口时，asEnumeration 可以把迭代器适配成 Enumeration。mergeEnumeration 依次消费多个来源，asList 将剩余结果收集成列表。"
keywords: ["Cobble", "Java 17", "cobble-lang", "集合", "适配 Enumeration", "CollectionUtils", "asEnumeration", "mergeEnumeration"]
---

## 运行示例 {#example}

保存为 `src/main/java/EnumerationsGuide.java`。

```java
import net.hasor.cobble.CollectionUtils;

public class EnumerationsGuide {
    public static void main(String[] args) throws Exception {
        var a = CollectionUtils.asEnumeration(java.util.List.of(1, 2).iterator());
        var b = java.util.Collections.enumeration(java.util.List.of(3));
        System.out.println(CollectionUtils.asList(CollectionUtils.mergeEnumeration(a, b)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=EnumerationsGuide
```

## 运行结果 {#result}

```text
[1, 2, 3]
```

## 方法参考 {#api}

### 枚举接口 {#api-enumeration-adapters}

从列表或迭代器获取枚举。合并时先消耗第一个枚举，再进入第二个，不能假设可以从头重读。

`net.hasor.cobble.CollectionUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CollectionUtils.asEnumeration(Iterator<T>)` | `iterator` | `Enumeration<T>` |
| `CollectionUtils.asEnumeration(List<T>)` | `list` | `Enumeration<T>` |
| `CollectionUtils.mergeEnumeration(Enumeration<T>, Enumeration<T>)` | `enum1, enum2` | `Enumeration<T>` |

## 延伸阅读 {#related}

- [合并迭代器](merge-iterator.md)
- [集合](index.md)
