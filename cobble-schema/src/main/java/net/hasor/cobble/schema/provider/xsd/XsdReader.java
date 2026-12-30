/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.xsd;
import java.math.BigDecimal;
import java.util.*;
import javax.xml.XMLConstants;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.*;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/** One XML type environment. Resolve names in two passes so recursive elements share their declarations. */
class XsdReader {
    private final XsdMetadata          metadata    = new XsdMetadata();
    private final Element              document;
    private final Map<String, Element> elements    = new LinkedHashMap<>();
    private final Map<String, Element> definitions = new LinkedHashMap<>();
    private final Map<Element, Type>   resolved    = new IdentityHashMap<>();
    private final Set<Element>         resolving   = Collections.newSetFromMap(new IdentityHashMap<>());

    XsdReader(Element document) {
        this.document = document;
        for (Element child : children(document)) {
            String name = child.getAttribute("name");
            switch (child.getLocalName()) {
                case "element" -> elements.put(name, child);
                case "complexType", "simpleType" -> definitions.put(name, child);
                case "annotation" -> {
                }
                default -> throw unsupported(child);
            }
        }
    }

    Schema read(String name) {
        if (name == null) {
            if (elements.size() != 1) {
                throw new IllegalArgumentException("Select one global element from " + elements.keySet());
            }
            name = elements.keySet().iterator().next();
        }
        if (!elements.containsKey(name)) {
            throw new IllegalArgumentException("Unknown global element " + name);
        }
        Schema schema = new Schema(name);
        metadata.read(document, "document").forEach(schema::setAttribute);
        XsdAttribute.ELEMENT.set(schema, name);
        copy(document, "targetNamespace", schema, XsdAttribute.NAMESPACE);
        copy(document, "elementFormDefault", schema, XsdAttribute.ELEMENT_FORM);
        copy(document, "attributeFormDefault", schema, XsdAttribute.ATTRIBUTE_FORM);
        definitions.forEach((key, value) -> register(schema, key, declaration(value)));
        elements.forEach((key, value) -> {
            Type type = declaration(value);
            Type existing = schema.findType(key);
            if (existing == null || existing == type) {
                register(schema, key, type);
            } else if (!sameStructure(type, existing)) {
                throw new IllegalArgumentException("Conflicting global element and type " + key);
            }
        });
        schema.setRootType(declaration(elements.get(name)));
        return schema.freeze();
    }

    private boolean sameStructure(Type left, Type right) {
        return left instanceof StructureType a && right instanceof StructureType b && a.getStructure() == b.getStructure();
    }

    private void register(Schema schema, String name, Type type) {
        schema.addType(name, type);
        if (type instanceof StructureType object && name.equals(object.getStructure().getName())) {
            schema.addStructure(object.getStructure());
        }
    }

    private void copy(Element from, String field, AttributeBag to, XsdAttribute<String> key) {
        if (from.hasAttribute(field)) {
            key.set(to, from.getAttribute(field));
        }
    }

    private Type alternatives(List<Type> members) {
        Type model = new AnyType();
        model.addConstraint(new XsdComposition("anyOf", members));
        return model;
    }

    private Type declaration(Element node) {
        Type known = resolved.get(node);
        if (known != null) {
            return known;
        }
        if (!resolving.add(node)) {
            throw new IllegalArgumentException("Circular XSD alias " + node.getAttribute("name"));
        }
        String name = node.getAttribute("name");
        Type result = switch (node.getLocalName()) {
            case "complexType" -> complex(node, node, name);
            case "simpleType" -> simple(node);
            default -> declaredType(node, name);
        };
        if (metadata.read(node, "wrapper").get("collection") instanceof String collection && result instanceof StructureType object && object.getStructure().getProperties().size() == 1 && object.getStructure().getProperty("item") != null) {
            Type item = object.getStructure().getProperty("item").getType();
            ArrayType array = new ArrayType(collection, item instanceof ArrayType list ? list.getElementType() : item);
            if (item instanceof ArrayType list) {
                list.getConstraints().forEach(array::addConstraint);
            } else {
                array.addConstraint(new Constraint("maxItems", 1));
            }
            result = array;
        }
        result = restoreType(node, result);
        resolved.put(node, result);
        resolving.remove(node);
        return result;
    }

    private Type restoreType(Element node, Type type) {
        var attributes = metadata.read(node, "type");
        if (!attributes.isEmpty()) {
            if (type instanceof StructureType object && node.hasAttribute("type")) {
                type = new StructureType(object.getStructure());
            }
            attributes.forEach(type::setAttribute);
        }
        return type;
    }

    private Type declaredType(Element node, String name) {
        if (node.hasAttribute("ref")) {
            String key = local(node.getAttribute("ref"));
            if (!elements.containsKey(key)) {
                throw new IllegalArgumentException("Unknown element " + key);
            }
            return declaration(elements.get(key));
        }
        if (node.hasAttribute("type")) {
            return resolve(node, node.getAttribute("type"));
        }
        for (Element child : children(node)) {
            if ("complexType".equals(child.getLocalName())) {
                return complex(node, child, name);
            }
            if ("simpleType".equals(child.getLocalName())) {
                return simple(child);
            }
        }
        return "attribute".equals(node.getLocalName()) ? BasicType.STRING : new AnyType();
    }

    private Type resolve(Element owner, String qname) {
        String name = local(qname);
        int colon = qname.indexOf(':');
        String namespace = owner.lookupNamespaceURI(colon < 0 ? null : qname.substring(0, colon));
        if (colon >= 0 && namespace == null) {
            throw new IllegalArgumentException("Unknown namespace for " + qname);
        }
        if (!XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(namespace) && definitions.containsKey(name) && (namespace == null || namespace.equals(document.getAttribute("targetNamespace")))) {
            return declaration(definitions.get(name));
        }
        if (namespace != null && !XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(namespace)) {
            throw new IllegalArgumentException("Unresolved XSD type " + qname);
        }
        if ("anyType".equals(name)) {
            return new AnyType();
        }
        BasicType primitive = switch (name) {
            case "string", "normalizedString", "token", "anyURI", "QName", "NCName", "ID", "IDREF", "language" -> BasicType.STRING;
            case "boolean" -> BasicType.BOOLEAN;
            case "decimal" -> BasicType.DECIMAL;
            case "double", "float" -> BasicType.FLOAT;
            case "integer", "long", "int", "short", "byte", "nonNegativeInteger", "positiveInteger", "nonPositiveInteger", "negativeInteger", "unsignedLong", "unsignedInt", "unsignedShort", "unsignedByte" -> BasicType.INTEGER;
            case "date" -> BasicType.DATE;
            case "dateTime" -> BasicType.DATETIME;
            case "time" -> BasicType.TIME;
            case "duration" -> BasicType.DURATION;
            case "base64Binary", "hexBinary" -> BasicType.BINARY;
            default -> throw new IllegalArgumentException("Unresolved XSD type " + qname);
        };
        BasicType scalar = new BasicType(primitive.getName(), primitive);
        XsdAttribute.TYPE.set(scalar, name);
        switch (name) {
            case "positiveInteger" -> scalar.addConstraint(new Constraint("exclusiveMinimum", BigDecimal.ZERO));
            case "nonNegativeInteger", "unsignedLong", "unsignedInt", "unsignedShort", "unsignedByte" -> scalar.addConstraint(new Constraint("minimum", BigDecimal.ZERO));
            case "nonPositiveInteger" -> scalar.addConstraint(new Constraint("maximum", BigDecimal.ZERO));
            case "negativeInteger" -> scalar.addConstraint(new Constraint("exclusiveMaximum", BigDecimal.ZERO));
        }
        return scalar;
    }

    private Type complex(Element owner, Element node, String name) {
        Structure structure = new Structure(name);
        metadata.read(node, "structure").forEach(structure::setAttribute);
        Type result = new StructureType(structure);
        resolved.put(owner, result);
        for (Element child : children(node)) {
            switch (child.getLocalName()) {
                case "complexContent" -> {
                    for (Element part : children(child)) {
                        if ("annotation".equals(part.getLocalName())) {
                            continue;
                        }
                        if (!"extension".equals(part.getLocalName())) {
                            throw unsupported(part);
                        }
                        Type base = resolve(part, part.getAttribute("base"));
                        structure.addConstraint(new XsdComposition("allOf", List.of(base)));
                        members(part, structure, false);
                    }
                }
                case "annotation" -> {
                }
                default -> member(child, structure, false);
            }
        }
        return result;
    }

    private void members(Element parent, Structure structure, boolean optional) {
        for (Element child : children(parent)) {
            member(child, structure, optional);
        }
    }

    private void member(Element node, Structure structure, boolean optional) {
        String tag = node.getLocalName();
        switch (tag) {
            case "annotation" -> {
            }
            case "sequence", "all" -> {
                if (bound(node, "maxOccurs") != 1) {
                    throw unsupported(node);
                }
                XsdAttribute.GROUP.set(structure, tag);
                members(node, structure, optional || bound(node, "minOccurs") == 0);
            }
            case "choice" -> {
                if (bound(node, "maxOccurs") != 1) {
                    throw unsupported(node);
                }
                List<List<String>> options = new ArrayList<>();
                for (Element option : children(node)) {
                    if ("annotation".equals(option.getLocalName())) {
                        continue;
                    }
                    int start = structure.getProperties().size();
                    member(option, structure, true);
                    options.add(structure.getProperties().stream().skip(start).map(Property::getName).toList());
                }
                structure.addConstraint(new Constraint(optional || bound(node, "minOccurs") == 0 ? "atMostOneGroup" : "exactlyOneGroup", options));
            }
            case "element", "attribute" -> {
                boolean attribute = "attribute".equals(tag);
                String name = node.hasAttribute("ref") ? local(node.getAttribute("ref")) : node.getAttribute("name");
                if (name.isEmpty() || "prohibited".equals(node.getAttribute("use"))) {
                    throw unsupported(node);
                }
                Type scalar = restoreType(node, declaredType(node, null));
                boolean nullable = Set.of("true", "1").contains(node.getAttribute("nillable"));
                Type type = nullable ? alternatives(List.of(scalar, BasicType.NULL)) : scalar;
                long min = bound(node, "minOccurs");
                long max = bound(node, "maxOccurs");
                Object collection = metadata.read(node, "repeated").get("collection");
                if (max != 1 || collection != null) {
                    type = new ArrayType(collection instanceof String nameOfCollection ? nameOfCollection : "ARRAY", type);
                    metadata.read(node, "array").forEach(type::setAttribute);
                    if (min > 0) {
                        type.addConstraint(new Constraint("minItems", min));
                    }
                    if (max < Long.MAX_VALUE) {
                        type.addConstraint(new Constraint("maxItems", max));
                    }
                }
                Property property = structure.addProperty(attribute ? "@" + name : name, type);
                metadata.read(node, "property").forEach(property::setAttribute);
                property.setRequired(!optional && (attribute ? "required".equals(node.getAttribute("use")) : min > 0));
                copy(node, "form", property, XsdAttribute.FORM);
                if (attribute) {
                    XsdAttribute.ATTRIBUTE.set(property, true);
                }
                if (nullable) {
                    XsdAttribute.NILLABLE.set(property, true);
                }
                if (node.hasAttribute("default")) {
                    property.setDefaultValue(literal(node.getAttribute("default"), scalar));
                }
                if (node.hasAttribute("fixed")) {
                    property.addConstraint(new Constraint("const", literal(node.getAttribute("fixed"), scalar)));
                }
            }
            default -> throw unsupported(node);
        }
    }

    private Type simple(Element simple) {
        for (Element child : children(simple)) {
            switch (child.getLocalName()) {
                case "annotation" -> {
                }
                case "list" -> {
                    Type item = child.hasAttribute("itemType") ? resolve(child, child.getAttribute("itemType")) : simple(child);
                    ArrayType list = new ArrayType("LIST", item);
                    XsdAttribute.LIST.set(list, true);
                    return list;
                }
                case "union" -> {
                    List<Type> types = new ArrayList<>();
                    for (String name : child.getAttribute("memberTypes").trim().split("\\s+")) {
                        if (!name.isBlank()) {
                            types.add(resolve(child, name));
                        }
                    }
                    for (Element local : children(child)) {
                        if ("simpleType".equals(local.getLocalName())) {
                            types.add(simple(local));
                        }
                    }
                    return alternatives(types);
                }
                case "simpleType" -> {
                    return simple(child);
                }
                case "restriction" -> {
                    return restrict(child);
                }
                default -> throw unsupported(child);
            }
        }
        throw unsupported(simple);
    }

    private Type restrict(Element node) {
        Type base = node.hasAttribute("base") ? resolve(node, node.getAttribute("base")) : simple(node);
        if (!(base instanceof BasicType scalar)) {
            throw unsupported(node);
        }
        BasicType type = new BasicType(scalar.getName(), scalar);
        EnumType enumeration = new EnumType(type);
        List<String> patterns = new ArrayList<>();
        for (Element facet : children(node)) {
            String value = facet.getAttribute("value");
            String kind = facet.getLocalName();
            switch (kind) {
                case "annotation", "simpleType" -> {
                }
                case "length" -> {
                    type.addConstraint(new Constraint("minLength", Integer.parseInt(value)));
                    type.addConstraint(new Constraint("maxLength", Integer.parseInt(value)));
                }
                case "minLength", "maxLength", "totalDigits", "fractionDigits" -> type.addConstraint(new Constraint(kind, Integer.parseInt(value)));
                case "minInclusive" -> type.addConstraint(new Constraint("minimum", new BigDecimal(value)));
                case "maxInclusive" -> type.addConstraint(new Constraint("maximum", new BigDecimal(value)));
                case "minExclusive" -> type.addConstraint(new Constraint("exclusiveMinimum", new BigDecimal(value)));
                case "maxExclusive" -> type.addConstraint(new Constraint("exclusiveMaximum", new BigDecimal(value)));
                case "pattern" -> patterns.add(value);
                case "enumeration" -> enumeration.addElement(new EnumElement(value, literal(value, scalar)));
                default -> throw unsupported(facet);
            }
        }
        if (!patterns.isEmpty()) {
            type.addConstraint(new Constraint("pattern", "(?:(?:" + String.join(")|(?:", patterns) + "))"));
        }
        return enumeration.getElements().isEmpty() ? type : enumeration;
    }

    private Object literal(String value, Type type) {
        if (type instanceof BasicType basic) {
            return switch (basic.getPrimitive().getName()) {
                case "BOOLEAN" -> "true".equals(value) || "1".equals(value);
                case "DECIMAL", "NUMBER", "FLOAT", "INTEGER" -> new BigDecimal(value);
                default -> value;
            };
        }
        return value;
    }

    private long bound(Element node, String key) {
        String text = node.getAttribute(key);
        return text.isEmpty() ? 1 : "unbounded".equals(text) ? Long.MAX_VALUE : Long.parseLong(text);
    }

    private String local(String qname) {
        return qname.substring(qname.indexOf(':') + 1);
    }

    private List<Element> children(Element parent) {
        List<Element> result = new ArrayList<>();
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element child && XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(child.getNamespaceURI())) {
                result.add(child);
            }
        }
        return result;
    }

    private IllegalArgumentException unsupported(Element element) {
        return new IllegalArgumentException("Unsupported XSD declaration " + element.getTagName() + " under " + element.getParentNode().getNodeName());
    }
}
