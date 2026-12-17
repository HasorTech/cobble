/*
 * Copyright 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.io.xml;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.hasor.cobble.io.xml.stream.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class XmlParserKitTest {
    private final XmlParserKitManager manager = new XmlParserKitManager();
    private final XmlParserKit        kit     = new XmlParserKit();
    private final List<String>        log     = new ArrayList<>();

    @Test
    void dispatchesAllHookTypesInDocumentOrder() throws Exception {
        this.manager.regeditKit("", this.kit);
        this.manager.setContext(this.log);
        assertSame(this.log, this.manager.getContext());
        this.kit.regeditHook("/", new XmlDocumentHook() {
            @Override
            public void beginDocument(XmlStackDecorator<Object> context, StartDocumentEvent event) {
                assertSame(log, context.getContext());
                context.put("document", "one");
                log.add("start");
            }

            @Override
            public void endDocument(XmlStackDecorator<Object> context, EndDocumentEvent event) {
                assertEquals("one", context.get("document"));
                assertFalse(context.containsKey("title"));
                log.add("finish");
            }
        });
        this.kit.regeditHook("*", new XmlElementHook() {
            @Override
            public void beginElement(XmlStackDecorator<Object> context, String xpath, StartElementEvent event) {
                log.add("begin " + xpath);
                if ("/book".equals(xpath)) {
                    context.put("title", "A");
                } else {
                    assertEquals("A", context.put("title", "B"));
                }
            }

            @Override
            public void endElement(XmlStackDecorator<Object> context, String xpath, EndElementEvent event) {
                log.add("end " + xpath + " " + context.get("title"));
            }
        });
        this.kit.regeditHook("*", (XmlAttributeHook) (context, path, event) -> {
            log.add(path + "=" + event.getValue());
            context.put("title", "attribute");
        });
        this.kit.regeditHook("*", (XmlTextHook) (context, path, event) -> log.add(path + "=" + event.getText()));
        read("<book id='7'><name>XML</name></book>");
        assertEquals(List.of("start", "begin /book", "/book/@id=7", "begin /book/name", "/book/name=XML", "end /book/name B", "end /book A", "finish"), this.log);
    }

    @Test
    void exactHookWinsThenUnregisterRestoresWildcard() throws Exception {
        this.manager.regeditKit("", this.kit);
        XmlTextHook exact = (context, path, text) -> this.log.add("exact " + path);
        this.kit.regeditHook("/r/?", (XmlTextHook) (context, path, text) -> this.log.add("one " + path));
        this.kit.regeditHook("/r/*", (XmlTextHook) (context, path, text) -> this.log.add("many " + path));
        String[] paths = { "/r/a", "/r/b" };
        this.kit.regeditHook(paths, exact);
        assertThrows(IllegalArgumentException.class, () -> this.kit.regeditHook("/r/a", exact));
        read("<r><a>A</a><b>B</b><c>C</c><long>L</long></r>");
        this.kit.unRegeditHook(paths, exact);
        this.kit.unRegeditHook("/absent", exact);
        read("<r><a>A</a><b>B</b></r>");
        assertEquals(List.of("exact /r/a", "exact /r/b", "one /r/c", "many /r/long", "one /r/a", "one /r/b"), this.log);
    }

    @Test
    void unregisterRemovesOnlyTheSelectedParser() throws Exception {
        XmlParserKit other = new XmlParserKit();
        this.manager.regeditKit("", this.kit);
        this.manager.regeditKit("", other);
        assertTrue(this.manager.isRegeditKit("", this.kit));
        assertThrows(IllegalArgumentException.class, () -> this.manager.regeditKit("", this.kit));
        assertThrows(NullPointerException.class, () -> this.manager.regeditKit(null, this.kit));
        assertEquals(Set.of(""), this.manager.getNamespace());
        assertEquals(List.of(this.kit, other), this.manager.getXmlNamespaceParser(""));
        assertThrows(UnsupportedOperationException.class, () -> this.manager.getNamespace().clear());
        assertThrows(UnsupportedOperationException.class, () -> this.manager.getXmlNamespaceParser("").clear());

        this.kit.regeditHook("/r", (XmlTextHook) (context, path, text) -> this.log.add("first"));
        other.regeditHook("/r", (XmlTextHook) (context, path, text) -> this.log.add("second"));
        read("<r>x</r>");
        this.manager.unRegeditKit("", this.kit);
        read("<r>y</r>");
        this.manager.unRegeditKit("", other);
        this.manager.unRegeditKit("", other);
        read("<r>z</r>");
        assertFalse(this.manager.isRegeditKit("", this.kit));
        assertTrue(this.manager.getNamespace().isEmpty());
        assertTrue(this.manager.getXmlNamespaceParser("").isEmpty());
        assertEquals(List.of("first", "second", "second"), this.log);
    }

    @Test
    void hookFailureReleasesScopeAndPropagatesTheOriginalException() throws Exception {
        IOException failure = new IOException("hook failed");
        XmlTextHook hook = (context, path, event) -> {
            context.put("partial", path);
            throw failure;
        };
        this.manager.regeditKit("", this.kit);
        this.kit.regeditHook("/r/a", hook);
        assertSame(failure, assertThrows(IOException.class, () -> read("<r><a>one</a></r>")));
        this.kit.unRegeditHook("/r/a", hook);
        this.kit.regeditHook("/r/a", (XmlTextHook) (context, path, event) -> {
            assertNull(context.get("partial"));
            this.log.add(path);
        });
        read("<r><a>two</a></r>");
        assertEquals(List.of("/r/a"), this.log);
    }

    private void read(String xml) throws Exception {
        new XmlReader(new StringReader(xml)).reader(this.manager, null);
    }
}
