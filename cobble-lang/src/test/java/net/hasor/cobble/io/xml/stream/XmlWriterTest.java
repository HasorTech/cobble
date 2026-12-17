/*
 * Copyright 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.io.xml.stream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.stream.XMLStreamException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Node;
import static org.junit.jupiter.api.Assertions.*;

class XmlWriterTest {
    @Test
    void roundTripPreservesNamespacesEscapingAndCdata() throws Exception {
        String xml = """
                <r xmlns='urn:main' xmlns:p='urn:item'>
                  <!--note--><p:item p:id='x&amp;y' label='a&quot;b'>甲 &amp; 乙<![CDATA[<tag/>]]></p:item>
                  <plain xmlns=''>plain</plain>
                </r>
                """;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        XmlReader reader = new XmlReader(new StringReader(xml));
        XmlWriter writer = new XmlWriter(output);
        reader.setIgnoreComment(false);
        reader.setIgnoreSpace(false);
        writer.setIgnoreComment(false);
        writer.setIgnoreSpace(false);
        reader.reader(writer, null);

        var document = DocumentBuilderFactory.newDefaultNSInstance().newDocumentBuilder().parse(new ByteArrayInputStream(output.toByteArray()));
        var root = document.getDocumentElement();
        assertEquals("urn:main", root.getNamespaceURI());
        assertEquals("urn:item", root.lookupNamespaceURI("p"));
        assertEquals("\n  ", root.getFirstChild().getNodeValue());
        assertEquals(Node.COMMENT_NODE, root.getFirstChild().getNextSibling().getNodeType());
        var item = document.getElementsByTagNameNS("urn:item", "item").item(0);
        assertEquals("x&y", item.getAttributes().getNamedItemNS("urn:item", "id").getNodeValue());
        assertEquals("a\"b", item.getAttributes().getNamedItem("label").getNodeValue());
        assertEquals("甲 & 乙<tag/>", item.getTextContent());
        assertEquals(Node.CDATA_SECTION_NODE, item.getLastChild().getNodeType());
        assertNull(document.getElementsByTagName("plain").item(0).getNamespaceURI());
    }

    @Test
    void writerCanFilterIndependentlyOfReader() throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        XmlWriter writer = new XmlWriter(output);
        assertTrue(writer.isIgnoreComment());
        assertTrue(writer.isIgnoreSpace());
        XmlReader reader = new XmlReader(new StringReader("<r>\n<!--hide--><a> keep </a><skip><x/></skip> </r>"));
        reader.setIgnoreComment(false);
        reader.setIgnoreSpace(false);
        reader.reader(writer, "/r/skip");
        assertTrue(output.toString(StandardCharsets.UTF_8).endsWith("<r><a> keep </a></r>"));
    }

    @Test
    void fileAndPathConstructorsWriteUtf8RegardlessOfInputEncoding(@TempDir Path directory) throws Exception {
        Path source = directory.resolve("source.xml");
        Path first = directory.resolve("first.xml");
        Path target = directory.resolve("target.xml");
        Files.writeString(source, "<?xml version='1.0' encoding='UTF-16'?><r>你好</r>", StandardCharsets.UTF_16);
        new XmlReader(source.toFile()).reader(new XmlWriter(first.toString()), null);
        new XmlReader(first.toString()).reader(new XmlWriter(target.toFile()), null);
        assertTrue(Files.readString(target).contains("<r>你好</r>"));
        assertEquals("UTF-8", DocumentBuilderFactory.newDefaultInstance().newDocumentBuilder().parse(target.toFile()).getXmlEncoding());
    }

    @Test
    void borrowedStreamsStayOpenAndOutputIsFlushed() throws Exception {
        AtomicBoolean flushed = new AtomicBoolean();
        ByteArrayOutputStream output = new ByteArrayOutputStream() {
            @Override
            public void flush() {
                flushed.set(true);
            }

            @Override
            public void close() {
                fail("Output belongs to the caller");
            }
        };
        ByteArrayInputStream input = new ByteArrayInputStream("<r/>".getBytes(StandardCharsets.UTF_8)) {
            @Override
            public void close() {
                fail("Input belongs to the caller");
            }
        };
        new XmlReader(input).reader(new XmlWriter(output), null);
        assertTrue(flushed.get());
        try (StringReader chars = new StringReader("<r/>")) {
            new XmlReader(chars).reader(new XmlWriter(output), null);
            assertEquals(-1, chars.read());
        }
    }

    @Test
    void outputFailuresReachCaller() {
        ByteArrayOutputStream output = new ByteArrayOutputStream() {
            @Override
            public void flush() throws IOException {
                throw new IOException("flush failed");
            }
        };
        XmlReader reader = new XmlReader(new StringReader("<r/>"));
        XMLStreamException error = assertThrows(XMLStreamException.class, () -> reader.reader(new XmlWriter(output), null));
        assertTrue(error.getMessage().contains("flush failed"));
    }
}
