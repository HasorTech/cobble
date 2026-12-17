/*
 * Copyright 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.io.xml;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.xml.XMLConstants;
import net.hasor.cobble.io.xml.stream.EndElementEvent;
import net.hasor.cobble.io.xml.stream.StartElementEvent;
import net.hasor.cobble.io.xml.stream.XmlReader;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class XmlNamespaceTest {
    private final XmlParserKitManager manager = new XmlParserKitManager();
    private final List<String>        log     = new ArrayList<>();

    @Test
    void eachNamespaceHasItsOwnPathAndPrefixRebindingIsScoped() throws Exception {
        listen("urn:root");
        listen("urn:a");
        listen("urn:b");
        listen("");
        read("""
                <root xmlns='urn:root' xmlns:p='urn:a'>
                  <p:item>one</p:item>
                  <p:item xmlns:p='urn:b'>two</p:item>
                  <p:item xmlns:q='urn:a'><q:child>three</q:child></p:item>
                  <item xmlns=''>four</item>
                  <item>five</item>
                </root>
                """);
        assertEquals(List.of("urn:a /item=one", "urn:b /item=two", "urn:a /item/child=three", " /item=four", "urn:root /root/item=five"), this.log);
    }

    @Test
    void nestedDefaultNamespaceCanReturnToAnAncestorUri() throws Exception {
        listen("urn:a");
        read("""
                <root xmlns="urn:a">
                  <group xmlns="urn:b"><item xmlns="urn:a">one</item></group>
                  <item>two</item>
                </root>
                """);
        assertEquals(List.of("urn:a /root/item=one", "urn:a /root/item=two"), this.log);
    }

    @Test
    void qualifiedAttributesUseTheirOwnNamespaceAndKeepTheFullWirePath() throws Exception {
        listen("urn:a");
        listen("urn:b");
        listen(XMLConstants.XML_NS_URI);
        read("<a:root xmlns:a='urn:a' xmlns:b='urn:b'><a:item id='1' b:id='2' xml:lang='zh'/></a:root>");
        assertEquals(List.of("urn:a /root/item/@id=1 /a:root/a:item/@id", "urn:b /@id=2 /a:root/a:item/@b:id", XMLConstants.XML_NS_URI + " /@lang=zh /a:root/a:item/@xml:lang"), this.log);
    }

    @Test
    void commentsAreSharedAndOrdinaryTextIsPrivate() throws Exception {
        listen("urn:a");
        listen("urn:b");
        XmlReader reader = new XmlReader(new StringReader("<!--outside--><r xmlns='urn:a'><!--inside-->value</r>"));
        reader.setIgnoreComment(false);
        reader.reader(this.manager, null);
        assertEquals(List.of("urn:a /=outside", "urn:b /=outside", "urn:a /r=inside", "urn:b /r=inside", "urn:a /r=value"), this.log);
    }

    @Test
    void skipRestoresTheParentScopeEvenWithoutAnEndEvent() throws Exception {
        XmlParserKit parent = listen("urn:parent");
        XmlParserKit child = listen("urn:child");
        child.regeditHook("/skip", new XmlElementHook() {
            @Override
            public void beginElement(XmlStackDecorator<Object> context, String xpath, StartElementEvent event) {
                context.put("child", true);
                assertEquals("urn:child", context.getNameSpace("p").getUri());
                event.skip();
            }

            @Override
            public void endElement(XmlStackDecorator<Object> context, String xpath, EndElementEvent event) {
                fail("Skipped elements have no end callback");
            }
        });
        parent.regeditHook("/root/item", (XmlTextHook) (context, path, event) -> {
            assertNull(context.get("child"));
            assertEquals("urn:parent", context.getNameSpace("p").getUri());
            assertEquals(path, context.getNameSpace("p").getXpath());
            this.log.add(path + "=" + event.getText());
        });
        read("""
                <p:root xmlns:p='urn:parent'>
                  <p:skip xmlns:p='urn:child' id='skip'><p:inner>ignored</p:inner></p:skip>
                  <p:item>ok</p:item>
                </p:root>
                """);
        assertEquals(List.of("/root/item=ok"), this.log);
    }

    @Test
    void nestedVariablesCanBeOverriddenAndClearedWithoutMutatingTheParent() {
        XmlStackDecorator<String> stack = new XmlStackDecorator<>();
        stack.setContext("document");
        stack.put("k", "root");
        stack.createStack();
        assertEquals("root", stack.put("k", "child"));
        stack.createStack();
        assertEquals("child", stack.remove("k"));
        assertFalse(stack.containsKey("k"));
        stack.dropStack();
        assertEquals(Map.of("k", "child"), stack);
        stack.clear();
        assertTrue(stack.isEmpty());
        stack.dropStack();
        assertEquals("root", stack.get("k"));
        assertEquals("document", stack.getContext());
    }

    private XmlParserKit listen(String uri) {
        XmlParserKit kit = new XmlParserKit();
        kit.regeditHook("*", (XmlTextHook) (context, path, event) -> this.log.add(uri + " " + path + "=" + event.getText()));
        kit.regeditHook("*", (XmlAttributeHook) (context, path, event) -> {
            this.log.add(uri + " " + path + "=" + event.getValue() + " " + event.getXpath());
        });
        this.manager.regeditKit(uri, kit);
        return kit;
    }

    private void read(String xml) throws Exception {
        new XmlReader(new StringReader(xml)).reader(this.manager, null);
    }
}
