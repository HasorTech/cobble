---
slug: /guides/convert-iterator
sidebar_position: 8
title: "转换遍历结果 · CollectionUtils"
sidebar_label: "转换遍历结果"
description: "Cobble CollectionUtils · 逐条读入数字文本时，convertIterator 在遍历时执行转换。这里两个结果按整数相加，输入错误也应在消费时处理。"
keywords: ["Cobble", "Java 17", "基础工具", "集合", "转换遍历结果", "cobble-lang", "CollectionUtils", "iterator", "convertIterator", "next"]
---

## 运行示例 {#example}

保存为 `src/main/java/ConvertIteratorDemo.java`。

```java
import java.util.List;
import net.hasor.cobble.CollectionUtils;

public class ConvertIteratorDemo {
    public static void main(String[] args) throws Exception {
        var rows = List.of("7", "21").iterator();
        var ids = CollectionUtils.convertIterator(rows, Integer::valueOf);
        System.out.println(ids.next() + ids.next());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ConvertIteratorDemo
```

## 结果说明 {#result}

```text
28
```

这里两个结果按整数相加，输入错误也应在消费时处理。

## 方法参考 {#api}

### 延迟转换 {#api-lazy-transformation}

转换发生在获取下一项时。把异常处理放在消费循环里，避免只捕获创建迭代器时的异常。

`net.hasor.cobble.CollectionUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CollectionUtils.convertIterator(Iterator<T>, Function<T, O>)` | `oriIterator, converter` | `Iterator<O>` |

## 延伸阅读 {#related}

- [合并迭代器](merge-iterator.md)
- [列表分批](collections.md)
- [按键分组](group.md)
