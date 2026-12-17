/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.loader.providers;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Predicate;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import net.hasor.cobble.ClassUtils;
import net.hasor.cobble.ExceptionUtils;
import net.hasor.cobble.StringUtils;
import net.hasor.cobble.SystemUtils;
import net.hasor.cobble.function.ESupplier;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.*;
import net.hasor.cobble.loader.Scanner;
import net.hasor.cobble.logging.Logger;
import static net.hasor.cobble.loader.jar.JarFile.getEntryUrl;

/**
 * 用于创建一个可以从 classpath 中获取资源的 ResourceLoader
 * @author 赵永春 (zyc@hasor.net)
 * @version : 2021-10-10
 */
public class ClassPathResourceLoader extends AbstractResourceLoader {
    private static final Logger         logger    = Logger.getLogger(ClassPathResourceLoader.class);
    public static        ResourceLoader INSTANCE  = new ClassPathResourceLoader();
    private final        ClassLoader    classLoader;
    private final        List<URL>      classpath;
    private final        String[]       ZIP_TYPES = new String[] { ".jar", ".JAR", ".zip", ".ZIP" };

    public ClassPathResourceLoader() {
        this.classLoader = Thread.currentThread().getContextClassLoader();
        this.classpath = getClassPath(this.classLoader);
    }

    public ClassPathResourceLoader(ClassLoader parent) {
        this.classLoader = Objects.requireNonNull(parent);
        this.classpath = getClassPath(this.classLoader);
    }

    public ClassLoader getClassLoader() {
        return this.classLoader;
    }

    /** 获取ClassPath路径 */
    protected List<URL> getClassPath(ClassLoader classLoader) {
        return ClassUtils.getClassPath(classLoader);
    }

    private String formatResourcePath(String resourcePath) {
        if (StringUtils.isBlank(resourcePath)) {
            return "";
        }
        resourcePath = resourcePath.replaceAll("/{2}", "/");
        if (resourcePath.charAt(0) == '/') {
            resourcePath = resourcePath.substring(1);
        }
        return resourcePath;
    }

    private void checkScanPaths(MatchType matchType, String[] scanPaths) {
        if (matchType == null || matchType == MatchType.None) {
            throw new IllegalArgumentException("ClassPathResourceLoader scan requires a bounded match type.");
        }
        if (scanPaths == null || scanPaths.length == 0) {
            throw new IllegalArgumentException("ClassPathResourceLoader scan requires at least one scan path.");
        }
        for (String scanPath : scanPaths) {
            String path = formatResourcePath(scanPath);
            if (StringUtils.isBlank(path) || ".".equals(path)) {
                throw new IllegalArgumentException("ClassPathResourceLoader scan path cannot be root.");
            }
        }
    }

    @Override
    public URL getResource(String resource) throws IOException {
        return this.classLoader.getResource(formatResourcePath(resource));
    }

    @Override
    public InputStream getResourceAsStream(String resource) {
        return this.classLoader.getResourceAsStream(formatResourcePath(resource));
    }

    @Override
    public long getResourceSize(String resource) throws IOException {
        return -1;
    }

    @Override
    public List<URL> getResources(String resource) throws IOException {
        resource = formatResourcePath(resource);
        List<URL> urls = new ArrayList<>();
        Enumeration<URL> urlEnumeration = this.classLoader.getResources(resource);
        while (urlEnumeration.hasMoreElements()) {
            URL url = urlEnumeration.nextElement();
            if (url != null) {
                urls.add(url);
            }
        }
        return urls;
    }

    @Override
    public List<InputStream> getResourcesAsStream(String resource) throws IOException {
        Enumeration<URL> urls = this.classLoader.getResources(formatResourcePath(resource));
        return ResourceStreams.collect(result -> {
            while (urls.hasMoreElements()) {
                URL url = urls.nextElement();
                InputStream in = url == null ? null : url.openStream();
                if (in != null) {
                    result.add(in);
                }
            }
        });
    }

    @Override
    public boolean exist(String resource) {
        return this.classLoader.getResource(formatResourcePath(resource)) != null;
    }

    @Override
    public <T> List<T> scanResources(MatchType matchType, Predicate<URI> matcher, Scanner<T> scanner, String[] scanPaths) throws IOException {
        return scan(matchType, matcher, scanner, scanPaths, false);
    }

    @Override
    public <T> T scanOneResource(MatchType matchType, Predicate<URI> matcher, Scanner<T> scanner, String[] scanPaths) throws IOException {
        List<T> result = scan(matchType, matcher, scanner, scanPaths, true);
        return result.isEmpty() ? null : result.get(0);
    }

    private <T> List<T> scan(MatchType matchType, Predicate<URI> matcher, Scanner<T> scanner, String[] scanPaths, boolean matchOnce) throws IOException {
        checkScanPaths(matchType, scanPaths);
        Predicate<String>[] tests = buildPredicate(matchType, scanPaths, s -> s);
        List<T> result = new ArrayList<>();
        for (URL url : this.classpath) {
            try {
                if (!matcher.test(url.toURI())) {
                    continue;
                }
            } catch (URISyntaxException e) {
                logger.error("cannot convert URL to URI jar (" + url + ") " + e.getMessage(), e);
                throw ExceptionUtils.toRuntime(e);
            }

            String protocol = url.getProtocol();
            if (protocol.equals("file")) {
                File contextDir = FileUtils.toFile(url);
                if (contextDir == null || !contextDir.exists()) {
                    continue;
                }

                if (contextDir.isDirectory()) {
                    dirScan(result, contextDir, contextDir, tests, scanner, matchOnce);
                } else {
                    String jarName = contextDir.getName();
                    if (!StringUtils.endsWithAny(jarName, ZIP_TYPES)) {
                        continue;
                    }

                    JarFile jarFile;
                    try {
                        jarFile = matchOnce ? new JarFile(contextDir) : new net.hasor.cobble.loader.jar.JarFile(contextDir);
                    } catch (Exception e) {
                        logger.error("cannot open jar (" + jarName + ") " + e.getMessage(), e);
                        continue;
                    }
                    try (jarFile) {
                        URL jarRoot = new URL("jar:" + url.toExternalForm().replace("!/", "%21/") + "!/");
                        jarScan(result, jarFile, jarRoot, "", tests, scanner, matchOnce);
                    }
                }
            } else if (protocol.equals("jar")) {
                JarURLConnection connection = (JarURLConnection) url.openConnection();
                connection.setUseCaches(false);
                try (JarFile jarFile = connection.getJarFile()) {
                    String prefix = connection.getEntryName();
                    jarScan(result, jarFile, new URL(url, "/"), prefix == null ? "" : prefix, tests, scanner, matchOnce);
                }
            }

            if (matchOnce && !result.isEmpty()) {
                break;
            }
        }
        return result;
    }

    private static <T> void jarScan(List<T> result, JarFile jarFile, URL jarRoot, String prefix, Predicate<String>[] tests, Scanner<T> scanner, boolean matchOnce) throws IOException {
        Iterator<JarEntry> zipEntry = jarFile.stream().iterator();
        while (zipEntry.hasNext()) {
            JarEntry entry = zipEntry.next();
            if (!entry.getName().startsWith(prefix)) {
                continue;
            }
            String name = entry.getName().substring(prefix.length());
            if (name.isEmpty() || !testFound(name, tests)) {
                continue;
            }

            URL resource = getEntryUrl(jarRoot, entry);
            // Scanners may retain the event or its stream after the scan closes the archive.
            ESupplier<InputStream, IOException> inputStream = () -> {
                URLConnection connection = resource.openConnection();
                connection.setUseCaches(false);
                return connection.getInputStream();
            };
            try {
                T res = scanner.found(new ScanEvent(name, entry.getSize(), resource.toURI(), inputStream));
                if (res != null) {
                    result.add(res);
                    if (matchOnce) {
                        return;
                    }
                }
            } catch (URISyntaxException e) {
                throw new IOException("Invalid jar entry URL " + resource, e);
            }
        }
    }

    private static <T> void dirScan(List<T> result, File contextDir, File curFile, Predicate<String>[] testDir, Scanner<T> scanner, boolean matchOnce) throws IOException {
        if (matchOnce && !result.isEmpty()) {
            return;
        }
        File[] listFiles = curFile.listFiles();
        if (listFiles == null) {
            return;
        }

        for (File fileItem : listFiles) {
            if (matchOnce && !result.isEmpty()) {
                return;
            }
            if (fileItem.isHidden() || !fileItem.exists()) {
                continue;
            }
            if (fileItem.isDirectory()) {
                dirScan(result, contextDir, fileItem, testDir, scanner, matchOnce);
                continue;
            }

            String resourceName = fileItem.getAbsolutePath().substring(contextDir.getAbsolutePath().length() + 1);
            if (SystemUtils.isWindows()) {
                resourceName = StringUtils.replace(resourceName, File.separator, "/");
            }

            if (!testFound(resourceName, testDir)) {
                continue;
            }
            ESupplier<InputStream, IOException> inputStream = () -> {
                if (fileItem.canRead()) {
                    return Files.newInputStream(fileItem.toPath());
                } else {
                    throw new IOException("file cannot be read :" + fileItem);
                }
            };

            T res = scanner.found(new ScanEvent(resourceName, fileItem.length(), fileItem.toURI(), inputStream));
            if (res != null) {
                result.add(res);
            }
        }
    }

    private static boolean testFound(String entry, Predicate<String>[] dirTest) {
        if (dirTest == null || dirTest.length == 0) {
            return true;
        } else {
            for (Predicate<String> predicate : dirTest) {
                if (predicate.test(entry)) {
                    return true;
                }
            }
            return false;
        }
    }

    @Override
    public Manifest getManifest(String resource) throws IOException {
        String name = formatResourcePath(resource);
        if (name.isEmpty()) {
            return null;
        }
        URL url = this.classLoader.getResource(name);
        if (url == null) {
            return null;
        }
        if ("jar".equals(url.getProtocol())) {
            JarURLConnection connection = (JarURLConnection) url.openConnection();
            connection.setUseCaches(false);
            try (JarFile jarFile = connection.getJarFile()) {
                return jarFile.getManifest();
            }
        }
        if ("file".equals(url.getProtocol())) {
            Path file = FileUtils.toFile(url).toPath();
            Path relative = Path.of(name);
            if (!file.endsWith(relative)) {
                return null;
            }
            for (int i = 0; i < relative.getNameCount(); i++) {
                file = file.getParent();
            }
            Path manifest = file.resolve(JarFile.MANIFEST_NAME);
            if (Files.isRegularFile(manifest)) {
                try (InputStream input = Files.newInputStream(manifest)) {
                    return new Manifest(input);
                }
            }
        }
        return null;
    }
}
