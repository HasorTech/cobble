/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.loader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.jar.Attributes;
import java.util.jar.Manifest;
import net.hasor.cobble.MatchUtils;
import net.hasor.cobble.StringUtils;
import net.hasor.cobble.loader.providers.MergedLoader;

/**
 * ResourceLoader 转 ClassLoader
 * @author 赵永春 (zyc@hasor.net)
 * @version : 2021-09-29
 */
public class CobbleClassLoader extends ClassLoader {

    private final    ResourceLoader                         resourceLoader;
    private final    Set<String>                            includePackages;
    private final    Set<String>                            excludePackages;
    private final    CobbleClassLoader                      owner;
    private volatile Map<ResourceLoader, CobbleClassLoader> isolationMap;

    public CobbleClassLoader(ClassLoader parent, ResourceLoader resourceLoader) {
        this(parent, resourceLoader, null);
    }

    private CobbleClassLoader(ClassLoader parent, ResourceLoader resourceLoader, CobbleClassLoader owner) {
        super(parent);
        this.includePackages = new HashSet<>();
        this.excludePackages = new HashSet<>();
        this.resourceLoader = resourceLoader;
        this.owner = owner;
        if (owner != null) {
            this.includePackages.addAll(owner.includePackages);
            this.excludePackages.addAll(owner.excludePackages);
        }
    }

    public ResourceLoader getResourceLoader() {
        return this.resourceLoader;
    }

    public CobbleClassLoader getOwner() {
        return this.owner == null ? this : this.owner;
    }

    public boolean isIsolation() {
        return this.isolationMap != null;
    }

    public synchronized void asIsolation() {
        if (this.isolationMap == null) {
            this.isolationMap = new ConcurrentHashMap<>();
        }
    }

    public void addIncludePackages(String packageOrClass) {
        if (StringUtils.isNotBlank(packageOrClass)) {
            this.includePackages.add(packageOrClass);
        }
    }

    public void addExcludePackages(String packageOrClass) {
        if (StringUtils.isNotBlank(packageOrClass)) {
            this.excludePackages.add(packageOrClass);
        }
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        synchronized (getClassLoadingLock(name)) {
            Class<?> loaded = findLoadedClass(name);
            if (loaded != null) {
                if (resolve) {
                    resolveClass(loaded);
                }
                return loaded;
            }

            // for isolation
            if (isIsolation() && this.resourceLoader instanceof MergedLoader) {
                String resource = name.replace(".", "/") + ".class";
                ResourceLoader loader = ((MergedLoader) this.resourceLoader).findLoader(resource);
                if (loader != null) {
                    CobbleClassLoader cl = this.isolationMap.computeIfAbsent(loader, rl -> {
                        return new CobbleClassLoader(this.getParent(), rl, this);
                    });
                    return cl.loadResourceClass(name, resolve);
                }
            }

            if (matchesAny(name, this.includePackages) && !matchesAny(name, this.excludePackages)) {
                try {
                    return findLocalClass(name, resolve);
                } catch (ClassNotFoundException ignored) {
                    // 本地未命中时继续使用父加载器。
                }
            }
            // ClassLoader.loadClass 在父加载器未命中时会回调 findClass。
            return super.loadClass(name, resolve);
        }
    }

    private boolean matchesAny(String name, Set<String> rules) {
        for (String rule : rules) {
            if (rule.indexOf('*') >= 0 || rule.indexOf('?') >= 0) {
                if (MatchUtils.matchWild(rule, name)) {
                    return true;
                }
            } else if (name.startsWith(rule)) {
                // 普通规则仅匹配完整包名、类名及其内部类。
                int length = rule.length();
                if (name.length() == length || rule.endsWith(".") || name.charAt(length) == '.' || name.charAt(length) == '$') {
                    return true;
                }
            }
        }
        return false;
    }

    private Class<?> loadResourceClass(String name, boolean resolve) throws ClassNotFoundException {
        synchronized (getClassLoadingLock(name)) {
            Class<?> loaded = findLoadedClass(name);
            if (loaded == null) {
                loaded = findClass(name);
            }
            if (resolve) {
                resolveClass(loaded);
            }
            return loaded;
        }
    }

    @Override
    protected Class<?> findClass(String className) throws ClassNotFoundException {
        String resource = className.replace(".", "/") + ".class";

        try {
            return findLocalClass(className, false);
        } catch (ClassNotFoundException ignored) {
        }

        try (InputStream inStream = super.getResourceAsStream(resource)) {
            if (inStream != null) {
                return innerLoadClass(className, resource, inStream);
            }
        } catch (IOException e2) {
            throw new ClassNotFoundException(className, e2);
        }

        return super.findClass(className);
    }

    private Class<?> findLocalClass(String className, boolean resolve) throws ClassNotFoundException {
        String resource = className.replace(".", "/") + ".class";
        try (InputStream inStream = this.resourceLoader.getResourceAsStream(resource)) {
            if (inStream != null) {
                Class<?> c = innerLoadClass(className, resource, inStream);
                if (resolve) {
                    this.resolveClass(c);
                }
                return c;
            }
        } catch (IOException e2) {
            throw new ClassNotFoundException(className, e2);
        }
        throw new ClassNotFoundException(className);
    }

    private Class<?> innerLoadClass(String className, String resource, InputStream inStream) throws IOException {
        int i = className.lastIndexOf('.');
        if (i != -1) {
            String pkgname = className.substring(0, i);
            Manifest man = this.resourceLoader.getManifest(resource);
            definePackageInternal(pkgname, man);
        }

        byte[] bs = inStream.readAllBytes();
        return this.defineClass(className, bs, 0, bs.length);
    }

    @Override
    protected URL findResource(String resource) {
        try {
            return this.resourceLoader.getResource(resource);
        } catch (IOException ignored) {
        }
        return null;
    }

    @Override
    public Enumeration<URL> findResources(String resource) throws IOException {
        List<URL> resources = this.resourceLoader.getResources(resource);
        return resources == null ? Collections.emptyEnumeration() : Collections.enumeration(resources);
    }

    @Override
    public InputStream getResourceAsStream(String resource) {
        try {
            InputStream local = this.resourceLoader.getResourceAsStream(resource);
            return local != null ? local : super.getResourceAsStream(resource);
        } catch (IOException ignored) {
            return null;
        }
    }

    /**
     * @return The absolute path of the native library.
     * @see ClassLoader#findLibrary(String)
     */
    @Override
    protected String findLibrary(String sLib) {
        try {
            File tempLib = findJarNativeEntry(sLib);
            if (tempLib != null) {
                return tempLib.getAbsolutePath();
            } else {
                return super.findLibrary(sLib);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Finds native library entry.
     * @param sLib Library name. For example for the library name "Native"
     * - Windows returns entry "Native.dll"
     * - Linux returns entry "libNative.so"
     * - Mac returns entry "libNative.jnilib" or "libNative.dylib"
     * (depending on Apple or Oracle JDK and/or JDK version)
     * @return Native library entry.
     */
    private File findJarNativeEntry(String sLib) throws IOException {
        String sName = System.mapLibraryName(sLib);
        return this.resourceLoader.scanOneResource(MatchType.Suffix, event -> {
            String entry = event.getName();
            if (!entry.equals(sName) && !entry.endsWith("/" + sName)) {
                return null;
            }

            // JVM 需要实际文件的绝对路径。只使用库文件名，不把归档内的路径带到临时目录。
            Path file = Files.createTempFile("cobble-", "-" + sName);
            file.toFile().deleteOnExit();
            try (InputStream in = event.getStream(); OutputStream out = Files.newOutputStream(file)) {
                in.transferTo(out);
            } catch (IOException e) {
                Files.deleteIfExists(file);
                throw e;
            }
            return file.toFile();
        }, new String[] { sName });
    }

    // Also called by VM to define Package for classes loaded from the CDS archive
    private void definePackageInternal(String pkgname, Manifest man) {
        if (getDefinedPackage(pkgname) == null) {
            try {
                if (man != null) {
                    definePackage(pkgname, man);
                } else {
                    definePackage(pkgname, null, null, null, null, null, null, null);
                }
            } catch (IllegalArgumentException iae) {
                // parallel-capable class loaders: re-verify in case of a
                // race condition
                if (getDefinedPackage(pkgname) == null) {
                    // Should never happen
                    throw new AssertionError("Cannot find package " + pkgname);
                }
            }
        }
    }

    /** 包目录的属性优先，未指定的属性沿用 Manifest 主属性。 */
    protected Package definePackage(String name, Manifest man) throws IllegalArgumentException {
        Attributes attributes = new Attributes(man.getMainAttributes());
        Attributes overrides = man.getAttributes(name.replace('.', '/') + "/");
        if (overrides != null) {
            attributes.putAll(overrides);
        }
        return definePackage(name, attributes.getValue(Attributes.Name.SPECIFICATION_TITLE), //
                attributes.getValue(Attributes.Name.SPECIFICATION_VERSION), attributes.getValue(Attributes.Name.SPECIFICATION_VENDOR), //
                attributes.getValue(Attributes.Name.IMPLEMENTATION_TITLE), attributes.getValue(Attributes.Name.IMPLEMENTATION_VERSION), //
                attributes.getValue(Attributes.Name.IMPLEMENTATION_VENDOR), null);
    }
}
