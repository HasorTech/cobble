/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.InnerJsonUtils;

/**
 * Block-style YAML for normalized data. Double-quoted strings keep keys, dates and
 * numeric-looking identifiers literal. Numbers are emitted without a floating-point conversion.
 */
public final class YmlTarget implements DataTarget<String> {
    @Override
    public String convert(DataTree tree) {
        StringBuilder out = new StringBuilder();
        write(tree.root(), "", out);
        return out.toString();
    }

    private void write(Object value, String indent, StringBuilder out) {
        if (value instanceof Map<?, ?> fields && !fields.isEmpty()) {
            for (var field : fields.entrySet()) {
                String key = quote((String) field.getKey());
                // YAML limits implicit keys to 1024 characters, including quotes.
                if (key.length() > 1024) {
                    out.append(indent).append("? ").append(key).append('\n').append(indent).append(':');
                } else {
                    out.append(indent).append(key).append(':');
                }
                child(field.getValue(), indent, out);
            }
        } else if (value instanceof List<?> items && !items.isEmpty()) {
            for (Object item : items) {
                out.append(indent).append('-');
                child(item, indent, out);
            }
        } else {
            out.append(value instanceof String text ? quote(text) : InnerJsonUtils.write(value)).append('\n');
        }
    }

    private void child(Object value, String indent, StringBuilder out) {
        if (value instanceof Map<?, ?> fields && !fields.isEmpty() || value instanceof List<?> list && !list.isEmpty()) {
            write(value, indent + "  ", out.append('\n'));
        } else {
            write(value, indent, out.append(' '));
        }
    }

    private String quote(String text) {
        // YAML treats some non-ASCII characters as line breaks or disallows them in literals.
        String quoted = InnerJsonUtils.write(text);
        StringBuilder escaped = null;
        for (int i = 0; i < quoted.length(); i++) {
            char ch = quoted.charAt(i);
            if (ch >= 0x7f && ch <= 0x9f || ch == 0x2028 || ch == 0x2029 || ch == 0xfeff || ch >= 0xfffe) {
                if (escaped == null) {
                    escaped = new StringBuilder(quoted.substring(0, i));
                }
                escaped.append(String.format("\\u%04x", (int) ch));
            } else if (escaped != null) {
                escaped.append(ch);
            }
        }
        return escaped == null ? quoted : escaped.toString();
    }
}
