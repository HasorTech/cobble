/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.*;
import net.hasor.cobble.schema.struct.search.ModelLinks;
import net.hasor.cobble.schema.struct.search.SchemaPath;
import net.hasor.cobble.schema.struct.search.Searchable;
import net.hasor.cobble.schema.struct.types.StructureType;

/** A catalog of definitions with an optional data root. */
public class Schema extends AttributeBag implements Constrained, Searchable {
    private final String                 name;
    private final SchemaIndex<Structure> structures  = new SchemaIndex<>();
    private final SchemaIndex<Type>      types       = new SchemaIndex<>();
    private final List<Function>         functions   = new ArrayList<>();
    private       Type                   rootType;
    private       String                 description;
    private final List<Constraint>       constraints = new ArrayList<>();

    public Schema(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public Type getRootType() {
        return rootType;
    }

    public void setRootType(Type type) {
        checkMutable();
        rootType = Objects.requireNonNull(type, "type");
    }

    public void setRootType(Structure structure) {
        setRootType(new StructureType(structure));
    }

    public void addStructure(Structure structure) {
        checkMutable();
        structures.register(structure.getName(), structure);
    }

    public Structure findStructure(String name) {
        return structures.find(name);
    }

    public List<Structure> getStructures() {
        return List.copyOf(structures.asMap().values());
    }

    public void addType(String name, Type type) {
        checkMutable();
        types.register(name, type);
    }

    public Type findType(String name) {
        return types.find(name);
    }

    public Map<String, Type> getTypes() {
        return types.asMap();
    }

    public void addFunction(Function function) {
        checkMutable();
        function.attach(this);
        functions.add(function);
    }

    public List<Function> getFunctions() {
        return Collections.unmodifiableList(functions);
    }

    public List<Function> getFunctions(String name) {
        return functions.stream().filter(f -> f.getName().equals(name)).toList();
    }

    public Property getProperty(String path) {
        return getProperty(new SchemaPath(path));
    }

    /** Checks the entire graph before making any declaration read-only. */
    public Schema freeze() {
        if (!isFrozen()) {
            new ModelLinks().checkedNodes(this).forEach(AttributeBag::seal);
        }
        return this;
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
