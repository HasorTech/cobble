---
slug: /category/network
sidebar_position: 16
title: "网络"
sidebar_label: "网络"
description: "查找 IP 地址、掩码、绑定地址和端口相关示例，以及 TLS 连接中的主机名校验用法。"
keywords: ["Cobble", "Java", "网络", "NetworkUtils", "JsseUtils", "IP", "TLS"]
omitLead: true
---

网络工具用于处理域名和 IP 地址、确定服务监听地址以及读取 TLS 证书。启动服务前可以检查本地绑定条件，连接远端时可以核对证书声明的主机名。

## 工具类和用法 {#usage}

- `NetworkUtils` — 在国际化域名和 DNS 使用的 ASCII 形式之间转换。[转换国际化域名](io-network.md)
- `NetworkUtils` — 转换 IPv4 地址表示并按前缀长度计算掩码。[转换 IP 地址](ip-addresses.md) · [计算子网掩码](mask.md)
- `NetworkUtils` — 确定监听地址，检查本地端口当前是否可用。[选择绑定地址](bind.md) · [检查端口可用性](port.md)
- `JsseUtils` — 加载密钥库、构建密钥和信任管理器并核对主机身份。[加载证书](tls.md) · [校验主机名](hostname.md)
