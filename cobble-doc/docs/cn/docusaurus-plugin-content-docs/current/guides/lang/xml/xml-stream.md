---
slug: /guides/xml-stream
sidebar_position: 1
title: "逐个读取元素"
description: "用 XmlReader 观察 XML 文档、元素和文本事件，按路径跳过子树，检查空白与注释设置，并用独立游标读取纯文本叶子节点。"
keywords: ["Cobble", "Java 17", "基础工具", "XML", "流式处理", "逐个读取元素", "cobble-lang", "XmlAccept", "XmlReader", "XmlStreamEvent", "reader", "跳过子树和读取叶子", "StartElementEvent", "setIgnoreComment", "setIgnoreSpace"]
---

## 运行示例 {#example}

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
| `XmlStreamEvent.getCurrentElement()` | — | `QName` |
| `XmlStreamEvent.getLocation()` | — | `Location` |
| `XmlStreamEvent.getNamespaceContext()` | — | `NamespaceContext` |
| `XmlStreamEvent.getReader()` | — | `XMLStreamReader` |
| `XmlStreamEvent.getXpath()` | — | `String` |
| `XmlStreamEvent.isPartner(XmlStreamEvent)` | `e` | `boolean` |
| `XmlStreamEvent.isPublicEvent()` | — | `boolean` |
| `XmlStreamEvent.isSkip()` | — | `boolean` |
| `XmlStreamEvent.skip()` | — | `void` |

`net.hasor.cobble.io.xml.stream.XmlReader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlReader.close()` | — | `void` |
| `XmlReader.isIgnoreComment()` | — | `boolean` |
| `XmlReader.isIgnoreSpace()` | — | `boolean` |
| `XmlReader.reader(XmlAccept, String)` | `accept, ignoreXPath` | `void` |
| `XmlReader.setIgnoreComment(boolean)` | `ignoreComment` | `void` |
| `XmlReader.setIgnoreSpace(boolean)` | `ignoreSpace` | `void` |

`net.hasor.cobble.io.xml.stream.XmlAccept`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlAccept.beginAccept()` | — | `void` |
| `XmlAccept.endAccept()` | — | `void` |
| `XmlAccept.sendEvent(XmlStreamEvent)` | `e` | `void` |

### 元素和属性 {#api-elements-and-attributes}

在开始事件上读取属性和命名空间，按数量控制下标。结束事件用于收束当前元素；属性事件可关联所属元素。

<details>
<summary>StartElementEvent 的 17 个方法签名</summary>

`net.hasor.cobble.io.xml.stream.StartElementEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StartElementEvent.getAttributeCount()` | — | `int` |
| `StartElementEvent.getAttributeName(int)` | `index` | `QName` |
| `StartElementEvent.getAttributeType(String)` | `name` | `String` |
| `StartElementEvent.getAttributeType(int)` | `index` | `String` |
| `StartElementEvent.getAttributeValue(String)` | `name` | `String` |
| `StartElementEvent.getAttributeValue(int)` | `index` | `String` |
| `StartElementEvent.getElementName()` | — | `String` |
| `StartElementEvent.getElementText()` | — | `String` |
| `StartElementEvent.getName()` | — | `QName` |
| `StartElementEvent.getNamespaceCount()` | — | `int` |
| `StartElementEvent.getNamespacePrefix(int)` | `index` | `String` |
| `StartElementEvent.getNamespaceURI()` | — | `String` |
| `StartElementEvent.getNamespaceURI(String)` | `prefix` | `String` |
| `StartElementEvent.getNamespaceURI(int)` | `index` | `String` |
| `StartElementEvent.getPrefix()` | — | `String` |
| `StartElementEvent.isPartner(XmlStreamEvent)` | `e` | `boolean` |
| `StartElementEvent.isPublicEvent()` | — | `boolean` |

</details>

`net.hasor.cobble.io.xml.stream.EndElementEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `EndElementEvent.getElementName()` | — | `String` |
| `EndElementEvent.getName()` | — | `QName` |
| `EndElementEvent.getNamespaceCount()` | — | `int` |
| `EndElementEvent.getNamespacePrefix(int)` | `index` | `String` |
| `EndElementEvent.getNamespaceURI()` | — | `String` |
| `EndElementEvent.getNamespaceURI(String)` | `prefix` | `String` |
| `EndElementEvent.getNamespaceURI(int)` | `index` | `String` |
| `EndElementEvent.getPrefix()` | — | `String` |
| `EndElementEvent.isPartner(XmlStreamEvent)` | `e` | `boolean` |
| `EndElementEvent.isPublicEvent()` | — | `boolean` |

`net.hasor.cobble.io.xml.stream.AttributeEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AttributeEvent.getElementEvent()` | — | `XmlStreamEvent` |
| `AttributeEvent.getElementName()` | — | `String` |
| `AttributeEvent.getName()` | — | `QName` |
| `AttributeEvent.getNamespaceURI()` | — | `String` |
| `AttributeEvent.getPrefix()` | — | `String` |
| `AttributeEvent.getValue()` | — | `String` |
| `AttributeEvent.isPartner(XmlStreamEvent)` | `e` | `boolean` |
| `AttributeEvent.isPublicEvent()` | — | `boolean` |

### 文档和文本 {#api-document-and-text-events}

从文档开始事件读取编码和版本。文本事件区分普通字符、空白、注释和 CDATA，保留空白时避免使用修剪后的结果。

<details>
<summary>TextEvent 的 14 个方法签名</summary>

`net.hasor.cobble.io.xml.stream.TextEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `TextEvent.getOriginalText()` | — | `String` |
| `TextEvent.getText()` | — | `String` |
| `TextEvent.getTextCharacters()` | — | `char[]` |
| `TextEvent.getTextCharacters(int, char[], int, int)` | `sourceStart, target, targetStart, length` | `int` |
| `TextEvent.getTextLength()` | — | `int` |
| `TextEvent.getTextStart()` | — | `int` |
| `TextEvent.getTrimText()` | — | `String` |
| `TextEvent.isCDATAEvent()` | — | `boolean` |
| `TextEvent.isCharsEvent()` | — | `boolean` |
| `TextEvent.isCommentEvent()` | — | `boolean` |
| `TextEvent.isPartner(XmlStreamEvent)` | `e` | `boolean` |
| `TextEvent.isPublicEvent()` | — | `boolean` |
| `TextEvent.isSpaceEvent()` | — | `boolean` |
| `TextEvent.isWhiteSpace()` | — | `boolean` |

</details>

`net.hasor.cobble.io.xml.stream.StartDocumentEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StartDocumentEvent.getCharacterEncoding()` | — | `String` |
| `StartDocumentEvent.getEncoding()` | — | `String` |
| `StartDocumentEvent.getVersion()` | — | `String` |
| `StartDocumentEvent.isPartner(XmlStreamEvent)` | `e` | `boolean` |
| `StartDocumentEvent.isPublicEvent()` | — | `boolean` |

`net.hasor.cobble.io.xml.stream.EndDocumentEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `EndDocumentEvent.isPartner(XmlStreamEvent)` | `e` | `boolean` |
| `EndDocumentEvent.isPublicEvent()` | — | `boolean` |

## 延伸阅读 {#related}

- [XML](../../settings/formats/xml-settings.md)
- [写出文档](xml-write.md)
- [注册元素回调](xml-hooks.md)
