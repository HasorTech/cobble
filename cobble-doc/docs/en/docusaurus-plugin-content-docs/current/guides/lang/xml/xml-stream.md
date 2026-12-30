---
slug: /guides/xml-stream
sidebar_position: 1
title: "Read XML elements · XmlReader"
sidebar_label: "Read XML elements"
description: "Inspect document, element and text events with XmlReader. Skip subtrees, filter comments and read leaf text with a separate StAX cursor."
keywords: ["Cobble", "Java 17", "Basic utilities", "XML", "Streaming", "Read XML elements", "cobble-lang", "XmlAccept", "XmlReader", "XmlStreamEvent", "reader", "Skipping subtrees and reading leaves", "StartElementEvent", "setIgnoreComment", "setIgnoreSpace"]
---

## Run the example {#example}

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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlReader.close()` | — | `void` |
| `XmlReader.isIgnoreComment()` | — | `boolean` |
| `XmlReader.isIgnoreSpace()` | — | `boolean` |
| `XmlReader.reader(XmlAccept, String)` | `accept, ignoreXPath` | `void` |
| `XmlReader.setIgnoreComment(boolean)` | `ignoreComment` | `void` |
| `XmlReader.setIgnoreSpace(boolean)` | `ignoreSpace` | `void` |

`net.hasor.cobble.io.xml.stream.XmlAccept`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlAccept.beginAccept()` | — | `void` |
| `XmlAccept.endAccept()` | — | `void` |
| `XmlAccept.sendEvent(XmlStreamEvent)` | `e` | `void` |

### Elements and attributes {#api-elements-and-attributes}

Inspect attributes and namespaces on start events and respect their counts when indexing. End events close elements. Attribute events link to the owning element.

<details>
<summary>StartElementEvent · 17 signatures</summary>

`net.hasor.cobble.io.xml.stream.StartElementEvent`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AttributeEvent.getElementEvent()` | — | `XmlStreamEvent` |
| `AttributeEvent.getElementName()` | — | `String` |
| `AttributeEvent.getName()` | — | `QName` |
| `AttributeEvent.getNamespaceURI()` | — | `String` |
| `AttributeEvent.getPrefix()` | — | `String` |
| `AttributeEvent.getValue()` | — | `String` |
| `AttributeEvent.isPartner(XmlStreamEvent)` | `e` | `boolean` |
| `AttributeEvent.isPublicEvent()` | — | `boolean` |

### Document and text events {#api-document-and-text-events}

Read version and encoding on document start. Distinguish character data, whitespace, comments and CDATA. Avoid trimmed text when spaces matter.

<details>
<summary>TextEvent · 14 signatures</summary>

`net.hasor.cobble.io.xml.stream.TextEvent`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StartDocumentEvent.getCharacterEncoding()` | — | `String` |
| `StartDocumentEvent.getEncoding()` | — | `String` |
| `StartDocumentEvent.getVersion()` | — | `String` |
| `StartDocumentEvent.isPartner(XmlStreamEvent)` | `e` | `boolean` |
| `StartDocumentEvent.isPublicEvent()` | — | `boolean` |

`net.hasor.cobble.io.xml.stream.EndDocumentEvent`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `EndDocumentEvent.isPartner(XmlStreamEvent)` | `e` | `boolean` |
| `EndDocumentEvent.isPublicEvent()` | — | `boolean` |

## Related guides {#related}

- [XML](../../settings/formats/xml-settings.md)
- [Write XML](xml-write.md)
- [Register element hooks](xml-hooks.md)
