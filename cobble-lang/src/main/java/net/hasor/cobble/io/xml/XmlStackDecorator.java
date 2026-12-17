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
import java.util.*;
import javax.xml.XMLConstants;

/**
 * 钩子共享文档上下文，元素和属性各有局部变量。退出当前作用域后恢复父级的变量和前缀。
 * @author 赵永春 (zyc@hasor.net)
 */
public class XmlStackDecorator<T> extends AbstractMap<String, Object> {
    private final Deque<Map<String, Object>>    parentValues   = new ArrayDeque<>();
    private final Deque<Map<String, NameSpace>> parentPrefixes = new ArrayDeque<>();
    private final Map<String, NameSpace>        pathsByUri     = new HashMap<>();
    private       Map<String, Object>           values         = new HashMap<>();
    private       Map<String, NameSpace>        prefixes       = new HashMap<>();
    private       T                             context;

    public XmlStackDecorator() {
        this.addNameSpace("", "");
        this.addNameSpace(XMLConstants.XML_NS_PREFIX, XMLConstants.XML_NS_URI);
    }

    public T getContext() {
        return this.context;
    }

    public void setContext(T context) {
        this.context = context;
    }

    public void createStack() {
        this.parentValues.push(this.values);
        this.parentPrefixes.push(this.prefixes);
    }

    public void dropStack() {
        this.values = this.parentValues.pop();
        this.prefixes = this.parentPrefixes.pop();
    }

    // 大部分元素只读父级上下文，首次写入才需要独立的变量表。
    private Map<String, Object> writableValues() {
        if (this.values == this.parentValues.peek()) {
            this.values = new HashMap<>(this.values);
        }
        return this.values;
    }

    @Override
    public Object put(String key, Object value) {
        return this.writableValues().put(key, value);
    }

    @Override
    public Object get(Object key) {
        return this.values.get(key);
    }

    @Override
    public Object remove(Object key) {
        return this.writableValues().remove(key);
    }

    @Override
    public void clear() {
        this.values = new HashMap<>();
    }

    @Override
    public Set<Entry<String, Object>> entrySet() {
        return Collections.unmodifiableMap(this.values).entrySet();
    }

    public NameSpace getNameSpace(String prefix) {
        return this.prefixes.get(Objects.requireNonNullElse(prefix, ""));
    }

    void addNameSpace(String prefix, String uri) {
        if (this.prefixes == this.parentPrefixes.peek()) {
            this.prefixes = new HashMap<>(this.prefixes);
        }
        String name = Objects.requireNonNullElse(prefix, "");
        String namespace = Objects.requireNonNullElse(uri, "");
        // 前缀被遮蔽再恢复时，同一 URI 仍要接着祖先元素的路径。
        this.prefixes.put(name, this.pathsByUri.computeIfAbsent(namespace, key -> new NameSpace(key, "/")));
    }
}
