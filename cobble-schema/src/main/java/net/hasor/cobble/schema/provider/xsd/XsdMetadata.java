/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.xsd;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import javax.xml.XMLConstants;
import net.hasor.cobble.schema.InnerJsonUtils;
import net.hasor.cobble.schema.struct.AttributeBag;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/** Carries extension values only. XML declarations and validation rules stay in XSD syntax. */
class XsdMetadata {
    private static final String      XS     = XMLConstants.W3C_XML_SCHEMA_NS_URI;
    private static final String      SOURCE = "urn:hasor:cobble:schema:attributes:";
    private static final Set<String> NATIVE = Set.of(XsdAttribute.ELEMENT.getCodeKey(), XsdAttribute.NAMESPACE.getCodeKey(), XsdAttribute.TYPE.getCodeKey(), XsdAttribute.ELEMENT_FORM.getCodeKey(), XsdAttribute.ATTRIBUTE_FORM.getCodeKey(), XsdAttribute.NILLABLE.getCodeKey(), XsdAttribute.FORM.getCodeKey(), XsdAttribute.ATTRIBUTE.getCodeKey(), XsdAttribute.GROUP.getCodeKey(), XsdAttribute.LIST.getCodeKey());

    void write(Element node, String position, AttributeBag owner) {
        if (owner.getAttributes().isEmpty()) {
            return;
        }
        var attributes = new LinkedHashMap<>(owner.getAttributes());
        attributes.keySet().removeAll(NATIVE);
        writeValues(node, position, attributes);
    }

    void writeValues(Element node, String position, Map<String, Object> attributes) {
        if (!attributes.isEmpty()) {
            Element info = node.getOwnerDocument().createElementNS(XS, "xs:appinfo");
            info.setAttribute("source", SOURCE + position);
            info.setTextContent(InnerJsonUtils.write(InnerJsonUtils.freeze(attributes)));
            annotation(node).appendChild(info);
        }
    }

    void warning(Element node, String message) {
        Element comment = node.getOwnerDocument().createElementNS(XS, "xs:documentation");
        comment.setTextContent(message);
        annotation(node).appendChild(comment);
    }

    private Element annotation(Element node) {
        if (node.getFirstChild() instanceof Element annotation && "annotation".equals(annotation.getLocalName())) {
            return annotation;
        }
        Element annotation = node.getOwnerDocument().createElementNS(XS, "xs:annotation");
        node.insertBefore(annotation, node.getFirstChild());
        return annotation;
    }

    Map<String, Object> read(Element node, String position) {
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (!"annotation".equals(child.getLocalName()) || !XS.equals(child.getNamespaceURI())) {
                continue;
            }
            for (Node part = child.getFirstChild(); part != null; part = part.getNextSibling()) {
                if (part instanceof Element info && XS.equals(info.getNamespaceURI()) && "appinfo".equals(info.getLocalName()) && (SOURCE + position).equals(info.getAttribute("source"))) {
                    return InnerJsonUtils.map(InnerJsonUtils.parse(info.getTextContent()));
                }
            }
        }
        return Map.of();
    }
}
