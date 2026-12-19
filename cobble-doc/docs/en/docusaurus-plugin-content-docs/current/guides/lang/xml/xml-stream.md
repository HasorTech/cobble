---
slug: /guides/xml-stream
sidebar_position: 1
title: "Read XML elements · XmlReader"
sidebar_label: "Read XML elements"
description: "Inspect document, element and text events with XmlReader. Skip subtrees, filter comments and read leaf text with a separate StAX cursor."
keywords: ["Cobble", "Java 17", "Basic utilities", "XML", "Streaming", "Read XML elements", "cobble-lang", "XmlAccept", "XmlReader", "XmlStreamEvent", "reader", "Skipping subtrees and reading leaves", "StartElementEvent", "setIgnoreComment", "setIgnoreSpace"]
---

## Run the preview example {#example}

This example requires the [development build](../index.md#development).

Save the class as `src/main/java/XmlStreamDemo.java`.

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

## Reading the result {#result}

```text
StartDocumentEvent
StartElementEvent
StartElementEvent
TextEvent
EndElementEvent
EndElementEvent
EndDocumentEvent
```

Observe document, nested element and text events in order without building an object tree.

## Skipping subtrees and reading leaves {#skip-branch}

Skip a branch at its start event. Read a text-only leaf on a separate StAX cursor because getElementText consumes the closing tag.

Save as `src/main/java/SkipBranch.java`.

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

## Method reference {#api}

### Consuming events {#api-consuming-events}

Set whitespace and comment handling before reading. Initialize the consumer, process events and release state at the end. Use paths and locations for diagnostics.

`net.hasor.cobble.io.xml.stream.XmlStreamEvent`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlStreamEvent.getCurrentElement()` (development only) | — | `QName` |
| `XmlStreamEvent.getLocation()` (development only) | — | `Location` |
| `XmlStreamEvent.getNamespaceContext()` (development only) | — | `NamespaceContext` |
| `XmlStreamEvent.getReader()` (development only) | — | `XMLStreamReader` |
| `XmlStreamEvent.getXpath()` (development only) | — | `String` |
| `XmlStreamEvent.isPartner(XmlStreamEvent)` (development only) | `e` | `boolean` |
| `XmlStreamEvent.isPublicEvent()` (development only) | — | `boolean` |
| `XmlStreamEvent.isSkip()` (development only) | — | `boolean` |
| `XmlStreamEvent.skip()` (development only) | — | `void` |

`net.hasor.cobble.io.xml.stream.XmlReader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlReader.close()` (development only) | — | `void` |
| `XmlReader.isIgnoreComment()` (development only) | — | `boolean` |
| `XmlReader.isIgnoreSpace()` (development only) | — | `boolean` |
| `XmlReader.reader(XmlAccept, String)` (development only) | `accept, ignoreXPath` | `void` |
| `XmlReader.setIgnoreComment(boolean)` (development only) | `ignoreComment` | `void` |
| `XmlReader.setIgnoreSpace(boolean)` (development only) | `ignoreSpace` | `void` |

`net.hasor.cobble.io.xml.stream.XmlAccept`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlAccept.beginAccept()` (development only) | — | `void` |
| `XmlAccept.endAccept()` (development only) | — | `void` |
| `XmlAccept.sendEvent(XmlStreamEvent)` (development only) | `e` | `void` |

### Elements and attributes {#api-elements-and-attributes}

Inspect attributes and namespaces on start events and respect their counts when indexing. End events close elements. Attribute events link to the owning element.

<details>
<summary>StartElementEvent · 17 signatures</summary>

`net.hasor.cobble.io.xml.stream.StartElementEvent`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StartElementEvent.getAttributeCount()` (development only) | — | `int` |
| `StartElementEvent.getAttributeName(int)` (development only) | `index` | `QName` |
| `StartElementEvent.getAttributeType(String)` (development only) | `name` | `String` |
| `StartElementEvent.getAttributeType(int)` (development only) | `index` | `String` |
| `StartElementEvent.getAttributeValue(String)` (development only) | `name` | `String` |
| `StartElementEvent.getAttributeValue(int)` (development only) | `index` | `String` |
| `StartElementEvent.getElementName()` (development only) | — | `String` |
| `StartElementEvent.getElementText()` (development only) | — | `String` |
| `StartElementEvent.getName()` (development only) | — | `QName` |
| `StartElementEvent.getNamespaceCount()` (development only) | — | `int` |
| `StartElementEvent.getNamespacePrefix(int)` (development only) | `index` | `String` |
| `StartElementEvent.getNamespaceURI()` (development only) | — | `String` |
| `StartElementEvent.getNamespaceURI(String)` (development only) | `prefix` | `String` |
| `StartElementEvent.getNamespaceURI(int)` (development only) | `index` | `String` |
| `StartElementEvent.getPrefix()` (development only) | — | `String` |
| `StartElementEvent.isPartner(XmlStreamEvent)` (development only) | `e` | `boolean` |
| `StartElementEvent.isPublicEvent()` (development only) | — | `boolean` |

</details>

`net.hasor.cobble.io.xml.stream.EndElementEvent`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `EndElementEvent.getElementName()` (development only) | — | `String` |
| `EndElementEvent.getName()` (development only) | — | `QName` |
| `EndElementEvent.getNamespaceCount()` (development only) | — | `int` |
| `EndElementEvent.getNamespacePrefix(int)` (development only) | `index` | `String` |
| `EndElementEvent.getNamespaceURI()` (development only) | — | `String` |
| `EndElementEvent.getNamespaceURI(String)` (development only) | `prefix` | `String` |
| `EndElementEvent.getNamespaceURI(int)` (development only) | `index` | `String` |
| `EndElementEvent.getPrefix()` (development only) | — | `String` |
| `EndElementEvent.isPartner(XmlStreamEvent)` (development only) | `e` | `boolean` |
| `EndElementEvent.isPublicEvent()` (development only) | — | `boolean` |

`net.hasor.cobble.io.xml.stream.AttributeEvent`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AttributeEvent.getElementEvent()` (development only) | — | `XmlStreamEvent` |
| `AttributeEvent.getElementName()` (development only) | — | `String` |
| `AttributeEvent.getName()` (development only) | — | `QName` |
| `AttributeEvent.getNamespaceURI()` (development only) | — | `String` |
| `AttributeEvent.getPrefix()` (development only) | — | `String` |
| `AttributeEvent.getValue()` (development only) | — | `String` |
| `AttributeEvent.isPartner(XmlStreamEvent)` (development only) | `e` | `boolean` |
| `AttributeEvent.isPublicEvent()` (development only) | — | `boolean` |

### Document and text events {#api-document-and-text-events}

Read version and encoding on document start. Distinguish character data, whitespace, comments and CDATA. Avoid trimmed text when spaces matter.

<details>
<summary>TextEvent · 14 signatures</summary>

`net.hasor.cobble.io.xml.stream.TextEvent`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `TextEvent.getOriginalText()` (development only) | — | `String` |
| `TextEvent.getText()` (development only) | — | `String` |
| `TextEvent.getTextCharacters()` (development only) | — | `char[]` |
| `TextEvent.getTextCharacters(int, char[], int, int)` (development only) | `sourceStart, target, targetStart, length` | `int` |
| `TextEvent.getTextLength()` (development only) | — | `int` |
| `TextEvent.getTextStart()` (development only) | — | `int` |
| `TextEvent.getTrimText()` (development only) | — | `String` |
| `TextEvent.isCDATAEvent()` (development only) | — | `boolean` |
| `TextEvent.isCharsEvent()` (development only) | — | `boolean` |
| `TextEvent.isCommentEvent()` (development only) | — | `boolean` |
| `TextEvent.isPartner(XmlStreamEvent)` (development only) | `e` | `boolean` |
| `TextEvent.isPublicEvent()` (development only) | — | `boolean` |
| `TextEvent.isSpaceEvent()` (development only) | — | `boolean` |
| `TextEvent.isWhiteSpace()` (development only) | — | `boolean` |

</details>

`net.hasor.cobble.io.xml.stream.StartDocumentEvent`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StartDocumentEvent.getCharacterEncoding()` (development only) | — | `String` |
| `StartDocumentEvent.getEncoding()` (development only) | — | `String` |
| `StartDocumentEvent.getVersion()` (development only) | — | `String` |
| `StartDocumentEvent.isPartner(XmlStreamEvent)` (development only) | `e` | `boolean` |
| `StartDocumentEvent.isPublicEvent()` (development only) | — | `boolean` |

`net.hasor.cobble.io.xml.stream.EndDocumentEvent`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `EndDocumentEvent.isPartner(XmlStreamEvent)` (development only) | `e` | `boolean` |
| `EndDocumentEvent.isPublicEvent()` (development only) | — | `boolean` |

## Related guides {#related}

- [XML](../../settings/formats/xml-settings.md)
- [Write XML](xml-write.md)
- [Register element hooks](xml-hooks.md)
