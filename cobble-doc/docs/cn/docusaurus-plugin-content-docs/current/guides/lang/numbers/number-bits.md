---
slug: /guides/number-bits
sidebar_position: 8
title: "整数位运算 · NumberUtils"
sidebar_label: "整数位运算"
description: "用 NumberUtils 的 shiftLeft 和 and 构造标记位并读取组合标志。位序从零开始，最低位对应数值 1。"
keywords: ["Cobble", "Java 17", "基础工具", "数值", "整数位运算", "cobble-lang", "NumberUtils", "shiftLeft", "符号位和标志位", "or", "xor"]
---

## 运行示例 {#example}

保存为 `src/main/java/NumberBitsExample.java`。

```java
import net.hasor.cobble.NumberUtils;

public class NumberBitsExample {
    public static void main(String[] args) throws Exception {
        Number flag = NumberUtils.shiftLeft(1, 2);
        System.out.println(flag);
        System.out.println(NumberUtils.and(5, flag));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NumberBitsExample
```

## 结果说明 {#result}

```text
4
4
```

左移两位得到二进制 100。数值 5 的二进制为 101，按位与保留命中的 100。结果非零表示该位已设置。

## 符号位和标志位 {#signed-bits}

按位或用于合并标志，异或用于翻转标志。用负数观察两种右移如何填补高位。

保存为 `src/main/java/SignedBits.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.NumberUtils;

public class SignedBits {
    public static void main(String[] args) throws Exception {
        Number flags = NumberUtils.or(4, 2);
        System.out.println(Arrays.asList(flags, NumberUtils.xor(flags, 2)));
        System.out.println(Arrays.asList(
                NumberUtils.shiftRight(-4, 1), NumberUtils.shiftRightWithUnsigned(-4, 1)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SignedBits
```

```text
[6, 4]
[-2, 2147483646]
```

## 方法参考 {#api}

### 逻辑和移位 {#api-bitwise-operations}

and 提取交集位，or 合并，xor 标出不同位。右移负数时，普通右移保留符号，无符号右移在高位补零。

`net.hasor.cobble.NumberUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NumberUtils.and(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.or(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.shiftLeft(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.shiftRight(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.shiftRightWithUnsigned(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.xor(Number, Number)` | `obj1, obj2` | `Number` |

## 延伸阅读 {#related}

- [数值舍入](round.md)
- [混合类型运算](math.md)
