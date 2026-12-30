/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.xsd;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.util.*;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import net.hasor.cobble.schema.provider.SchemaAttribute;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.*;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/** One export per instance. References are resolved by model identity, never by parsing a source pointer. */
class XsdWriter {
    private static final String              XS          = XMLConstants.W3C_XML_SCHEMA_NS_URI;
    private static final Map<String, String> FACETS      = Map.ofEntries(Map.entry("minimum", "minInclusive"), Map.entry("maximum", "maxInclusive"), Map.entry("exclusiveMinimum", "minExclusive"), Map.entry("exclusiveMaximum", "maxExclusive"), Map.entry("minLength", "minLength"), Map.entry("maxLength", "maxLength"), Map.entry("pattern", "pattern"), Map.entry("totalDigits", "totalDigits"), Map.entry("fractionDigits", "fractionDigits"));
    private final        Map<Object, String> names       = new IdentityHashMap<>();
    private final        Map<String, Type>   definitions = new LinkedHashMap<>();
    private final        Deque<String>       pending     = new ArrayDeque<>();
    private final        XsdMetadata         metadata    = new XsdMetadata();
    private              Document            document;
    private              Element             schema;
    private              String              prefix      = "";

    String write(Schema model, String selector) {
        try {
            document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            schema = element("schema", null);
            document.appendChild(schema);
            schema.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:xs", XS);
            if (XsdAttribute.NAMESPACE.get(model) != null) {
                schema.setAttribute("targetNamespace", XsdAttribute.NAMESPACE.get(model));
                schema.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:tns", XsdAttribute.NAMESPACE.get(model));
                prefix = "tns:";
            }
            attribute(schema, "elementFormDefault", XsdAttribute.ELEMENT_FORM.get(model));
            attribute(schema, "attributeFormDefault", XsdAttribute.ATTRIBUTE_FORM.get(model));
            metadata.write(schema, "document", model);
            emit(model, selector);
            var transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            var text = new StringWriter();
            transformer.transform(new DOMSource(document), new StreamResult(text));
            return text.toString();
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot write XSD", e);
        }
    }

    private void emit(Schema model, String selector) {
        if (!model.getFunctions().isEmpty()) {
            throw unsupported("#", "function " + model.getFunctions().get(0).getName());
        }
        Type root = model.getRootType();
        if (root == null && selector != null) {
            root = model.findType(selector);
            if (root == null && model.findStructure(selector) != null) {
                root = new StructureType(model.findStructure(selector));
            }
        }
        if (root == null) {
            throw unsupported("#", "a catalog without a selected root");
        }
        String name = selector != null ? selector : XsdAttribute.ELEMENT.get(model);
        if (name == null && root instanceof StructureType object) {
            name = object.getStructure().getName();
        }
        if (name == null) {
            name = "root";
        }
        model.getTypes().forEach(this::register);
        for (Structure structure : model.getStructures()) {
            register(structure.getName(), new StructureType(structure));
        }
        Element node = element("element", name);
        describe(node, root, List.of(), "#", true);
        while (!pending.isEmpty()) {
            String key = pending.remove();
            Type type = definitions.get(key);
            String path = "#/" + key;
            Element definition = element(simple(type) ? "simpleType" : "complexType", key);
            metadata.write(definition, "type", type);
            if (type instanceof ArrayType array && !simple(type)) {
                metadata.writeValues(definition, "wrapper", Map.of("collection", array.getCollectionType()));
            }
            Map<String, Object> rules = rules(type, List.of(), definition, path);
            if (simple(type)) {
                simpleContent(definition, type, rules, path);
            } else {
                complexContent(definition, type, path);
            }
            schema.appendChild(definition);
        }
        schema.appendChild(node);
    }

    private Object identity(Type type) {
        return type instanceof StructureType object ? object.getStructure() : type;
    }

    private void register(String name, Type type) {
        Object id = identity(type);
        if (names.containsKey(id)) {
            return;
        }
        if (definitions.putIfAbsent(name, type) != null) {
            throw unsupported("#/" + name, "conflicting definitions");
        }
        names.put(id, name);
        pending.add(name);
    }

    private Element element(String kind, String name) {
        Element e = document.createElementNS(XS, "xs:" + kind);
        if (name != null) {
            if (!name.matches("[\\p{L}_][\\p{L}\\p{N}._-]*")) {
                throw unsupported(name, "invalid XML name");
            }
            e.setAttribute("name", name);
        }
        return e;
    }

    private Element child(Element parent, String kind) {
        Element node = element(kind, null);
        parent.appendChild(node);
        return node;
    }

    private void attribute(Element node, String key, Object value) {
        if (value != null) {
            node.setAttribute(key, value instanceof BigDecimal number ? number.toPlainString() : value.toString());
        }
    }

    private boolean isNull(Type type) {
        return type instanceof BasicType basic && basic.getPrimitive() == BasicType.NULL;
    }

    private List<Type> components(Constrained owner, Set<String> keywords) {
        for (Constraint rule : owner.getConstraints()) {
            if (rule instanceof TypeLinks links && keywords.contains(rule.getKind())) {
                List<Type> types = new ArrayList<>();
                links.linkedTypes((path, type) -> types.add(type));
                return types;
            }
        }
        return List.of();
    }

    private List<Type> alternatives(Type type) {
        return type instanceof AnyType ? components(type, Set.of("anyOf", "oneOf")) : List.of();
    }

    private boolean simple(Type type) {
        if (type instanceof AnyType) {
            List<Type> options = alternatives(type);
            return !options.isEmpty() && options.stream().allMatch(this::simple);
        }
        return type instanceof BasicType || type instanceof EnumType || type instanceof ArrayType && Boolean.TRUE.equals(XsdAttribute.LIST.get(type));
    }

    private void describe(Element node, Type type, List<Constraint> constraints, String path, boolean global) {
        if (SchemaAttribute.SOURCE_ONLY.contains(type)) {
            throw unsupported(path, SchemaAttribute.SOURCE_ONLY.get(type));
        }
        if (type instanceof StructureType object && !names.containsKey(identity(type))) {
            String preferred = object.getStructure().getName();
            if (preferred == null || definitions.containsKey(preferred)) {
                int n = definitions.size();
                do {
                    preferred = "Anonymous" + n++;
                } while (definitions.containsKey(preferred));
            }
            // An inline use may have its own attributes. Only the structure is shared.
            register(preferred, new StructureType(object.getStructure()));
        }
        String registered = names.get(identity(type));
        if (registered != null && definitions.get(registered) != type && !type.getConstraints().isEmpty()) {
            List<Constraint> combined = new ArrayList<>(constraints);
            combined.addAll(type.getConstraints());
            constraints = combined;
        }
        if ((registered == null || definitions.get(registered) != type) && !(type instanceof ArrayType && !simple(type) && !global)) {
            metadata.write(node, "type", type);
        }
        List<Type> options = alternatives(type);
        if (options.stream().anyMatch(this::isNull)) {
            List<Type> values = options.stream().filter(t -> !isNull(t)).toList();
            if (values.size() != 1 || !"element".equals(node.getLocalName())) {
                throw unsupported(path, "nullable alternatives");
            }
            node.setAttribute("nillable", "true");
            type = values.get(0);
        }
        if (type instanceof ArrayType array && !simple(array) && (!global || registered == null)) {
            Map<String, Object> bounds = rules(type, constraints, node, path);
            Element item = node;
            if (global) {
                metadata.writeValues(node, "wrapper", Map.of("collection", array.getCollectionType()));
                item = element("element", "item");
                child(child(node, "complexType"), "sequence").appendChild(item);
                item.setAttribute("minOccurs", "0");
            } else {
                metadata.write(node, "array", array);
                if ("1".equals(String.valueOf(bounds.get("maxItems"))) || !"ARRAY".equals(array.getCollectionType())) {
                    metadata.writeValues(node, "repeated", Map.of("collection", array.getCollectionType()));
                }
            }
            attribute(item, "minOccurs", bounds.get("minItems"));
            attribute(item, "maxOccurs", bounds.getOrDefault("maxItems", "unbounded"));
            if (array.getElementType() instanceof ArrayType) {
                throw unsupported(path, "nested arrays without an element wrapper");
            }
            describe(item, array.getElementType(), List.of(), path + "[]", false);
            return;
        }
        String name = names.get(identity(type));
        if (name != null) {
            Map<String, Object> local = collect(type, constraints, node, path);
            if (!local.isEmpty()) {
                if (!simple(type)) {
                    throw unsupported(path, "facets on a complex type");
                }
                restriction(child(node, "simpleType"), prefix + name, local);
            } else {
                node.setAttribute("type", prefix + name);
            }
            return;
        }
        Map<String, Object> values = rules(type, constraints, node, path);
        if (type instanceof BasicType basic && values.isEmpty() && !names.containsKey(basic.getBaseType())) {
            node.setAttribute("type", scalar(basic, path));
        } else if (simple(type)) {
            simpleContent(child(node, "simpleType"), type, values, path);
        } else if (type instanceof AnyType && options.isEmpty() && components(type, Set.of("allOf")).isEmpty()) {
            node.setAttribute("type", "xs:anyType");
        } else {
            complexContent(child(node, "complexType"), type, path);
        }
    }

    private void complexContent(Element host, Type type, String path) {
        List<Type> options = alternatives(type);
        if (type instanceof StructureType object) {
            List<Type> bases = components(object.getStructure(), Set.of("allOf"));
            if (!bases.isEmpty()) {
                if (bases.size() != 1 || !(bases.get(0) instanceof StructureType)) {
                    throw unsupported(path, "extension requires one complex base");
                }
                host = extension(host, bases.get(0), path);
            }
            members(host, object.getStructure(), path);
        } else if (!options.isEmpty()) {
            Element choice = child(host, "choice");
            for (Type branch : options) {
                if (!(branch instanceof StructureType object) || object.getStructure().getProperties().size() != 1) {
                    throw unsupported(path, "union without distinct element alternatives");
                }
                Property property = object.getStructure().getProperties().get(0);
                choice.appendChild(property(property, path, true));
            }
        } else if (type instanceof ArrayType array) {
            Element item = element("element", "item");
            child(host, "sequence").appendChild(item);
            item.setAttribute("minOccurs", "0");
            describe(item, array, List.of(), path, false);
        } else if (type instanceof AnyType) {
            List<Type> parts = components(type, Set.of("allOf"));
            if (!parts.isEmpty()) {
                if (parts.size() != 2 || !(parts.get(0) instanceof StructureType) || !(parts.get(1) instanceof StructureType extra)) {
                    throw unsupported(path, "allOf requires a base and an object extension");
                }
                members(extension(host, parts.get(0), path), extra.getStructure(), path);
            }
        } else {
            throw unsupported(path, type.getClass().getSimpleName());
        }
    }

    private Element extension(Element host, Type base, String path) {
        String name = names.get(identity(base));
        if (name == null) {
            throw unsupported(path, "unnamed extension base");
        }
        Element extension = child(child(host, "complexContent"), "extension");
        extension.setAttribute("base", prefix + name);
        return extension;
    }

    private void members(Element host, Structure structure, String path) {
        if (SchemaAttribute.SOURCE_ONLY.contains(structure)) {
            throw unsupported(path, SchemaAttribute.SOURCE_ONLY.get(structure));
        }
        if (!structure.getFunctions().isEmpty()) {
            throw unsupported(path, "method " + structure.getFunctions().get(0).getName());
        }
        metadata.write(host, "structure", structure);
        Element group = element(Objects.requireNonNullElse(XsdAttribute.GROUP.get(structure), "sequence"), null);
        Map<String, Element> choices = new HashMap<>();
        for (Constraint rule : structure.getConstraints()) {
            if ("exactlyOneGroup".equals(rule.getKind()) || "atMostOneGroup".equals(rule.getKind())) {
                Element choice = element("choice", null);
                if ("atMostOneGroup".equals(rule.getKind())) {
                    choice.setAttribute("minOccurs", "0");
                }
                for (Object fields : (List<?>) rule.getValue()) {
                    List<?> names = (List<?>) fields;
                    Element branch = names.size() == 1 ? choice : child(choice, "sequence");
                    for (Object key : names) {
                        Property field = structure.getProperty((String) key);
                        if (field == null || isAttribute(field) || choices.putIfAbsent(field.getName(), choice) != null) {
                            throw unsupported(path, "invalid choice member " + key);
                        }
                        branch.appendChild(property(field, path, true));
                    }
                }
            }
        }
        for (Property field : structure.getProperties()) {
            Element choice = choices.get(field.getName());
            if (choice != null) {
                if (choice.getParentNode() == null) {
                    group.appendChild(choice);
                }
            } else if (!isAttribute(field)) {
                group.appendChild(property(field, path, field.isRequired()));
            }
        }
        if (group.hasChildNodes()) {
            host.appendChild(group);
        }
        for (Property field : structure.getProperties()) {
            if (isAttribute(field)) {
                host.appendChild(property(field, path, field.isRequired()));
            }
        }
    }

    private boolean isAttribute(Property field) {
        return Boolean.TRUE.equals(XsdAttribute.ATTRIBUTE.get(field)) || field.getName().startsWith("@");
    }

    private Element property(Property field, String parent, boolean required) {
        boolean attribute = isAttribute(field);
        String key = field.getName();
        String path = parent + "/" + key;
        Element node = element(attribute ? "attribute" : "element", key.startsWith("@") ? key.substring(1) : key);
        if (attribute && required) {
            node.setAttribute("use", "required");
        } else if (!attribute && !required) {
            node.setAttribute("minOccurs", "0");
        }
        metadata.write(node, "property", field);
        attribute(node, "form", XsdAttribute.FORM.get(field));
        attribute(node, "nillable", XsdAttribute.NILLABLE.get(field));
        if (field.hasDefaultValue()) {
            attribute(node, "default", field.getDefaultValue());
        }
        describe(node, field.getType(), field.getConstraints(), path, false);
        return node;
    }

    private Map<String, Object> rules(Type type, List<Constraint> more, Element node, String path) {
        if (SchemaAttribute.SOURCE_ONLY.contains(type)) {
            throw unsupported(path, SchemaAttribute.SOURCE_ONLY.get(type));
        }
        List<Constraint> rules = new ArrayList<>(type.getConstraints());
        if (type instanceof StructureType object) {
            rules.addAll(object.getStructure().getConstraints());
        }
        if (type instanceof EnumType enumeration) {
            rules.addAll(enumeration.getUnderlyingType().getConstraints());
        }
        rules.addAll(more);
        return collect(type, rules, node, path);
    }

    private Map<String, Object> collect(Type type, List<Constraint> constraints, Element node, String path) {
        var result = new LinkedHashMap<String, Object>();
        Set<String> lost = new LinkedHashSet<>();
        for (Constraint rule : constraints) {
            String key = rule.getKind();
            if (rule instanceof TypeLinks && Set.of("allOf", "anyOf", "oneOf").contains(key)) {
                continue;
            }
            if ("never".equals(key) || "unresolvedReference".equals(key)) {
                throw unsupported(path, key);
            }
            if ("const".equals(key) && Set.of("element", "attribute").contains(node.getLocalName())) {
                if (rule.getValue() == null) {
                    throw unsupported(path, "null constant");
                }
                attribute(node, "fixed", rule.getValue());
            } else if ("digits".equals(key) && rule.getValue() instanceof Map<?, ?> limits && limits.get("integer") instanceof Number integer && limits.get("fraction") instanceof Number fraction) {
                // These facets retain the representable part of the Bean declaration.
                if (type instanceof BasicType basic && Set.of("xs:decimal", "xs:integer").contains(scalar(basic, path))) {
                    long decimals = basic.getPrimitive() == BasicType.INTEGER ? 0 : fraction.longValue();
                    long total = integer.longValue() + decimals;
                    if (total > 0) {
                        result.put("totalDigits", total);
                        result.put("fractionDigits", decimals);
                    }
                }
                lost.add("digits (independent integer limit and decimal scale)");
            } else if (FACETS.containsKey(key) || Set.of("enum", "minItems", "maxItems").contains(key)) {
                result.put(key, rule.getValue());
            } else if (!"exactlyOneGroup".equals(key) && !"atMostOneGroup".equals(key)) {
                lost.add(key);
            }
        }
        if (!lost.isEmpty()) {
            String message = "Not expressed in XSD: " + String.join(", ", lost) + " at " + path;
            metadata.warning(node, message);
        }
        return result;
    }

    private void simpleContent(Element host, Type type, Map<String, Object> facets, String path) {
        if (type instanceof EnumType enumeration) {
            facets.put("enum", enumeration.getElements().stream().map(EnumElement::getValue).toList());
            type = enumeration.getUnderlyingType();
        }
        List<Type> options = alternatives(type);
        if (type instanceof BasicType basic) {
            String base = names.get(basic.getBaseType());
            restriction(host, base == null ? scalar(basic, path) : prefix + base, facets);
        } else if (type instanceof AnyType && facets.get("enum") instanceof List<?> values) {
            restriction(host, values.stream().allMatch(Number.class::isInstance) ? "xs:decimal" : "xs:string", facets);
        } else if (!options.isEmpty()) {
            var members = new StringJoiner(" ");
            for (Type branch : options) {
                if (!(branch instanceof BasicType basic) || !branch.getConstraints().isEmpty()) {
                    throw unsupported(path, "non-scalar union member");
                }
                members.add(scalar(basic, path));
            }
            child(host, "union").setAttribute("memberTypes", members.toString());
        } else if (type instanceof ArrayType array && array.getElementType() instanceof BasicType basic) {
            child(host, "list").setAttribute("itemType", scalar(basic, path));
        } else {
            throw unsupported(path, "unsupported simple type");
        }
    }

    private void restriction(Element host, String base, Map<String, Object> facets) {
        Element restriction = child(host, "restriction");
        restriction.setAttribute("base", base);
        facets.forEach((key, value) -> {
            if ("enum".equals(key) && value instanceof List<?> options) {
                for (Object option : options) {
                    attribute(child(restriction, "enumeration"), "value", option);
                }
            } else if (FACETS.containsKey(key)) {
                if ("pattern".equals(key) && value instanceof String pattern) {
                    String end = ")(?![\\s\\S])";
                    if (pattern.startsWith("^(?:") && pattern.endsWith(end)) {
                        value = pattern.substring(4, pattern.length() - end.length());
                    } else if (pattern.startsWith("(?:(?:") && pattern.endsWith("))")) {
                        value = pattern.substring(6, pattern.length() - 2).replace(")|(?:", "|");
                    }
                }
                attribute(child(restriction, FACETS.get(key)), "value", value);
            }
        });
    }

    private String scalar(BasicType basic, String path) {
        for (BasicType current = basic; current != null; current = current.getBaseType()) {
            String original = XsdAttribute.TYPE.get(current);
            if (original != null) {
                return "xs:" + original;
            }
        }
        return switch (basic.getPrimitive().getName()) {
            case "BOOLEAN" -> "xs:boolean";
            case "INTEGER" -> "xs:integer";
            case "DECIMAL", "NUMBER" -> "xs:decimal";
            case "FLOAT" -> "xs:double";
            case "STRING", "CHAR" -> "xs:string";
            case "DATE" -> "xs:date";
            case "DATETIME" -> "xs:dateTime";
            case "TIME" -> "xs:time";
            case "DURATION" -> "xs:duration";
            case "BINARY" -> "xs:base64Binary";
            default -> throw unsupported(path, basic.getName());
        };
    }

    private IllegalArgumentException unsupported(String path, String feature) {
        return new IllegalArgumentException("Cannot express " + feature + " in XSD at " + path);
    }
}
