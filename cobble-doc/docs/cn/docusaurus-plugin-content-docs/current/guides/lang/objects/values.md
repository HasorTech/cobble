---
slug: /guides/values
sidebar_position: 1
title: "处理空对象 · ObjectUtils"
sidebar_label: "处理空对象"
description: "Cobble ObjectUtils · 可选用户名为 null 时用 defaultIfNull 回退到 guest。空字符串仍是有效引用，因此第二行显示长度为零。"
keywords: ["Cobble", "Java 17", "基础工具", "对象", "处理空对象", "cobble-lang", "ObjectUtils", "defaultIfNull", "checkPositive"]
---

## 运行示例 {#example}

保存为 `src/main/java/ValuesDemo.java`。

```java
import net.hasor.cobble.ObjectUtils;

public class ValuesDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(ObjectUtils.defaultIfNull(null, "guest"));
        System.out.println(ObjectUtils.defaultIfNull("", "guest").toString().length());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ValuesDemo
```

## 结果说明 {#result}

```text
guest
0
```

空字符串仍是有效引用，因此第二行显示长度为零。

## 参数校验 {#checks}

用 checkPositive 校验分页大小，避免非法值进入后续处理。

保存为 `src/main/java/ValuesChecksExample.java`。

```java
import net.hasor.cobble.ObjectUtils;

public class ValuesChecksExample {
    public static void main(String[] args) throws Exception {
        System.out.println(ObjectUtils.checkPositive(20, "pageSize"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ValuesChecksExample
```

```text
20
```

正数原样返回。允许零的参数使用 checkPositiveOrZero。

## 方法参考 {#api}

### 默认值和约束 {#api-defaults-and-constraints}

defaultIfNull 为缺失对象提供回退。check 系列用于明确拒绝非法参数。identityToString 适合在调试时区分内容相同的两个实例。

<details>
<summary>ObjectUtils 的 14 个方法签名</summary>

`net.hasor.cobble.ObjectUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ObjectUtils.assertTrue(boolean)` | `value` | `boolean` |
| `ObjectUtils.assertTrue(boolean, Object)` | `value, message` | `boolean` |
| `ObjectUtils.checkInRange(int, int, int, String)` | `i, start, end, name` | `int` |
| `ObjectUtils.checkInRange(long, long, long, String)` | `l, start, end, name` | `long` |
| `ObjectUtils.checkNotNull(T, String)` | `arg, text` | `T` |
| `ObjectUtils.checkPositive(int, String)` | `i, name` | `int` |
| `ObjectUtils.checkPositive(long, String)` | `l, name` | `long` |
| `ObjectUtils.checkPositiveOrZero(int, String)` | `i, name` | `int` |
| `ObjectUtils.checkPositiveOrZero(long, String)` | `l, name` | `long` |
| `ObjectUtils.defaultIfNull(Object, Object)` | `object, defaultValue` | `Object` |
| `ObjectUtils.identityToString(Object)` | `object` | `String` |
| `ObjectUtils.identityToString(StringBuffer, Object)` | `buffer, object` | `void` |
| `ObjectUtils.toString(Object)` | `obj` | `String` |
| `ObjectUtils.toString(Object, String)` | `obj, nullStr` | `String` |

</details>

## 延伸阅读 {#related}

- [元组类型（Tuple）](tuple.md)
- [选择实例作用域](providers.md)
- [对象池化](object-pool.md)
