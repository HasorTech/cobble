/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package net.hasor.cobble.io.xml;
import java.io.IOException;
import java.util.*;
import javax.xml.namespace.QName;
import javax.xml.stream.XMLStreamException;
import net.hasor.cobble.io.xml.stream.*;

/**
 * 按命名空间 URI 分发 XML 事件。注册空字符串可接收无命名空间的元素。
 * 钩子得到所在命名空间的局部路径，事件本身保留带前缀的完整路径。
 * @author 赵永春 (zyc@hasor.net)
 */
public class XmlParserKitManager implements XmlAccept {
    private final Map<String, List<XmlNamespaceParser>> parsers = new LinkedHashMap<>();
    private       XmlStackDecorator<Object>             stack   = new XmlStackDecorator<>();

    public void setContext(Object context) {
        this.stack.setContext(context);
    }

    public Object getContext() {
        return this.stack.getContext();
    }

    public boolean isRegeditKit(String namespace, XmlNamespaceParser kit) {
        List<XmlNamespaceParser> list = this.parsers.get(namespace);
        return list != null && list.contains(kit);
    }

    public void regeditKit(String namespace, XmlNamespaceParser kit) {
        Objects.requireNonNull(namespace, "namespace");
        Objects.requireNonNull(kit, "kit");
        List<XmlNamespaceParser> list = this.parsers.computeIfAbsent(namespace, key -> new ArrayList<>());
        if (list.contains(kit)) {
            throw new IllegalArgumentException("Duplicate parser for namespace: " + namespace);
        }
        list.add(kit);
    }

    public void unRegeditKit(String namespace, XmlNamespaceParser kit) {
        Objects.requireNonNull(namespace, "namespace");
        Objects.requireNonNull(kit, "kit");
        List<XmlNamespaceParser> list = this.parsers.get(namespace);
        if (list != null && list.remove(kit) && list.isEmpty()) {
            this.parsers.remove(namespace);
        }
    }

    public Set<String> getNamespace() {
        return Collections.unmodifiableSet(this.parsers.keySet());
    }

    public List<XmlNamespaceParser> getXmlNamespaceParser(String namespace) {
        List<XmlNamespaceParser> list = this.parsers.get(namespace);
        return list == null ? Collections.emptyList() : Collections.unmodifiableList(list);
    }

    @Override
    public void beginAccept() {
        for (List<XmlNamespaceParser> list : this.parsers.values()) {
            for (XmlNamespaceParser parser : list) {
                parser.beginAccept();
            }
        }
    }

    @Override
    public void endAccept() {
        this.stack = new XmlStackDecorator<>();
        for (List<XmlNamespaceParser> list : this.parsers.values()) {
            for (XmlNamespaceParser parser : list) {
                parser.endAccept();
            }
        }
    }

    @Override
    public void sendEvent(XmlStreamEvent event) throws XMLStreamException, IOException {
        if (event instanceof StartElementEvent start) {
            this.stack.createStack();
            for (int i = 0; i < start.getNamespaceCount(); i++) {
                this.stack.addNameSpace(start.getNamespacePrefix(i), start.getNamespaceURI(i));
            }
            NameSpace ns = this.namespace(start.getPrefix());
            ns.appendXPath(start.getElementName(), false);
            this.dispatch(ns, event);
            // 跳过子树时，读取器也会略过与之配对的结束事件。
            if (start.isSkip()) {
                ns.removeXPath();
                this.stack.dropStack();
            }
        } else if (event instanceof EndElementEvent end) {
            NameSpace ns = this.namespace(end.getPrefix());
            this.dispatch(ns, event);
            ns.removeXPath();
            this.stack.dropStack();
        } else if (event instanceof AttributeEvent attr) {
            // 无前缀属性随所属元素分发，带前缀属性交给其声明的命名空间。
            NameSpace ns = this.namespace(attr.getPrefix().isEmpty() ? attr.getCurrentElement().getPrefix() : attr.getPrefix());
            this.stack.createStack();
            ns.appendXPath(attr.getElementName(), true);
            try {
                this.dispatch(ns, event);
            } finally {
                ns.removeXPath();
                this.stack.dropStack();
            }
        } else {
            QName element = event.getCurrentElement();
            this.dispatch(element == null ? null : this.namespace(element.getPrefix()), event);
        }
    }

    private NameSpace namespace(String prefix) throws XmlFormatException {
        NameSpace ns = this.stack.getNameSpace(prefix);
        if (ns == null) {
            throw new XmlFormatException("Unknown namespace prefix: " + prefix);
        }
        return ns;
    }

    private void dispatch(NameSpace ns, XmlStreamEvent event) throws IOException, XMLStreamException {
        String xpath = ns == null ? "/" : ns.getXpath();
        if (event.isPublicEvent()) {
            for (List<XmlNamespaceParser> list : this.parsers.values()) {
                for (XmlNamespaceParser parser : list) {
                    parser.sendEvent(this.stack, xpath, event);
                }
            }
        } else if (ns != null) {
            for (XmlNamespaceParser parser : this.parsers.getOrDefault(ns.getUri(), Collections.emptyList())) {
                parser.sendEvent(this.stack, xpath, event);
            }
        }
    }
}
