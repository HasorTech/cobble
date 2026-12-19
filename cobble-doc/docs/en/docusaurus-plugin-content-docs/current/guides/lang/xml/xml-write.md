---
slug: /guides/xml-write
sidebar_position: 2
title: "Write XML · XmlWriter"
sidebar_label: "Write XML"
description: "Preview API. Send events directly to XmlWriter backed by a byte stream. Finish the writer before inspecting the resulting attribute and escaped text."
keywords: ["Cobble", "Java 17", "Basic utilities", "XML", "Streaming", "Write XML", "cobble-lang", "XmlReader", "XmlWriter", "reader", "Filtering whitespace and comments", "ByteArrayOutputStream", "setIgnoreComment"]
---

## Run the preview example {#example}

This example requires the [development build](../index.md#development).

Save the class as `src/main/java/XmlWriteDemo.java`.

```java
import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import net.hasor.cobble.io.xml.stream.XmlReader;
import net.hasor.cobble.io.xml.stream.XmlWriter;

public class XmlWriteDemo {
    public static void main(String[] args) throws Exception {
        var bytes = new ByteArrayOutputStream();
        var reader = new XmlReader(new StringReader("<item id='7'>A&amp;B</item>"));
        try (var writer = new XmlWriter(bytes)) {
            reader.reader(writer, null);
        }
        System.out.println(bytes.toString(StandardCharsets.UTF_8));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=XmlWriteDemo
```

## Reading the result {#result}

```text
<?xml version="1.0" encoding="UTF-8"?><item id="7">A&amp;B</item>
```

Finish the writer before inspecting the resulting attribute and escaped text.

## Filtering whitespace and comments {#writer-filters}

Pass comments through the reader and filter them at the writer. Inspect the retained content after closing the writer.

Save as `src/main/java/WriterFilters.java`.

```java
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import net.hasor.cobble.io.xml.stream.XmlReader;
import net.hasor.cobble.io.xml.stream.XmlWriter;

public class WriterFilters {
    public static void main(String[] args) throws Exception {
        var bytes = new java.io.ByteArrayOutputStream();
        String xml = "<r><!--note--><id>7</id></r>";
        try (var reader = new XmlReader(new StringReader(xml)); var writer = new XmlWriter(bytes)) {
            reader.setIgnoreComment(false);
            writer.setIgnoreComment(true);
            writer.setIgnoreSpace(true);
            System.out.println(Arrays.asList(writer.isIgnoreComment(), writer.isIgnoreSpace()));
            reader.reader(writer, null);
        }
        String text = bytes.toString(StandardCharsets.UTF_8);
        System.out.println(Arrays.asList(text.contains("note"), text.contains("7")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WriterFilters
```

```text
[true, true]
[false, true]
```

## Method reference {#api}

### Writer lifecycle {#api-writer-lifecycle}

Forward events in input order after starting the writer. Finish the document and close resources. Whitespace and comment flags affect the serialized result.

`net.hasor.cobble.io.xml.stream.XmlWriter`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlWriter.beginAccept()` (development only) | — | `void` |
| `XmlWriter.close()` (development only) | — | `void` |
| `XmlWriter.endAccept()` (development only) | — | `void` |
| `XmlWriter.isIgnoreComment()` (development only) | — | `boolean` |
| `XmlWriter.isIgnoreSpace()` (development only) | — | `boolean` |
| `XmlWriter.sendEvent(XmlStreamEvent)` (development only) | `event` | `void` |
| `XmlWriter.setIgnoreComment(boolean)` (development only) | `ignoreComment` | `void` |
| `XmlWriter.setIgnoreSpace(boolean)` (development only) | `ignoreSpace` | `void` |

## Related guides {#related}

- [Read XML elements](xml-stream.md)
- [Register element hooks](xml-hooks.md)
- [Parse by namespace](xml-namespace.md)
