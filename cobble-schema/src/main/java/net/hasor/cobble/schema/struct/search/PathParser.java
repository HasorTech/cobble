/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.search;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

class PathParser {
    private final String text;
    private       int    pos;

    PathParser(String text) {
        this.text = Objects.requireNonNull(text, "path");
    }

    List<PathSegment> parse() {
        List<PathSegment> result = new ArrayList<>();
        while (pos < text.length()) {
            boolean suffix = "[{<".indexOf(text.charAt(pos)) >= 0;
            if (!suffix && pos != 0) {
                expect(".");
            }
            if (suffix) {
                result.add(suffix());
            } else if (take("@")) {
                result.add(declaration());
            } else {
                int start = pos;
                while (pos < text.length()) {
                    int ch = text.codePointAt(pos);
                    if (!Character.isLetterOrDigit(ch) && ch != '_') {
                        break;
                    }
                    pos += Character.charCount(ch);
                }
                if (start == pos) {
                    throw invalid();
                }
                result.add(new PathSegment(PathKind.PROPERTY, text.substring(start, pos), -1));
            }
        }
        return result;
    }

    private PathSegment suffix() {
        if (take("[]")) {
            return new PathSegment(PathKind.ELEMENT, null, -1);
        }
        if (take("{}")) {
            return new PathSegment(PathKind.MAP_VALUE, null, -1);
        }
        if (take("{key}")) {
            return new PathSegment(PathKind.MAP_KEY, null, -1);
        }
        if (take("<")) {
            return indexed(PathKind.BRANCH, ">");
        }
        expect("[\"");
        StringBuilder name = new StringBuilder();
        while (!take("\"")) {
            if (take("\\") && !text.startsWith("\\", pos) && !text.startsWith("\"", pos)) {
                throw invalid();
            }
            if (pos == text.length()) {
                throw invalid();
            }
            name.append(text.charAt(pos++));
        }
        expect("]");
        return new PathSegment(PathKind.PROPERTY, name.toString(), -1);
    }

    private PathSegment declaration() {
        if (take("return")) {
            return new PathSegment(PathKind.RETURN, null, -1);
        }
        if (take("base")) {
            return new PathSegment(PathKind.UNDERLYING, null, -1);
        }
        int start = pos;
        while (pos < text.length() && Character.isLetter(text.charAt(pos))) {
            pos++;
        }
        PathKind kind = switch (text.substring(start, pos)) {
            case "global" -> PathKind.GLOBAL_FUNCTION;
            case "fn" -> PathKind.FUNCTION;
            case "arg" -> PathKind.PARAMETER;
            case "constraint" -> PathKind.CONSTRAINT;
            case "enum" -> PathKind.ENUM_ELEMENT;
            default -> throw invalid();
        };
        expect("[");
        return indexed(kind, "]");
    }

    private PathSegment indexed(PathKind kind, String end) {
        int start = pos;
        while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
            pos++;
        }
        try {
            int index = Integer.parseInt(text, start, pos, 10);
            expect(end);
            return new PathSegment(kind, null, index);
        } catch (NumberFormatException e) {
            throw invalid();
        }
    }

    private void expect(String token) {
        if (!take(token)) {
            throw invalid();
        }
    }

    private boolean take(String token) {
        if (!text.startsWith(token, pos)) {
            return false;
        }
        pos += token.length();
        return true;
    }

    private IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid model path at " + pos + ": " + text);
    }
}
