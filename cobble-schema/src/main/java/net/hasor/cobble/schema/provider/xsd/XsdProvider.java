/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.xsd;
import java.io.StringReader;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import net.hasor.cobble.schema.provider.SchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import org.w3c.dom.Document;

/** XML Schema documents. The optional selector identifies the global element used as the data root. */
public final class XsdProvider implements SchemaProvider {
    private static final String XS = "http://www.w3.org/2001/XMLSchema";

    private final String elementName;

    public XsdProvider() {
        this(null);
    }

    public XsdProvider(String elementName) {
        this.elementName = elementName;
    }

    @Override
    public Schema decode(String document) {
        return elementName == null ? read(document) : read(document, elementName);
    }

    @Override
    public String encode(Schema schema) {
        return new XsdWriter().write(schema, elementName);
    }

    public static Schema read(String xsd) {
        return read(xsd, null);
    }

    public static Schema read(String xsd, String elementName) {
        return new XsdReader(parse(xsd).getDocumentElement()).read(elementName);
    }

    public static String write(Schema schema) {
        return new XsdWriter().write(schema, null);
    }

    private static Document parse(String xsd) {
        try {
            var factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setExpandEntityReferences(false);
            try {
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            } catch (javax.xml.parsers.ParserConfigurationException ignored) {
            }
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new org.xml.sax.InputSource(new StringReader(xsd)));
            if (!"schema".equals(document.getDocumentElement().getLocalName()) || !XS.equals(document.getDocumentElement().getNamespaceURI())) {
                throw new IllegalArgumentException("Expected an xs:schema root element");
            }
            return document;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid XSD document", e);
        }
    }

}
