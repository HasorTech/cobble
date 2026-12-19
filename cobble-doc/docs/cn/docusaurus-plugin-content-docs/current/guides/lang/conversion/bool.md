---
slug: /guides/bool
sidebar_position: 4
title: "转换布尔值 · BooleanUtils"
sidebar_label: "转换布尔值"
description: "Cobble BooleanUtils · 读取可选开关时，toBooleanObject 能区分未识别的文本和明确的 false。先决定缺省值，再转换为基本类型。"
keywords: ["Cobble", "Java 17", "基础工具", "类型转换", "转换布尔值", "cobble-lang", "BooleanUtils", "toBoolean", "toBooleanObject", "toBooleanDefaultIfNull", "toInteger", "可空开关", "isBooleanType", "isTrue"]
---

## 运行示例 {#example}

保存为 `src/main/java/BoolDemo.java`。

```java
import net.hasor.cobble.BooleanUtils;

public class BoolDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(BooleanUtils.toBoolean("yes"));
        System.out.println(BooleanUtils.toBooleanObject("unknown"));
        System.out.println(BooleanUtils.toBooleanDefaultIfNull(null, true));
        System.out.println(BooleanUtils.toInteger(false));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BoolDemo
```

## 结果说明 {#result}

```text
true
null
true
0
```

先决定缺省值，再转换为基本类型。

## 可空开关 {#nullable-flag}

未设置的开关既不等于真也不等于假。对照四个谓词，再检查两个选项中恰好有一个开启的情况。

保存为 `src/main/java/NullableFlag.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.BooleanUtils;

public class NullableFlag {
    public static void main(String[] args) throws Exception {
        System.out.println(BooleanUtils.isBooleanType(Boolean.class));
        for (Boolean flag : new Boolean[]{true, false, null}) {
            System.out.println(Arrays.asList(
                    BooleanUtils.isTrue(flag), BooleanUtils.isNotTrue(flag), BooleanUtils.isFalse(flag),
                    BooleanUtils.isNotFalse(flag)));
        }
        System.out.println(BooleanUtils.xor(new boolean[]{true, false}));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NullableFlag
```

```text
true
[true, false, false, true]
[false, true, true, false]
[false, true, false, true]
true
```

## 方法参考 {#api}

### 输入识别 {#api-recognizing-flags}

需要保留未知状态时优先选择包装类型返回值。isNotTrue 允许 null，而 isFalse 只接受明确的假值。自定义映射时注意参数顺序。

<details>
<summary>BooleanUtils 的 18 个方法签名</summary>

`net.hasor.cobble.BooleanUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BooleanUtils.isBooleanType(Class)` | `targetType` | `boolean` |
| `BooleanUtils.isFalse(Boolean)` | `bool` | `boolean` |
| `BooleanUtils.isNotFalse(Boolean)` | `bool` | `boolean` |
| `BooleanUtils.isNotTrue(Boolean)` | `bool` | `boolean` |
| `BooleanUtils.isTrue(Boolean)` | `bool` | `boolean` |
| `BooleanUtils.toBoolean(Boolean)` | `bool` | `boolean` |
| `BooleanUtils.toBoolean(String)` | `str` | `boolean` |
| `BooleanUtils.toBoolean(int)` | `value` | `boolean` |
| `BooleanUtils.toBoolean(Integer, Integer, Integer)` | `value, trueValue, falseValue` | `boolean` |
| `BooleanUtils.toBoolean(String, String, String)` | `str, trueString, falseString` | `boolean` |
| `BooleanUtils.toBoolean(int, int, int)` | `value, trueValue, falseValue` | `boolean` |
| `BooleanUtils.toBooleanObject(Integer)` | `value` | `Boolean` |
| `BooleanUtils.toBooleanObject(String)` | `str` | `Boolean` |
| `BooleanUtils.toBooleanObject(boolean)` | `bool` | `Boolean` |
| `BooleanUtils.toBooleanObject(int)` | `value` | `Boolean` |
| `BooleanUtils.toBooleanObject(Integer, Integer, Integer, Integer)` | `value, trueValue, falseValue, nullValue` | `Boolean` |
| `BooleanUtils.toBooleanObject(String, String, String, String)` | `str, trueString, falseString, nullString` | `Boolean` |
| `BooleanUtils.toBooleanObject(int, int, int, int)` | `value, trueValue, falseValue, nullValue` | `Boolean` |

</details>

## 延伸阅读 {#related}

- [转换请求参数](type-conversion.md)
- [数组装箱](boxing.md)
- [注册自定义转换器](custom-converter.md)
