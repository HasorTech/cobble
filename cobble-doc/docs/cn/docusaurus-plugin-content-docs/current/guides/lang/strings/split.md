---
slug: /guides/split
sidebar_position: 14
title: "按分隔符拆分 · StringUtils"
sidebar_label: "按分隔符拆分"
description: "Cobble StringUtils · 按列号取值时要保留空列。split 会跳过相邻分隔符间的空项，splitPreserveAllTokens 还会保留末尾空列。"
keywords: ["Cobble", "Java 17", "基础工具", "字符串", "按分隔符拆分", "cobble-lang", "StringUtils", "split", "splitPreserveAllTokens"]
---

## 运行示例 {#example}

保存为 `src/main/java/SplitDemo.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class SplitDemo {
    public static void main(String[] args) throws Exception {
        String row = "A,,C,";
        System.out.println(Arrays.toString(StringUtils.split(row, ",")));
        System.out.println(Arrays.toString(StringUtils.splitPreserveAllTokens(row, ",")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SplitDemo
```

## 结果说明 {#result}

```text
[A, C]
[A, , C, ]
```

split 会跳过相邻分隔符间的空项，splitPreserveAllTokens 还会保留末尾空列。

## 方法参考 {#api}

### 字段保留 {#api-keeping-fields}

split 默认跳过连续分隔符间的空项。PreserveAllTokens 保留空项，splitKeep 则保留分隔信息。先明确是否需要空列，再选择重载。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.split(String)` | `str` | `String[]` |
| `StringUtils.split(String, String)` | `str, separatorChars` | `String[]` |
| `StringUtils.split(String, char)` | `str, separatorChar` | `String[]` |
| `StringUtils.split(String, String, int)` | `str, separatorChars, max` | `String[]` |
| `StringUtils.splitKeep(String, String)` | `str, separatorStr` | `String[]` |
| `StringUtils.splitKeep(String, char)` | `str, separatorChar` | `String[]` |
| `StringUtils.splitPreserveAllTokens(String)` | `str` | `String[]` |
| `StringUtils.splitPreserveAllTokens(String, String)` | `str, separatorChars` | `String[]` |
| `StringUtils.splitPreserveAllTokens(String, char)` | `str, separatorChar` | `String[]` |
| `StringUtils.splitPreserveAllTokens(String, String, int)` | `str, separatorChars, max` | `String[]` |

## 延伸阅读 {#related}

- [按标记截取子串](substring.md)
- [判断空白字符串](strings.md)
- [判断字符类型](chars.md)
