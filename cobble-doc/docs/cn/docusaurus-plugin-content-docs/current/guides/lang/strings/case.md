---
slug: /guides/case
sidebar_position: 10
title: "转换命名风格 · StringUtils"
sidebar_label: "转换命名风格"
description: "Cobble StringUtils · 数据库列名 order_id 可以用 lineToHump 转成 Java 属性名。将结果再交给 humpToLine，检查映射能否往返。"
keywords: ["Cobble", "Java 17", "基础工具", "字符串", "转换命名风格", "cobble-lang", "StringUtils", "lineToHump", "humpToLine"]
---

## 运行示例 {#example}

保存为 `src/main/java/CaseDemo.java`。

```java
import net.hasor.cobble.StringUtils;

public class CaseDemo {
    public static void main(String[] args) throws Exception {
        String key = StringUtils.lineToHump("order_id");
        System.out.println(key);
        System.out.println(StringUtils.humpToLine(key));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CaseDemo
```

## 结果说明 {#result}

```text
orderId
order_id
```

将结果再交给 humpToLine，检查映射能否往返。

## 方法参考 {#api}

### 命名转换 {#api-identifier-mapping}

字段映射要区分转换方向。下划线转驼峰使用 lineToHump，反向使用 humpToLine。缩写和连续大写需要用实际字段检查往返结果。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.humpToLine(String)` | `str` | `String` |
| `StringUtils.lineToHump(String)` | `name` | `String` |

## 延伸阅读 {#related}

- [清理空白](trim.md)
- [判断空白字符串](strings.md)
- [判断字符类型](chars.md)
