---
slug: /guides/deferred-stream
sidebar_position: 7
title: "Spill data to disk · DeferredFileOutputStream"
sidebar_label: "Spill data to disk"
description: "Cobble DeferredFileOutputStream · With a three-byte threshold, exactly three bytes stay in memory. The fourth triggers a spill to disk. Remove the temporary file after use."
keywords: ["Cobble", "Java 17", "Basic utilities", "I/O streams", "Spill data to disk", "cobble-lang", "DeferredFileOutputStream", "write", "isInMemory", "Crossing the threshold", "ThresholdingOutputStream"]
---

## Run the example {#example}

Save the class as `src/main/java/DeferredStreamDemo.java`.

```java
import java.io.File;
import java.nio.file.Files;
import net.hasor.cobble.io.output.DeferredFileOutputStream;

public class DeferredStreamDemo {
    public static void main(String[] args) throws Exception {
        File file = File.createTempFile("spill", ".bin");
        try (var out = new DeferredFileOutputStream(3, file)) {
            out.write(new byte[]{1, 2, 3});
            System.out.println(out.isInMemory());
            out.write(4);
            System.out.println(out.isInMemory());
        } finally {
            Files.delete(file.toPath());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DeferredStreamDemo
```

## Reading the result {#result}

```text
true
false
```

The fourth triggers a spill to disk. Remove the temporary file after use.

## Crossing the threshold {#spill-threshold}

Keep two bytes in memory and spill on the third. Close the output before copying the entire payload.

Save as `src/main/java/SpillThreshold.java`.

```java
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import net.hasor.cobble.io.output.DeferredFileOutputStream;
import net.hasor.cobble.io.output.ThresholdingOutputStream;

public class SpillThreshold {
    public static void main(String[] args) throws Exception {
        File temp = Files.createTempFile("spill", ".bin").toFile();
        try {
            var dst = new DeferredFileOutputStream(2, temp);
            try (ThresholdingOutputStream stream = dst) {
                stream.write(new byte[]{1, 2});
                System.out.println(Arrays.asList(stream.getThreshold(), Arrays.toString(dst.getData())));
                stream.write(3);
                stream.flush();
                System.out.println(Arrays.asList(
                        stream.getByteCount(), stream.isThresholdExceeded(), temp.equals(dst.getFile())));
            }
            var out = new java.io.ByteArrayOutputStream();
            dst.writeTo(out);
            System.out.println(Arrays.toString(out.toByteArray()));
        } finally {
            Files.deleteIfExists(temp.toPath());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SpillThreshold
```

```text
[2, [1, 2]]
[3, true, true]
[1, 2, 3]
```

## Method reference {#api}

### Threshold and storage {#api-threshold-and-storage}

Check isInMemory before selecting bytes or a file. Finish and close the source before writeTo and clean up temporary files afterwards.

`net.hasor.cobble.io.output.ThresholdingOutputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ThresholdingOutputStream.close()` | — | `void` |
| `ThresholdingOutputStream.flush()` | — | `void` |
| `ThresholdingOutputStream.getByteCount()` | — | `long` |
| `ThresholdingOutputStream.getThreshold()` | — | `int` |
| `ThresholdingOutputStream.isThresholdExceeded()` | — | `boolean` |
| `ThresholdingOutputStream.write(byte[])` | `b` | `void` |
| `ThresholdingOutputStream.write(int)` | `b` | `void` |
| `ThresholdingOutputStream.write(byte[], int, int)` | `b, off, len` | `void` |

`net.hasor.cobble.io.output.DeferredFileOutputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DeferredFileOutputStream.close()` | — | `void` |
| `DeferredFileOutputStream.getData()` | — | `byte[]` |
| `DeferredFileOutputStream.getFile()` | — | `File` |
| `DeferredFileOutputStream.isInMemory()` | — | `boolean` |
| `DeferredFileOutputStream.writeTo(OutputStream)` | `out` | `void` |

## Related guides {#related}

- [Adapt a Reader](stream-adapters.md)
- [Adapt a Writer](writer-stream.md)
- [Copy streams](streams.md)
