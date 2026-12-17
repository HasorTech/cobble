/*
 * Copyright 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.io.xml.stream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.xml.namespace.QName;
import javax.xml.stream.StreamFilter;
import javax.xml.stream.XMLStreamException;
import net.hasor.cobble.io.xml.XmlFormatException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class XmlReaderTest implements XmlAccept {
    private final List<XmlStreamEvent>     events  = new ArrayList<>();
    private       Consumer<XmlStreamEvent> inspect = event -> {
    };
    private       int                      begin;
    private       int                      end;

    @Override
    public void beginAccept() {
        this.begin++;
    }

    @Override
    public void sendEvent(XmlStreamEvent event) {
        this.events.add(event);
        this.inspect.accept(event);
    }

    @Override
    public void endAccept() {
        this.end++;
    }

    @Test
    void documentEventsHaveQualifiedPathsAndMatchingPartners() throws Exception {
        String xml = "<?xml version='1.0' encoding='UTF-8'?><r xmlns:p='urn:p'><p:entry p:id='7'>ok</p:entry></r>";
        this.inspect = event -> {
            if (event instanceof StartElementEvent start && "entry".equals(start.getElementName())) {
                assertEquals("urn:p", start.getNamespaceURI("p"));
                assertEquals("urn:p", start.getNamespaceContext().getNamespaceURI("p"));
                assertEquals(1, start.getAttributeCount());
                assertEquals(new QName("urn:p", "id"), start.getAttributeName(0));
                assertEquals("7", start.getAttributeValue("id"));
                assertEquals("CDATA", start.getAttributeType("id"));
                assertNull(start.getAttributeType("missing"));
                assertNull(start.getAttributeValue("missing"));
                assertNull(start.getAttributeName(-1));
                assertNull(start.getAttributeValue(1));
                assertNull(start.getAttributeType(1));
            }
            if (event instanceof EndElementEvent close && "r".equals(close.getElementName())) {
                assertEquals(1, close.getNamespaceCount());
                assertEquals("p", close.getNamespacePrefix(0));
                assertEquals("urn:p", close.getNamespaceURI(0));
                assertEquals("urn:p", close.getNamespaceURI("p"));
            }
        };
        new XmlReader(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))).reader(this, null);

        assertEquals(1, this.begin);
        assertEquals(1, this.end);
        assertEquals(List.of("/", "/r", "/r/p:entry", "/r/p:entry/@p:id", "/r/p:entry", "/r/p:entry", "/r", "/"), paths());
        StartDocumentEvent document = assertInstanceOf(StartDocumentEvent.class, this.events.get(0));
        assertEquals("1.0", document.getVersion());
        assertEquals("UTF-8", document.getCharacterEncoding());
        assertEquals("UTF-8", document.getEncoding());
        assertNull(document.getCurrentElement());
        assertTrue(document.isPartner(this.events.get(7)));
        assertTrue(this.events.get(7).isPartner(document));

        StartElementEvent entry = assertInstanceOf(StartElementEvent.class, this.events.get(2));
        assertEquals("p", entry.getPrefix());
        assertEquals("urn:p", entry.getNamespaceURI());
        assertEquals(1, entry.getLocation().getLineNumber());
        assertTrue(entry.isPartner(this.events.get(5)));
        assertTrue(this.events.get(5).isPartner(entry));
        assertFalse(entry.isPartner(this.events.get(6)));
        assertFalse(entry.isPartner(document));

        AttributeEvent id = assertInstanceOf(AttributeEvent.class, this.events.get(3));
        assertEquals(new QName("urn:p", "id"), id.getName());
        assertSame(entry, id.getElementEvent());
        assertEquals(entry.getName(), id.getCurrentElement());
        assertEquals("p", id.getPrefix());
        assertEquals("urn:p", id.getNamespaceURI());
        assertEquals("7", id.getValue());
        assertFalse(id.isPartner(entry));
        assertEquals(entry.getName(), this.events.get(4).getCurrentElement());
        assertEquals("urn:p", ((EndElementEvent) this.events.get(5)).getNamespaceURI());
    }

    @Test
    void commentsCdataAndWhitespaceAreDistinct() throws Exception {
        XmlReader reader = new XmlReader(new StringReader("<r> \n<!--note--><![CDATA[ <&>'\" ]]><?pi test?>x</r>"));
        assertTrue(reader.isIgnoreComment());
        assertTrue(reader.isIgnoreSpace());
        reader.setIgnoreSpace(false);
        reader.setIgnoreComment(false);
        reader.reader(this, null);
        List<TextEvent> text = texts();
        assertEquals(4, text.size());
        assertTrue(text.get(0).isSpaceEvent());
        assertTrue(text.get(0).isWhiteSpace());
        assertTrue(text.get(1).isCommentEvent());
        assertTrue(text.get(1).isPublicEvent());
        assertEquals("note", text.get(1).getText());
        TextEvent cdata = text.get(2);
        assertTrue(cdata.isCDATAEvent());
        assertFalse(cdata.isPublicEvent());
        assertEquals("<&>'\"", cdata.getTrimText());
        assertEquals(" &lt;&amp;&gt;&apos;&quot; ", cdata.getOriginalText());
        assertEquals(cdata.getText(), new String(cdata.getTextCharacters(), cdata.getTextStart(), cdata.getTextLength()));
        char[] target = new char[4];
        assertEquals(3, cdata.getTextCharacters(1, target, 1, 3));
        assertEquals("<&>", new String(target, 1, 3));
        assertTrue(text.get(3).isCharsEvent());
        assertEquals("x", text.get(3).getText());
        assertTrue(cdata.isPartner(text.get(3)));
    }

    @Test
    void wildcardAndSkipIgnoreWholeSubtreesWithoutHidingSiblings() throws Exception {
        String xml = "<r><a1 x='1'><hidden/></a1><b x='2'><b><b/></b></b><c x='3'>ok</c></r>";
        this.inspect = event -> {
            if (event instanceof StartElementEvent && "/r/b".equals(event.getXpath())) {
                event.skip();
            }
        };
        new XmlReader(new StringReader(xml)).reader(this, "/r/a?");
        assertEquals(List.of("/", "/r", "/r/b", "/r/c", "/r/c/@x", "/r/c", "/r/c", "/r", "/"), paths());
        assertTrue(this.events.get(2).isSkip());
        assertEquals("ok", texts().get(0).getText());
    }

    @Test
    void skippingLeafEventsHasNoEffectOnSiblings() throws Exception {
        this.inspect = event -> {
            if (event instanceof AttributeEvent || event instanceof TextEvent || event instanceof EndElementEvent) {
                event.skip();
            }
        };
        new XmlReader(new StringReader("<r><!--note--><i id='1' label='a'>A</i> <i>B</i></r>")).reader(this, "*/@id");
        assertEquals(List.of("/", "/r", "/r/i", "/r/i/@label", "/r/i", "/r/i", "/r/i", "/r/i", "/r/i", "/r", "/"), paths());
        assertEquals(List.of("A", "B"), texts().stream().map(TextEvent::getText).toList());
    }

    @Test
    void skippingDocumentStillFinishesReceiver() throws Exception {
        this.inspect = XmlStreamEvent::skip;
        new XmlReader(new StringReader("<r/>")).reader(this, null);
        assertEquals(1, this.events.size());
        assertInstanceOf(StartDocumentEvent.class, this.events.get(0));
        assertEquals(1, this.end);
    }

    @Test
    void customStaxFilterCanSelectOnlyText() throws Exception {
        XmlReader reader = new XmlReader(new StringReader("<r><a>one</a><b>two</b></r>")) {
            @Override
            protected StreamFilter getXmlStreamFilter() {
                return cursor -> cursor.isCharacters();
            }
        };
        reader.reader(this, null);
        assertEquals(List.of("/r/a", "/r/b"), paths());
        assertEquals(List.of("one", "two"), texts().stream().map(TextEvent::getText).toList());
    }

    @Test
    void elementTextLeavesTheCursorAtItsOwnEndTag() throws Exception {
        List<String> content = new ArrayList<>();
        XmlReader reader = new XmlReader(new StringReader("<r><name id='n'>a&amp;b</name><next/></r>")) {
            @Override
            protected void pushEvent(XmlAccept target, XmlStreamEvent event) throws XMLStreamException, IOException {
                if (event instanceof StartElementEvent start && "name".equals(start.getElementName())) {
                    content.add(start.getElementText());
                }
                super.pushEvent(target, event);
            }
        };
        reader.reader(this, null);
        assertEquals(List.of("a&b"), content);
        assertEquals(List.of("/", "/r", "/r/name", "/r/name", "/r/next", "/r/next", "/r", "/"), paths());
        assertTrue(this.events.get(2).isPartner(this.events.get(3)));
    }

    @Test
    void malformedXmlAndDtdDoNotCompleteTheDocument() {
        XmlReader invalid = new XmlReader(new StringReader("<r><a></r>"));
        assertThrows(XMLStreamException.class, () -> invalid.reader(this, null));
        XmlReader dtd = new XmlReader(new StringReader("<!DOCTYPE r [<!ENTITY text 'forbidden'>]><r>&text;</r>"));
        assertThrows(XmlFormatException.class, () -> dtd.reader(this, null));
        assertEquals(2, this.begin);
        assertEquals(2, this.end);
        assertFalse(this.events.stream().anyMatch(EndDocumentEvent.class::isInstance));
        assertTrue(texts().isEmpty());
    }

    @Test
    void byteStreamsUseXmlDeclarationOrExplicitEncoding() throws Exception {
        String xml = "<?xml version='1.0' encoding='UTF-16'?><r>中文</r>";
        new XmlReader(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_16))).reader(this, null);
        byte[] bytes = "<r>café</r>".getBytes(StandardCharsets.ISO_8859_1);
        new XmlReader(new ByteArrayInputStream(bytes), "ISO-8859-1").reader(this, null);
        assertEquals(List.of("中文", "café"), texts().stream().map(TextEvent::getText).toList());
        assertThrows(UnsupportedEncodingException.class, () -> new XmlReader(new ByteArrayInputStream(bytes), "NOT-AN-ENCODING"));
    }

    private List<String> paths() {
        return this.events.stream().map(XmlStreamEvent::getXpath).toList();
    }

    private List<TextEvent> texts() {
        return this.events.stream().filter(TextEvent.class::isInstance).map(TextEvent.class::cast).toList();
    }
}
