/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.hasor.cobble.schema.struct.Type;

public class FunctionType extends Type {
    private final Type            returnType;
    private final List<Parameter> parameters = new ArrayList<>();
    private       boolean         variableArguments;

    public FunctionType(Type returnType) {
        this.returnType = Objects.requireNonNull(returnType, "returnType");
    }

    public Type getReturnType() {
        return returnType;
    }

    public void addParameter(Parameter parameter) {
        checkMutable();
        String name = parameter.getName();
        if (name != null && parameters.stream().anyMatch(p -> name.equals(p.getName()))) {
            throw new IllegalArgumentException("Duplicate parameter: " + name);
        }
        parameter.attach(parameters.size());
        parameters.add(parameter);
    }

    public List<Parameter> getParameters() {
        return Collections.unmodifiableList(parameters);
    }

    public boolean isVariableArguments() {
        return variableArguments;
    }

    public void setVariableArguments(boolean variableArguments) {
        checkMutable();
        this.variableArguments = variableArguments;
    }
}
