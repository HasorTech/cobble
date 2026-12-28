/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse.xml;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.*;
import net.hasor.cobble.schema.traverse.AbstractTraverser;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Traverser for XML documents. Mapping rules: elements become object properties
 * (repeated names become arrays), attributes become "{@code @name}" properties, and
 * simple text content becomes the element value. XML carries no types, so scalar
 * text is interpreted literally: {@code true}/{@code false} as boolean, well-formed
 * numbers as numbers, everything else as string.
 */
public final class XmlTraverser extends AbstractTraverser {
    private XmlTraverser(Schema document) {
        super(document);
    }

    private XmlTraverser(Type type) {
        super(type);
    }

    public static XmlTraverser of(Schema document) {
        return new XmlTraverser(document);
    }

    public static XmlTraverser of(Type type) {
        return new XmlTraverser(type);
    }

    @Override
    protected Object decode(Object data, Type selected) {
        if (!(data instanceof String text)) {
            throw new IllegalArgumentException("Expected XML text");
        }
        try {
            var factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            factory.setExpandEntityReferences(false);
            try {
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            } catch (javax.xml.parsers.ParserConfigurationException ignored) {
            }
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new org.xml.sax.InputSource(new StringReader(text)));
            return align(selected, element(document.getDocumentElement()), 0);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid XML document", e);
        }
    }

    /**
     * XML cannot distinguish a single element from a one-element sequence. Where the structure
     * declares an array, a lone element is wrapped so both spellings validate.
     */
    private Object align(Type type, Object value, int depth) {
        if (depth > 256) {
            return value;
        }
        // An extended XSD complex type inherits the lexical types of the base members.
        if (type instanceof IntersectionType intersection) {
            for (Type component : intersection.getComponents()) {
                value = align(component, value, depth + 1);
            }
            return value;
        }
        if (type instanceof EnumType enumeration) {
            return align(enumeration.getUnderlyingType(), value, depth + 1);
        }
        if (type instanceof UnionType union && union.getAlternatives().size() == 2 && union.getAlternatives().contains(BasicType.NULL)) {
            Type branch = union.getAlternatives().get(0);
            return align(branch == BasicType.NULL ? union.getAlternatives().get(1) : branch, value, depth + 1);
        }
        Structure structure = type instanceof StructureType object ? object.getStructure() : null;
        Type element = type instanceof ArrayType array ? array.getElementType() : null;
        if (element != null && Boolean.TRUE.equals(type.getAttribute("xsd:list")) && value instanceof String text) {
            value = text.isBlank() ? List.of() : List.of(text.trim().split("\\s+"));
        } else if (element != null && depth == 0) {
            // The XML document has a single root, so root arrays use repeated item children.
            if (value instanceof Map<?, ?> wrapper && wrapper.size() == 1 && wrapper.containsKey("item")) {
                value = wrapper.get("item");
            } else if ("".equals(value)) {
                value = List.of();
            }
        }
        if (element != null && !(value instanceof List)) {
            value = List.of(value);
        }
        if (value instanceof List<?> values && element != null) {
            List<Object> aligned = new ArrayList<>(values.size());
            for (Object item : values) {
                aligned.add(align(element, item, depth + 1));
            }
            return aligned;
        }
        if (value instanceof Map<?, ?> data && structure != null) {
            int level = depth;
            Map<String, Object> copy = new LinkedHashMap<>();
            data.forEach((key, item) -> copy.put(String.valueOf(key), item));
            structure.getProperties().forEach(property -> {
                if (copy.containsKey(property.getName())) {
                    copy.put(property.getName(), align(property.getType(), copy.get(property.getName()), level + 1));
                }
            });
            return copy;
        }
        if (value instanceof String text && type instanceof BasicType basic && List.of(BasicType.INTEGER, BasicType.NUMBER, BasicType.FLOAT, BasicType.DECIMAL, BasicType.BOOLEAN).contains(basic.getPrimitive())) {
            return scalar(text);
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    private Object element(Element element) {
        Map<String, Object> value = new LinkedHashMap<>();
        for (int i = 0; i < element.getAttributes().getLength(); i++) {
            Node attribute = element.getAttributes().item(i);
            value.put("@" + attribute.getNodeName(), attribute.getNodeValue());
        }
        Map<String, Object> children = new LinkedHashMap<>();
        boolean hasElements = false;
        StringBuilder text = new StringBuilder();
        NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node child = nodes.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE) {
                hasElements = true;
                String name = child.getNodeName();
                Object converted = element((Element) child);
                if (children.containsKey(name)) {
                    Object existing = children.get(name);
                    if (!(existing instanceof java.util.List<?> list)) {
                        var repeated = new java.util.ArrayList<Object>();
                        repeated.add(existing);
                        existing = repeated;
                        children.put(name, existing);
                    }
                    ((java.util.List<Object>) existing).add(converted);
                } else {
                    children.put(name, converted);
                }
            } else if (child.getNodeType() == Node.TEXT_NODE || child.getNodeType() == Node.CDATA_SECTION_NODE) {
                text.append(child.getNodeValue());
            }
        }
        if (hasElements) {
            value.putAll(children);
            String trimmed = text.toString().trim();
            if (!trimmed.isEmpty()) {
                value.put("#text", scalar(trimmed));
            }
            return value;
        }
        String content = text.toString().trim();
        if (value.isEmpty()) {
            return content;
        }
        if (!content.isEmpty()) {
            value.put("#text", scalar(content));
        }
        return value;
    }

    static Object scalar(String text) {
        if (text.isEmpty()) {
            return "";
        }
        if ("true".equals(text)) {
            return Boolean.TRUE;
        }
        if ("false".equals(text)) {
            return Boolean.FALSE;
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            return text;
        }
    }
}
