---
slug: /guides/xml-write
sidebar_position: 2
title: "写出 XML · XmlWriter"
sidebar_label: "写出 XML"
description: "开发版示例。将读取事件直接交给 XmlWriter 输出到字节流。读取结果前先结束写入，检查属性值和转义后的文本是否保留。"
keywords: ["Cobble", "Java 17", "基础工具", "XML", "流式处理", "写出 XML", "cobble-lang", "XmlReader", "XmlWriter", "reader", "过滤空白和注释", "ByteArrayOutputStream", "setIgnoreComment"]
---

## 运行开发版示例 {#example}

本例需要[开发版依赖](../index.md#development)。

保存为 `src/main/java/XmlWriteDemo.java`。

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

## 结果说明 {#result}

```text
<?xml version="1.0" encoding="UTF-8"?><item id="7">A&amp;B</item>
```

读取结果前先结束写入，检查属性值和转义后的文本是否保留。

## 过滤空白和注释 {#writer-filters}

让读取端传递注释，再由写入端过滤。关闭写入器后检查输出中保留了正文。

保存为 `src/main/java/WriterFilters.java`。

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

## 方法参考 {#api}

### 输出生命周期 {#api-writer-lifecycle}

开始输出后按原有顺序传递事件，结束时完成文档并关闭资源。是否保留空白和注释会影响写出的内容。

`net.hasor.cobble.io.xml.stream.XmlWriter`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlWriter.beginAccept()`（仅开发版） | — | `void` |
| `XmlWriter.close()`（仅开发版） | — | `void` |
| `XmlWriter.endAccept()`（仅开发版） | — | `void` |
| `XmlWriter.isIgnoreComment()`（仅开发版） | — | `boolean` |
| `XmlWriter.isIgnoreSpace()`（仅开发版） | — | `boolean` |
| `XmlWriter.sendEvent(XmlStreamEvent)`（仅开发版） | `event` | `void` |
| `XmlWriter.setIgnoreComment(boolean)`（仅开发版） | `ignoreComment` | `void` |
| `XmlWriter.setIgnoreSpace(boolean)`（仅开发版） | `ignoreSpace` | `void` |

## 延伸阅读 {#related}

- [逐个读取元素](xml-stream.md)
- [注册元素回调](xml-hooks.md)
- [按命名空间解析](xml-namespace.md)
