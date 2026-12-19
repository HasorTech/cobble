---
slug: /guides/xml-hooks
sidebar_position: 3
title: "注册元素回调 · XmlParserKit"
sidebar_label: "注册元素回调"
description: "开发版示例。Cobble XmlParserKit · 把元素回调限定在 /r/id 路径。开始和结束事件成对到达，同级的 other 元素不会触发这组回调。"
keywords: ["Cobble", "Java 17", "基础工具", "XML", "解析扩展", "注册元素回调", "cobble-lang", "XmlElementHook", "XmlParserKit", "XmlParserKitManager", "XmlStackDecorator", "EndElementEvent", "StartElementEvent", "XmlReader", "regeditHook", "regeditKit", "reader", "文档边界和属性事件", "XmlAttributeHook", "XmlDocumentHook", "getVersion", "getEncoding"]
---

## 运行开发版示例 {#example}

本例需要[开发版依赖](../index.md#development)。

保存为 `src/main/java/XmlHooksDemo.java`。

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

## 结果说明 {#result}

```text
enter /r/id
exit /r/id
```

开始和结束事件成对到达，同级的 other 元素不会触发这组回调。

## 文档边界和属性事件 {#document-events}

将文档、属性和文本钩子注册到同一路径规则。文档事件用于配对，属性事件关联所属元素，文本事件在回调内读取字符片段。

保存为 `src/main/java/DocumentEvents.java`。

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

## 方法参考 {#api}

### 层级状态 {#api-stack-state}

进入子元素时创建对应状态，退出时移除。跨层共享的上下文和仅属于当前元素的键值应分开管理。

`net.hasor.cobble.io.xml.XmlStackDecorator`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlStackDecorator.clear()`（仅开发版） | — | `void` |
| `XmlStackDecorator.createStack()`（仅开发版） | — | `void` |
| `XmlStackDecorator.dropStack()`（仅开发版） | — | `void` |
| `XmlStackDecorator.entrySet()`（仅开发版） | — | `Set<Entry<String, Object>>` |
| `XmlStackDecorator.get(Object)`（仅开发版） | `key` | `Object` |
| `XmlStackDecorator.getContext()`（仅开发版） | — | `T` |
| `XmlStackDecorator.getNameSpace(String)`（仅开发版） | `prefix` | `NameSpace` |
| `XmlStackDecorator.put(String, Object)`（仅开发版） | `key, value` | `Object` |
| `XmlStackDecorator.remove(Object)`（仅开发版） | `key` | `Object` |
| `XmlStackDecorator.setContext(T)`（仅开发版） | `context` | `void` |

### 回调类型 {#api-hook-selection}

按文档、元素、属性和文本选择钩子类型。元素开始和结束回调应配对使用。处理结束后可以撤销不再需要的规则。

`net.hasor.cobble.io.xml.XmlParserKit`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlParserKit.beginAccept()`（仅开发版） | — | `void` |
| `XmlParserKit.endAccept()`（仅开发版） | — | `void` |
| `XmlParserKit.regeditHook(String, XmlParserHook)`（仅开发版） | `xpath, hook` | `void` |
| `XmlParserKit.regeditHook(String[], XmlParserHook)`（仅开发版） | `xpath, hook` | `void` |
| `XmlParserKit.sendEvent(XmlStackDecorator<Object>, String, XmlStreamEvent)`（仅开发版） | `context, xpath, event` | `void` |
| `XmlParserKit.unRegeditHook(String, XmlParserHook)`（仅开发版） | `xpath, hook` | `void` |
| `XmlParserKit.unRegeditHook(String[], XmlParserHook)`（仅开发版） | `xpath, hook` | `void` |

`net.hasor.cobble.io.xml.XmlDocumentHook`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlDocumentHook.beginDocument(XmlStackDecorator<Object>, StartDocumentEvent)`（仅开发版） | `context, event` | `void` |
| `XmlDocumentHook.endDocument(XmlStackDecorator<Object>, EndDocumentEvent)`（仅开发版） | `context, event` | `void` |

`net.hasor.cobble.io.xml.XmlElementHook`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlElementHook.beginElement(XmlStackDecorator<Object>, String, StartElementEvent)`（仅开发版） | `context, xpath, event` | `void` |
| `XmlElementHook.endElement(XmlStackDecorator<Object>, String, EndElementEvent)`（仅开发版） | `context, xpath, event` | `void` |

`net.hasor.cobble.io.xml.XmlAttributeHook`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlAttributeHook.attribute(XmlStackDecorator<Object>, String, AttributeEvent)`（仅开发版） | `context, xpath, event` | `void` |

`net.hasor.cobble.io.xml.XmlTextHook`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlTextHook.text(XmlStackDecorator<Object>, String, TextEvent)`（仅开发版） | `context, xpath, event` | `void` |

## 延伸阅读 {#related}

- [按命名空间解析](xml-namespace.md)
- [逐个读取元素](xml-stream.md)
- [写出 XML](xml-write.md)
