---
slug: /guides/ip-addresses
sidebar_position: 2
title: "Convert IP addresses · NetworkUtils"
sidebar_label: "Convert IP addresses"
description: "Cobble NetworkUtils · An IPv4 address stored in a signed int can appear negative when its high bit is set. ipDataToString recovers the dotted decimal representation."
keywords: ["Cobble", "Java 17", "Networking", "Addresses", "Convert IP addresses", "cobble-lang", "NetworkUtils", "ipStrToBytes", "ipDataByBytes", "ipDataToString"]
---

## Run the example {#example}

Save the class as `src/main/java/IpAddressesDemo.java`.

```java
import net.hasor.cobble.NetworkUtils;

public class IpAddressesDemo {
    public static void main(String[] args) throws Exception {
        byte[] bytes = NetworkUtils.ipStrToBytes("192.0.2.1");
        int value = NetworkUtils.ipDataByBytes(bytes);
        System.out.println(value);
        System.out.println(NetworkUtils.ipDataToString(value));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=IpAddressesDemo
```

## Reading the result {#result}

```text
-1073741311
192.0.2.1
```

ipDataToString recovers the dotted decimal representation.

## Method reference {#api}

### Address formats {#api-address-formats}

Choose dotted text, an integer or bytes. Java int is signed, so compare bit patterns or reconstructed addresses.

`net.hasor.cobble.NetworkUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NetworkUtils.ipDataByBytes(byte[])` | `ipData` | `int` |
| `NetworkUtils.ipDataByInt(int)` | `ipData` | `byte[]` |
| `NetworkUtils.ipDataToString(byte[])` | `ipData` | `String` |
| `NetworkUtils.ipDataToString(int)` | `ipData` | `String` |
| `NetworkUtils.ipStrToBytes(String)` | `ipData` | `byte[]` |

## Related guides {#related}

- [Convert internationalized domains](io-network.md)
- [Calculate subnet masks](mask.md)
- [Choose a bind address](bind.md)
