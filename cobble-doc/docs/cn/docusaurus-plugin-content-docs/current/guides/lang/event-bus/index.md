---
slug: /category/event-bus
sidebar_position: 18
title: "EventBus"
sidebar_label: "EventBus"
description: "从发布第一条事件开始，了解主题路由、事件订阅和消费速度跟不上发布速度时的背压处理。"
keywords: ["Cobble", "Java", "EventBus", "ConsumeStatus", "serialTopic", "Topic", "Subscription"]
omitLead: true
---

EventBus 在应用内把事件分发给监听器。发布方只需发出事件，库存、通知等模块可以分别订阅。开发版的主题接口还支持串行派发和异步背压处理。

## 工具类和用法 {#usage}

- `EventBus` — 注册监听器并按事件名分发消息。[发布事件](event-bus.md)
- `EventBus`、`Topic` — 创建普通或串行主题并控制事件派发顺序。[选择主题派发模式](event-topics.md)
- `Topic`、`Subscription` — 管理普通订阅、一次性订阅和取消操作。[取消事件订阅](subscribe.md)
- `Topic`、`ConsumeStatus` — 在消费方暂时无法接收时保留事件并恢复派发。[处理异步背压](event-backpressure.md)
