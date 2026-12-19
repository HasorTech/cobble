---
slug: /guides/xml-namespace
sidebar_position: 4
title: "Parse by namespace · XmlParserKit"
sidebar_label: "Parse by namespace"
description: "Preview · XmlParserKit · Dispatch two id elements by namespace URI. Prefixes declare the bindings in the input while the registered URI selects the parser for each value."
keywords: ["Cobble", "Java 17", "Basic utilities", "XML", "Parser extensions", "Parse by namespace", "cobble-lang", "XmlParserKit", "XmlParserKitManager", "XmlTextHook", "XmlReader", "regeditHook", "getText", "regeditKit", "reader", "Namespace scope and element pairs", "XmlElementHook", "setContext", "Local variable scopes", "XmlStackDecorator"]
---

## Run the preview example {#example}

This example requires the [development build](../index.md#development).

Save the class as `src/main/java/XmlNamespaceDemo.java`.

```java
import java.io.StringReader;
import java.util.List;
import net.hasor.cobble.io.xml.XmlParserKit;
import net.hasor.cobble.io.xml.XmlParserKitManager;
import net.hasor.cobble.io.xml.XmlTextHook;
import net.hasor.cobble.io.xml.stream.XmlReader;

public class XmlNamespaceDemo {
    public static void main(String[] args) throws Exception {
        var manager = new XmlParserKitManager();
        for (String uri : List.of("urn:a", "urn:b")) {
            var kit = new XmlParserKit();
            kit.regeditHook("*", (XmlTextHook) (c, path, e) -> System.out.println(uri + " " + path + "=" + e.getText()));
            manager.regeditKit(uri, kit);
        }
        String xml = "<r xmlns:a='urn:a' xmlns:b='urn:b'><a:id>1</a:id><b:id>2</b:id></r>";
        new XmlReader(new StringReader(xml)).reader(manager, null);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=XmlNamespaceDemo
```

## Reading the result {#result}

```text
urn:a /id=1
urn:b /id=2
```

Prefixes declare the bindings in the input while the registered URI selects the parser for each value.

## Namespace scope and element pairs {#element-scope}

Read declarations and attributes at element start and check pairing at the end. Resolve the prefix on the current stack and unregister the parser after use.

Save as `src/main/java/ElementScope.java`.

```java
import java.io.StringReader;
import java.util.Arrays;
import net.hasor.cobble.io.xml.XmlElementHook;
import net.hasor.cobble.io.xml.XmlParserKit;
import net.hasor.cobble.io.xml.XmlParserKitManager;
import net.hasor.cobble.io.xml.XmlStackDecorator;
import net.hasor.cobble.io.xml.stream.EndElementEvent;
import net.hasor.cobble.io.xml.stream.StartElementEvent;
import net.hasor.cobble.io.xml.stream.XmlReader;

public class ElementScope {
    public static void main(String[] args) throws Exception {
        var manager = new XmlParserKitManager();
        manager.setContext("sample");
        var kit = new XmlParserKit();
        kit.regeditHook("*", new XmlElementHook() {
            StartElementEvent start;
            public void beginElement(XmlStackDecorator<Object> c, String path, StartElementEvent e) {
                start = e;
                var ns = c.getNameSpace("a");
                System.out.println(Arrays.asList(c.getContext(), ns.getUri(), ns.getXpath()));
                System.out.println(Arrays.asList(
                        e.getName(), e.getElementName(), e.getPrefix(), e.getNamespaceURI()));
                System.out.println(Arrays.asList(
                        e.getNamespaceCount(), e.getNamespacePrefix(0), e.isPublicEvent()));
                System.out.println(Arrays.asList(
                        e.getAttributeCount(), e.getAttributeName(0), e.getAttributeType(0),
                        e.getAttributeValue(0)));
            }
            public void endElement(XmlStackDecorator<Object> c, String path, EndElementEvent e) {
                System.out.println(Arrays.asList(
                        e.getName(), e.getElementName(), e.getPrefix(), e.getNamespaceURI()));
                System.out.println(Arrays.asList(
                        e.getNamespaceCount(), e.getNamespacePrefix(0), e.isPublicEvent()));
                System.out.println(Arrays.asList(e.isPartner(start), start.isPartner(e)));
            }
        });
        manager.regeditKit("urn:test", kit);
        System.out.println(Arrays.asList(
                manager.getContext(), manager.getNamespace(),
                manager.getXmlNamespaceParser("urn:test").size()));
        String xml = "<a:r xmlns:a='urn:test' id='7'/>";
        try (var reader = new XmlReader(new StringReader(xml))) {
            reader.reader(manager, null);
        }
        manager.unRegeditKit("urn:test", kit);
        System.out.println(manager.isRegeditKit("urn:test", kit));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ElementScope
```

```text
[sample, [urn:test], 1]
[sample, urn:test, /r]
[{urn:test}r, r, a, urn:test]
[1, a, false]
[1, id, CDATA, 7]
[{urn:test}r, r, a, urn:test]
[1, a, false]
[true, true]
false
```

## Local variable scopes {#stack-frames}

Override a variable in a child frame and pop it to restore the parent. The context object is stored separately.

Save as `src/main/java/StackFrames.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.io.xml.XmlStackDecorator;

public class StackFrames {
    public static void main(String[] args) throws Exception {
        var stack = new XmlStackDecorator<String>();
        stack.setContext("document");
        stack.put("id", 1);
        stack.createStack();
        stack.put("id", 2);
        System.out.println(Arrays.asList(stack.getContext(), stack.remove("id"), stack.entrySet().size()));
        stack.dropStack();
        System.out.println(stack.get("id"));
        stack.clear();
        System.out.println(stack.entrySet().size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=StackFrames
```

```text
[document, 2, 0]
1
0
```

## Method reference {#api}

### Namespace dispatch {#api-namespace-dispatch}

Select a parser by URI and path. Multiple prefixes can represent the same URI, so a prefix alone cannot identify the vocabulary.

`net.hasor.cobble.io.xml.XmlParserKitManager`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlParserKitManager.beginAccept()` (development only) | — | `void` |
| `XmlParserKitManager.endAccept()` (development only) | — | `void` |
| `XmlParserKitManager.getContext()` (development only) | — | `Object` |
| `XmlParserKitManager.getNamespace()` (development only) | — | `Set<String>` |
| `XmlParserKitManager.getXmlNamespaceParser(String)` (development only) | `namespace` | `List<XmlNamespaceParser>` |
| `XmlParserKitManager.isRegeditKit(String, XmlNamespaceParser)` (development only) | `namespace, kit` | `boolean` |
| `XmlParserKitManager.regeditKit(String, XmlNamespaceParser)` (development only) | `namespace, kit` | `void` |
| `XmlParserKitManager.sendEvent(XmlStreamEvent)` (development only) | `event` | `void` |
| `XmlParserKitManager.setContext(Object)` (development only) | `context` | `void` |
| `XmlParserKitManager.unRegeditKit(String, XmlNamespaceParser)` (development only) | `namespace, kit` | `void` |

`net.hasor.cobble.io.xml.XmlNamespaceParser`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlNamespaceParser.beginAccept()` (development only) | — | `void` |
| `XmlNamespaceParser.endAccept()` (development only) | — | `void` |
| `XmlNamespaceParser.sendEvent(XmlStackDecorator<Object>, String, XmlStreamEvent)` (development only) | `context, xpath, event` | `void` |

`net.hasor.cobble.io.xml.NameSpace`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NameSpace.getUri()` (development only) | — | `String` |
| `NameSpace.getXpath()` (development only) | — | `String` |

## Related guides {#related}

- [Register element hooks](xml-hooks.md)
- [Read XML elements](xml-stream.md)
- [Write XML](xml-write.md)
