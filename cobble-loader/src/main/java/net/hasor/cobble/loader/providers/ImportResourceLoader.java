/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.loader.providers;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.jar.Manifest;
import net.hasor.cobble.loader.AbstractResourceLoader;
import net.hasor.cobble.loader.MatchType;
import net.hasor.cobble.loader.ResourceLoader;
import net.hasor.cobble.loader.Scanner;

/**
 * 允许将 ResourceLoader 的中的一部分资源设置为 '可见'，并将不同的 ResourceLoader 之间 '可见' 部分汇聚为一个新的 ResourceLoader。
 * --
 * -- ExportResourceLoader 强调的是对外部分可见、ImportResourceLoader 强调的是按需汇聚。
 * @author 赵永春 (zyc@hasor.net)
 * @version : 2021-10-10
 */
public class ImportResourceLoader extends AbstractResourceLoader implements MergedLoader {

    private final Map<String, List<LoaderWrap>> packageLoaders;

    public ImportResourceLoader() {
        this.packageLoaders = new ConcurrentHashMap<>();
    }

    /** 仅导入 SPI 描述文件和实现类。成功返回 true 时由本加载器接管源加载器的关闭。 */
    public boolean importServices(String servicePrefix, ResourceLoader loader) throws IOException {
        Set<String> resources = serviceResources(servicePrefix, loader);
        synchronized (this) {
            // 先查重再导入，避免冲突时留下部分可见的 SPI。
            for (String path : resources) {
                if (!path.endsWith(".class") || path.startsWith("META-INF/")) {
                    continue;
                }
                for (LoaderWrap source : this.packageLoaders.getOrDefault(path, Collections.emptyList())) {
                    if (source.loader != loader) {
                        String name = path.substring(0, path.length() - ".class".length()).replace('/', '.');
                        throw new IOException("Duplicate provider " + name + " in " + source.loader.getResource(path) + " and " + loader.getResource(path));
                    }
                }
            }
            for (String path : resources) {
                importResources(path, loader);
            }
        }
        return !resources.isEmpty();
    }

    /** import all path */
    public void importResources(ResourceLoader loader) {
        this.importResources(0, "", loader);
    }

    /** import all path */
    public void importResources(int order, ResourceLoader loader) {
        this.importResources(order, "", loader);
    }

    /** import specified path or resource */
    public void importResources(String importPath, ResourceLoader loader) {
        this.importResources(0, importPath, loader);
    }

    /** import specified path or resource */
    public synchronized void importResources(int order, String importPath, ResourceLoader loader) {
        importPath = pathOrResource(importPath);
        List<LoaderWrap> loaders = this.packageLoaders.computeIfAbsent(importPath, s -> new ArrayList<>());
        LoaderWrap wrap = new LoaderWrap(order, loader);
        if (!loaders.contains(wrap)) {
            loaders.add(wrap);
        }
    }

    private static String pathOrResource(String dirPath) {
        dirPath = dirPath.replace("\\", "/");
        if (!dirPath.isEmpty() && dirPath.charAt(0) == '/') {
            dirPath = dirPath.substring(1);
        }
        return dirPath;
    }

    public Set<String> getAllPackages() {
        return this.packageLoaders.keySet();
    }

    protected Iterator<LoaderWrap> getAllLoader() {
        Map<Integer, Set<LoaderWrap>> byOrder = new TreeMap<>();
        for (List<LoaderWrap> loaders : this.packageLoaders.values()) {
            for (LoaderWrap wrap : loaders) {
                byOrder.computeIfAbsent(wrap.order, key -> new LinkedHashSet<>()).add(wrap);
            }
        }
        return byOrder.values().stream().flatMap(Collection::stream).iterator();
    }

    private static boolean matchesImport(String path, String resource) {
        if (path.isEmpty() || path.equals(resource)) {
            return true;
        }
        return resource.startsWith(path) && (path.endsWith("/") || resource.charAt(path.length()) == '/');
    }

    protected Iterator<LoaderWrap> getLoader(String resource) {
        String name = pathOrResource(resource);
        List<LoaderWrap> loaders = new ArrayList<>();
        this.packageLoaders.forEach((path, registered) -> {
            if (name.isEmpty() || matchesImport(path, name)) {
                loaders.addAll(registered);
            }
        });
        Collections.sort(loaders);
        return new LinkedHashSet<>(loaders).iterator();
    }

    @Override
    public ResourceLoader findLoader(String resource) {
        Iterator<LoaderWrap> loaders = getLoader(resource);
        while (loaders.hasNext()) {
            LoaderWrap wrap = loaders.next();
            if (wrap.loader.exist(resource)) {
                return wrap.loader;
            }
        }
        return null;
    }

    private <T> Scanner<T> scannerProxy(LoaderWrap source, Scanner<T> scanner) {
        Map<String, Integer> imports = new HashMap<>();
        this.packageLoaders.forEach((path, registered) -> {
            int index = registered.indexOf(source);
            if (index >= 0) {
                imports.put(path, registered.get(index).order);
            }
        });
        return event -> {
            // 导入范围重叠时，同一加载器仅按最先匹配的优先级回调一次。
            boolean matched = false;
            for (Map.Entry<String, Integer> entry : imports.entrySet()) {
                if (matchesImport(entry.getKey(), event.getName())) {
                    if (entry.getValue() < source.order) {
                        return null;
                    }
                    if (entry.getValue() == source.order) {
                        matched = true;
                    }
                }
            }
            return matched ? scanner.found(event) : null;
        };
    }

    @Override
    public <T> List<T> scanResources(MatchType matchType, Predicate<URI> matcher, Scanner<T> scanner, String[] scanPaths) throws IOException {
        Iterator<LoaderWrap> loaders = getAllLoader();
        List<T> result = new ArrayList<>();

        while (loaders.hasNext()) {
            LoaderWrap loader = loaders.next();
            List<T> foundResources = loader.loader.scanResources(matchType, matcher, scannerProxy(loader, scanner), scanPaths);
            if (foundResources != null) {
                result.addAll(foundResources);
            }
        }
        return result;
    }

    @Override
    public <T> T scanOneResource(MatchType matchType, Predicate<URI> matcher, Scanner<T> scanner, String[] scanPaths) throws IOException {
        Iterator<LoaderWrap> loaders = getAllLoader();
        while (loaders.hasNext()) {
            LoaderWrap loader = loaders.next();
            T result = loader.loader.scanOneResource(matchType, matcher, scannerProxy(loader, scanner), scanPaths);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    @Override
    public URL getResource(String resource) throws IOException {
        Iterator<LoaderWrap> loaders = getLoader(resource);
        while (loaders.hasNext()) {
            URL resourceURL = loaders.next().loader.getResource(resource);
            if (resourceURL != null) {
                return resourceURL;
            }
        }
        return null;
    }

    @Override
    public InputStream getResourceAsStream(String resource) throws IOException {
        Iterator<LoaderWrap> loaders = getLoader(resource);
        while (loaders.hasNext()) {
            InputStream resourceStream = loaders.next().loader.getResourceAsStream(resource);
            if (resourceStream != null) {
                return resourceStream;
            }
        }
        return null;
    }

    @Override
    public long getResourceSize(String resource) throws IOException {
        Iterator<LoaderWrap> loaders = getLoader(resource);
        while (loaders.hasNext()) {
            ResourceLoader loader = loaders.next().loader;
            try (InputStream resourceStream = loader.getResourceAsStream(resource)) {
                if (resourceStream != null) {
                    return loader.getResourceSize(resource);
                }
            }
        }
        return -1;
    }

    @Override
    public List<URL> getResources(String resource) throws IOException {
        List<URL> result = new ArrayList<>();
        Iterator<LoaderWrap> loaders = getLoader(resource);
        while (loaders.hasNext()) {
            List<URL> resourceURLs = loaders.next().loader.getResources(resource);
            if (resourceURLs != null && !resourceURLs.isEmpty()) {
                result.addAll(resourceURLs);
            }
        }
        return result;
    }

    @Override
    public List<InputStream> getResourcesAsStream(String resource) throws IOException {
        return ResourceStreams.collect(result -> {
            Iterator<LoaderWrap> loaders = getLoader(resource);
            while (loaders.hasNext()) {
                List<InputStream> resourceStreams = loaders.next().loader.getResourcesAsStream(resource);
                if (resourceStreams != null && !resourceStreams.isEmpty()) {
                    result.addAll(resourceStreams);
                }
            }
        });
    }

    @Override
    public boolean exist(String resource) {
        Iterator<LoaderWrap> loaders = getLoader(resource);
        while (loaders.hasNext()) {
            boolean result = loaders.next().loader.exist(resource);
            if (result) {
                return true;
            }
        }
        return false;
    }

    protected static class LoaderWrap implements Comparable<LoaderWrap> {
        int order;
        final ResourceLoader loader;

        public LoaderWrap(int order, ResourceLoader loader) {
            this.order = order;
            this.loader = loader;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof LoaderWrap other && Objects.equals(other.loader, this.loader);
        }

        @Override
        public int hashCode() {
            return this.loader.hashCode();
        }

        @Override
        public String toString() {
            return "{" + "order=" + order + ", loader=" + loader + '}';
        }

        @Override
        public int compareTo(LoaderWrap o) {
            return Integer.compare(this.order, o.order);
        }
    }

    @Override
    public Manifest getManifest(String resource) throws IOException {
        ResourceLoader loader = findLoader(resource);
        return loader == null ? null : loader.getManifest(resource);
    }

    @Override
    public void close() throws IOException {
        IOException closeError = null;
        Set<ResourceLoader> loaders = new LinkedHashSet<>();
        Iterator<LoaderWrap> allLoader = getAllLoader();
        while (allLoader.hasNext()) {
            loaders.add(allLoader.next().loader);
        }
        for (ResourceLoader loader : loaders) {
            try {
                loader.close();
            } catch (IOException e) {
                if (closeError == null) {
                    closeError = e;
                } else {
                    closeError.addSuppressed(e);
                }
            }
        }
        if (closeError != null) {
            throw closeError;
        }
    }
}
