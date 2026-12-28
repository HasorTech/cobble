/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.xsd;
import net.hasor.cobble.schema.provider.SchemaAttribute;

public class XsdAttribute<T> extends SchemaAttribute<T> {
    public static final XsdAttribute<String>  ELEMENT        = new XsdAttribute<>("element", String.class);
    public static final XsdAttribute<String>  NAMESPACE      = new XsdAttribute<>("targetNamespace", String.class);
    public static final XsdAttribute<String>  ELEMENT_FORM   = new XsdAttribute<>("elementFormDefault", String.class);
    public static final XsdAttribute<String>  ATTRIBUTE_FORM = new XsdAttribute<>("attributeFormDefault", String.class);
    public static final XsdAttribute<String>  TYPE           = new XsdAttribute<>("type", String.class);
    public static final XsdAttribute<String>  FORM           = new XsdAttribute<>("form", String.class);
    public static final XsdAttribute<String>  GROUP          = new XsdAttribute<>("group", String.class);
    public static final XsdAttribute<Boolean> NILLABLE       = new XsdAttribute<>("nillable", Boolean.class);
    public static final XsdAttribute<Boolean> ATTRIBUTE      = new XsdAttribute<>("attribute", Boolean.class);
    public static final XsdAttribute<Boolean> LIST           = new XsdAttribute<>("list", Boolean.class);

    public XsdAttribute(String name, Class<T> type) {
        super("xsd", name, type);
    }
}
