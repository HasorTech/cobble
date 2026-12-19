---
slug: /guides/port
sidebar_position: 5
title: "Check port availability · NetworkUtils"
sidebar_label: "Check port availability"
description: "Cobble NetworkUtils · Let the OS assign a port and keep the socket open during the check. isPortAvailable reports a momentary observation and cannot reserve a port."
keywords: ["Cobble", "Java 17", "Networking", "Listening sockets", "Check port availability", "cobble-lang", "NetworkUtils", "getLocalPort", "isPortAvailable"]
---

## Run the example {#example}

Save the class as `src/main/java/PortDemo.java`.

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

## Reading the result {#result}

```text
false
```

isPortAvailable reports a momentary observation and cannot reserve a port.

## Method reference {#api}

### Port probes {#api-port-probes}

A probe describes availability at that instant and holds no reservation. Handle errors at bind time.

`net.hasor.cobble.NetworkUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NetworkUtils.isPortAvailable(int)` | `port` | `boolean` |

## Related guides {#related}

- [Choose a bind address](bind.md)
- [Convert internationalized domains](io-network.md)
- [Convert IP addresses](ip-addresses.md)
