/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.xsd;
import java.util.List;
import java.util.function.BiConsumer;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.TypeLinks;
import net.hasor.cobble.schema.struct.search.PathKind;
import net.hasor.cobble.schema.struct.search.PathSegment;

/** An XSD extension links to its base. Unions and nillable elements admit alternatives. */
final class XsdComposition extends Constraint implements TypeLinks {
    XsdComposition(String kind, List<Type> members) {
        super(kind, members);
        if (members.isEmpty()) {
            throw new IllegalArgumentException("Empty XSD composition");
        }
    }

    @Override
    public Position position() {
        return "allOf".equals(getKind()) ? Position.CURRENT : Position.CONDITIONAL;
    }

    @Override
    public void linkedTypes(BiConsumer<PathSegment, Type> target) {
        List<?> members = (List<?>) getValue();
        for (int i = 0; i < members.size(); i++) {
            target.accept(new PathSegment(PathKind.INDEX, null, i), (Type) members.get(i));
        }
    }
}
