---
slug: /category/event-bus
sidebar_position: 18
title: "EventBus"
sidebar_label: "EventBus"
description: "Publish an event, choose a topic and register subscribers. Explore backpressure when consumers fall behind."
keywords: ["Cobble", "Java", "EventBus", "ConsumeStatus", "serialTopic", "Topic", "Subscription"]
omitLead: true
---

EventBus delivers events to listeners within an application. Inventory and notification modules can subscribe independently. Topics support serial delivery and asynchronous backpressure.

## Classes and usage {#usage}

- `EventBus` — Get a topic by name and payload type, subscribe and publish events. [Publish events](event-bus.md)
- `EventBus`, `Topic` — Create regular or serial topics and select delivery order. [Select a dispatch mode](event-topics.md)
- `Topic`, `Subscription` — Manage regular and one-shot subscriptions and unsubscribe. [Cancel a subscription](subscribe.md)
- `Topic`, `ConsumeStatus` — Retain pending events and resume delivery when a consumer is ready. [Handle backpressure](event-backpressure.md)
