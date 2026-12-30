---
slug: /category/schema-validation
sidebar_position: 5
omitLead: true
title: "数据校验"
description: "使用 ValidateProcessor 执行类型与约束校验，读取错误路径、扩展业务规则、处理组合约束，并按需接入 JSR 380。"
keywords: ["Cobble", "Java 17", "cobble-schema", "数据校验", "ValidateProcessor", "Validator", "ValidationResult", "Jsr380Processor"]
---

`ValidateProcessor` 在收到 `processed` 事件时，根据当前声明检查保留下来的值。规则可以来自手工声明的约束，也可以由 Provider 从规范文档生成。遍历器提供当前位置的候选声明，校验处理器负责解释组合规则。

先用 `isValid()` 判断结果，再用 `firstError()` 定位第一个错误。需要为业务约束指定行为时，通过 `with` 注册 `Validator`。已有 Bean Validation 2.0 实现的项目还可以检查原始 Bean 上的注解。

## 用法 {#usage}

- `ValidateProcessor` — [内置校验规则](quickstart.md)。订单数量必须大于等于 1。用一份 JSON Schema 校验整个数组，找出第一项错误及触发它的规则。
- `Validator` — [扩展校验规则](rules.md)。让读取和写入共用同一个用户结构。用自定义校验规则在写入时拒绝客户端提交的只读编号，并定位出错的字段。
- `ValidationResult` — [组合约束校验](branches.md)。校验订单编号，比较三种组合规则的结果，区分约束作用于数组和作用于元素的差别。
- `Jsr380Processor` — [对象注解校验](jsr380.md)。把现有的 javax.validation.Validator 交给 Jsr380Processor。对原始 Java 对象执行注解校验，并读取违反约束的字段路径。
