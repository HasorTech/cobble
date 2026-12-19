---
slug: /category/numbers
sidebar_position: 1
title: "数值"
sidebar_label: "数值"
description: "按用途选择 NumberUtils 的数值解析、高精度运算、舍入、比较和位运算方法，配合 Range、RandomUtils 和 RandomRatio 处理区间和随机抽取。"
keywords: ["Cobble", "Java", "数值", "NumberUtils", "Range", "RandomRatio", "RandomUtils"]
omitLead: true
---

Cobble 的数值工具负责把文本转换为合适的数值类型，处理不同类型之间的运算和舍入。区间比较、随机取值和按权重抽取也可以独立使用。

## 工具类和用法 {#usage}

- `NumberUtils` — 判断数值语法，识别基本类型和包装类型。[判断数字文本](numcheck.md) · [识别数值类型](numeric-types.md)
- `NumberUtils` — 按文本范围和精度选择数值类型。[创建数值对象](numparse.md) · [高精度数值](exact-numbers.md)
- `NumberUtils` — 处理混合运算、整商、余数和比较。[混合类型运算](math.md) · [除法和余数](quotient.md) · [比较数值和取最值](math.md#compare)
- `NumberUtils` — 选择小数位数和舍入规则。[数值舍入](round.md)
- `NumberUtils` — 对整数执行按位逻辑和移位运算。[整数位运算](number-bits.md)
- `Range` — 表示闭区间并判断包含和重叠。[判断区间交集](range-tuple.md)
- `RandomUtils` — 按范围生成整数、小数和随机字节。[生成随机数](random.md)
- `RandomRatio` — 按相对权重选择候选项。[按权重抽取](ratio.md)
