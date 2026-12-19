---
slug: /guides/bind
sidebar_position: 4
title: "选择绑定地址 · NetworkUtils"
sidebar_label: "选择绑定地址"
description: "Cobble NetworkUtils · 本地测试服务可显式传入回环地址。finalBindAddress 用来确定地址，真正开始监听仍需要创建套接字。"
keywords: ["Cobble", "Java 17", "网络", "服务监听", "选择绑定地址", "cobble-lang", "NetworkUtils", "finalBindAddress", "getHostAddress", "isLoopbackAddress"]
---

## 运行示例 {#example}

保存为 `src/main/java/BindDemo.java`。

```java
import net.hasor.cobble.NetworkUtils;

public class BindDemo {
    public static void main(String[] args) throws Exception {
        var address = NetworkUtils.finalBindAddress("127.0.0.1");
        System.out.println(address.getHostAddress());
        System.out.println(address.isLoopbackAddress());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BindDemo
```

## 结果说明 {#result}

```text
127.0.0.1
true
```

finalBindAddress 用来确定地址，真正开始监听仍需要创建套接字。

## 方法参考 {#api}

### 绑定地址 {#api-bind-addresses}

本地 IPv4 地址用于选择候选接口。回环地址只接受本机访问，绑定前确认服务的预期可达范围。

`net.hasor.cobble.NetworkUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NetworkUtils.finalBindAddress(String)` | `hostString` | `InetAddress` |
| `NetworkUtils.localAddrForIPv4()` | — | `List<String>` |

## 延伸阅读 {#related}

- [检查端口可用性](port.md)
- [转换国际化域名](io-network.md)
- [转换 IP 地址](ip-addresses.md)
