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
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

/**
 * 将事件流写为 UTF-8 XML。写完后关闭自身打开的文件，调用方传入的输出流保持打开。
 * @author 赵永春 (zyc@hasor.net)
 */
public class XmlWriter implements XmlAccept, AutoCloseable {
    private final OutputStream    output;
    private final boolean         owned;
    private       XMLStreamWriter writer;
    private       boolean         ignoreComment = true;
    private       boolean         ignoreSpace   = true;

    public XmlWriter(String fileName) throws FileNotFoundException {
        this(new File(fileName));
    }

    public XmlWriter(File file) throws FileNotFoundException {
        this.output = new FileOutputStream(file);
        this.owned = true;
    }

    public XmlWriter(OutputStream output) {
        this.output = Objects.requireNonNull(output, "output");
        this.owned = false;
    }

    public boolean isIgnoreComment() {
        return this.ignoreComment;
    }

    public void setIgnoreComment(boolean ignoreComment) {
        this.ignoreComment = ignoreComment;
    }

    public boolean isIgnoreSpace() {
        return this.ignoreSpace;
    }

    public void setIgnoreSpace(boolean ignoreSpace) {
        this.ignoreSpace = ignoreSpace;
    }

    @Override
    public void beginAccept() throws XMLStreamException {
        this.writer = XMLOutputFactory.newDefaultFactory().createXMLStreamWriter(this.output, StandardCharsets.UTF_8.name());
    }

    @Override
    public void endAccept() throws XMLStreamException {
        this.close();
    }

    @Override
    public void sendEvent(XmlStreamEvent event) throws XMLStreamException {
        if (event instanceof StartDocumentEvent start) {
            this.writer.writeStartDocument(StandardCharsets.UTF_8.name(), Objects.requireNonNullElse(start.getVersion(), "1.0"));
        } else if (event instanceof EndDocumentEvent) {
            this.writer.writeEndDocument();
        } else if (event instanceof StartElementEvent start) {
            this.writer.writeStartElement(start.getPrefix(), start.getElementName(), start.getNamespaceURI());
            for (int i = 0; i < start.getNamespaceCount(); i++) {
                this.writer.writeNamespace(start.getNamespacePrefix(i), start.getNamespaceURI(i));
            }
        } else if (event instanceof EndElementEvent) {
            this.writer.writeEndElement();
        } else if (event instanceof AttributeEvent attr) {
            this.writer.writeAttribute(attr.getPrefix(), attr.getNamespaceURI(), attr.getElementName(), attr.getValue());
        } else if (event instanceof TextEvent text) {
            if (text.isCommentEvent()) {
                if (!this.ignoreComment) {
                    this.writer.writeComment(text.getText());
                }
            } else if (text.isCDATAEvent()) {
                this.writer.writeCData(text.getText());
            } else if (!text.isSpaceEvent() || !this.ignoreSpace) {
                this.writer.writeCharacters(text.getText());
            }
        }
    }

    @Override
    public void close() throws XMLStreamException {
        try (OutputStream file = this.owned ? this.output : null) {
            if (this.writer != null) {
                try {
                    this.writer.flush();
                } finally {
                    this.writer.close();
                    this.writer = null;
                }
            }
        } catch (IOException e) {
            throw new XMLStreamException(e);
        }
    }
}
