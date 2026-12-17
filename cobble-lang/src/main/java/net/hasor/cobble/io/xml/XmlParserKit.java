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
import javax.xml.stream.XMLStreamException;
import net.hasor.cobble.MatchUtils;
import net.hasor.cobble.io.xml.stream.*;

/**
 * 一个命名空间内的路径钩子。文档事件绑定到 /，属性路径形如 /book/@id。
 * 优先匹配精确路径，其次取注册顺序中第一条命中的通配路径。
 * @author 赵永春 (zyc@hasor.net)
 */
public class XmlParserKit implements XmlNamespaceParser {
    private final Map<String, List<XmlParserHook>> hooks = new LinkedHashMap<>();

    public void regeditHook(String[] xpath, XmlParserHook hook) {
        if (xpath != null && hook != null) {
            for (String path : xpath) {
                this.regeditHook(path, hook);
            }
        }
    }

    public void regeditHook(String xpath, XmlParserHook hook) {
        Objects.requireNonNull(xpath, "xpath");
        Objects.requireNonNull(hook, "hook");
        List<XmlParserHook> list = this.hooks.computeIfAbsent(xpath, key -> new ArrayList<>());
        if (list.contains(hook)) {
            throw new IllegalArgumentException("Duplicate XML hook for path: " + xpath);
        }
        list.add(hook);
    }

    public void unRegeditHook(String[] xpath, XmlParserHook hook) {
        for (String path : xpath) {
            this.unRegeditHook(path, hook);
        }
    }

    public void unRegeditHook(String xpath, XmlParserHook hook) {
        List<XmlParserHook> list = this.hooks.get(xpath);
        if (list != null && list.remove(hook) && list.isEmpty()) {
            this.hooks.remove(xpath);
        }
    }

    @Override
    public void beginAccept() {
    }

    @Override
    public void endAccept() {
    }

    private List<XmlParserHook> getHooks(String xpath) {
        List<XmlParserHook> exact = this.hooks.get(xpath);
        if (exact != null) {
            return exact;
        }
        for (String path : this.hooks.keySet()) {
            if ((path.indexOf('*') >= 0 || path.indexOf('?') >= 0) && MatchUtils.matchWild(path, xpath)) {
                return this.hooks.get(path);
            }
        }
        return List.of();
    }

    @Override
    public void sendEvent(XmlStackDecorator<Object> context, String xpath, XmlStreamEvent event) throws XMLStreamException, IOException {
        for (XmlParserHook hook : this.getHooks(xpath)) {
            if (event instanceof StartDocumentEvent start && hook instanceof XmlDocumentHook document) {
                document.beginDocument(context, start);
            } else if (event instanceof EndDocumentEvent end && hook instanceof XmlDocumentHook document) {
                document.endDocument(context, end);
            } else if (event instanceof StartElementEvent start && hook instanceof XmlElementHook element) {
                element.beginElement(context, xpath, start);
            } else if (event instanceof EndElementEvent end && hook instanceof XmlElementHook element) {
                element.endElement(context, xpath, end);
            } else if (event instanceof TextEvent text && hook instanceof XmlTextHook textHook) {
                textHook.text(context, xpath, text);
            } else if (event instanceof AttributeEvent attr && hook instanceof XmlAttributeHook attrHook) {
                attrHook.attribute(context, xpath, attr);
            }
        }
    }
}
