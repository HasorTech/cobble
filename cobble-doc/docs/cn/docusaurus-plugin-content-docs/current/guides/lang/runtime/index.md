---
slug: /category/runtime
sidebar_position: 17
title: "运行环境"
sidebar_label: "运行环境"
description: "读取 Java 运行环境信息，注册退出任务，或查找日志、异常处理和函数适配相关示例。"
keywords: ["Cobble", "Java", "运行环境", "LoggerFactory", "EFunction", "JVM", "SystemUtils", "ExceptionUtils", "EConsumer", "ESupplier"]
omitLead: true
---

运行环境工具为 Java 程序提供启动参数读取、日志初始化和退出清理能力。程序执行失败时，还可以从包装异常中找到最初的原因，或在函数接口之间传递异常。

## 工具类和用法 {#usage}

- `SystemUtils` — 识别 JVM 和操作系统、读取启动属性并管理退出任务。[读取系统属性](system.md) · [注册退出钩子](shutdown.md)
- `LoggerFactory` — 选择日志实现并取得日志对象。[选择日志实现](logs.md)
- `ExceptionUtils` — 沿异常链定位根因，提取消息和堆栈。[提取异常原因](exceptions.md)
- `ExceptionUtils` — 按精确类型或父类型查找异常所在的层次。[定位异常链位置](error-chain.md)
- `EFunction`、`EConsumer`、`ESupplier` — 让函数、消费方和数据提供方传递受检异常。[传递函数异常](functions.md)
