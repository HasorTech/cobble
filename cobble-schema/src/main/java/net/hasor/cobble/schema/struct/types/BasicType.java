/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.types;
import java.util.Objects;
import net.hasor.cobble.schema.struct.Type;

/** Shared built-ins are read-only. Derive a type to attach application metadata. */
public class BasicType extends Type {
    public static final BasicType STRING   = new BasicType("STRING");
    public static final BasicType CHAR     = new BasicType("CHAR");
    public static final BasicType BOOLEAN  = new BasicType("BOOLEAN");
    public static final BasicType NUMBER   = new BasicType("NUMBER");
    public static final BasicType INTEGER  = new BasicType("INTEGER");
    public static final BasicType FLOAT    = new BasicType("FLOAT");
    public static final BasicType DECIMAL  = new BasicType("DECIMAL");
    public static final BasicType DATE     = new BasicType("DATE");
    public static final BasicType TIME     = new BasicType("TIME");
    public static final BasicType DATETIME = new BasicType("DATETIME");
    public static final BasicType DURATION = new BasicType("DURATION");
    public static final BasicType BINARY   = new BasicType("BINARY");
    public static final BasicType NULL     = new BasicType("NULL");
    public static final BasicType VOID     = new BasicType("VOID");

    private final String    name;
    private final BasicType baseType;

    private BasicType(String name) {
        this.name = name;
        this.baseType = null;
        seal();
    }

    public BasicType(String name, BasicType baseType) {
        this.name = Objects.requireNonNull(name, "name");
        this.baseType = Objects.requireNonNull(baseType, "baseType");
    }

    public String getName() {
        return name;
    }

    public BasicType getBaseType() {
        return baseType;
    }

    public BasicType getPrimitive() {
        BasicType type = this;
        while (type.baseType != null) {
            type = type.baseType;
        }
        return type;
    }
}
