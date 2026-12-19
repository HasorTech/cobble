---
slug: /guides/bits
sidebar_position: 1
title: "Manipulate bits · BitUtils"
sidebar_label: "Manipulate bits"
description: "Cobble BitUtils · For flags, checkAnd requires every supplied mask to match. checkOr accepts any matching mask. Compare the same pair in the last two checks."
keywords: ["Cobble", "Java 17", "Codecs", "Binary representation", "Manipulate bits", "cobble-lang", "BitUtils", "checkAnd", "checkOr"]
---

## Run the example {#example}

Save the class as `src/main/java/BitsDemo.java`.

```java
import net.hasor.cobble.BitUtils;

public class BitsDemo {
    public static void main(String[] args) throws Exception {
        int flags = 0b0101;
        System.out.println(BitUtils.checkAnd(flags, 1, 4));
        System.out.println(BitUtils.checkAnd(flags, 1, 2));
        System.out.println(BitUtils.checkOr(flags, 1, 2));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BitsDemo
```

## Reading the result {#result}

```text
true
false
true
```

checkOr accepts any matching mask. Compare the same pair in the last two checks.

## Method reference {#api}

### Combining masks {#api-combining-masks}

Use checkAnd for all required bits and checkOr for any matching bit. A zero mask sets no permission bit.

`net.hasor.cobble.BitUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BitUtils.checkAnd(int, int...)` | `data, check` | `boolean` |
| `BitUtils.checkOr(int, int...)` | `data, check` | `boolean` |

## Related guides {#related}

- [Convert to bytes](byte-array.md)
- [Base64 encoding](codecs.md)
- [Stream Base64 data](base64-stream.md)
