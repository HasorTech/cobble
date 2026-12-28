/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.search.SchemaPath;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;

/** A model occurrence. The same type can be reached by several paths at one data position. */
public final class Declaration {
    private final Type             type;
    private final SchemaPath       location;
    private final Declaration      parent;
    private final Property         member;
    private final Constraint       origin;
    private final List<Constraint> constraints;

    public Declaration(Type type, Property member) {
        this(type, new SchemaPath(List.of()), null, member, null);
    }

    Declaration(Type type, SchemaPath location, Declaration parent, Property member, Constraint origin) {
        this.type = Objects.requireNonNull(type);
        this.location = location;
        this.parent = parent;
        this.member = member;
        this.origin = origin;
        // Keep the same constraint offsets as ModelSearch along links sharing this path.
        List<Constraint> rules = new ArrayList<>();
        if (member != null) {
            rules.addAll(member.getConstraints());
        }
        rules.addAll(type.getConstraints());
        if (structure() != null) {
            rules.addAll(structure().getConstraints());
        }
        if (type instanceof BasicType basic) {
            for (BasicType base = basic.getBaseType(); base != null; base = base.getBaseType()) {
                rules.addAll(base.getConstraints());
            }
        }
        this.constraints = List.copyOf(rules);
    }

    public Type type() {
        return type;
    }

    public Property property() {
        return member;
    }

    public SchemaPath location() {
        return location;
    }

    public Structure structure() {
        return type instanceof StructureType object ? object.getStructure() : null;
    }

    public List<Constraint> constraints() {
        return constraints;
    }

    /** The constraint containing this type, or null for a direct model link. */
    public Constraint origin() {
        return origin;
    }

    public Declaration parent() {
        return parent;
    }

    public List<Type> scope() {
        List<Type> scope = new ArrayList<>();
        for (Declaration current = this; current != null; current = current.parent) {
            scope.add(current.type);
        }
        Collections.reverse(scope);
        return List.copyOf(scope);
    }
}
