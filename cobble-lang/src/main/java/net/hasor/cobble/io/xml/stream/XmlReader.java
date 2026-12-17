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
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import javax.xml.XMLConstants;
import javax.xml.namespace.QName;
import javax.xml.stream.*;
import javax.xml.transform.stream.StreamSource;
import net.hasor.cobble.MatchUtils;
import net.hasor.cobble.io.xml.XmlFormatException;
import net.hasor.cobble.io.xml.stream.TextEvent.Type;

/**
 * 将 XML 按文档顺序读成事件。文件由阅读器关闭，传入的流由调用方关闭。
 * @author 赵永春 (zyc@hasor.net)
 */
public class XmlReader implements Closeable {
    private final StreamSource source;
    private final InputStream  owned;
    private       boolean      ignoreComment = true;
    private       boolean      ignoreSpace   = true;

    public XmlReader(String fileName) throws FileNotFoundException {
        this(new File(fileName));
    }

    public XmlReader(File file) throws FileNotFoundException {
        this.owned = new FileInputStream(file);
        this.source = new StreamSource(this.owned);
    }

    /** 保留字节流，让 StAX 根据 BOM 和 XML 声明判断编码。 */
    public XmlReader(InputStream input) throws UnsupportedEncodingException {
        this.owned = null;
        this.source = new StreamSource(new FilterInputStream(Objects.requireNonNull(input, "input")) {
            @Override
            public void close() {
                // StAX 读到文档末尾时可能关闭输入流。
            }
        });
    }

    public XmlReader(InputStream input, String encoding) throws UnsupportedEncodingException {
        this(new InputStreamReader(input, encoding));
    }

    public XmlReader(Reader reader) {
        this.owned = null;
        this.source = new StreamSource(new FilterReader(Objects.requireNonNull(reader, "reader")) {
            @Override
            public void close() {
                // 保留调用方的 Reader。
            }
        });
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

    protected StreamFilter getXmlStreamFilter() {
        return null;
    }

    /** 路径包含前缀，属性段以 @ 开头。支持 ? 和 * 通配符。 */
    protected boolean ignoreXPath(String currentXPath, String testWild) {
        return testWild != null && MatchUtils.matchWild(testWild, currentXPath);
    }

    /** 读取一个文档，忽略路径命中的元素子树或单个属性。 */
    public synchronized void reader(XmlAccept accept, String ignoreXPath) throws XMLStreamException, IOException {
        try (this) {
            if (accept == null) {
                return;
            }
            accept.beginAccept();
            try {
                XMLStreamReader reader = this.openReader();
                try {
                    this.scan(reader, accept, ignoreXPath);
                } finally {
                    reader.close();
                }
            } finally {
                accept.endAccept();
            }
        }
    }

    private XMLStreamReader openReader() throws XMLStreamException {
        XMLInputFactory factory = XMLInputFactory.newDefaultFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setProperty("http://java.sun.com/xml/stream/properties/report-cdata-event", true);
        return factory.createXMLStreamReader(this.source);
    }

    private void scan(XMLStreamReader reader, XmlAccept accept, String ignoreXPath) throws XMLStreamException, IOException {
        StreamFilter filter = this.getXmlStreamFilter();
        Deque<QName> elements = new ArrayDeque<>();
        String path = "/";
        while (true) {
            int type = reader.getEventType();
            if (type == XMLStreamConstants.DTD) {
                throw new XmlFormatException("DTD is not supported");
            }
            boolean send = filter == null || filter.accept(reader);
            switch (type) {
                case XMLStreamConstants.START_DOCUMENT -> {
                    if (this.ignoreXPath(path, ignoreXPath)) {
                        return;
                    }
                    if (send) {
                        StartDocumentEvent start = new StartDocumentEvent(path, reader);
                        this.pushEvent(accept, start);
                        if (start.isSkip()) {
                            return;
                        }
                    }
                }
                case XMLStreamConstants.END_DOCUMENT -> {
                    if (send) {
                        this.pushEvent(accept, new EndDocumentEvent(path, reader));
                    }
                    return;
                }
                case XMLStreamConstants.START_ELEMENT -> {
                    QName name = reader.getName();
                    String child = (elements.isEmpty() ? "/" : path + "/") + qualifiedName(name);
                    if (this.ignoreXPath(child, ignoreXPath) || (send && !this.startElement(reader, accept, child, ignoreXPath))) {
                        if (reader.isStartElement()) {
                            skipElement(reader);
                        }
                        break;
                    }
                    elements.push(name);
                    path = child;
                    // getElementText() 已将游标移到结束标签，仍需发出这一次结束事件。
                    if (reader.isEndElement()) {
                        continue;
                    }
                }
                case XMLStreamConstants.END_ELEMENT -> {
                    if (send) {
                        this.pushEvent(accept, new EndElementEvent(path, reader));
                    }
                    elements.pop();
                    path = path.substring(0, Math.max(1, path.lastIndexOf('/')));
                }
                case XMLStreamConstants.CHARACTERS, XMLStreamConstants.SPACE, XMLStreamConstants.CDATA, XMLStreamConstants.COMMENT -> {
                    Type kind = switch (type) {
                        case XMLStreamConstants.COMMENT -> Type.Comment;
                        case XMLStreamConstants.CDATA -> Type.CDATA;
                        default -> reader.isWhiteSpace() ? Type.Space : Type.Chars;
                    };
                    if (send && !(kind == Type.Comment && this.ignoreComment) && !(kind == Type.Space && this.ignoreSpace)) {
                        TextEvent text = new TextEvent(path, reader, kind);
                        text.setCurrentElement(elements.peek());
                        this.pushEvent(accept, text);
                    }
                }
            }
            reader.next();
        }
    }

    private boolean startElement(XMLStreamReader reader, XmlAccept accept, String path, String ignoreXPath) throws XMLStreamException, IOException {
        StartElementEvent start = new StartElementEvent(path, reader);
        this.pushEvent(accept, start);
        if (start.isSkip()) {
            return false;
        }
        if (reader.isStartElement()) {
            for (int i = 0; i < reader.getAttributeCount(); i++) {
                String attr = path + "/@" + qualifiedName(reader.getAttributeName(i));
                if (!this.ignoreXPath(attr, ignoreXPath)) {
                    this.pushEvent(accept, new AttributeEvent(start, attr, reader, i));
                }
            }
        }
        return true;
    }

    private static String qualifiedName(QName name) {
        return name.getPrefix().isEmpty() ? name.getLocalPart() : name.getPrefix() + ":" + name.getLocalPart();
    }

    private static void skipElement(XMLStreamReader reader) throws XMLStreamException {
        int depth = 1;
        while (depth > 0) {
            switch (reader.next()) {
                case XMLStreamConstants.START_ELEMENT -> depth++;
                case XMLStreamConstants.END_ELEMENT -> depth--;
            }
        }
    }

    protected void pushEvent(XmlAccept accept, XmlStreamEvent e) throws XMLStreamException, IOException {
        accept.sendEvent(e);
    }

    @Override
    public void close() throws IOException {
        if (this.owned != null) {
            this.owned.close();
        }
    }
}
