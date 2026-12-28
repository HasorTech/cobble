/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.util.List;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.search.SchemaPath;

/** The declaration and effects for one data position. */
public interface VisitContext {
    /**
     * The exact input passed to visit or visitAt, before parsing, normalization or edits.
     * Shared by all events in this visit. Treat this reference as read-only.
     */
    Object rootInput();

    /** Original value at this position, before normalization and edits. Treat it as read-only. */
    Object source();

    /** Explicit null has a source. Appended properties and all their descendants have none. */
    boolean hasSource();

    /** Shape of the incoming data, after unwrapping scalar representations. */
    DataKind dataKind();

    /** The type at the current data path, or null when no schema applies. */
    Type type();

    /** The named member at this position, or null for the root, items and dynamic keys. */
    Property property();

    /** Parent data position, or null at the root. */
    VisitContext parent();

    /** Field name or array index, or null at the root. */
    Object key();

    List<Constraint> constraints();

    /** All declarations at this position, including referenced and composed types. */
    List<Declaration> declarations();

    /** Collect a finding. Deduplication and the cap are handled by the engine. */
    void report(Finding finding);

    /** Whether the processor received a replacement whose children were skipped. */
    boolean replaced();

    /** Model path relative to the selected entry, or null for an undeclared value. */
    SchemaPath location();
}
