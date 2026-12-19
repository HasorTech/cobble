---
slug: /guides/port
sidebar_position: 5
title: "检查端口可用性 · NetworkUtils"
sidebar_label: "检查端口可用性"
description: "Cobble NetworkUtils · 让操作系统分配端口并保持监听，然后检查该端口。isPortAvailable 只能反映探测时的状态，不能预留端口。"
keywords: ["Cobble", "Java 17", "网络", "服务监听", "检查端口可用性", "cobble-lang", "NetworkUtils", "getLocalPort", "isPortAvailable"]
---

## 运行示例 {#example}

保存为 `src/main/java/PortDemo.java`。

```java
import java.net.ServerSocket;
import net.hasor.cobble.NetworkUtils;

public class PortDemo {
    public static void main(String[] args) throws Exception {
        try (var server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            System.out.println(NetworkUtils.isPortAvailable(port));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PortDemo
```

## 结果说明 {#result}

```text
false
```

isPortAvailable 只能反映探测时的状态，不能预留端口。

## 方法参考 {#api}

### 探测时机 {#api-port-probes}

返回结果只反映探测时刻，本次调用并不持有端口。服务启动时仍要处理绑定失败。

`net.hasor.cobble.NetworkUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NetworkUtils.isPortAvailable(int)` | `port` | `boolean` |

## 延伸阅读 {#related}

- [选择绑定地址](bind.md)
- [转换国际化域名](io-network.md)
- [转换 IP 地址](ip-addresses.md)
