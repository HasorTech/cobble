---
slug: /guides/defaults
sidebar_position: 2
title: "空值回退 · StringUtils"
sidebar_label: "空值回退"
description: "缺省值可以只替换 null，也可以覆盖空串或纯空白。表单提示通常用 defaultIfBlank，允许空格的字段则用 defaultIfEmpty。"
keywords: ["Cobble", "Java 17", "cobble-lang", "字符串", "空值回退", "StringUtils", "defaultString", "defaultIfEmpty", "defaultIfBlank", "输入约束", "ObjectUtils", "checkNotNull", "doConvert"]
---

## 运行示例 {#example}

保存为 `src/main/java/DefaultsGuide.java`。

```java
import net.hasor.cobble.StringUtils;

public class DefaultsGuide {
    public static void main(String[] args) throws Exception {
        String s = "  ";
        System.out.println(StringUtils.defaultString(null, "guest"));
        System.out.println(StringUtils.defaultIfEmpty(s, "guest").length());
        System.out.println(StringUtils.defaultIfBlank(s, "guest"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DefaultsGuide
```

## 运行结果 {#result}

```text
guest
2
guest
```

## 输入约束 {#valid-quantity}

先检查必填项，再转换并验证数量范围。零可以通过非负检查。

保存为 `src/main/java/ValidQuantity.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ObjectUtils;

public class ValidQuantity {
    public static void main(String[] args) throws Exception {
        String raw = ObjectUtils.checkNotNull("5", "quantity");
        int n = ObjectUtils.doConvert(raw, Integer::valueOf);
        System.out.println(Arrays.asList(
                ObjectUtils.checkInRange(n, 1, 10, "quantity"), ObjectUtils.checkPositiveOrZero(0,
                "stock")));
        System.out.println(Arrays.asList(
                ObjectUtils.assertTrue(n > 0), ObjectUtils.min(n, 3), ObjectUtils.max(n, 3)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ValidQuantity
```

```text
[5, 0]
[true, 3, 5]
```

## 方法参考 {#api}

### 回退条件 {#api-fallback-conditions}

defaultString 处理 null，defaultIfEmpty 再包括空串，defaultIfBlank 和 getOrDefault 还处理纯空白。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.defaultIfBlank(String, String)` | `str, defaultStr` | `String` |
| `StringUtils.defaultIfEmpty(String, String)` | `str, defaultStr` | `String` |
| `StringUtils.defaultString(String)` | `str` | `String` |
| `StringUtils.defaultString(String, String)` | `str, defaultStr` | `String` |
| `StringUtils.getOrDefault(String, String)` | `value, defaultValue` | `String` |

## 延伸阅读 {#related}

- [判断空白字符串](strings.md)
- [字符串](index.md)
