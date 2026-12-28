/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate;
import java.util.*;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.search.SchemaPath;
import net.hasor.cobble.schema.traverse.Declaration;

/** Model and data visible to a validation rule for one invocation. */
public final class ValidationContext {
    private final Validation       session;
    private final Declaration      declaration;
    private final Object           value;
    private final String           path;
    private final String           source;
    private final boolean          local;
    private final boolean          hasSource;
    private final Set<Object>      direct = new HashSet<>();
    final         ValidationResult result = new ValidationResult();

    ValidationContext(Validation session, Declaration at, Object value, String path, String source, boolean local, boolean hasSource) {
        this.session = session;
        this.declaration = at;
        this.value = value;
        this.path = path;
        this.source = source;
        this.local = local;
        this.hasSource = hasSource;
    }

    public Declaration declaration() {
        return declaration;
    }

    public Type type() {
        return declaration.type();
    }

    public Property property() {
        return declaration.property();
    }

    /** Original traversal input, also shared by nested validation trials. */
    public Object rootInput() {
        return session.event.rootInput();
    }

    /** Original input at the current traversal event, including same-position trials. */
    public Object source() {
        return hasSource ? session.event.source() : null;
    }

    /** Synthetic values and detached child trials have no corresponding traversal event. */
    public boolean hasSource() {
        return hasSource;
    }

    public Object value() {
        return value;
    }

    public String path() {
        return path;
    }

    public SchemaPath location() {
        return declaration.location();
    }

    public String sourceLocation() {
        return source;
    }

    public List<Constraint> constraints() {
        return declaration.constraints();
    }

    public List<Type> scope() {
        return List.copyOf(session.scope);
    }

    public void report(Violation violation) {
        result.violations.add(Objects.requireNonNull(violation));
    }

    /** Apply an explicitly configured replacement for a built-in type check, if present. */
    public boolean override(String kind, Object argument) {
        return session.override(this, kind, argument);
    }

    public void deny() {
        reject("false", "Value not allowed");
    }

    public void reject(String kind, String message, Object... args) {
        report(new Violation(path, source, kind, message, args));
    }

    public void require(String name) {
        if (value instanceof Map<?, ?> data && !data.containsKey(name)) {
            report(new Violation(childPath(name), source, "required", "Missing property"));
        }
    }

    public void forbid(String name) {
        forbid(name, source);
    }

    public void forbid(String name, String address) {
        if (value instanceof Map<?, ?> data && data.containsKey(name)) {
            report(new Violation(childPath(name), address, "false", "Value not allowed"));
        }
    }

    /** Register a direct match. Inherited branch coverage is tracked separately. */
    public void cover(Object key) {
        direct.add(key);
        result.covered.add(key);
    }

    public boolean directlyCovered(Object key) {
        return direct.contains(key);
    }

    public boolean covered(Object key) {
        return result.covered.contains(key);
    }

    public String childPath(Object key) {
        return path + "/" + key.toString().replace("~", "~0").replace("/", "~1");
    }

    /** Test a candidate without publishing errors or coverage. */
    public ValidationResult evaluate(Type candidate, Object data) {
        return session.visit(new Declaration(candidate, null), data, path, source, false, hasSource && data == value);
    }

    /** Test the candidate at a keyword, optionally qualified by a key or index. */
    public ValidationResult evaluate(Constraint origin, Object key, Type candidate) {
        return evaluate(origin.getKind(), key, candidate);
    }

    public ValidationResult evaluate(String kind, Object key, Type candidate) {
        String address = source + "/" + kind;
        if (key != null) {
            address += "/" + key.toString().replace("~", "~0").replace("/", "~1");
        }
        return session.visit(new Declaration(candidate, null), value, path, address, false, hasSource);
    }

    /** Commit a same-position branch. Only valid branches contribute coverage. */
    public void include(ValidationResult branch) {
        result.include(branch);
    }

    public void apply(Constraint origin, Object key, Type candidate) {
        include(evaluate(origin, key, candidate));
    }

    /** A child has its own coverage and required fields. Only its violations propagate. */
    public ValidationResult evaluateChild(Object key, Type candidate, Object data, String address) {
        return session.visit(new Declaration(candidate, null), data, childPath(key), address, false, false);
    }

    public void checkChild(Object key, Type candidate, Object data, String address) {
        result.violations.addAll(evaluateChild(key, candidate, data, address).violations);
    }

    void checkProperty(Property member, Object data) {
        String name = member.getName();
        String address = source + "/properties/" + name.replace("~", "~0").replace("/", "~1");
        ValidationResult child = session.visit(new Declaration(member.getType(), member), data, childPath(name), address, false, false);
        result.violations.addAll(child.violations);
    }

    /** True when ordinary children are handled by their own traversal events. */
    public boolean local() {
        return local;
    }
}
