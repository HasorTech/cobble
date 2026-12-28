/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema;
import java.math.BigDecimal;
import java.util.*;

/**
 * 仅供 cobble-schema 内部读写 JSON 数据。解析结果使用不可变 Map、List 和 BigDecimal。
 * @hidden
 */
public final class InnerJsonUtils {
    private final String text;
    private       int    pos;

    private InnerJsonUtils(String text) {
        this.text = text;
    }

    public static Object parse(String text) {
        InnerJsonUtils reader = new InnerJsonUtils(text);
        Object value = reader.read(0);
        reader.space();
        if (reader.pos != text.length()) {
            throw reader.invalid();
        }
        return value;
    }

    private IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid JSON at offset " + pos);
    }

    private void space() {
        while (pos < text.length() && " \r\n\t".indexOf(text.charAt(pos)) >= 0) {
            pos++;
        }
    }

    private boolean take(char ch) {
        if (pos == text.length() || text.charAt(pos) != ch) {
            return false;
        }
        pos++;
        return true;
    }

    private Object read(int depth) {
        space();
        if (depth > 512 || pos == text.length()) {
            throw invalid();
        }
        if (take('{')) {
            Map<String, Object> map = new LinkedHashMap<>();
            space();
            if (!take('}')) {
                do {
                    space();
                    String key = string();
                    space();
                    if (map.containsKey(key) || !take(':')) {
                        throw invalid();
                    }
                    map.put(key, read(depth + 1));
                    space();
                } while (take(','));
                if (!take('}')) {
                    throw invalid();
                }
            }
            return Collections.unmodifiableMap(map);
        }

        if (take('[')) {
            List<Object> items = new ArrayList<>();
            space();
            if (!take(']')) {
                do {
                    items.add(read(depth + 1));
                    space();
                } while (take(','));
                if (!take(']')) {
                    throw invalid();
                }
            }
            return Collections.unmodifiableList(items);
        }

        if (text.charAt(pos) == '"') {
            return string();
        }
        if (text.startsWith("null", pos)) {
            pos += 4;
            return null;
        }
        if (text.startsWith("true", pos)) {
            pos += 4;
            return true;
        }
        if (text.startsWith("false", pos)) {
            pos += 5;
            return false;
        }

        int start = pos;
        take('-');
        if (!take('0')) {
            digits();
        }
        if (take('.')) {
            digits();
        }
        if (take('e') || take('E')) {
            if (!take('+')) {
                take('-');
            }
            digits();
        }
        return new BigDecimal(text.substring(start, pos));
    }

    private void digits() {
        int start = pos;
        while (pos < text.length() && text.charAt(pos) >= '0' && text.charAt(pos) <= '9') {
            pos++;
        }
        if (pos == start) {
            throw invalid();
        }
    }

    private String string() {
        if (!take('"')) {
            throw invalid();
        }
        StringBuilder value = new StringBuilder();
        while (pos < text.length()) {
            char ch = text.charAt(pos++);
            if (ch == '"') {
                return value.toString();
            }
            if (ch < 32) {
                throw invalid();
            }
            if (ch == '\\') {
                if (pos == text.length()) {
                    throw invalid();
                }
                char escape = text.charAt(pos++);
                if (escape == 'u' && pos + 4 <= text.length()) {
                    int code = 0;
                    for (int i = 0; i < 4; i++) {
                        char digit = text.charAt(pos++);
                        if (digit > 127 || Character.digit(digit, 16) < 0) {
                            throw invalid();
                        }
                        code = code * 16 + Character.digit(digit, 16);
                    }
                    ch = (char) code;
                } else {
                    int index = "\"\\/bfnrt".indexOf(escape);
                    if (index < 0) {
                        throw invalid();
                    }
                    ch = "\"\\/\b\f\n\r\t".charAt(index);
                }
            }
            value.append(ch);
        }
        throw invalid();
    }

    /** Object member view, or an empty map for other JSON values. */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> map(Object value) {
        return value instanceof Map ? (Map<String, Object>) value : Map.of();
    }

    /** The value as a list, or empty when it is not a list. */
    public static List<?> list(Object value) {
        return value instanceof List<?> entries ? entries : List.of();
    }

    /** Copy a JSON value into an immutable tree and normalize numbers to BigDecimal. */
    public static Object freeze(Object value) {
        return freeze(value, 0);
    }

    private static Object freeze(Object value, int depth) {
        if (depth > 512) {
            throw new IllegalArgumentException("Excessive JSON nesting");
        }
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> copy = new LinkedHashMap<>();
            map.forEach((k, v) -> {
                if (!(k instanceof String key)) {
                    throw new IllegalArgumentException("Expected a JSON property name");
                }
                copy.put(key, freeze(v, depth + 1));
            });
            return Collections.unmodifiableMap(copy);
        }
        if (value instanceof List<?> list) {
            return list.stream().map(v -> freeze(v, depth + 1)).toList();
        }
        if (value instanceof Number n) {
            return new BigDecimal(n.toString());
        }
        if (value == null || value instanceof Boolean || value instanceof String) {
            return value;
        }
        throw new IllegalArgumentException("Unsupported JSON value " + value.getClass());
    }

    public static String write(Object value) {
        StringBuilder text = new StringBuilder();
        append(text, value, 0);
        return text.toString();
    }

    private static void append(StringBuilder text, Object value, int depth) {
        if (depth > 512) {
            throw new IllegalArgumentException("Excessive JSON nesting");
        }
        if (value instanceof Map<?, ?> map) {
            text.append('{');
            for (var it = map.entrySet().iterator(); it.hasNext(); ) {
                var entry = it.next();
                if (!(entry.getKey() instanceof String key)) {
                    throw new IllegalArgumentException("Expected a JSON property name");
                }
                append(text, key, depth);
                text.append(':');
                append(text, entry.getValue(), depth + 1);
                if (it.hasNext()) {
                    text.append(',');
                }
            }
            text.append('}');
        } else if (value instanceof List<?> list) {
            text.append('[');
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) {
                    text.append(',');
                }
                append(text, list.get(i), depth + 1);
            }
            text.append(']');
        } else if (value instanceof String string) {
            text.append('"');
            for (int i = 0; i < string.length(); i++) {
                char ch = string.charAt(i);
                if (ch < 32 || Character.isSurrogate(ch)) {
                    text.append(String.format("\\u%04x", (int) ch));
                } else {
                    if (ch == '"' || ch == '\\') {
                        text.append('\\');
                    }
                    text.append(ch);
                }
            }
            text.append('"');
        } else if (value == null || value instanceof Boolean || value instanceof BigDecimal) {
            text.append(value);
        } else if (value instanceof Number number) {
            text.append(new BigDecimal(number.toString()));
        } else {
            throw new IllegalArgumentException("Unsupported JSON value " + value.getClass());
        }
    }
}
