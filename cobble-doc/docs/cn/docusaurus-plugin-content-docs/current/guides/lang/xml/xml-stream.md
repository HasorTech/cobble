---
slug: /guides/xml-stream
sidebar_position: 1
title: "逐个读取元素 · XmlReader"
sidebar_label: "逐个读取元素"
description: "用 XmlReader 观察 XML 文档、元素和文本事件，按路径跳过子树，检查空白与注释设置，并用独立游标读取纯文本叶子节点。"
keywords: ["Cobble", "Java 17", "基础工具", "XML", "流式处理", "逐个读取元素", "cobble-lang", "XmlAccept", "XmlReader", "XmlStreamEvent", "reader", "跳过子树和读取叶子", "StartElementEvent", "setIgnoreComment", "setIgnoreSpace"]
---

## 运行开发版示例 {#example}

本例需要[开发版依赖](../index.md#development)。

保存为 `src/main/java/XmlStreamDemo.java`。

```java
import java.io.StringReader;
import net.hasor.cobble.io.xml.stream.XmlAccept;
import net.hasor.cobble.io.xml.stream.XmlReader;
import net.hasor.cobble.io.xml.stream.XmlStreamEvent;

public class XmlStreamDemo {
    public static void main(String[] args) throws Exception {
        var reader = new XmlReader(new StringReader("<r><id>7</id></r>"));
        reader.reader(new XmlAccept() {
            public void beginAccept() {}
            public void endAccept() {}
            public void sendEvent(XmlStreamEvent event) {
                System.out.println(event.getClass().getSimpleName());
            } }, null);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=XmlStreamDemo
```

## 结果说明 {#result}

```text
StartDocumentEvent
StartElementEvent
StartElementEvent
TextEvent
EndElementEvent
EndElementEvent
EndDocumentEvent
```

观察文档、嵌套元素和文本的先后顺序，无需构造完整对象树。

## 跳过子树和读取叶子 {#skip-branch}

在开始事件上跳过整个分支。读取纯文本叶子时使用独立的 StAX 游标，因为 getElementText 会消费对应结束标签。

保存为 `src/main/java/SkipBranch.java`。

```java
import java.io.StringReader;
import java.util.Arrays;
import net.hasor.cobble.io.xml.stream.StartElementEvent;
import net.hasor.cobble.io.xml.stream.XmlAccept;
import net.hasor.cobble.io.xml.stream.XmlReader;
import net.hasor.cobble.io.xml.stream.XmlStreamEvent;

public class SkipBranch {
    public static void main(String[] args) throws Exception {
        try (var reader = new XmlReader(new StringReader("<r><omit><x/></omit><keep/></r>"))) {
            reader.setIgnoreComment(true);
            reader.setIgnoreSpace(true);
            System.out.println(Arrays.asList(reader.isIgnoreComment(), reader.isIgnoreSpace()));
            reader.reader(new XmlAccept() {
                public void beginAccept() {}
                public void endAccept() {}
                public void sendEvent(XmlStreamEvent e) {
                    if (e instanceof StartElementEvent) {
                        if ("omit".equals(e.getCurrentElement().getLocalPart())) e.skip();
                        System.out.println(Arrays.asList(
                                e.getXpath(), e.isSkip(), e.isPublicEvent(), e.isPartner(e)));
                        System.out.println(Arrays.asList(
                                e.getReader() != null, e.getLocation() != null,
                                e.getNamespaceContext() != null));
                    }
                }
            }, null);
        }
        var factory = javax.xml.stream.XMLInputFactory.newFactory();
        var cursor = factory.createXMLStreamReader(new StringReader("<id>7</id>"));
        try {
            cursor.nextTag();
            System.out.println(new StartElementEvent("/id", cursor).getElementText());
        } finally {
            cursor.close();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SkipBranch
```

```text
[true, true]
[/r, false, false, false]
[true, true, true]
[/r/omit, true, false, false]
[true, true, true]
[/r/keep, false, false, false]
[true, true, true]
7
```

## 方法参考 {#api}

### 事件消费 {#api-consuming-events}

读取前设置空白和注释处理选项。消费方先初始化上下文，逐个处理事件，结束后释放状态。路径和位置信息可用于错误定位。

`net.hasor.cobble.io.xml.stream.XmlStreamEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlStreamEvent.getCurrentElement()`（仅开发版） | — | `QName` |
| `XmlStreamEvent.getLocation()`（仅开发版） | — | `Location` |
| `XmlStreamEvent.getNamespaceContext()`（仅开发版） | — | `NamespaceContext` |
| `XmlStreamEvent.getReader()`（仅开发版） | — | `XMLStreamReader` |
| `XmlStreamEvent.getXpath()`（仅开发版） | — | `String` |
| `XmlStreamEvent.isPartner(XmlStreamEvent)`（仅开发版） | `e` | `boolean` |
| `XmlStreamEvent.isPublicEvent()`（仅开发版） | — | `boolean` |
| `XmlStreamEvent.isSkip()`（仅开发版） | — | `boolean` |
| `XmlStreamEvent.skip()`（仅开发版） | — | `void` |

`net.hasor.cobble.io.xml.stream.XmlReader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlReader.close()`（仅开发版） | — | `void` |
| `XmlReader.isIgnoreComment()`（仅开发版） | — | `boolean` |
| `XmlReader.isIgnoreSpace()`（仅开发版） | — | `boolean` |
| `XmlReader.reader(XmlAccept, String)`（仅开发版） | `accept, ignoreXPath` | `void` |
| `XmlReader.setIgnoreComment(boolean)`（仅开发版） | `ignoreComment` | `void` |
| `XmlReader.setIgnoreSpace(boolean)`（仅开发版） | `ignoreSpace` | `void` |

`net.hasor.cobble.io.xml.stream.XmlAccept`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlAccept.beginAccept()`（仅开发版） | — | `void` |
| `XmlAccept.endAccept()`（仅开发版） | — | `void` |
| `XmlAccept.sendEvent(XmlStreamEvent)`（仅开发版） | `e` | `void` |

### 元素和属性 {#api-elements-and-attributes}

在开始事件上读取属性和命名空间，按数量控制下标。结束事件用于收束当前元素；属性事件可关联所属元素。

<details>
<summary>StartElementEvent 的 17 个方法签名</summary>

`net.hasor.cobble.io.xml.stream.StartElementEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StartElementEvent.getAttributeCount()`（仅开发版） | — | `int` |
| `StartElementEvent.getAttributeName(int)`（仅开发版） | `index` | `QName` |
| `StartElementEvent.getAttributeType(String)`（仅开发版） | `name` | `String` |
| `StartElementEvent.getAttributeType(int)`（仅开发版） | `index` | `String` |
| `StartElementEvent.getAttributeValue(String)`（仅开发版） | `name` | `String` |
| `StartElementEvent.getAttributeValue(int)`（仅开发版） | `index` | `String` |
| `StartElementEvent.getElementName()`（仅开发版） | — | `String` |
| `StartElementEvent.getElementText()`（仅开发版） | — | `String` |
| `StartElementEvent.getName()`（仅开发版） | — | `QName` |
| `StartElementEvent.getNamespaceCount()`（仅开发版） | — | `int` |
| `StartElementEvent.getNamespacePrefix(int)`（仅开发版） | `index` | `String` |
| `StartElementEvent.getNamespaceURI()`（仅开发版） | — | `String` |
| `StartElementEvent.getNamespaceURI(String)`（仅开发版） | `prefix` | `String` |
| `StartElementEvent.getNamespaceURI(int)`（仅开发版） | `index` | `String` |
| `StartElementEvent.getPrefix()`（仅开发版） | — | `String` |
| `StartElementEvent.isPartner(XmlStreamEvent)`（仅开发版） | `e` | `boolean` |
| `StartElementEvent.isPublicEvent()`（仅开发版） | — | `boolean` |

</details>

`net.hasor.cobble.io.xml.stream.EndElementEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `EndElementEvent.getElementName()`（仅开发版） | — | `String` |
| `EndElementEvent.getName()`（仅开发版） | — | `QName` |
| `EndElementEvent.getNamespaceCount()`（仅开发版） | — | `int` |
| `EndElementEvent.getNamespacePrefix(int)`（仅开发版） | `index` | `String` |
| `EndElementEvent.getNamespaceURI()`（仅开发版） | — | `String` |
| `EndElementEvent.getNamespaceURI(String)`（仅开发版） | `prefix` | `String` |
| `EndElementEvent.getNamespaceURI(int)`（仅开发版） | `index` | `String` |
| `EndElementEvent.getPrefix()`（仅开发版） | — | `String` |
| `EndElementEvent.isPartner(XmlStreamEvent)`（仅开发版） | `e` | `boolean` |
| `EndElementEvent.isPublicEvent()`（仅开发版） | — | `boolean` |

`net.hasor.cobble.io.xml.stream.AttributeEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AttributeEvent.getElementEvent()`（仅开发版） | — | `XmlStreamEvent` |
| `AttributeEvent.getElementName()`（仅开发版） | — | `String` |
| `AttributeEvent.getName()`（仅开发版） | — | `QName` |
| `AttributeEvent.getNamespaceURI()`（仅开发版） | — | `String` |
| `AttributeEvent.getPrefix()`（仅开发版） | — | `String` |
| `AttributeEvent.getValue()`（仅开发版） | — | `String` |
| `AttributeEvent.isPartner(XmlStreamEvent)`（仅开发版） | `e` | `boolean` |
| `AttributeEvent.isPublicEvent()`（仅开发版） | — | `boolean` |

### 文档和文本 {#api-document-and-text-events}

从文档开始事件读取编码和版本。文本事件区分普通字符、空白、注释和 CDATA，保留空白时避免使用修剪后的结果。

<details>
<summary>TextEvent 的 14 个方法签名</summary>

`net.hasor.cobble.io.xml.stream.TextEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `TextEvent.getOriginalText()`（仅开发版） | — | `String` |
| `TextEvent.getText()`（仅开发版） | — | `String` |
| `TextEvent.getTextCharacters()`（仅开发版） | — | `char[]` |
| `TextEvent.getTextCharacters(int, char[], int, int)`（仅开发版） | `sourceStart, target, targetStart, length` | `int` |
| `TextEvent.getTextLength()`（仅开发版） | — | `int` |
| `TextEvent.getTextStart()`（仅开发版） | — | `int` |
| `TextEvent.getTrimText()`（仅开发版） | — | `String` |
| `TextEvent.isCDATAEvent()`（仅开发版） | — | `boolean` |
| `TextEvent.isCharsEvent()`（仅开发版） | — | `boolean` |
| `TextEvent.isCommentEvent()`（仅开发版） | — | `boolean` |
| `TextEvent.isPartner(XmlStreamEvent)`（仅开发版） | `e` | `boolean` |
| `TextEvent.isPublicEvent()`（仅开发版） | — | `boolean` |
| `TextEvent.isSpaceEvent()`（仅开发版） | — | `boolean` |
| `TextEvent.isWhiteSpace()`（仅开发版） | — | `boolean` |

</details>

`net.hasor.cobble.io.xml.stream.StartDocumentEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StartDocumentEvent.getCharacterEncoding()`（仅开发版） | — | `String` |
| `StartDocumentEvent.getEncoding()`（仅开发版） | — | `String` |
| `StartDocumentEvent.getVersion()`（仅开发版） | — | `String` |
| `StartDocumentEvent.isPartner(XmlStreamEvent)`（仅开发版） | `e` | `boolean` |
| `StartDocumentEvent.isPublicEvent()`（仅开发版） | — | `boolean` |

`net.hasor.cobble.io.xml.stream.EndDocumentEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `EndDocumentEvent.isPartner(XmlStreamEvent)`（仅开发版） | `e` | `boolean` |
| `EndDocumentEvent.isPublicEvent()`（仅开发版） | — | `boolean` |

## 延伸阅读 {#related}

- [XML](../../settings/formats/xml-settings.md)
- [写出 XML](xml-write.md)
- [注册元素回调](xml-hooks.md)
