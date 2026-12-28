/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;
import java.net.URI;
import java.util.*;
import net.hasor.cobble.schema.InnerJsonUtils;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.TypeResolver;
import net.hasor.cobble.schema.struct.types.ReferenceType;

/** Per-document resource resolver. Pointer traversal only targets indexed schema positions. */
final class JsonIndex implements TypeResolver {
    private static final URI                 ROOT      = URI.create("schema:/root");
    private final        Map<URI, Object>    schemas   = new HashMap<>();
    private final        Map<Object, URI>    bases     = new IdentityHashMap<>();
    private final        Map<Object, String> locations = new IdentityHashMap<>();
    private final        Map<Object, String> names     = new IdentityHashMap<>();
    private final        Map<Object, Type>   types     = new IdentityHashMap<>();
    private final        Map<Type, Object>   origins   = new IdentityHashMap<>();
    private final        Map<Type, Object>   detached  = new IdentityHashMap<>();
    private final        Object              root;
    private              boolean             dynamic;

    JsonIndex(Object root, Map<String, Object> resources) {
        this.root = root;
        resources.forEach((uri, document) -> register(URI.create(uri), document));
        register(ROOT, root);
    }

    Set<Object> nodes() {
        return names.keySet();
    }

    String name(Object node) {
        return names.get(node);
    }

    void bind(Object node, Type type) {
        types.put(node, type);
        origins.putIfAbsent(type, node);
    }

    Type type(Object node) {
        return types.get(node);
    }

    boolean owns(Type type, Object node) {
        return origins.get(type) == node;
    }

    /** A static alias can cross an intervening resource with its own dynamic anchors. */
    boolean crossesScope(Object from, Object to) {
        return dynamic && !Objects.equals(bases.get(from), bases.get(to));
    }

    ReferenceType reference(Object node, String reference) {
        return new ReferenceType(reference, scope -> type(follow(node, reference, scope)));
    }

    ReferenceType recursion(Object node) {
        return new ReferenceType("#", scope -> type(node));
    }

    void separate(Type type, Object fields) {
        detached.put(type, fields);
    }

    boolean hasSource(Type type) {
        return origins.containsKey(type);
    }

    Object source(Type type) {
        if (types.get(root) == type) {
            return root;
        }
        Object node = detached.getOrDefault(type, origins.get(type));
        return node == null ? null : new JsonPointers().detach(node, root);
    }

    @Override
    public Type resolve(String reference) {
        return type(at(ROOT, reference, null));
    }

    /** Resolves a reference carried by {@code node}; the scope is consulted only by dynamic and recursive references. */
    Object follow(Object node, String reference, List<Type> dynamicScope) {
        URI base = base(node);
        var fields = InnerJsonUtils.map(node);
        // Asked outside a visit, a dynamic or recursive reference resolves statically.
        List<Type> scope = dynamicScope == null ? List.of() : dynamicScope;
        if (fields.containsKey("$recursiveRef")) {
            return recursive(base, reference, scope);
        }
        return at(base, reference, fields.containsKey("$dynamicRef") ? scope : null);
    }

    @Override
    public String location(Type type) {
        return locations.get(origins.get(type));
    }

    private void register(URI uri, Object document) {
        schemas.put(uri, document);
        index(uri, document, null, uri.equals(ROOT) ? "#" : uri + "#");
    }

    private void index(URI parent, Object node, String address, String path) {
        locations.put(node, path);
        names.put(node, address);
        if (node instanceof Boolean) {
            return;
        }
        if (!(node instanceof Map)) {
            throw new IllegalArgumentException("Expected a schema at " + parent);
        }
        var fields = InnerJsonUtils.map(node);
        dynamic |= fields.containsKey("$dynamicRef") || fields.containsKey("$recursiveRef");
        URI base = fields.get("$id") instanceof String id ? resolve(parent, id) : parent;
        bases.put(node, base);
        if (fields.containsKey("$id")) {
            schemas.put(base, node);
        }
        for (String key : List.of("$anchor", "$dynamicAnchor")) {
            if (fields.get(key) instanceof String anchor) {
                schemas.put(resolve(base, "#" + anchor), node);
            }
        }
        fields.forEach((keyword, value) -> {
            if (JsonKeywords.GROUPS.contains(keyword)) {
                if (!(value instanceof Map<?, ?> group)) {
                    throw new IllegalArgumentException("Expected object for " + keyword);
                }
                boolean named = JsonKeywords.DEFINITIONS.contains(keyword);
                group.forEach((name, child) -> index(base, child, named ? (String) name : null, path + "/" + keyword + "/" + name.toString().replace("~", "~0").replace("/", "~1")));
            } else if (JsonKeywords.SEQUENCES.contains(keyword)) {
                if (!(value instanceof List<?> group) || group.isEmpty()) {
                    throw new IllegalArgumentException("Expected non-empty array for " + keyword);
                }
                for (int i = 0; i < group.size(); i++) {
                    index(base, group.get(i), null, path + "/" + keyword + "/" + i);
                }
            } else if (JsonKeywords.SINGLES.contains(keyword)) {
                index(base, value, null, path + "/" + keyword);
            } else {
                checkKeyword(keyword, value);
            }
        });
    }

    private URI base(Object node) {
        URI base = bases.get(node);
        if (base == null) {
            throw new IllegalArgumentException("A boolean schema carries no references");
        }
        return base;
    }

    private Object at(URI base, String reference, List<Type> dynamicScope) {
        URI uri = resolve(base, reference);
        String fragment = uri.getFragment();
        Object node = schemas.get(uri);
        if (node != null) {
            if (dynamicScope != null && fragment != null && fragment.equals(InnerJsonUtils.map(node).get("$dynamicAnchor"))) {
                for (Type outer : dynamicScope) {
                    Object parent = origins.get(outer);
                    if (!bases.containsKey(parent))
                        continue;
                    Object candidate = schemas.get(resolve(bases.get(parent), "#" + fragment));
                    if (fragment.equals(InnerJsonUtils.map(candidate).get("$dynamicAnchor"))) {
                        return candidate;
                    }
                }
            }
            return node;
        }
        if (fragment != null) {
            String full = uri.toString();
            node = schemas.get(URI.create(full.substring(0, full.indexOf('#'))));
            if (fragment.startsWith("/")) {
                for (String token : fragment.substring(1).split("/", -1)) {
                    String key = token.replace("~1", "/").replace("~0", "~");
                    node = node instanceof List<?> sequence ? sequence.get(Integer.parseInt(key)) : InnerJsonUtils.map(node).get(key);
                }
            } else if (!fragment.isEmpty()) {
                node = null;
            }
        }
        if (!(node instanceof Boolean) && !bases.containsKey(node)) {
            throw new IllegalArgumentException("Unresolved schema " + uri);
        }
        return node;
    }

    private Object recursive(URI base, String reference, List<Type> dynamicScope) {
        Object target = at(base, reference, null);
        if (Boolean.TRUE.equals(InnerJsonUtils.map(target).get("$recursiveAnchor"))) {
            for (int i = dynamicScope.size() - 1; i >= 0; i--) {
                Object parent = origins.get(dynamicScope.get(i));
                if (!bases.containsKey(parent))
                    continue;
                Object outer = schemas.get(bases.get(parent));
                if (!Boolean.TRUE.equals(InnerJsonUtils.map(outer).get("$recursiveAnchor"))) {
                    break;
                }
                target = outer;
            }
        }
        return target;
    }

    // Reject malformed structural keywords instead of silently treating them as absent.
    // The arguments of the information carried on a type are not judged here.
    private static void checkKeyword(String key, Object value) {
        boolean valid = switch (key) {
            case "type" -> value instanceof String name ? isKind(name) : value instanceof List<?> types && !types.isEmpty() && types.stream().allMatch(t -> t instanceof String type && isKind(type));
            case "required" -> value instanceof List<?> fields && fields.stream().allMatch(String.class::isInstance);
            case "$ref", "$dynamicRef", "$recursiveRef", "$id", "$anchor", "$dynamicAnchor" -> value instanceof String;
            case "$recursiveAnchor" -> value instanceof Boolean;
            case JsonKeywords.ATTRIBUTES, JsonKeywords.STRUCTURE_ATTRS, JsonKeywords.MEMBER_ATTRS, JsonKeywords.CONSTRAINT_ATTRS -> value instanceof Map;
            default -> true;
        };
        if (!valid) {
            throw new IllegalArgumentException("Invalid schema keyword " + key);
        }
    }

    private static boolean isKind(String keyword) {
        return JsonKeywords.KINDS.contains(keyword);
    }

    private static URI resolve(URI base, String ref) {
        if (base.getRawFragment() != null) {
            base = URI.create(base.toString().substring(0, base.toString().indexOf('#')));
        }
        if (ref.isEmpty() || ref.equals("#")) {
            return base;
        }
        if (ref.startsWith("#")) {
            return URI.create(base + ref);
        }
        // URI.resolve on JDK 17 drops the last segment for query-only references.
        if (ref.startsWith("?")) {
            String address = base.toString();
            int query = address.indexOf('?');
            return URI.create((query < 0 ? address : address.substring(0, query)) + ref);
        }
        if (base.getRawAuthority() != null && base.getRawPath().isEmpty()) {
            base = base.resolve("/");
        }
        URI resolved = base.resolve(ref);
        if ("".equals(resolved.getRawFragment())) {
            return URI.create(resolved.toString().substring(0, resolved.toString().length() - 1));
        }
        return resolved;
    }
}
