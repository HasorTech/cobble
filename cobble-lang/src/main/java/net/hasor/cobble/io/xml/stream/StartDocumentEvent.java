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
import javax.xml.stream.XMLStreamReader;

/** 文档开始时的版本和编码信息。 */
public class StartDocumentEvent extends XmlStreamEvent {
    private final String encoding;
    private final String version;
    private final String characterEncoding;

    public StartDocumentEvent(String xpath, XMLStreamReader reader) {
        super(xpath, reader);
        this.encoding = reader.getEncoding();
        this.version = reader.getVersion();
        this.characterEncoding = reader.getCharacterEncodingScheme();
    }

    /** 字节流的实际编码。 */
    public String getEncoding() {
        return this.encoding;
    }

    public String getVersion() {
        return this.version;
    }

    /** XML 声明中的编码。 */
    public String getCharacterEncoding() {
        return this.characterEncoding;
    }

    @Override
    public boolean isPartner(XmlStreamEvent e) {
        return e instanceof EndDocumentEvent;
    }

    @Override
    public boolean isPublicEvent() {
        return true;
    }
}
