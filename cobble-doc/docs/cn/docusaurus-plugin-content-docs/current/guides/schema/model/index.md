---
slug: /category/schema-model
sidebar_position: 1
omitLead: true
title: "结构模型"
description: "理解 Schema 如何组织类型、成员、约束和扩展属性。使用 Searchable 查找模型中的定义及其所有匹配位置。"
keywords: ["Cobble", "Java 17", "cobble-schema", "结构模型", "Schema", "Structure", "Type", "Member", "Constraint", "AttributeBag", "Searchable", "FindResult"]
---

`Schema` 保存类型、结构和全局函数。目录可以指定一个根类型。`Type` 描述值的形态，`Structure` 声明对象包含的成员，`StructureType` 将对象结构用作类型。

同一类型可以被多个成员引用。共享类型和各字段分别保存自己的约束与扩展属性。

## 模型组成 {#usage}

- `Schema` — [定义与成员](model.md)。先看目录与根类型的关系，再看对象如何通过成员引用其他定义。
- `Type` — [类型体系](types.md)。认识基本类型、容器类型、函数类型等声明，按值的形态选择类型。
- `Constraint` — [约束声明](constraints.md)。确定规则的归属，接入数据库联合唯一约束，扩展外键约束。
- `AttributeBag` — [属性袋](attributes.md)。了解哪些模型对象拥有属性袋，学习读写扩展属性。

## 定位声明 {#lookup}

`Schema` 和 `Structure` 都提供查找能力。查询结果中的路径相对于查询起点。同一个定义被多处引用时，可以取得它在各处的路径。

- `Searchable` — [查找定义](lookup.md)。按名称、条件或实例查找定义，取得所有匹配位置。
