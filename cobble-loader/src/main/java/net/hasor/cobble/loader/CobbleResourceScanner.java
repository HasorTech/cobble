/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.loader;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.hasor.cobble.StringUtils;
import net.hasor.cobble.loader.ClassMatcher.ClassInfo;
import net.hasor.cobble.loader.ClassMatcher.ClassMatcherContext;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Opcodes;

/**
 * ResourceLoader 的 ClassFinder 接口实现
 * @author 赵永春 (zyc@hasor.net)
 * @version : 2021-09-29
 */
public class CobbleResourceScanner {

    protected final ResourceLoader         loader;
    private final   Map<String, ClassInfo> classInfoMap = new ConcurrentHashMap<>();

    /** Scanner using ClassPathResourceLoader scan,load class using new ClassLoader */
    public CobbleResourceScanner(ResourceLoader loader) {
        this.loader = Objects.requireNonNull(loader, "loader is null.");
    }

    /**
     * 扫描jar包中凡是匹配compareType参数的类均被返回。（对执行结果不缓存）
     * @param matcher 匹配规则。
     * @return 返回扫描结果。
     */
    public Set<String> getClassNamesSet(String[] loadPackages, ClassMatcher matcher) {
        String[] packages = packagePrefixes(loadPackages);
        try {
            List<String> classes = this.loader.scanResources(MatchType.Prefix, event -> {
                String name = event.getName();
                if (!name.endsWith(".class")) {
                    return null;
                }
                String className = name.substring(0, name.length() - 6).replace('/', '.');
                try {
                    return testAndLoad(className, matcher);
                } catch (ClassNotFoundException e) {
                    throw new IOException(e);
                }
            }, packages);
            return new HashSet<>(classes);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String[] packagePrefixes(String[] loadPackages) {
        if (loadPackages == null || loadPackages.length == 0) {
            throw new IllegalArgumentException("Class scan requires at least one package.");
        }
        String[] prefixes = new String[loadPackages.length];
        for (int i = 0; i < loadPackages.length; i++) {
            String path = StringUtils.strip(StringUtils.trimToEmpty(loadPackages[i]).replace('.', '/'), "/");
            if (path.isBlank()) {
                throw new IllegalArgumentException("Class scan package cannot be root.");
            }
            // 包名必须在目录边界结束，避免扫描 app 时也命中 apple。
            prefixes[i] = path + "/";
        }
        return prefixes;
    }

    protected String testAndLoad(String className, ClassMatcher matcher) throws IOException, ClassNotFoundException {
        ClassInfo classInfo = loadClassInfo(className);
        if (classInfo == null) {
            return null;
        }

        ClassMatcherContext context = new ClassMatcherContext(classInfo) {

            @Override
            public ClassInfo loadClass(String className) throws IOException {
                return loadClassInfo(className);
            }
        };
        return matcher.matcher(context) ? className : null;
    }

    /** 分析类的字节码，分析过程中会递归解析父类和实现的接口 */
    public ClassInfo loadClassInfo(String className) throws IOException {
        return loadClassInfo(className, new HashSet<>());
    }

    private ClassInfo loadClassInfo(String className, Set<String> visiting) throws IOException {
        ClassInfo cached = this.classInfoMap.get(className);
        if (cached != null) {
            return cached;
        }
        if (!visiting.add(className)) {
            throw new IOException("Circular class hierarchy: " + className);
        }

        ClassInfo info;
        try (InputStream stream = this.loader.getResourceAsStream(className.replace('.', '/') + ".class")) {
            if (stream == null) {
                visiting.remove(className);
                return null;
            }
            info = readClassInfo(new ClassReader(stream));
        }

        // 父类型的 castType 已包含其完整继承链，菱形继承只解析一次公共祖先。
        Set<String> types = new TreeSet<>();
        types.add(info.className);
        if (info.superName != null) {
            addParentTypes(info.superName, types, visiting);
        }
        for (String face : info.interFaces) {
            addParentTypes(face, types, visiting);
        }
        info.castType = types.toArray(new String[0]);
        visiting.remove(className);
        this.classInfoMap.putIfAbsent(className, info);
        return info;
    }

    private void addParentTypes(String name, Set<String> types, Set<String> visiting) throws IOException {
        if (types.add(name)) {
            ClassInfo parent = loadClassInfo(name, visiting);
            if (parent != null) {
                Collections.addAll(types, parent.castType);
            }
        }
    }

    private ClassInfo readClassInfo(ClassReader classReader) {
        ClassInfo info = new ClassInfo();
        List<String> annotations = new ArrayList<>();
        classReader.accept(new ClassVisitor(Opcodes.ASM9) {

            @Override
            public void visit(final int version, final int access, final String name, final String signature, final String superName, final String[] interfaces) {
                info.className = name.replace('/', '.');
                if (superName != null) {
                    info.superName = superName.replace('/', '.');
                }
                info.interFaces = interfaces;
                for (int i = 0; i < info.interFaces.length; i++) {
                    info.interFaces[i] = info.interFaces[i].replace('/', '.');
                }
                super.visit(version, access, name, signature, superName, interfaces);
            }

            @Override
            public AnnotationVisitor visitAnnotation(final String desc, final boolean visible) {
                annotations.add(desc.substring(1, desc.length() - 1).replace('/', '.'));
                return null;
            }
        }, ClassReader.SKIP_CODE);
        info.annos = annotations.toArray(new String[0]);
        return info;
    }
}
