/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.defaults;
import java.util.*;
import net.hasor.cobble.schema.struct.BranchConstraint;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.UnionType;
import net.hasor.cobble.schema.traverse.DataKind;
import net.hasor.cobble.schema.traverse.Declaration;
import net.hasor.cobble.schema.traverse.Transformer;
import net.hasor.cobble.schema.traverse.VisitContext;

/** Apply unambiguous defaults to absent fields, including optional fields. */
public final class DefaultProcessor implements Transformer {
    @Override
    public void transform(Type type, Object value, String path, VisitContext ctx, Edits edits) {
        if (ctx.dataKind() != DataKind.OBJECT) {
            return;
        }
        Map<String, Property> defaults = new LinkedHashMap<>();
        Set<String> conflicts = new HashSet<>();
        for (Declaration at : ctx.declarations()) {
            if (at.structure() == null || conditional(at)) {
                continue;
            }
            for (Property field : at.structure().getProperties()) {
                String name = field.getName();
                if (field.hasDefaultValue()) {
                    Property prior = defaults.putIfAbsent(name, field);
                    if (prior != null && !Objects.equals(prior.getDefaultValue(), field.getDefaultValue())) {
                        conflicts.add(name);
                    }
                }
            }
        }
        defaults.forEach((name, field) -> {
            String location = path + "/" + name.replace("~", "~0").replace("/", "~1");
            if (conflicts.contains(name)) {
                edits.reportIfAbsent(name, new Defaulted(Defaulted.CONFLICT, location, null));
            } else {
                Object def = field.getDefaultValue();
                edits.addProperty(name, def);
                edits.reportIfAbsent(name, new Defaulted(Defaulted.FILLED, location, def));
            }
        });
    }

    // A field nested under an alternative remains conditional even if it is the only declaration here.
    private boolean conditional(Declaration at) {
        for (Declaration current = at; current.parent() != null; current = current.parent()) {
            if (current.parent().type() instanceof UnionType) {
                return true;
            }
            if (current.origin() instanceof BranchConstraint branch && !"allOf".equals(branch.getKind())) {
                return true;
            }
        }
        return false;
    }
}
