/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.lang.annotation.Annotation;
import java.lang.reflect.*;
import java.util.*;
import net.hasor.cobble.BeanUtils;
import net.hasor.cobble.StringUtils;
import net.hasor.cobble.function.Property;

/** A logical Bean property. Resolvers can change its mapping only during access resolution. */
public final class BeanProperty {
    public enum Access {
        READ_WRITE,
        READ_ONLY,
        WRITE_ONLY,
        IGNORE
    }

    private final String                 javaName;
    private final Class<?>               owner;
    private final Field                  field;
    private final Method                 getter;
    private final Method                 setter;
    private final RecordComponent        component;
    private final List<AnnotatedElement> sites;
    private final boolean                readable;
    private       String                 name;
    private       Type                   type;
    private       Access                 access = Access.READ_WRITE;
    private       boolean                typeOverridden;
    private       boolean                sealed;

    private BeanProperty(String name, Property reader, Method writer, List<AnnotatedElement> sites, boolean fieldsOnly) {
        this.javaName = this.name = name;
        this.sites = sites;
        this.readable = reader != null;
        this.getter = !fieldsOnly && readable && reader.getReaderHandler() instanceof Method method ? method : null;
        this.setter = readable && reader.getWriterHandler() instanceof Method method ? method : writer;
        this.field = readable && reader.getField() != null ? reader.getField() : site(Field.class);
        this.component = site(RecordComponent.class);
        if (setter != null) {
            setter.trySetAccessible();
        } else if (field != null && Modifier.isPublic(field.getModifiers())) {
            field.trySetAccessible();
        }
        if (getter != null) {
            this.owner = getter.getDeclaringClass();
            this.type = getter.getGenericReturnType();
        } else if (!readable && setter != null) {
            this.owner = setter.getDeclaringClass();
            this.type = setter.getGenericParameterTypes()[0];
        } else {
            this.owner = field.getDeclaringClass();
            this.type = field.getGenericType();
        }
    }

    private <T> T site(Class<T> kind) {
        for (AnnotatedElement site : sites) {
            if (kind.isInstance(site)) {
                return kind.cast(site);
            }
        }
        return null;
    }

    public String getJavaName() {
        return javaName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        checkMutable();
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Bean property name cannot be blank");
        }
        this.name = name;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        checkMutable();
        this.type = Objects.requireNonNull(type, "type");
        this.typeOverridden = true;
    }

    /** Whether an access resolver explicitly selected a Java type for this property. */
    public boolean isTypeOverridden() {
        return typeOverridden;
    }

    public Field getField() {
        return field;
    }

    public Method getGetter() {
        return getter;
    }

    public Method getSetter() {
        return setter;
    }

    public RecordComponent getComponent() {
        return component;
    }

    /** Declaring class against which the property's generic type is resolved. */
    public Class<?> getOwner() {
        return owner;
    }

    public Access getAccess() {
        return access;
    }

    public void setAccess(Access access) {
        checkMutable();
        if (this.access != Access.IGNORE) {
            this.access = Objects.requireNonNull(access, "access");
        }
    }

    public boolean isReadable() {
        return readable && (access == Access.READ_WRITE || access == Access.READ_ONLY);
    }

    public boolean isWritable() {
        if (access == Access.READ_ONLY || access == Access.IGNORE) {
            return false;
        }
        return setter != null || field != null && javaName.equals(field.getName()) && writableField(field);
    }

    /** Includes non-public backing fields, overridden accessors and interface declarations. */
    public boolean hasAnnotation(Class<? extends Annotation> annotation) {
        for (AnnotatedElement site : sites) {
            if (site.isAnnotationPresent(annotation)) {
                return true;
            }
        }
        return false;
    }

    private void checkMutable() {
        if (sealed) {
            throw new IllegalStateException("Bean property mapping is complete");
        }
    }

    static List<BeanProperty> discover(Class<?> beanType, boolean fieldsOnly, List<BeanMetadataResolver> resolvers) {
        Map<String, Property> readers = new LinkedHashMap<>();
        for (Class<?> owner = beanType; owner != null && owner != Object.class; owner = owner.getSuperclass()) {
            BeanUtils.getDeclaredReadableProperties(owner, fieldsOnly).forEach(readers::putIfAbsent);
        }
        Set<String> names = new LinkedHashSet<>(readers.keySet());
        Map<String, Method> writers = new LinkedHashMap<>();
        if (!fieldsOnly) {
            for (Method method : beanType.getMethods()) {
                if (!Modifier.isStatic(method.getModifiers()) && !method.isSynthetic() && isSetter(method)) {
                    String name = StringUtils.uncapitalize(method.getName().substring(3));
                    writers.putIfAbsent(name, method);
                    names.add(name);
                }
            }
        }
        // A public transient field can be assigned even though it is not a source of data.
        for (Field field : beanType.getFields()) {
            if (writableField(field)) {
                names.add(field.getName());
            }
        }
        Map<String, List<AnnotatedElement>> sites = new LinkedHashMap<>();
        collect(beanType, sites, new HashSet<>());
        Map<String, BeanProperty> properties = new LinkedHashMap<>();
        for (String name : names) {
            BeanProperty property = new BeanProperty(name, readers.get(name), writers.get(name), sites.get(StringUtils.uncapitalize(name)), fieldsOnly);
            try {
                for (BeanMetadataResolver resolver : resolvers) {
                    resolver.resolveAccess(property);
                    if (property.access == Access.IGNORE) {
                        break;
                    }
                }
            } finally {
                property.sealed = true;
            }
            if (property.access != Access.IGNORE && properties.putIfAbsent(property.name, property) != null) {
                throw new IllegalArgumentException("Duplicate Bean property '" + property.name + "' in " + beanType.getName());
            }
        }
        return List.copyOf(properties.values());
    }

    private static boolean writableField(Field field) {
        int modifiers = field.getModifiers();
        return Modifier.isPublic(modifiers) && !Modifier.isStatic(modifiers) && !Modifier.isFinal(modifiers);
    }

    private static boolean isSetter(Method method) {
        return method.getName().startsWith("set") && method.getName().length() > 3 && method.getParameterCount() == 1;
    }

    // Collect annotations independently of the active access policy so hiding a getter cannot bypass an exclusion.
    private static void collect(Class<?> type, Map<String, List<AnnotatedElement>> sites, Set<Class<?>> visited) {
        if (type == null || type == Object.class || !visited.add(type)) {
            return;
        }
        if (type.isRecord()) {
            for (RecordComponent component : type.getRecordComponents()) {
                List<AnnotatedElement> members = sites.computeIfAbsent(StringUtils.uncapitalize(component.getName()), key -> new ArrayList<>());
                members.add(component);
                members.add(component.getAccessor());
            }
        }
        List<Field> aliases = new ArrayList<>();
        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            String name = field.getName();
            sites.computeIfAbsent(StringUtils.uncapitalize(name), key -> new ArrayList<>()).add(field);
            if ((field.getType() == boolean.class || field.getType() == Boolean.class) && name.startsWith("is") && name.length() > 2 && Character.isUpperCase(name.charAt(2))) {
                aliases.add(field);
            }
        }
        for (Method method : type.getDeclaredMethods()) {
            if (Modifier.isStatic(method.getModifiers()) || method.isSynthetic()) {
                continue;
            }
            String name = method.getName();
            if (isSetter(method)) {
                name = name.substring(3);
            } else if (method.getParameterCount() == 0 && method.getReturnType() != void.class && name.startsWith("get") && name.length() > 3) {
                name = name.substring(3);
            } else if (method.getParameterCount() == 0 && (method.getReturnType() == boolean.class || method.getReturnType() == Boolean.class) && name.startsWith("is") && name.length() > 2) {
                name = name.substring(2);
            } else {
                continue;
            }
            sites.computeIfAbsent(StringUtils.uncapitalize(name), key -> new ArrayList<>()).add(method);
        }
        collect(type.getSuperclass(), sites, visited);
        for (Class<?> contract : type.getInterfaces()) {
            collect(contract, sites, visited);
        }
        // isAdmin and admin can address the same boolean field.
        for (Field field : aliases) {
            String name = field.getName();
            List<AnnotatedElement> members = sites.get(name);
            List<AnnotatedElement> other = sites.put(StringUtils.uncapitalize(name.substring(2)), members);
            if (other != null && other != members) {
                members.addAll(other);
            }
        }
    }
}
