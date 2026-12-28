// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import com.sun.source.doctree.DocCommentTree;
import com.sun.source.doctree.DocTree;
import com.sun.source.tree.*;
import com.sun.source.util.*;
import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;
import javax.lang.model.element.Modifier;
import javax.tools.*;

/** Parse declarations only. No annotation processing, class loading or resolution of application dependencies. */
public final class JavaIndex {
    private static final class Source extends SimpleJavaFileObject {
        final String module, group;
        final List<String> rows;
        final String path;
        final String content;

        Source(String module, String group, File root, File file, List<String> rows) throws IOException {
            super(file.toURI(), Kind.SOURCE);
            this.module = module;
            this.group = group;
            this.rows = rows;
            this.path = root.toPath().relativize(file.toPath()).toString().replace(File.separatorChar, '/');
            this.content = Files.readString(file.toPath());
        }

        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return content;
        }
    }

    private final DocTrees docs;
    private final CompilationUnitTree unit;
    private final Source source;

    private JavaIndex(DocTrees docs, CompilationUnitTree unit, Source source) {
        this.docs = docs;
        this.unit = unit;
        this.source = source;
    }

    public static String generate(File root, String module, String group, List<File> inputs) throws IOException {
        List<String> rows = new ArrayList<>();
        Map<URI, Source> sources = new LinkedHashMap<>();
        for (File file : inputs) {
            Source src = new Source(module, group, root, file, rows);
            sources.put(src.toUri(), src);
        }
        if (sources.isEmpty()) return "[]";
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager files = compiler.getStandardFileManager(diagnostics, Locale.ROOT, StandardCharsets.UTF_8)) {
            JavacTask task = (JavacTask) compiler.getTask(null, files, diagnostics, List.of("-proc:none"), null, sources.values());
            DocTrees docs = DocTrees.instance(task);
            for (CompilationUnitTree unit : task.parse()) {
                JavaIndex index = new JavaIndex(docs, unit, sources.get(unit.getSourceFile().toUri()));
                if (unit.getPackageName() == null) continue;
                String pkg = unit.getPackageName().toString();
                if (Arrays.asList(pkg.split("\\.")).contains("internal")) continue;
                for (Tree declaration : unit.getTypeDecls()) {
                    if (declaration instanceof ClassTree type) index.type(new TreePath(unit), type, pkg, false);
                }
            }
        }
        for (Diagnostic<?> diagnostic : diagnostics.getDiagnostics()) {
            if (diagnostic.getKind() == Diagnostic.Kind.ERROR) throw new IOException(diagnostic.toString());
        }
        return "[" + String.join(",\n", rows) + "]";
    }

    private static boolean visible(ModifiersTree modifiers, boolean inInterface) {
        Set<Modifier> flags = modifiers.getFlags();
        return flags.contains(Modifier.PUBLIC) || (inInterface && !flags.contains(Modifier.PRIVATE));
    }

    private Map<String, Object> entry(TreePath path, ModifiersTree modifiers, String type, String member, String kind) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("module", source.module);
        row.put("group", source.group);
        row.put("path", source.path);
        long pos = docs.getSourcePositions().getStartPosition(unit, path.getLeaf());
        row.put("line", unit.getLineMap().getLineNumber(pos));
        row.put("type", type);
        row.put("member", member);
        row.put("kind", kind);
        if (!modifiers.getFlags().isEmpty()) row.put("modifiers", modifiers.getFlags());
        if (!modifiers.getAnnotations().isEmpty()) row.put("annotations", modifiers.getAnnotations());
        String doc = docs.getDocComment(path);
        if (doc != null) {
            doc.lines().map(String::strip).filter(line -> !line.isEmpty()).findFirst()
                    .filter(line -> !line.startsWith("@")).ifPresent(line -> row.put("doc", line));
        }
        return row;
    }

    private void type(TreePath parent, ClassTree type, String prefix, boolean inInterface) {
        if (!visible(type.getModifiers(), inInterface)) return;
        TreePath path = new TreePath(parent, type);
        DocCommentTree comment = docs.getDocCommentTree(path);
        if (comment != null && comment.getBlockTags().stream().anyMatch(tag -> tag.getKind() == DocTree.Kind.HIDDEN)) return;
        String name = prefix + "." + type.getSimpleName();
        Map<String, Object> row = entry(path, type.getModifiers(), name, "", type.getKind().name().toLowerCase(Locale.ROOT));
        row.put("signature", name);
        boolean contract = type.getKind() == Tree.Kind.INTERFACE || type.getKind() == Tree.Kind.ANNOTATION_TYPE;
        if (type.getExtendsClause() != null) row.put("extends", List.of(type.getExtendsClause()));
        if (!type.getImplementsClause().isEmpty()) row.put(contract ? "extends" : "implements", type.getImplementsClause());
        if (!type.getTypeParameters().isEmpty()) row.put("typeParameters", type.getTypeParameters());
        source.rows.add(json(row));
        for (Tree item : type.getMembers()) {
            if (item instanceof ClassTree nested) type(path, nested, name, contract);
            if (item instanceof MethodTree method && visible(method.getModifiers(), contract)) {
                method(path, method, name, type.getSimpleName().toString());
            }
        }
    }

    private void method(TreePath parent, MethodTree method, String type, String simpleName) {
        boolean constructor = method.getReturnType() == null;
        String name = constructor ? simpleName : method.getName().toString();
        Map<String, Object> row = entry(new TreePath(parent, method), method.getModifiers(), type, name,
            constructor ? "constructor" : "method");
        List<Map<String, String>> parameters = new ArrayList<>();
        for (VariableTree param : method.getParameters()) {
            String syntax = param.getType().toString();
            // javac represents varargs as an array in the type tree.
            if (param.toString().endsWith("... " + param.getName())) syntax = syntax.replaceFirst("\\[\\]$", "...");
            Map<String, String> pair = new LinkedHashMap<>();
            pair.put("name", param.getName().toString());
            pair.put("type", syntax);
            parameters.add(pair);
        }
        row.put("parameters", parameters);
        row.put("signature", parameters.stream().map(p -> p.get("type")).collect(Collectors.joining(", ", name + "(", ")")));
        if (!constructor) row.put("returns", method.getReturnType());
        if (!method.getThrows().isEmpty()) row.put("throws", method.getThrows());
        if (!method.getTypeParameters().isEmpty()) row.put("typeParameters", method.getTypeParameters());
        source.rows.add(json(row));
    }

    private static String json(Object value) {
        if (value instanceof Number) return value.toString();
        if (value instanceof Map<?, ?> map) {
            return map.entrySet().stream().map(e -> json(e.getKey()) + ":" + json(e.getValue()))
                    .collect(Collectors.joining(",", "{", "}"));
        }
        if (value instanceof Collection<?> items) {
            return items.stream().map(JavaIndex::json).collect(Collectors.joining(",", "[", "]"));
        }
        StringBuilder buffer = new StringBuilder().append('"');
        for (char c : value.toString().toCharArray()) {
            if (c == '"' || c == '\\') buffer.append('\\').append(c);
            else if (c < ' ') buffer.append(String.format("\\u%04x", (int) c));
            else buffer.append(c);
        }
        return buffer.append('"').toString();
    }
}
