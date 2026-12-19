---
slug: /guides/xml-namespace
sidebar_position: 4
title: "按命名空间解析 · XmlParserKit"
sidebar_label: "按命名空间解析"
description: "开发版示例。Cobble XmlParserKit · 两个元素都叫 id 时，用命名空间 URI 分配解析器。前缀只在输入中标识绑定，回调按 URI 区分同名内容。"
keywords: ["Cobble", "Java 17", "基础工具", "XML", "解析扩展", "按命名空间解析", "cobble-lang", "XmlParserKit", "XmlParserKitManager", "XmlTextHook", "XmlReader", "regeditHook", "getText", "regeditKit", "reader", "命名空间和元素配对", "XmlElementHook", "setContext", "局部变量作用域", "XmlStackDecorator"]
---

## 运行开发版示例 {#example}

本例需要[开发版依赖](../index.md#development)。

保存为 `src/main/java/XmlNamespaceDemo.java`。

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

## 结果说明 {#result}

```text
urn:a /id=1
urn:b /id=2
```

前缀只在输入中标识绑定，回调按 URI 区分同名内容。

## 命名空间和元素配对 {#element-scope}

在元素开始时读取声明和属性，在结束时检查配对关系。命名空间前缀由当前栈解析，解析完成后注销处理器。

保存为 `src/main/java/ElementScope.java`。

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

## 局部变量作用域 {#stack-frames}

子层覆盖同名变量，弹栈后恢复父层。上下文对象与栈内键值分别保存。

保存为 `src/main/java/StackFrames.java`。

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

## 方法参考 {#api}

### 命名空间分派 {#api-namespace-dispatch}

以 URI 和路径选择解析器。相同的 URI 可以绑定不同前缀；需要区别同名元素时不能只比较前缀。

`net.hasor.cobble.io.xml.XmlParserKitManager`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlParserKitManager.beginAccept()`（仅开发版） | — | `void` |
| `XmlParserKitManager.endAccept()`（仅开发版） | — | `void` |
| `XmlParserKitManager.getContext()`（仅开发版） | — | `Object` |
| `XmlParserKitManager.getNamespace()`（仅开发版） | — | `Set<String>` |
| `XmlParserKitManager.getXmlNamespaceParser(String)`（仅开发版） | `namespace` | `List<XmlNamespaceParser>` |
| `XmlParserKitManager.isRegeditKit(String, XmlNamespaceParser)`（仅开发版） | `namespace, kit` | `boolean` |
| `XmlParserKitManager.regeditKit(String, XmlNamespaceParser)`（仅开发版） | `namespace, kit` | `void` |
| `XmlParserKitManager.sendEvent(XmlStreamEvent)`（仅开发版） | `event` | `void` |
| `XmlParserKitManager.setContext(Object)`（仅开发版） | `context` | `void` |
| `XmlParserKitManager.unRegeditKit(String, XmlNamespaceParser)`（仅开发版） | `namespace, kit` | `void` |

`net.hasor.cobble.io.xml.XmlNamespaceParser`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlNamespaceParser.beginAccept()`（仅开发版） | — | `void` |
| `XmlNamespaceParser.endAccept()`（仅开发版） | — | `void` |
| `XmlNamespaceParser.sendEvent(XmlStackDecorator<Object>, String, XmlStreamEvent)`（仅开发版） | `context, xpath, event` | `void` |

`net.hasor.cobble.io.xml.NameSpace`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NameSpace.getUri()`（仅开发版） | — | `String` |
| `NameSpace.getXpath()`（仅开发版） | — | `String` |

## 延伸阅读 {#related}

- [注册元素回调](xml-hooks.md)
- [逐个读取元素](xml-stream.md)
- [写出 XML](xml-write.md)
