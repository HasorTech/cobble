/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * XML with one named root. Object fields become elements, @name denotes an attribute
 * and #text denotes the element's text. Lists repeat the field name, or item at the root.
 */
public final class XmlTarget implements DataTarget<String> {
    private final String rootName;

    public XmlTarget(String rootName) {
        this.rootName = Objects.requireNonNull(rootName, "rootName");
    }

    @Override
    public String convert(DataTree tree) {
        try {
            Document doc = DocumentBuilderFactory.newDefaultInstance().newDocumentBuilder().newDocument();
            Element root = element(doc, rootName, "");
            doc.appendChild(root);
            fill(root, tree.root(), new SchemaCursor(tree.type()), "");
            StringWriter result = new StringWriter();
            var serializer = TransformerFactory.newDefaultInstance().newTransformer();
            serializer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            serializer.transform(new DOMSource(doc), new StreamResult(result));
            return result.toString();
        } catch (ParserConfigurationException | TransformerException e) {
            throw new DataMappingException("", XmlTarget.class, "Cannot write XML", e);
        }
    }

    private Element element(Document doc, String name, String path) {
        try {
            return doc.createElementNS(null, name);
        } catch (DOMException e) {
            throw new DataMappingException(path, XmlTarget.class, "Invalid XML element name: " + name, e);
        }
    }

    private void fill(Element node, Object value, SchemaCursor model, String path) {
        if (value == null) {
            node.setAttributeNS(XMLConstants.W3C_XML_SCHEMA_INSTANCE_NS_URI, "xsi:nil", "true");
        } else if (value instanceof Map<?, ?> fields) {
            for (var field : fields.entrySet()) {
                String name = (String) field.getKey();
                String at = path + "/" + name.replace("~", "~0").replace("/", "~1");
                Object child = field.getValue();
                SchemaCursor declared = model.child(name);
                if (name.startsWith("@")) {
                    try {
                        node.setAttributeNS(null, name.substring(1), text(child, declared, at));
                    } catch (DOMException e) {
                        throw new DataMappingException(at, XmlTarget.class, "Invalid XML attribute: " + name, e);
                    }
                } else if ("#text".equals(name)) {
                    node.appendChild(node.getOwnerDocument().createTextNode(text(child, declared, at)));
                } else if (child instanceof List<?> list && !isTextList(declared)) {
                    repeat(node, name, list, declared, at);
                } else {
                    append(node, name, child, declared, at);
                }
            }
        } else if (value instanceof List<?> list && !isTextList(model)) {
            repeat(node, "item", list, model, path);
        } else {
            node.setTextContent(text(value, model, path));
        }
    }

    private void repeat(Element parent, String name, List<?> items, SchemaCursor model, String path) {
        for (int i = 0; i < items.size(); i++) {
            append(parent, name, items.get(i), model.child(i), path + "/" + i);
        }
    }

    private void append(Element parent, String name, Object value, SchemaCursor model, String path) {
        Element child = element(parent.getOwnerDocument(), name, path);
        parent.appendChild(child);
        fill(child, value, model, path);
    }

    private boolean isTextList(SchemaCursor model) {
        return model.array() != null && Boolean.TRUE.equals(model.array().getAttribute("xsd:list"));
    }

    private String text(Object value, SchemaCursor model, String path) {
        if (value instanceof List<?> list && isTextList(model)) {
            StringJoiner joined = new StringJoiner(" ");
            for (int i = 0; i < list.size(); i++) {
                String item = text(list.get(i), model.child(i), path + "/" + i);
                if (item.isEmpty() || item.chars().anyMatch(Character::isWhitespace)) {
                    throw new DataMappingException(path + "/" + i, XmlTarget.class, "Expected a single XSD list token");
                }
                joined.add(item);
            }
            return joined.toString();
        }
        if (value == null || value instanceof Map || value instanceof List) {
            throw new DataMappingException(path, XmlTarget.class, "Expected a scalar XML value");
        }
        String text = value.toString();
        if (!text.codePoints().allMatch(c -> c == 9 || c == 10 || c == 13 || c >= 32 && c <= 0xd7ff || c >= 0xe000 && c <= 0xfffd || c >= 0x10000)) {
            throw new DataMappingException(path, XmlTarget.class, "Invalid XML character");
        }
        return text;
    }
}
