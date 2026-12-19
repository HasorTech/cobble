---
slug: /category/conversion
sidebar_position: 6
title: "类型转换"
sidebar_label: "类型转换"
description: "从请求中的页码和开关入手，了解 Cobble 如何转换布尔值、为数组装箱和注册自定义转换器，以及如何用 tryCast 检查未知对象的类型。"
keywords: ["Cobble", "Java", "类型转换", "Converter", "ObjectUtils", "tryCast", "ConverterUtils", "ConverterBean", "BooleanUtils", "ArrayUtils"]
omitLead: true
---

类型转换工具用于把请求参数、数组和运行时对象交给要求特定 Java 类型的接口。内置规则能处理常用类型，业务类型可以注册自己的转换器。

## 工具类和用法 {#usage}

- `ConverterUtils`、`ConverterBean` — 将输入转换为指定 Java 类型，处理数字、日期和数组。[转换请求参数](type-conversion.md)
- `ArrayConverter`、`IntegerConverter` — 组合分隔规则与元素转换器，解析数组。[转换分隔列表](convert-list.md)
- `DateConverter`、`IntegerConverter` — 定制日期模板、时区和数字转换的回退值。[转换格式和默认值](convert-format.md)
- `ConverterUtils`、`ConverterBean` — 注册、查询和移除面向目标类型的转换规则。[注册自定义转换器](custom-converter.md)
- `BooleanUtils` — 解析开关值，处理未知值并转换成数字或文本。[转换布尔值](bool.md)
- `BooleanUtils` — 将开关状态输出为文本或数值标志。[布尔值输出格式](bool-output.md)
- `ArrayUtils` — 在基本类型数组和包装类型数组之间转换。[数组装箱](boxing.md)
- `ObjectUtils` — 检查运行时类型并在匹配后转换对象。[安全转换对象](convert-fallback.md)
