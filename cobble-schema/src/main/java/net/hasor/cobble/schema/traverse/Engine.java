/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.util.*;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.search.SchemaPath;

/** One depth-first walk of the input. Only actual values determine the shape and order of events. */
final class Engine {
    private static final Object                NO_SOURCE   = new Object();
    private static final Object                DROPPED     = new Object();
    private final        AbstractTraverser     format;
    private final        Type                  start;
    private final        String                reference;
    private final        TraversalMode         mode;
    private final        Object                rootInput;
    private final        boolean               reuse;
    private final        List<ResultProcessor> completions = new ArrayList<>();
    private final        List<Processor>       observers   = new ArrayList<>();
    private final        Set<Object>           ancestors   = Collections.newSetFromMap(new IdentityHashMap<>());
    private final        VisitResult.Collector findings    = new VisitResult.Collector();

    Engine(AbstractTraverser format, Type start, String reference, TraversalMode mode, Object rootInput, List<Processor> processors) {
        Set<Processor> mounted = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Processor processor : processors) {
            if (!mounted.add(processor)) {
                throw new IllegalArgumentException("Processor mounted twice: " + processor);
            }
            processor = Objects.requireNonNull(processor.forVisit());
            if (processor instanceof ResultProcessor completion) {
                completions.add(completion);
            } else {
                observers.add(processor);
            }
        }
        this.format = format;
        this.start = start;
        this.reference = reference;
        this.mode = mode;
        this.rootInput = rootInput;
        this.reuse = format.reusable(rootInput) && observers.stream().noneMatch(Transformer.class::isInstance);
    }

    VisitResult run(Object data) {
        Object value = format.read(data);
        DataKind kind = format.kind(value);
        Context root = observers.isEmpty() && completions.isEmpty() ? null : new Context(new SchemaCursor(start), null, null, data, kind);
        Object result = reuse && observers.isEmpty() ? value : visit(root, value, kind, "", 0);
        for (ResultProcessor completion : completions) {
            completion.finish(start, result, reference, root);
        }
        return findings.finish(new DataTree(start, result));
    }

    /** A null context copies an unobserved subtree without resolving declarations or emitting events. */
    private Object visit(Context ctx, Object value, DataKind kind, String path, int depth) {
        if (depth > 512) {
            throw new IllegalArgumentException("Excessive nesting at #" + path);
        }
        if (ctx != null) {
            for (Processor processor : observers) {
                processor.enter(ctx.type(), value, path, ctx);
                if (processor instanceof Transformer transformer) {
                    Context.Changes edits = ctx.new Changes();
                    try {
                        transformer.transform(ctx.type(), value, path, ctx, edits);
                    } finally {
                        edits.active = false;
                    }
                }
            }
        }
        if (ctx != null && ctx.replaced) {
            Object replacement = format.read(ctx.replacement);
            value = visit(null, replacement, format.kind(replacement), path, depth);
        } else if ((ctx == null || !ctx.dropped) && (kind == DataKind.OBJECT || kind == DataKind.ARRAY)) {
            Object container = value;
            if (!ancestors.add(container)) {
                throw new IllegalArgumentException("Cyclic data at #" + path);
            }
            try {
                value = kind == DataKind.OBJECT ? object(ctx, value, path, depth) : array(ctx, value, path, depth);
            } finally {
                ancestors.remove(container);
            }
        }
        if (ctx == null) {
            return value;
        }
        if (!ctx.replaced) {
            for (Processor processor : observers) {
                processor.leave(ctx.type(), value, path, ctx);
            }
        }
        if (ctx.dropped) {
            return DROPPED;
        }
        for (Processor processor : observers) {
            processor.processed(ctx.type(), value, path, ctx);
        }
        return value;
    }

    private Object object(Context ctx, Object data, String path, int depth) {
        if (ctx != null) {
            for (Processor processor : observers) {
                processor.object(ctx.cursor.structure(), data, path, ctx);
            }
        }
        Map<String, Object> result = reuse ? null : new LinkedHashMap<>();
        for (var entry : format.properties(data)) {
            String name = format.propertyName(entry.getKey());
            // Presence is determined before edits. Dropping an existing field never makes it missing.
            if (ctx != null && ctx.pending != null) {
                ctx.pending.remove(name);
            }
            property(ctx, result, name, entry.getValue(), path, depth, false);
        }
        if (ctx != null && ctx.pending != null) {
            for (var entry : ctx.pending.entrySet()) {
                Pending pending = entry.getValue();
                if (pending.reports != null) {
                    pending.reports.forEach(ctx::report);
                }
                if (pending.value != NO_SOURCE) {
                    property(ctx, result, entry.getKey(), pending.value, path, depth, true);
                }
            }
        }
        return reuse ? data : Collections.unmodifiableMap(result);
    }

    private void property(Context ctx, Map<String, Object> result, String name, Object input, String path, int depth, boolean added) {
        String current = path + "/" + name.replace("~", "~0").replace("/", "~1");
        Object item = child(ctx, name, name, input, added, current, depth + 1);
        if (!reuse && item != DROPPED) {
            result.put(name, item);
        }
    }

    private Object array(Context ctx, Object data, String path, int depth) {
        if (ctx != null) {
            for (Processor processor : observers) {
                processor.array(ctx.cursor.array(), path, ctx);
            }
        }
        List<Object> result = reuse ? null : new ArrayList<>();
        int index = 0;
        for (Object input : format.items(data)) {
            // Input positions identify sources. Tuple declarations follow retained positions.
            Object item = child(ctx, index, reuse ? index : result.size(), input, false, path + "/" + index, depth + 1);
            if (!reuse && item != DROPPED) {
                result.add(item);
            }
            index++;
        }
        return reuse ? data : Collections.unmodifiableList(result);
    }

    private Object child(Context parent, Object key, Object position, Object input, boolean added, String path, int depth) {
        Object value = format.read(input);
        DataKind kind = format.kind(value);
        if (parent == null || observers.isEmpty()) {
            return visit(null, value, kind, path, depth);
        }
        SchemaCursor cursor = parent.cursor.child(position);
        if (mode == TraversalMode.SCHEMA_ONLY && !cursor.defined()) {
            return reuse ? value : visit(null, value, kind, path, depth);
        }
        Object source = added || !parent.hasSource() ? NO_SOURCE : input;
        Context ctx = new Context(cursor, parent, key, source, kind);
        for (Processor processor : observers) {
            if (key instanceof String name) {
                processor.property(name, cursor.owner(), cursor.property(), path, ctx);
            } else {
                processor.item((Integer) key, cursor.type(), path, ctx);
            }
        }
        return visit(ctx, value, kind, path, depth);
    }

    private static final class Pending {
        Object        value = NO_SOURCE;
        List<Finding> reports;
    }

    /** Effects belong to one position and cannot leak into a sibling or a parent. */
    private final class Context implements VisitContext {
        final SchemaCursor cursor;
        final VisitContext parent;
        final Object       key;
        final Object       source;
        final DataKind     kind;
        boolean              dropped;
        boolean              replaced;
        Object               replacement;
        Map<String, Pending> pending;

        Context(SchemaCursor cursor, VisitContext parent, Object key, Object source, DataKind kind) {
            this.source = source;
            this.kind = kind;
            this.cursor = cursor;
            this.parent = parent;
            this.key = key;
        }

        @Override
        public Object rootInput() {
            return rootInput;
        }

        @Override
        public Object source() {
            return hasSource() ? source : null;
        }

        @Override
        public boolean hasSource() {
            return source != NO_SOURCE;
        }

        @Override
        public DataKind dataKind() {
            return kind;
        }

        @Override
        public VisitContext parent() {
            return parent;
        }

        @Override
        public Object key() {
            return key;
        }

        @Override
        public Type type() {
            return cursor.type();
        }

        @Override
        public Property property() {
            return cursor.property();
        }

        @Override
        public SchemaPath location() {
            return cursor.location();
        }

        @Override
        public List<Constraint> constraints() {
            return cursor.constraints();
        }

        @Override
        public List<Declaration> declarations() {
            return cursor.declarations();
        }

        @Override
        public void report(Finding finding) {
            findings.report(finding);
        }

        @Override
        public boolean replaced() {
            return replaced;
        }

        private final class Changes implements Transformer.Edits {
            private boolean active = true;

            private void checkActive() {
                if (!active) {
                    throw new IllegalStateException("The transformation callback has returned");
                }
            }

            @Override
            public void replace(Object newValue) {
                checkActive();
                replacement = newValue;
                replaced = true;
            }

            @Override
            public void drop() {
                checkActive();
                if (parent == null) {
                    throw new IllegalStateException("Cannot drop the root");
                }
                dropped = true;
            }

            private Pending pending(String name) {
                checkActive();
                if (kind != DataKind.OBJECT) {
                    throw new IllegalStateException("Properties require an object");
                }
                if (pending == null) {
                    pending = new LinkedHashMap<>();
                }
                return pending.computeIfAbsent(Objects.requireNonNull(name), key -> new Pending());
            }

            @Override
            public void addProperty(String name, Object value) {
                pending(name).value = value;
            }

            @Override
            public void reportIfAbsent(String name, Finding finding) {
                Pending request = pending(name);
                if (request.reports == null) {
                    request.reports = new ArrayList<>();
                }
                request.reports.add(Objects.requireNonNull(finding));
            }
        }
    }
}
