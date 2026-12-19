---
slug: /guides/bind
sidebar_position: 4
title: "Choose a bind address · NetworkUtils"
sidebar_label: "Choose a bind address"
description: "Cobble NetworkUtils · Pass a loopback literal for a local test service. finalBindAddress resolves the address. Opening a listening socket is a separate step."
keywords: ["Cobble", "Java 17", "Networking", "Listening sockets", "Choose a bind address", "cobble-lang", "NetworkUtils", "finalBindAddress", "getHostAddress", "isLoopbackAddress"]
---

## Run the example {#example}

Save the class as `src/main/java/BindDemo.java`.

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

## Reading the result {#result}

```text
127.0.0.1
true
```

finalBindAddress resolves the address. Opening a listening socket is a separate step.

## Method reference {#api}

### Bind addresses {#api-bind-addresses}

Local IPv4 discovery identifies candidate interfaces. Loopback accepts local traffic only. Select the intended scope before binding.

`net.hasor.cobble.NetworkUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NetworkUtils.finalBindAddress(String)` | `hostString` | `InetAddress` |
| `NetworkUtils.localAddrForIPv4()` | — | `List<String>` |

## Related guides {#related}

- [Check port availability](port.md)
- [Convert internationalized domains](io-network.md)
- [Convert IP addresses](ip-addresses.md)
