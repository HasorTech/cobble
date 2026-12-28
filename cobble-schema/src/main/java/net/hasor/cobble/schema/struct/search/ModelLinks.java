/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.search;
import java.util.*;
import java.util.function.BiConsumer;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.*;
import static net.hasor.cobble.schema.struct.search.PathKind.*;

/** Outgoing declaration links. A null segment keeps the current data position. */
public final class ModelLinks {
    /** Check the entire graph before the caller seals any node, including unreferenced catalog entries. */
    public Set<AttributeBag> checkedNodes(Schema schema) {
        Set<AttributeBag> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Deque<AttributeBag> queue = new ArrayDeque<>();
        queue.add(schema);
        queue.addAll(schema.getStructures());
        queue.addAll(schema.getTypes().values());
        while (!queue.isEmpty()) {
            AttributeBag node = queue.remove();
            if (!visited.add(node)) {
                continue;
            }
            if (node instanceof FunctionType function && function.isVariableArguments()) {
                List<Parameter> args = function.getParameters();
                if (args.isEmpty() || args.get(args.size() - 1).getMode() != ParameterMode.IN) {
                    throw new IllegalStateException("Variable arguments require a trailing IN parameter");
                }
            }
            if (node instanceof ArrayType array && !array.hasElementType()) {
                queue.add(array.getElementType());
            }
            if (node instanceof BasicType type && type.getBaseType() != null) {
                queue.add(type.getBaseType());
            }
            children(node, 0, (step, child) -> {
                if (child instanceof BasicType scalar && scalar.getPrimitive() == BasicType.VOID && (step == null || step.getKind() != PathKind.RETURN)) {
                    throw new IllegalStateException("VOID is only a function return type");
                }
                queue.add(child);
            });
        }
        return visited;
    }

    public void children(AttributeBag node, int offset, BiConsumer<PathSegment, AttributeBag> next) {
        if (node instanceof Constrained carrier) {
            for (Constraint rule : carrier.getConstraints()) {
                next.accept(new PathSegment(CONSTRAINT, null, offset++), rule);
            }
        }
        if (node instanceof Constraint constraint) {
            Object argument = constraint.getValue();
            if (argument instanceof Type type) {
                next.accept(null, type);
            } else if (argument instanceof List<?> values) {
                for (int i = 0; i < values.size(); i++) {
                    if (values.get(i) instanceof Type type) {
                        next.accept(new PathSegment(BRANCH, null, i), type);
                    }
                }
            } else if (argument instanceof Map<?, ?> values) {
                values.forEach((key, value) -> {
                    if (value instanceof Type type) {
                        next.accept(new PathSegment(PROPERTY, key.toString(), -1), type);
                    }
                });
            }
        } else if (node instanceof Schema schema) {
            if (schema.getRootType() != null) {
                next.accept(null, schema.getRootType());
            }
            indexed(GLOBAL_FUNCTION, schema.getFunctions(), next);
        } else if (node instanceof Structure structure) {
            int number = 0;
            for (Member member : structure.getMembers()) {
                PathSegment step = member instanceof Property ? new PathSegment(PROPERTY, member.getName(), -1) : new PathSegment(FUNCTION, null, number++);
                next.accept(step, member);
            }
        } else if (node instanceof Member member) {
            next.accept(null, member.getType());
        } else if (node instanceof Parameter arg) {
            next.accept(null, arg.getType());
        } else if (node instanceof StructureType type) {
            next.accept(null, type.getStructure());
        } else if (node instanceof ArrayType type) {
            if (type.hasElementType()) {
                next.accept(new PathSegment(ELEMENT, null, -1), type.getElementType());
            }
        } else if (node instanceof MapType type) {
            next.accept(new PathSegment(MAP_KEY, null, -1), type.getKeyType());
            next.accept(new PathSegment(MAP_VALUE, null, -1), type.getValueType());
        } else if (node instanceof UnionType type) {
            indexed(BRANCH, type.getAlternatives(), next);
        } else if (node instanceof IntersectionType type) {
            indexed(BRANCH, type.getComponents(), next);
        } else if (node instanceof FunctionType type) {
            indexed(PARAMETER, type.getParameters(), next);
            next.accept(new PathSegment(RETURN, null, -1), type.getReturnType());
        } else if (node instanceof EnumType type) {
            indexed(ENUM_ELEMENT, type.getElements(), next);
            next.accept(new PathSegment(UNDERLYING, null, -1), type.getUnderlyingType());
        }
    }

    private void indexed(PathKind kind, List<? extends AttributeBag> nodes, BiConsumer<PathSegment, AttributeBag> next) {
        for (int i = 0; i < nodes.size(); i++) {
            next.accept(new PathSegment(kind, null, i), nodes.get(i));
        }
    }
}
