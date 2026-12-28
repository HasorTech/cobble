/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.*;
import net.hasor.cobble.schema.struct.search.Searchable;
import net.hasor.cobble.schema.struct.types.StructureType;

/** Declared, ordered members. A member is attached once, its type may be shared. */
public class Structure extends AttributeBag implements Constrained, Searchable {
    private final String                name;
    private final List<Member>          members     = new ArrayList<>();
    private final Map<String, Property> properties  = new LinkedHashMap<>();
    private final List<Constraint>      constraints = new ArrayList<>();
    private       String                description;

    public Structure(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public List<Property> getProperties() {
        return List.copyOf(properties.values());
    }

    /** Looks up a literal name, even if it contains dots. */
    public Property getProperty(String name) {
        return properties.get(name);
    }

    public Property addProperty(String name, Type type) {
        Property property = new Property(name, type);
        addProperty(property);
        return property;
    }

    public Property addProperty(String name, Structure structure) {
        return addProperty(name, new StructureType(structure));
    }

    public void addProperty(Property property) {
        checkMutable();
        if (properties.containsKey(property.getName())) {
            throw new IllegalArgumentException("Duplicate property: " + property.getName());
        }

        property.attach(this);
        properties.put(property.getName(), property);
        members.add(property);
    }

    public void addFunction(Function function) {
        checkMutable();
        function.attach(this);
        members.add(function);
    }

    public List<Function> getFunctions() {
        return members.stream().filter(Function.class::isInstance).map(Function.class::cast).toList();
    }

    public List<Function> getFunctions(String name) {
        return getFunctions().stream().filter(f -> {
            return f.getName().equals(name);
        }).toList();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        checkMutable();
        this.description = description;
    }

    @Override
    public List<Constraint> getConstraints() {
        return Collections.unmodifiableList(constraints);
    }

    @Override
    public void addConstraint(Constraint constraint) {
        checkMutable();
        constraints.add(Objects.requireNonNull(constraint, "constraint"));
    }
}