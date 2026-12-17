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
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import net.hasor.cobble.text.StringEscapeUtils;

/** 来自文本、CDATA、注释或空白的字符片段。 */
public class TextEvent extends XmlStreamEvent {
    public enum Type {
        CDATA,
        Chars,
        Comment,
        Space
    }

    private final Type    type;
    private final String  text;
    private final boolean whiteSpace;

    public TextEvent(String xpath, XMLStreamReader reader, Type type) {
        super(xpath, reader);
        this.type = type;
        this.text = reader.getText();
        this.whiteSpace = reader.isWhiteSpace();
    }

    public boolean isCDATAEvent() {
        return this.type == Type.CDATA;
    }

    public boolean isCharsEvent() {
        return this.type == Type.Chars;
    }

    public boolean isSpaceEvent() {
        return this.type == Type.Space;
    }

    public boolean isCommentEvent() {
        return this.type == Type.Comment;
    }

    public boolean isWhiteSpace() {
        return this.whiteSpace;
    }

    public String getTrimText() {
        return this.text.trim();
    }

    public String getText() {
        return this.text;
    }

    /** 将文本中的 XML 特殊字符还原为实体引用。 */
    public String getOriginalText() {
        return StringEscapeUtils.escapeXml10(this.text);
    }

    public char[] getTextCharacters() {
        return this.text.toCharArray();
    }

    public int getTextCharacters(int sourceStart, char[] target, int targetStart, int length) throws XMLStreamException {
        int count = Math.min(length, this.text.length() - sourceStart);
        this.text.getChars(sourceStart, sourceStart + count, target, targetStart);
        return count;
    }

    public int getTextLength() {
        return this.text.length();
    }

    public int getTextStart() {
        return 0;
    }

    @Override
    public boolean isPartner(XmlStreamEvent e) {
        return e instanceof TextEvent;
    }

    @Override
    public boolean isPublicEvent() {
        return this.isCommentEvent();
    }
}
