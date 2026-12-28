/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Outcome of one traversal. Findings from every mounted processor are merged into a
 * single discovery-ordered list; what to do with them is the caller's business.
 */
public final class VisitResult {
    private final Object        data;
    private final List<Finding> findings;
    private final boolean       truncated;
    private final Finding       firstError;

    public VisitResult(Object data, List<Finding> findings, boolean truncated) {
        this(data, findings, truncated, findings.stream().filter(Finding::isError).findFirst().orElse(null));
    }

    private VisitResult(Object data, List<Finding> findings, boolean truncated, Finding firstError) {
        this.firstError = firstError;
        this.data = data;
        this.findings = List.copyOf(findings);
        this.truncated = truncated;
    }

    /** Normalized result with all edits applied. Container values are read-only. */
    public Object data() {
        return this.data;
    }

    /** All findings in discovery order, deduplicated by their equals contract, capped at 100. */
    public List<Finding> findings() {
        return this.findings;
    }

    /** True when findings were dropped because of the cap. */
    public boolean truncated() {
        return this.truncated;
    }

    /** Convenience: no processor reported an error, including truncated findings. */
    public boolean isValid() {
        return firstError == null;
    }

    /** First reported error, including one beyond the display limit, or null on success. */
    public Finding firstError() {
        return firstError;
    }

    static final class Collector {
        private static final int          LIMIT    = 100;
        private final        Set<Finding> findings = new LinkedHashSet<>();
        private              Finding      firstError;
        private              boolean      truncated;

        void report(Finding finding) {
            if (firstError == null && finding.isError()) {
                firstError = finding;
            }
            if (findings.size() < LIMIT) {
                findings.add(finding);
            } else if (!findings.contains(finding)) {
                truncated = true;
            }
        }

        VisitResult finish(Object data) {
            return new VisitResult(data, List.copyOf(findings), truncated, firstError);
        }
    }
}
