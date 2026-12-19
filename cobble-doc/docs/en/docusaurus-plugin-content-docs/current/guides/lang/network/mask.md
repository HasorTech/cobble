---
slug: /guides/mask
sidebar_position: 3
title: "Calculate subnet masks · NetworkUtils"
sidebar_label: "Calculate subnet masks"
description: "Cobble NetworkUtils · Convert an IPv4 prefix length into a dotted mask with maskToStringByPrefixLength. Compare the network bits for 24-bit and 16-bit prefixes."
keywords: ["Cobble", "Java 17", "Networking", "Addresses", "Calculate subnet masks", "cobble-lang", "NetworkUtils", "maskToStringByPrefixLength", "Mask byte order", "maskByPrefixLength", "ipDataByInt"]
---

## Run the example {#example}

Save the class as `src/main/java/MaskDemo.java`.

```java
import net.hasor.cobble.NetworkUtils;

public class MaskDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(NetworkUtils.maskToStringByPrefixLength(24));
        System.out.println(NetworkUtils.maskToStringByPrefixLength(16));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MaskDemo
```

## Reading the result {#result}

```text
255.255.255.0
255.255.0.0
```

Compare the network bits for 24-bit and 16-bit prefixes.

## Mask byte order {#mask-bytes}

Convert a prefix to an integer and then bytes. Display unsigned octets and check local addresses without printing them.

Save as `src/main/java/MaskBytes.java`.

```java
import net.hasor.cobble.NetworkUtils;

public class MaskBytes {
    public static void main(String[] args) throws Exception {
        int mask = NetworkUtils.maskByPrefixLength(24);
        for (byte b : NetworkUtils.ipDataByInt(mask)) {
            System.out.println(Byte.toUnsignedInt(b));
        }
        System.out.println(NetworkUtils.localAddrForIPv4().stream().noneMatch(ip -> ip.contains(":")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MaskBytes
```

```text
255
255
255
0
true
```

## Method reference {#api}

### Prefix lengths {#api-prefix-lengths}

Use dotted text for display and numeric masks for bit operations. IPv4 prefix lengths range from 0 through 32.

`net.hasor.cobble.NetworkUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NetworkUtils.maskByPrefixLength(int)` | `length` | `int` |
| `NetworkUtils.maskToStringByPrefixLength(int)` | `length` | `String` |

## Related guides {#related}

- [Convert internationalized domains](io-network.md)
- [Convert IP addresses](ip-addresses.md)
- [Choose a bind address](bind.md)
