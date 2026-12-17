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
import javax.xml.namespace.QName;
import javax.xml.stream.XMLStreamReader;

/** 元素属性事件，路径的最后一段以 @ 开头。 */
public class AttributeEvent extends XmlStreamEvent {
    private final QName          name;
    private final String         value;
    private final XmlStreamEvent elementEvent;

    public AttributeEvent(XmlStreamEvent elementEvent, String xpath, XMLStreamReader reader, int index) {
        super(xpath, reader);
        this.name = reader.getAttributeName(index);
        this.value = reader.getAttributeValue(index);
        this.elementEvent = elementEvent;
    }

    public QName getName() {
        return this.name;
    }

    public XmlStreamEvent getElementEvent() {
        return this.elementEvent;
    }

    public String getElementName() {
        return this.name.getLocalPart();
    }

    public String getPrefix() {
        return this.name.getPrefix();
    }

    public String getNamespaceURI() {
        return this.name.getNamespaceURI();
    }

    public String getValue() {
        return this.value;
    }

    @Override
    public boolean isPartner(XmlStreamEvent e) {
        return false;
    }

    @Override
    public boolean isPublicEvent() {
        return false;
    }
}
