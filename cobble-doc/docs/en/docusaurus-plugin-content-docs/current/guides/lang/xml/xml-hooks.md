---
slug: /guides/xml-hooks
sidebar_position: 3
title: "Register element hooks · XmlParserKit"
sidebar_label: "Register element hooks"
description: "Preview · XmlParserKit · Register element callbacks specifically for /r/id. Entry and exit arrive as a pair. The sibling other element does not trigger these callbacks."
keywords: ["Cobble", "Java 17", "Basic utilities", "XML", "Parser extensions", "Register element hooks", "cobble-lang", "XmlElementHook", "XmlParserKit", "XmlParserKitManager", "XmlStackDecorator", "EndElementEvent", "StartElementEvent", "XmlReader", "regeditHook", "regeditKit", "reader", "Document boundaries and attributes", "XmlAttributeHook", "XmlDocumentHook", "getVersion", "getEncoding"]
---

## Run the preview example {#example}

This example requires the [development build](../index.md#development).

Save the class as `src/main/java/XmlHooksDemo.java`.

```java
import java.io.StringReader;
import net.hasor.cobble.io.xml.XmlElementHook;
import net.hasor.cobble.io.xml.XmlParserKit;
import net.hasor.cobble.io.xml.XmlParserKitManager;
import net.hasor.cobble.io.xml.XmlStackDecorator;
import net.hasor.cobble.io.xml.stream.EndElementEvent;
import net.hasor.cobble.io.xml.stream.StartElementEvent;
import net.hasor.cobble.io.xml.stream.XmlReader;

public class XmlHooksDemo {
    public static void main(String[] args) throws Exception {
        var kit = new XmlParserKit();
        kit.regeditHook("/r/id", new XmlElementHook() {
            public void beginElement(XmlStackDecorator<Object> c, String path, StartElementEvent e) {
                System.out.println("enter " + path);
            }
            public void endElement(XmlStackDecorator<Object> c, String path, EndElementEvent e) {
                System.out.println("exit " + path);
            } });
            var manager = new XmlParserKitManager();
            manager.regeditKit("", kit);
            new XmlReader(new StringReader("<r><id>7</id><other/></r>")).reader(manager, null);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=XmlHooksDemo
```

## Reading the result {#result}

```text
enter /r/id
exit /r/id
```

Entry and exit arrive as a pair. The sibling other element does not trigger these callbacks.

## Document boundaries and attributes {#document-events}

Register document, attribute and text hooks on one path rule. Pair document events, find an attribute's owner and read character slices inside the callback.

Save as `src/main/java/DocumentEvents.java`.

```java
import java.io.StringReader;
import java.util.Arrays;
import net.hasor.cobble.io.xml.XmlAttributeHook;
import net.hasor.cobble.io.xml.XmlDocumentHook;
import net.hasor.cobble.io.xml.XmlParserKit;
import net.hasor.cobble.io.xml.XmlParserKitManager;
import net.hasor.cobble.io.xml.XmlStackDecorator;
import net.hasor.cobble.io.xml.XmlTextHook;
import net.hasor.cobble.io.xml.stream.EndDocumentEvent;
import net.hasor.cobble.io.xml.stream.StartDocumentEvent;
import net.hasor.cobble.io.xml.stream.XmlReader;

public class DocumentEvents {
    public static void main(String[] args) throws Exception {
        var kit = new XmlParserKit();
        var hook = new XmlDocumentHook() {
            StartDocumentEvent first;
            public void beginDocument(XmlStackDecorator<Object> c, StartDocumentEvent e) {
                first = e;
                System.out.println(Arrays.asList(
                        e.getVersion(), e.getEncoding(), e.getCharacterEncoding(), e.isPublicEvent()));
            }
            public void endDocument(XmlStackDecorator<Object> c, EndDocumentEvent e) {
                System.out.println(Arrays.asList(
                        e.isPublicEvent(), e.isPartner(first), first.isPartner(e)));
            }
        };
        kit.regeditHook("*", hook);
        kit.regeditHook("*", (XmlAttributeHook) (ctx, path, a) -> {
            System.out.println(Arrays.asList(
                    a.getName(), a.getElementName(), a.getPrefix(), a.getNamespaceURI(), a.getValue()));
            System.out.println(Arrays.asList(
                    a.getElementEvent().getXpath(), a.isPublicEvent(), a.isPartner(a.getElementEvent())));
        });
        kit.regeditHook("*", (XmlTextHook) (ctx, path, t) -> {
            System.out.println(Arrays.asList(t.getOriginalText(), t.getTrimText(), t.isWhiteSpace()));
            System.out.println("[" + new String(t.getTextCharacters(), t.getTextStart(), t.getTextLength()) + "]");
            System.out.println(Arrays.asList(
                    t.isCharsEvent(), t.isCDATAEvent(), t.isCommentEvent(), t.isSpaceEvent()));
            System.out.println(Arrays.asList(t.isPartner(t), t.isPublicEvent()));
        });
        var manager = new XmlParserKitManager();
        manager.regeditKit("", kit);
        String xml = "<?xml version='1.0'?><r id='7'> hi </r>";
        try (var reader = new XmlReader(new StringReader(xml))) {
            reader.reader(manager, null);
        }
        kit.unRegeditHook("*", hook);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DocumentEvents
```

```text
[1.0, null, null, true]
[id, id, , , 7]
[/r, false, false]
[ hi , hi, false]
[ hi ]
[true, false, false, false]
[true, false]
[true, true, true]
```

## Method reference {#api}

### Stack state {#api-stack-state}

Create state when entering a child and drop it on exit. Keep shared context separate from entries local to the current element.

`net.hasor.cobble.io.xml.XmlStackDecorator`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlStackDecorator.clear()` (development only) | — | `void` |
| `XmlStackDecorator.createStack()` (development only) | — | `void` |
| `XmlStackDecorator.dropStack()` (development only) | — | `void` |
| `XmlStackDecorator.entrySet()` (development only) | — | `Set<Entry<String, Object>>` |
| `XmlStackDecorator.get(Object)` (development only) | `key` | `Object` |
| `XmlStackDecorator.getContext()` (development only) | — | `T` |
| `XmlStackDecorator.getNameSpace(String)` (development only) | `prefix` | `NameSpace` |
| `XmlStackDecorator.put(String, Object)` (development only) | `key, value` | `Object` |
| `XmlStackDecorator.remove(Object)` (development only) | `key` | `Object` |
| `XmlStackDecorator.setContext(T)` (development only) | `context` | `void` |

### Hook selection {#api-hook-selection}

Choose document, element, attribute or text hooks. Pair element start and end handling. Remove obsolete registrations when processing finishes.

`net.hasor.cobble.io.xml.XmlParserKit`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlParserKit.beginAccept()` (development only) | — | `void` |
| `XmlParserKit.endAccept()` (development only) | — | `void` |
| `XmlParserKit.regeditHook(String, XmlParserHook)` (development only) | `xpath, hook` | `void` |
| `XmlParserKit.regeditHook(String[], XmlParserHook)` (development only) | `xpath, hook` | `void` |
| `XmlParserKit.sendEvent(XmlStackDecorator<Object>, String, XmlStreamEvent)` (development only) | `context, xpath, event` | `void` |
| `XmlParserKit.unRegeditHook(String, XmlParserHook)` (development only) | `xpath, hook` | `void` |
| `XmlParserKit.unRegeditHook(String[], XmlParserHook)` (development only) | `xpath, hook` | `void` |

`net.hasor.cobble.io.xml.XmlDocumentHook`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlDocumentHook.beginDocument(XmlStackDecorator<Object>, StartDocumentEvent)` (development only) | `context, event` | `void` |
| `XmlDocumentHook.endDocument(XmlStackDecorator<Object>, EndDocumentEvent)` (development only) | `context, event` | `void` |

`net.hasor.cobble.io.xml.XmlElementHook`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlElementHook.beginElement(XmlStackDecorator<Object>, String, StartElementEvent)` (development only) | `context, xpath, event` | `void` |
| `XmlElementHook.endElement(XmlStackDecorator<Object>, String, EndElementEvent)` (development only) | `context, xpath, event` | `void` |

`net.hasor.cobble.io.xml.XmlAttributeHook`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlAttributeHook.attribute(XmlStackDecorator<Object>, String, AttributeEvent)` (development only) | `context, xpath, event` | `void` |

`net.hasor.cobble.io.xml.XmlTextHook`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlTextHook.text(XmlStackDecorator<Object>, String, TextEvent)` (development only) | `context, xpath, event` | `void` |

## Related guides {#related}

- [Parse by namespace](xml-namespace.md)
- [Read XML elements](xml-stream.md)
- [Write XML](xml-write.md)
