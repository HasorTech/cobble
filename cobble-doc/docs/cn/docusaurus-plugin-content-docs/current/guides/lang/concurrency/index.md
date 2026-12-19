---
slug: /category/concurrency
sidebar_position: 12
title: "并发"
sidebar_label: "并发"
description: "从线程工厂和线程池开始，学习等待异步结果、注册回调、安排定时任务和限制调用速率。"
keywords: ["Cobble", "Java", "并发", "ThreadUtils", "BasicFuture", "Future", "HashedWheelTimer", "QoSBucket"]
omitLead: true
---

并发工具用于安排后台任务、跨线程传递结果和控制执行节奏。线程池控制同时执行的任务数，定时器控制启动时间，限流器控制单位时间内允许的请求量。

## 工具类和用法 {#usage}

- `ThreadUtils` — 设置线程属性，创建线程工厂和固定大小的线程池。[创建线程工厂](thread-factory.md) · [创建固定线程池](thread-pool.md)
- `BasicFuture` — 在线程之间交付结果，报告失败、超时或取消。[等待异步结果](concurrency.md)
- `Futures` — 为缓存命中、失败和取消直接构造结果。[预先完成的异步结果](future-state.md)
- `BasicFuture` — 注册成功、失败、取消和最终完成回调。[注册完成回调](future-callbacks.md)
- `HashedWheelTimer` — 安排延时任务并通过任务句柄取消执行。[调度延时任务](timer.md)
- `QoSBucket` — 用令牌控制请求速率和突发容量。[限制请求速率](rate-limiting.md)
