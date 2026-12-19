---
slug: /category/reflection
sidebar_position: 8
title: "反射"
sidebar_label: "反射"
description: "从 Java 处理器类的发现和调用入手，介绍 Cobble 如何检查继承关系、泛型参数和注解，再按参数类型查找构造器、字段和重载方法。"
keywords: ["Cobble", "Java", "反射", "Class", "JavaBean", "Annotation", "ClassUtils", "ResolvableType", "Annotations", "ConstructorUtils", "FieldUtils", "MethodUtils"]
omitLead: true
---

反射工具用于在运行时检查 Java 类型和操作对象。编写框架、通用绑定器或插件加载逻辑时，可以从 Class 取得继承关系、泛型和注解，再选择匹配的成员。

## 工具类和用法 {#usage}

- `ClassUtils` — 解析类名和继承关系，查找类加载器并判断类型兼容性。[查询继承关系](class-inspection.md) · [拆分类名](class-inspection.md#names)
- `ClassUtils` — 判断赋值兼容性并转换基本类型和包装类型。[类型兼容和装箱](type-match.md)
- `ByteCodeTools` — 生成和解析 JVM 类型及方法描述符。[JVM 类型描述符](bytecode.md)
- `ResolvableType` — 从父类、字段和方法签名中还原泛型参数。[解析泛型参数](generics.md)
- `Annotations` — 收集类、字段和方法上的注解并读取属性。[读取注解](annotations.md)
- `ConstructorUtils` — 按参数类型查找并调用构造器。[调用构造器](members.md)
- `FieldUtils` — 读取或写入实例字段和静态字段。[读写字段](fields.md)
- `MethodUtils` — 匹配重载签名，调用实例方法和静态方法。[调用重载方法](methods.md)
