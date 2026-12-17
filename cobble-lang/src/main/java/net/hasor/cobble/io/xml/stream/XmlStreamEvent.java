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
package net.hasor.cobble.io.xml.stream;
import javax.xml.namespace.NamespaceContext;
import javax.xml.namespace.QName;
import javax.xml.stream.Location;
import javax.xml.stream.XMLStreamReader;

/**
 * XML 事件。路径和元素名属于当前事件，底层 StAX 游标只在回调期间可用。
 * @author 赵永春 (zyc@hasor.net)
 */
public abstract class XmlStreamEvent {
    private final String          xpath;
    private final XMLStreamReader reader;
    private final Location        location;
    private       QName           currentElement;
    private       boolean         skip;

    public XmlStreamEvent(String xpath, XMLStreamReader reader) {
        this.xpath = xpath;
        this.reader = reader;
        this.location = reader.getLocation();
        if (reader.isStartElement() || reader.isEndElement()) {
            this.currentElement = reader.getName();
        }
    }

    /** 属性和文本事件返回所属元素，文档事件返回 null。 */
    public QName getCurrentElement() {
        return this.currentElement;
    }

    void setCurrentElement(QName currentElement) {
        this.currentElement = currentElement;
    }

    public String getXpath() {
        return this.xpath;
    }

    public XMLStreamReader getReader() {
        return this.reader;
    }

    public Location getLocation() {
        return this.location;
    }

    public NamespaceContext getNamespaceContext() {
        return this.reader.getNamespaceContext();
    }

    public boolean isSkip() {
        return this.skip;
    }

    /** 在文档或元素开始时调用，会跳过其内容以及对应的结束事件。 */
    public void skip() {
        this.skip = true;
    }

    /** 公共事件会分发给所有命名空间解析器。 */
    public abstract boolean isPublicEvent();

    /** 判断两个事件是否配对。 */
    public abstract boolean isPartner(XmlStreamEvent e);
}
