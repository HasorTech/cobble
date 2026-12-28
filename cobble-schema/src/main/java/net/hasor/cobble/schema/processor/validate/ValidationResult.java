/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate;
import java.util.*;

/** The errors and evaluated positions of an isolated validation attempt. */
public final class ValidationResult {
    final List<Violation> violations = new ArrayList<>();
    final Set<Object>     covered    = new HashSet<>();

    public boolean isValid() {
        return violations.isEmpty();
    }

    public List<Violation> violations() {
        return Collections.unmodifiableList(violations);
    }

    public Set<Object> covered() {
        return Collections.unmodifiableSet(covered);
    }

    void include(ValidationResult branch) {
        violations.addAll(branch.violations);
        if (branch.isValid()) {
            covered.addAll(branch.covered);
        }
    }
}
