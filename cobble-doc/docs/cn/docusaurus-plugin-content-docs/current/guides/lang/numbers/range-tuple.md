---
slug: /guides/range-tuple
sidebar_position: 9
title: "判断区间交集 · Range"
sidebar_label: "判断区间交集"
description: "Range.between 包含两个端点。两个时段只共享 12 点也算重叠，求交集前先调用 isOverlappedBy。"
keywords: ["Cobble", "Java 17", "基础工具", "数值", "判断区间交集", "cobble-lang", "Range", "between", "isOverlappedBy", "intersectionWith", "getMinimum", "端点和区间关系"]
---

## 运行示例 {#example}

保存为 `src/main/java/RangeTupleDemo.java`。

```java
import net.hasor.cobble.ref.Range;

public class RangeTupleDemo {
    public static void main(String[] args) throws Exception {
        var hours = Range.between(9, 12);
        var next = Range.between(12, 15);
        System.out.println(hours.isOverlappedBy(next));
        System.out.println(hours.intersectionWith(next).getMinimum());
        System.out.println(hours.isOverlappedBy(Range.between(13, 15)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RangeTupleDemo
```

## 结果说明 {#result}

```text
true
12
false
```

两个时段只共享 12 点也算重叠，求交集前先调用 isOverlappedBy。

## 端点和区间关系 {#range-edges}

用单点区间检查包含关系，区分元素在区间外和两个区间完全分离。最后比较相同区间的值和散列。

保存为 `src/main/java/RangeEdges.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ref.Range;

public class RangeEdges {
    public static void main(String[] args) throws Exception {
        var r = Range.between(2, 5);
        var same = Range.between(2, 5);
        System.out.println(Arrays.asList(r.getMaximum(), r.contains(3), r.containsRange(Range.is(3))));
        System.out.println(Arrays.asList(r.isStartedBy(2), r.isEndedBy(5), r.elementCompareTo(6)));
        System.out.println(Arrays.asList(
                r.isAfter(1), r.isBefore(6), r.isAfterRange(Range.is(1)), r.isBeforeRange(Range.is(6))));
        System.out.println(Arrays.asList(r.isNaturalOrdering(), r.getComparator().compare(2, 5)));
        System.out.println(Arrays.asList(r.toString(), r.equals(same), r.hashCode() == same.hashCode()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RangeEdges
```

```text
[5, true, true]
[true, true, 1]
[true, true, true, true]
[true, -1]
[[2..5], true, true]
```

## 方法参考 {#api}

### 相对位置 {#api-relative-position}

区分单点、区间包含和部分重叠。端点也在闭区间内。调用 intersectionWith 前先确认两个区间有交集。

`net.hasor.cobble.ref.Range`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Range.contains(T)` | `element` | `boolean` |
| `Range.containsRange(Range<T>)` | `otherRange` | `boolean` |
| `Range.elementCompareTo(T)` | `element` | `int` |
| `Range.intersectionWith(Range<T>)` | `other` | `Range<T>` |
| `Range.isAfter(T)` | `element` | `boolean` |
| `Range.isAfterRange(Range<T>)` | `otherRange` | `boolean` |
| `Range.isBefore(T)` | `element` | `boolean` |
| `Range.isBeforeRange(Range<T>)` | `otherRange` | `boolean` |
| `Range.isEndedBy(T)` | `element` | `boolean` |
| `Range.isOverlappedBy(Range<T>)` | `otherRange` | `boolean` |
| `Range.isStartedBy(T)` | `element` | `boolean` |

### 区间构造 {#api-creating-intervals}

is 从单点创建区间，between 接收两个端点。使用自定义比较器时，最小值和最大值由比较器的顺序确定。

`net.hasor.cobble.ref.Range`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Range.between(T, T)` | `fromInclusive, toInclusive` | `Range<T>` |
| `Range.between(T, T, Comparator<T>)` | `fromInclusive, toInclusive, comparator` | `Range<T>` |
| `Range.equals(Object)` | `obj` | `boolean` |
| `Range.getComparator()` | — | `Comparator<T>` |
| `Range.getMaximum()` | — | `T` |
| `Range.getMinimum()` | — | `T` |
| `Range.hashCode()` | — | `int` |
| `Range.is(T)` | `element` | `Range<T>` |
| `Range.is(T, Comparator<T>)` | `element, comparator` | `Range<T>` |
| `Range.isNaturalOrdering()` | — | `boolean` |
| `Range.toString()` | — | `String` |
| `Range.toString(String)` | `format` | `String` |

## 延伸阅读 {#related}

- [混合类型运算](math.md)
- [数值舍入](round.md)
- [判断数字文本](numcheck.md)
