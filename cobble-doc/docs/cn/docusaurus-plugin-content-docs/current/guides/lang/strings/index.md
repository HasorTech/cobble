---
slug: /category/strings
sidebar_position: 2
title: "字符串"
sidebar_label: "字符串"
description: "按用途查阅 StringUtils、CharUtils 和 StringEscapeUtils，比较空值处理、字符校验、文本查找、切分、替换、排版和转义方法，定位具体重载和 Java 示例。"
keywords: ["Cobble", "Java", "字符串", "StringUtils", "GenericTokenParser", "MatchUtils", "CharUtils", "StringEscapeUtils"]
omitLead: true
---

字符串工具用于校验、清理和转换文本。处理表单、日志或模板时，可以按输入规则保留空列、提取字段，再按目标格式拼接或转义。

## 工具类和用法 {#usage}

### 内容判断 {#input}

- `StringUtils` — 判断空白，按空引用、空串或空白分别设置默认值。[判断空白字符串](strings.md) · [空值回退](defaults.md)
- `CharUtils`、`StringUtils` — 检查单个字符或整段输入的字符组成。[判断字符类型](chars.md) · [校验字符串组成](text-check.md)
- `StringUtils` — 比较值、公共前缀、差异位置和编辑距离。[比较文本差异](text-compare.md)

### 查找和提取 {#search}

- `StringUtils` — 检查前后缀，定位重复出现的内容。[前缀和后缀](prefixes.md) · [查找字符位置](text-find.md) · [定位重复分隔符](substring.md#search)
- `StringUtils` — 按位置、长度或左右标记提取内容。[按位置截取](text-window.md) · [按标记截取子串](substring.md)
- `MatchUtils` — 用通配符匹配名称或转换为正则表达式。[通配符匹配](match.md)

### 清理和格式化 {#fields}

- `StringUtils` — 清理首尾空白、行结束符和连续空格。[清理空白](trim.md) · [去除行尾](line-end.md)
- `StringUtils` — 转换命名风格和大小写。[转换命名风格](case.md) · [首字母和大小写](letter-case.md)
- `StringUtils` — 控制文本宽度和字符顺序。[文本补齐和缩写](text-layout.md) · [反转和重复](text-reverse.md)
- `StringUtils` — 按分隔符或字符类别切分字段。[按分隔符拆分](split.md) · [多字符分隔符](split-rules.md) · [按字符类型切词](split-words.md)
- `StringUtils` — 拼接字段，替换或删除指定内容。[拼接字符串](join.md) · [批量替换文本](replace.md) · [删除和覆盖文本](text-remove.md)

### 模板和转义 {#output}

- `GenericTokenParser` — 定义模板边界并解析占位符。[替换模板占位符](tokens.md)
- `StringEscapeUtils`、`JavaUnicodeEscaper` — 按输出格式或码点范围转义文本。[转义特殊字符](text-escape.md) · [CSV 字段转义](csv-escape.md) · [按码点转义](unicode-escape.md)
