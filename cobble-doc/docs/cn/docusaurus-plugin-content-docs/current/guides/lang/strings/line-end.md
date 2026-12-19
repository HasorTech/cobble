---
slug: /guides/line-end
sidebar_position: 9
title: "去除行尾 · StringUtils"
sidebar_label: "去除行尾"
description: "逐行处理日志时，chomp 只去掉末尾的一组换行符。chop 还会删除普通末字符，适合明确要去掉最后一个字符的场合。"
keywords: ["Cobble", "Java 17", "cobble-lang", "字符串", "去除行尾", "StringUtils", "chomp", "chop"]
---

## 运行示例 {#example}

保存为 `src/main/java/LineEndGuide.java`。

```java
import net.hasor.cobble.StringUtils;

public class LineEndGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(StringUtils.chomp("ok\r\n"));
        System.out.println(StringUtils.chomp("ok"));
        System.out.println(StringUtils.chop("ok"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LineEndGuide
```

## 运行结果 {#result}

```text
ok
ok
o
```

## 方法参考 {#api}

### 移除末尾 {#api-removing-a-suffix}

保留没有换行符的末字符时选 chomp。chop 会删除普通末字符，末尾为 CRLF 时会一起处理。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.chomp(String)` | `str` | `String` |
| `StringUtils.chomp(String, String)` | `str, separator` | `String` |
| `StringUtils.chop(String)` | `str` | `String` |

## 延伸阅读 {#related}

- [清理空白](trim.md)
- [字符串](index.md)
