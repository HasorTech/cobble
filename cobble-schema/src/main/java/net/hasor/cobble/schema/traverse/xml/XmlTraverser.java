/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse.xml;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.*;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.*;
import net.hasor.cobble.schema.traverse.AbstractTraverser;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Traverser for XML documents. Mapping rules: elements become object properties
 * (repeated names become arrays), attributes become "{@code @name}" properties, and
 * simple text content becomes the element value. Numeric and boolean declarations
 * determine scalar conversion. Text alongside attributes or children uses {@code #text}.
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
            return align(selected, element(document.getDocumentElement()), 0, true);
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
    private Object align(Type type, Object value, int depth, boolean wrapped) {
        if (depth > 256 || value == null && wrapped) {
            return value;
        }
        if (type instanceof EnumType enumeration) {
            return align(enumeration.getUnderlyingType(), value, depth + 1, wrapped);
        }
        Structure structure = type instanceof StructureType object ? object.getStructure() : null;
        if (type instanceof AnyType || structure != null) {
            for (Constraint rule : structure == null ? type.getConstraints() : structure.getConstraints()) {
                if (!(rule instanceof TypeLinks links) || links.position() == TypeLinks.Position.REFERENCE) {
                    continue;
                }
                for (Type linked : lexicalTypes(links)) {
                    value = align(linked, value, depth + 1, wrapped);
                }
            }
        }
        Type element = type instanceof ArrayType array ? array.getElementType() : null;
        if (element != null && Boolean.TRUE.equals(type.getAttribute("xsd:list")) && value instanceof String text) {
            value = text.isBlank() ? List.of() : List.of(text.trim().split("\\s+"));
        } else if (element != null && wrapped) {
            // Root arrays and arrays nested directly in arrays use repeated item children.
            if (value instanceof Map<?, ?> wrapper && wrapper.size() == 1 && wrapper.containsKey("item")) {
                value = wrapper.get("item");
            } else if ("".equals(value)) {
                value = List.of();
            }
        }
        if (element != null && !(value instanceof List)) {
            value = Collections.singletonList(value);
        }
        if (value instanceof List<?> values && element != null) {
            List<Object> aligned = new ArrayList<>(values.size());
            for (Object item : values) {
                aligned.add(align(element, item, depth + 1, true));
            }
            return aligned;
        }
        if (value instanceof String text && structure != null && structure.getProperty("#text") != null && !text.isEmpty()) {
            // With no attributes or children, the same text looks like a plain scalar.
            value = Map.of("#text", text);
        }
        if ("".equals(value) && (structure != null && !type.isInferred() || type instanceof MapType)) {
            return Map.of();
        }
        if (value instanceof Map<?, ?> data && type instanceof MapType map) {
            Map<String, Object> copy = new LinkedHashMap<>();
            for (Object key : data.keySet()) {
                copy.put(String.valueOf(key), align(map.getValueType(), lexical(data, key), depth + 1, false));
            }
            return copy;
        }
        if (value instanceof Map<?, ?> data && structure != null) {
            Map<String, Object> copy = new LinkedHashMap<>();
            data.forEach((key, item) -> copy.put(String.valueOf(key), item));
            structure.getProperties().forEach(property -> {
                if (copy.containsKey(property.getName())) {
                    copy.put(property.getName(), align(property.getType(), lexical(data, property.getName()), depth + 1, false));
                }
            });
            return copy;
        }
        if (value instanceof String text && type instanceof BasicType basic && List.of(BasicType.INTEGER, BasicType.NUMBER, BasicType.FLOAT, BasicType.DECIMAL, BasicType.BOOLEAN).contains(basic.getPrimitive())) {
            return scalar(text);
        }
        return value;
    }

    private List<Type> lexicalTypes(TypeLinks links) {
        List<Type> types = new ArrayList<>();
        links.linkedTypes((step, linked) -> types.add(linked));
        if (links.position() == TypeLinks.Position.CURRENT) {
            return types;
        }
        // A nullable declaration has a unique non-null lexical shape.
        if (types.size() == 2) {
            types.removeIf(t -> t instanceof BasicType basic && basic.getPrimitive() == BasicType.NULL);
            if (types.size() == 1) {
                return types;
            }
        }
        return List.of();
    }

    private Object lexical(Map<?, ?> fields, Object key) {
        return "#text".equals(key) && fields instanceof ElementFields xml ? xml.text : fields.get(key);
    }

    /** Keep the original spelling until a declaration selects the type of #text. */
    private static final class ElementFields extends LinkedHashMap<String, Object> {
        private String text;

        void setText(String content) {
            this.text = content;
            put("#text", scalar(content));
        }
    }

    @SuppressWarnings("unchecked")
    private Object element(Element element) {
        if (!element.hasChildNodes() && element.getAttributes().getLength() == 2 && "true".equals(element.getAttribute("xsi:nil")) && XMLConstants.W3C_XML_SCHEMA_INSTANCE_NS_URI.equals(element.getAttribute("xmlns:xsi"))) {
            return null;
        }
        ElementFields value = new ElementFields();
        for (int i = 0; i < element.getAttributes().getLength(); i++) {
            Node attribute = element.getAttributes().item(i);
            value.put("@" + attribute.getNodeName(), attribute.getNodeValue());
        }
        Map<String, Object> children = new LinkedHashMap<>();
        StringBuilder text = new StringBuilder();
        NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node child = nodes.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE) {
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
        value.putAll(children);
        String content = text.toString().trim();
        if (value.isEmpty()) {
            return content;
        }
        if (!content.isEmpty()) {
            value.setText(content);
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
