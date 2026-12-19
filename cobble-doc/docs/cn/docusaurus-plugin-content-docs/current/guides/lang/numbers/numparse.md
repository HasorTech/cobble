---
slug: /guides/numparse
sidebar_position: 3
title: "创建数值对象 · NumberUtils"
sidebar_label: "创建数值对象"
description: "Cobble NumberUtils · createNumber 会根据文本范围和格式选择数值类型。超过 Integer 上界的结果不能直接强转为 Integer。"
keywords: ["Cobble", "Java 17", "基础工具", "数值", "创建数值对象", "cobble-lang", "NumberUtils", "createNumber", "指定目标类型", "createInteger", "createLong"]
---

## 运行示例 {#example}

保存为 `src/main/java/NumparseDemo.java`。

```java
import java.util.List;
import net.hasor.cobble.NumberUtils;

public class NumparseDemo {
    public static void main(String[] args) throws Exception {
        for (String s : List.of("42", "2147483648", "1.5")) {
            Number n = NumberUtils.createNumber(s);
            System.out.println(n.getClass().getSimpleName());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NumparseDemo
```

## 结果说明 {#result}

```text
Integer
Long
Float
```

超过 Integer 上界的结果不能直接强转为 Integer。

## 指定目标类型 {#parse-columns}

列类型已知时直接创建对应包装对象。对允许缺省的计数列，比较非法输入和显式回退值。

保存为 `src/main/java/ParseColumns.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.NumberUtils;

public class ParseColumns {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.asList(
                NumberUtils.createInteger("17"), NumberUtils.createLong("2147483648")));
        System.out.println(Arrays.asList(NumberUtils.createFloat("1.5"), NumberUtils.createDouble("1e3")));
        System.out.println(Arrays.asList(NumberUtils.stringToInt("x"), NumberUtils.stringToInt("x", -1)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ParseColumns
```

```text
[17, 2147483648]
[1.5, 1000.0]
[0, -1]
```

## 方法参考 {#api}

### 显式和自动类型 {#api-explicit-and-inferred-types}

固定类型使用相应的 create 方法并检查范围。自动选择时保留 Number 返回值，转换失败需要默认整数时使用 stringToInt 的默认值重载。

`net.hasor.cobble.NumberUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NumberUtils.createDouble(String)` | `val` | `Double` |
| `NumberUtils.createFloat(String)` | `val` | `Float` |
| `NumberUtils.createInteger(String)` | `val` | `Integer` |
| `NumberUtils.createLong(String)` | `val` | `Long` |
| `NumberUtils.createNumber(String)` | `val` | `Number` |
| `NumberUtils.stringToInt(String)` | `str` | `int` |
| `NumberUtils.stringToInt(String, int)` | `str, defaultValue` | `int` |

## 延伸阅读 {#related}

- [判断数字文本](numcheck.md)
- [混合类型运算](math.md)
- [数值舍入](round.md)
