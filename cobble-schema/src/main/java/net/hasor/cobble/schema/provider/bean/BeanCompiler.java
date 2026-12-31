/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.lang.reflect.*;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetTime;
import java.time.temporal.TemporalAccessor;
import java.util.*;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaAttribute;
import net.hasor.cobble.schema.provider.jsonschema.JsonWriter;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.*;

/** Compiles one root. A use of a shared structure has independent type and property metadata. */
final class BeanCompiler {
    private final BeanSemantics.Options      options;
    private final Map<String, StructureType> declarations = new LinkedHashMap<>();
    private final Set<Structure>             repeated     = new HashSet<>();

    BeanCompiler(BeanSemantics.Options options) {
        this.options = Objects.requireNonNull(options, "options");
    }

    net.hasor.cobble.schema.struct.Type compile(Type type, AnnotatedElement member) {
        var root = describe(type, Map.of(), 0);
        Schema schema = new Schema(null);
        for (var declaration : declarations.values()) {
            Structure structure = declaration.getStructure();
            if (root instanceof StructureType use && use.getStructure() == structure) {
                if (!repeated.contains(structure)) {
                    root = declaration;
                    continue;
                }
                use.setDescription(declaration.getDescription());
            }
            schema.addStructure(structure);
            schema.addType(structure.getName(), declaration);
        }
        if (member != null) {
            for (var resolver : options.resolvers) {
                resolver.resolveType(member, root);
            }
            options.nested(root, member, null);
        }
        schema.setRootType(root);
        return JsonWriter.compileInferred(schema);
    }

    private net.hasor.cobble.schema.struct.Type describe(Type type, Map<TypeVariable<?>, Type> bindings, int depth) {
        if (depth > 128) {
            throw new IllegalArgumentException("Unbounded generic type " + type);
        }
        if (type instanceof TypeVariable<?> variable) {
            return describe(bindings.getOrDefault(variable, Object.class), bindings, depth + 1);
        }
        if (type instanceof WildcardType wildcard) {
            return describe(wildcard.getUpperBounds()[0], bindings, depth + 1);
        }
        if (type instanceof GenericArrayType array) {
            return new ArrayType(describe(array.getGenericComponentType(), bindings, depth + 1));
        }
        Class<?> raw = raw(type);
        net.hasor.cobble.schema.struct.Type result;
        if (raw == Object.class) {
            result = new AnyType();
        } else if (raw == void.class || raw == Void.class) {
            result = basic(BasicType.NULL);
        } else if (raw == boolean.class || raw == Boolean.class) {
            result = basic(BasicType.BOOLEAN);
        } else if (raw == char.class || raw == Character.class || CharSequence.class.isAssignableFrom(raw) || raw == UUID.class) {
            result = basic(BasicType.STRING);
        } else if (raw.isEnum()) {
            result = enumeration(raw);
        } else if (raw.isPrimitive() || Number.class.isAssignableFrom(raw)) {
            boolean integer = Set.of(byte.class, short.class, int.class, long.class, Byte.class, Short.class, Integer.class, Long.class, BigInteger.class).contains(raw);
            var number = basic(integer ? BasicType.INTEGER : BasicType.NUMBER);
            if (options.deriveRanges()) {
                numericRange(number, raw);
            }
            result = number;
        } else if (raw == byte[].class) {
            result = basic(BasicType.STRING);
            JsonSchemaAttribute.ENCODING.set(result, "base64");
        } else if (raw.isArray() || Collection.class.isAssignableFrom(raw)) {
            Type item = raw.isArray() ? raw.getComponentType() : argument(type, 0);
            result = new ArrayType(Set.class.isAssignableFrom(raw) ? "SET" : "ARRAY", describe(item, bindings, depth + 1));
        } else if (raw == Optional.class) {
            result = new AnyType();
            result.addConstraint(new Constraint("anyOf", List.of(describe(argument(type, 0), bindings, depth + 1), BasicType.NULL)));
        } else if (Map.class.isAssignableFrom(raw)) {
            result = new MapType(basic(BasicType.STRING), describe(argument(type, 1), bindings, depth + 1));
        } else if (TemporalAccessor.class.isAssignableFrom(raw) || Date.class.isAssignableFrom(raw)) {
            result = basic(BasicType.STRING);
            JsonSchemaAttribute.FORMAT.set(result, raw == LocalDate.class ? "date" : raw == LocalTime.class || raw == OffsetTime.class ? "time" : "date-time");
        } else {
            return bean(type, bindings, depth + 1);
        }
        for (var resolver : options.resolvers) {
            resolver.resolveType(raw, result);
        }
        return result;
    }

    private StructureType bean(Type type, Map<TypeVariable<?>, Type> inherited, int depth) {
        String key = signature(type, inherited);
        StructureType known = declarations.get(key);
        if (known != null) {
            repeated.add(known.getStructure());
            return new StructureType(known.getStructure());
        }
        Class<?> raw = raw(type);
        String simple = raw.getSimpleName().isEmpty() ? raw.getName() : raw.getSimpleName();
        String name = options.name(raw, simple);
        boolean renamed = !simple.equals(name);
        Structure structure = new Structure(renamed ? name : name + "_" + declarations.size());
        StructureType declaration = new StructureType(structure);
        declarations.put(key, declaration);
        if (renamed) {
            JsonSchemaAttribute.TITLE.set(declaration, name);
        }
        var bindings = new HashMap<>(inherited);
        for (Class<?> owner = raw; owner != null && owner != Object.class; owner = owner.getSuperclass()) {
            if (type instanceof ParameterizedType parameterized) {
                Type[] arguments = parameterized.getActualTypeArguments();
                for (int i = 0; i < arguments.length; i++) {
                    Type arg = arguments[i];
                    if (arg instanceof TypeVariable<?> variable) {
                        arg = bindings.getOrDefault(variable, Object.class);
                    }
                    bindings.put(owner.getTypeParameters()[i], arg);
                }
            }
            type = owner.getGenericSuperclass();
        }
        for (BeanProperty source : options.properties(raw).values()) {
            if (!source.isReadable() && source.getAccess() != BeanProperty.Access.WRITE_ONLY) {
                continue;
            }
            var property = structure.addProperty(source.getName(), describe(source.getType(), bindings, depth));
            if (source.getAccess() == BeanProperty.Access.READ_ONLY) {
                property.addConstraint(new Constraint("readOnly", true));
            } else if (source.getAccess() == BeanProperty.Access.WRITE_ONLY) {
                property.addConstraint(new Constraint("writeOnly", true));
            }
            options.resolvers.forEach(resolver -> resolver.resolveProperty(source, property));
            options.nested(property.getType(), source.getField(), source.getGetter());
        }
        for (var resolver : options.resolvers) {
            resolver.resolveStructure(raw, structure);
            resolver.resolveType(raw, declaration);
        }
        if (declaration.getDescription() == null) {
            declaration.setDescription(structure.getDescription());
        }
        return new StructureType(structure);
    }

    private EnumType enumeration(Class<?> raw) {
        Collection<EnumElement> elements = options.elements(raw);
        var values = elements.stream().map(EnumElement::getValue).toList();
        EnumType result = new EnumType(values.stream().allMatch(String.class::isInstance) ? BasicType.STRING : values.stream().allMatch(Number.class::isInstance) ? BasicType.NUMBER : values.stream().allMatch(Boolean.class::isInstance) ? BasicType.BOOLEAN : new AnyType());
        for (var element : elements) {
            var copy = new EnumElement(element.getName(), element.getValue());
            copy.setDescription(element.getDescription());
            copy.mergeAttributes(element);
            result.addElement(copy);
        }
        return result;
    }

    private BasicType basic(BasicType primitive) {
        return new BasicType(primitive.getName(), primitive);
    }

    private void numericRange(BasicType number, Class<?> raw) {
        if (raw == byte.class || raw == Byte.class) {
            bounds(number, Byte.MIN_VALUE, Byte.MAX_VALUE);
        } else if (raw == short.class || raw == Short.class) {
            bounds(number, Short.MIN_VALUE, Short.MAX_VALUE);
        } else if (raw == int.class || raw == Integer.class) {
            bounds(number, Integer.MIN_VALUE, Integer.MAX_VALUE);
        } else if (raw == long.class || raw == Long.class) {
            bounds(number, Long.MIN_VALUE, Long.MAX_VALUE);
        }
    }

    private void bounds(BasicType type, long min, long max) {
        type.addConstraint(new Constraint("minimum", min));
        type.addConstraint(new Constraint("maximum", max));
    }

    private Type argument(Type type, int index) {
        return type instanceof ParameterizedType p ? p.getActualTypeArguments()[index] : Object.class;
    }

    private Class<?> raw(Type type) {
        return type instanceof ParameterizedType p ? (Class<?>) p.getRawType() : (Class<?>) type;
    }

    private String signature(Type type, Map<TypeVariable<?>, Type> bindings) {
        if (type instanceof TypeVariable<?> v) {
            return signature(bindings.getOrDefault(v, Object.class), bindings);
        }
        if (type instanceof ParameterizedType p) {
            var key = new StringJoiner(",", p.getRawType().getTypeName() + "<", ">");
            for (Type argument : p.getActualTypeArguments()) {
                key.add(signature(argument, bindings));
            }
            return key.toString();
        }
        return type.getTypeName();
    }
}
