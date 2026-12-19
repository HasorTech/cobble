---
slug: /guides/io-network
sidebar_position: 1
title: "Convert internationalized domains · NetworkUtils"
sidebar_label: "Convert internationalized domains"
description: "Read a UTF-8 list of domain names with IOUtils and convert between Unicode and ASCII DNS names using NetworkUtils."
keywords: ["Cobble", "Java 17", "Networking", "Addresses", "Convert internationalized domains", "cobble-lang", "IOUtils", "NetworkUtils", "Punycode", "toDNSAscii", "readLines"]
---

When importing a list of domains, convert each name to its ASCII form for DNS and back to Unicode for display. Supply just the host name, without a scheme, port or path.

## Read UTF-8 text {#read-domains}

The example uses an in-memory stream for two lines of input. `IOUtils.readLines` reads the entire stream and returns a list of lines.

Save this as `src/main/java/DomainDemo.java`.

```java
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import net.hasor.cobble.NetworkUtils;
import net.hasor.cobble.io.IOUtils;

public class DomainDemo {
    public static void main(String[] args) throws IOException {
        String names = "中国.中国\nexample.org";
        try (var input = IOUtils.toInputStream(names, StandardCharsets.UTF_8)) {
            for (String name : IOUtils.readLines(input, StandardCharsets.UTF_8)) {
                String ascii = NetworkUtils.toDNSAscii(name);
                System.out.println(ascii + " -> " + NetworkUtils.toDNSUnicode(ascii));
            }
        }
    }
}
```

## Compare the two forms {#run}

```bash
mvn -q compile exec:java -Dexec.mainClass=DomainDemo
```

```text
xn--fiqs8s.xn--fiqs8s -> 中国.中国
example.org -> example.org
```

`toDNSAscii` encodes the Chinese labels with the `xn--` prefix, and `toDNSUnicode` restores their readable form. Both conversions run locally without a DNS lookup.

## Method reference {#api}

### Domain conversion {#api-domain-conversion}

Pass only the host to DNS conversion. Separate schemes, paths and ports before encoding or decoding the name.

`net.hasor.cobble.NetworkUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NetworkUtils.toDNSAscii(String)` | `name` | `String` |
| `NetworkUtils.toDNSUnicode(String)` | `name` | `String` |

## Related guides {#related}

- [Iterate over lines](../streams/line-iterator.md)
- [Convert IP addresses](ip-addresses.md)
- [Calculate subnet masks](mask.md)
