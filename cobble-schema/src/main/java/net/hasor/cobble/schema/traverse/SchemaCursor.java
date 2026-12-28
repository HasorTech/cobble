/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.search.PathSegment;
import net.hasor.cobble.schema.struct.search.SchemaPath;
import net.hasor.cobble.schema.struct.types.*;
import static net.hasor.cobble.schema.struct.search.PathKind.*;

/** Follows model links for a data position. Values and processor decisions never select declarations. */
final class SchemaCursor {
    private final List<Declaration> bindings = new ArrayList<>();
    private       Property          property;
    private       Structure         owner;

    SchemaCursor(Type root) {
        bind(new Declaration(root, null), 0);
    }

    private SchemaCursor() {
    }

    boolean defined() {
        return !bindings.isEmpty();
    }

    Property property() {
        return property;
    }

    Structure owner() {
        return owner;
    }

    Type type() {
        return defined() ? bindings.get(0).type() : null;
    }

    SchemaPath location() {
        return defined() ? bindings.get(0).location() : null;
    }

    List<Constraint> constraints() {
        return defined() ? bindings.get(0).constraints() : List.of();
    }

    List<Declaration> declarations() {
        return Collections.unmodifiableList(bindings);
    }

    Structure structure() {
        for (Declaration at : bindings) {
            if (at.structure() != null) {
                return at.structure();
            }
        }
        return null;
    }

    ArrayType array() {
        for (Declaration at : bindings) {
            if (at.type() instanceof ArrayType array) {
                return array;
            }
        }
        return null;
    }

    private void bind(Declaration current, int depth) {
        Type type = current.type();
        SchemaPath path = current.location();
        if (depth >= 512) {
            throw new IllegalArgumentException("Excessive nesting at " + path);
        }
        Declaration ancestor = current.parent();
        for (int i = 0; i < depth; i++) {
            if (ancestor.type() == type) {
                // A candidate can link back to its owner at the same data position.
                // The processor checks progress only when that branch actually applies.
                if (current.origin() instanceof BranchConstraint) {
                    return;
                }
                throw new IllegalArgumentException("Non-progressing reference at " + path);
            }
            ancestor = ancestor.parent();
        }
        if (type instanceof ReferenceType ref) {
            Type target;
            try {
                target = ref.resolve(current.scope());
            } catch (IllegalArgumentException unresolved) {
                // Keep the edge visible. An inactive candidate may reference an unregistered resource.
                bindings.add(current);
                return;
            }
            bind(new Declaration(target, path, current, current.property(), null), depth + 1);
            return;
        }
        bindings.add(current);
        if (type instanceof IntersectionType intersection) {
            components(current, intersection.getComponents(), depth);
        } else if (type instanceof UnionType union) {
            components(current, union.getAlternatives(), depth);
        } else if (type instanceof EnumType enumeration) {
            bind(new Declaration(enumeration.getUnderlyingType(), path.append(new PathSegment(UNDERLYING, null, -1)), current, null, null), depth + 1);
        }
        for (int i = 0; i < current.constraints().size(); i++) {
            if (current.constraints().get(i) instanceof BranchConstraint branch) {
                branch.candidates(target(current, i, depth + 1));
            }
        }
    }

    private void components(Declaration parent, List<Type> types, int depth) {
        for (int i = 0; i < types.size(); i++) {
            SchemaPath path = parent.location().append(new PathSegment(BRANCH, null, i));
            bind(new Declaration(types.get(i), path, parent, null, null), depth + 1);
        }
    }

    private BiConsumer<PathSegment, Type> target(Declaration parent, int index, int depth) {
        return (step, type) -> {
            SchemaPath path = parent.location().append(new PathSegment(CONSTRAINT, null, index));
            bind(new Declaration(type, step == null ? path : path.append(step), parent, null, parent.constraints().get(index)), depth);
        };
    }

    SchemaCursor child(Object key) {
        SchemaCursor child = new SchemaCursor();
        if (key instanceof String name) {
            child.owner = structure();
            for (Declaration parent : bindings) {
                Structure structure = parent.structure();
                Property field = structure == null ? null : structure.getProperty(name);
                if (field != null) {
                    if (child.property == null) {
                        child.owner = structure;
                        child.property = field;
                    }
                    SchemaPath path = parent.location().append(new PathSegment(PROPERTY, name, -1));
                    child.bind(new Declaration(field.getType(), path, parent, field, null), 0);
                }
            }
        }
        for (Declaration parent : bindings) {
            int before = child.bindings.size();
            child.map(parent, key, false);
            if (child.bindings.size() != before || key instanceof String name && parent.structure() != null && parent.structure().getProperty(name) != null) {
                continue;
            }
            if (key instanceof Integer && parent.type() instanceof ArrayType array && array.hasElementType()) {
                SchemaPath path = parent.location().append(new PathSegment(ELEMENT, null, -1));
                child.bind(new Declaration(array.getElementType(), path, parent, null, null), 0);
            } else if (key instanceof String && parent.type() instanceof MapType map) {
                SchemaPath path = parent.location().append(new PathSegment(MAP_VALUE, null, -1));
                child.bind(new Declaration(map.getValueType(), path, parent, null, null), 0);
            } else {
                child.map(parent, key, true);
            }
        }
        return child;
    }

    private void map(Declaration parent, Object key, boolean fallback) {
        for (int i = 0; i < parent.constraints().size(); i++) {
            if (parent.constraints().get(i) instanceof ChildMapping mapping && mapping.fallback() == fallback) {
                mapping.match(key, target(parent, i, 0));
            }
        }
    }
}
