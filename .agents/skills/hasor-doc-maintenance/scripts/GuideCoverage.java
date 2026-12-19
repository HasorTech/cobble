import com.sun.source.tree.MemberReferenceTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreePathScanner;
import com.sun.source.util.Trees;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.ProtectionDomain;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import jdk.internal.org.objectweb.asm.*;

// Java 17 test agent. Only the example JVM sees the transformed classes.
public class GuideCoverage implements ClassFileTransformer {
    private static final String PREFIX = System.getProperty("guide.package") + ".";
    private static final String INTERNAL_PREFIX = PREFIX.replace('.', '/');
    private static final String MAIN = System.getProperty("guide.main", "").replace('.', '/');
    private static final Set<String> hits = ConcurrentHashMap.newKeySet();

    // Resolve inherited methods and anonymous subclasses to their declaring
    // types before javac lowers try-with-resources and method references.
    public static void main(String[] args) throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        var errors = new DiagnosticCollector<JavaFileObject>();
        try (var files = compiler.getStandardFileManager(errors, null, StandardCharsets.UTF_8)) {
            var sources = files.getJavaFileObjects(Arrays.copyOfRange(args, 1, args.length));
            var options = List.of("--release", "17", "-proc:none", "-cp", args[0]);
            var task = (JavacTask) compiler.getTask(null, files, errors, options, null, sources);
            var units = task.parse();
            task.analyze();
            var trees = Trees.instance(task);
            for (var unit : units) {
                Set<String> calls = new HashSet<>();
                new TreePathScanner<Void, Void>() {
                    private void collect() {
                        var element = trees.getElement(getCurrentPath());
                        if (element != null && element.getEnclosingElement() instanceof TypeElement type
                                && type.getQualifiedName().toString().startsWith(PREFIX)) {
                            calls.add("source " + type.getQualifiedName() + "." + element.getSimpleName());
                        }
                    }

                    @Override
                    public Void visitMethodInvocation(MethodInvocationTree tree, Void unused) {
                        collect();
                        return super.visitMethodInvocation(tree, unused);
                    }

                    @Override
                    public Void visitMemberReference(MemberReferenceTree tree, Void unused) {
                        collect();
                        return super.visitMemberReference(tree, unused);
                    }
                }.scan(unit, null);
                Files.write(Path.of(Path.of(unit.getSourceFile().toUri()).toString() + ".calls"), calls);
            }
            task.generate();
            for (var diag : errors.getDiagnostics()) {
                if (diag.getKind() == Diagnostic.Kind.ERROR) throw new IllegalStateException(diag.toString());
            }
        }
    }

    public static void hit(String key) {
        hits.add(key);
    }

    public static void premain(String path, Instrumentation instrumentation) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                Files.write(Path.of(path), hits);
            } catch (Exception ex) {
                throw new IllegalStateException(ex);
            }
        }));
        instrumentation.addTransformer(new GuideCoverage());
    }

    @Override
    public byte[] transform(ClassLoader loader, String name, Class<?> clazz, ProtectionDomain domain, byte[] bytes) {
        if (name == null || name.startsWith("GuideCoverage")) return null;
        boolean example = MAIN.isEmpty() ? !name.contains("/") : name.equals(MAIN) || name.startsWith(MAIN + "$");
        if (!example && !name.startsWith(INTERNAL_PREFIX)) return null;
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(Opcodes.ASM8, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String method, String desc, String signature, String[] errors) {
                return new MethodVisitor(Opcodes.ASM8, super.visitMethod(access, method, desc, signature, errors)) {
                    private void record(String kind, String owner, String member) {
                        if (member.startsWith("<")) return;
                        mv.visitLdcInsn(kind + " " + owner.replace('/', '.').replace('$', '.') + "." + member);
                        mv.visitMethodInsn(Opcodes.INVOKESTATIC, "GuideCoverage", "hit", "(Ljava/lang/String;)V", false);
                    }

                    @Override
                    public void visitCode() {
                        super.visitCode();
                        if (!example && (access & Opcodes.ACC_PUBLIC) != 0) record("entry", name, method);
                    }

                    @Override
                    public void visitMethodInsn(int opcode, String owner, String member, String descriptor, boolean itf) {
                        if (owner.startsWith(INTERNAL_PREFIX)) {
                            record(example ? "callsite" : "internal", owner, member);
                        }
                        super.visitMethodInsn(opcode, owner, member, descriptor, itf);
                    }
                };
            }
        }, 0);
        return writer.toByteArray();
    }
}
