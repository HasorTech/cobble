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
import java.util.List;
import java.util.function.Predicate;
import java.util.jar.Manifest;
import net.hasor.cobble.loader.*;

/**
 * Presents a prefixed resource directory as a resource loader root.
 * @author 赵永春 (zyc@hasor.net)
 * @version : 2026-06-16
 */
public class PrefixResourceLoader extends AbstractResourceLoader {
    private final ResourceLoader resourceLoader;
    private final String         prefix;

    public PrefixResourceLoader(ResourceLoader resourceLoader, String prefix) {
        this.resourceLoader = resourceLoader;
        this.prefix = formatPrefix(prefix);
    }

    private static String formatPrefix(String prefix) {
        if (prefix == null || prefix.isEmpty()) {
            return "";
        }
        prefix = relativeName(prefix.replace('\\', '/'));
        if (!prefix.isEmpty() && !prefix.endsWith("/")) {
            prefix = prefix + "/";
        }
        return prefix;
    }

    private String withPrefix(String resource) {
        return this.prefix + relativeName(resource);
    }

    private static String relativeName(String resource) {
        if (resource == null || resource.isEmpty()) {
            return "";
        }
        while (resource.startsWith("/")) {
            resource = resource.substring(1);
        }
        return resource;
    }

    @Override
    public <T> List<T> scanResources(MatchType matchType, Predicate<URI> matcher, Scanner<T> scanner, String[] scanPaths) throws IOException {
        scanPaths = relativePaths(matchType, scanPaths);
        if (this.prefix.isEmpty()) {
            return this.resourceLoader.scanResources(matchType, matcher, scanner, scanPaths);
        }
        return this.resourceLoader.scanResources(MatchType.Prefix, matcher, relativeScanner(matchType, scanner, scanPaths), new String[] { this.prefix });
    }

    @Override
    public <T> T scanOneResource(MatchType matchType, Predicate<URI> matcher, Scanner<T> scanner, String[] scanPaths) throws IOException {
        scanPaths = relativePaths(matchType, scanPaths);
        if (this.prefix.isEmpty()) {
            return this.resourceLoader.scanOneResource(matchType, matcher, scanner, scanPaths);
        }
        return this.resourceLoader.scanOneResource(MatchType.Prefix, matcher, relativeScanner(matchType, scanner, scanPaths), new String[] { this.prefix });
    }

    private static String[] relativePaths(MatchType matchType, String[] scanPaths) {
        if (scanPaths == null) {
            return new String[0];
        }
        if (matchType == MatchType.Match || matchType == MatchType.Prefix) {
            scanPaths = scanPaths.clone();
            for (int i = 0; i < scanPaths.length; i++) {
                scanPaths[i] = relativeName(scanPaths[i]);
            }
        }
        return scanPaths;
    }

    private <T> Scanner<T> relativeScanner(MatchType matchType, Scanner<T> scanner, String[] scanPaths) {
        Predicate<String>[] tests = buildPredicate(matchType, scanPaths, name -> name);
        return event -> {
            String name = event.getName().substring(this.prefix.length());
            if (name.isEmpty()) {
                return null;
            }
            boolean matched = tests.length == 0;
            for (Predicate<String> test : tests) {
                if (test.test(name)) {
                    matched = true;
                    break;
                }
            }
            return matched ? scanner.found(new ScanEvent(name, event.getSize(), event.getResource(), event::getStream)) : null;
        };
    }

    @Override
    public URL getResource(String resource) throws IOException {
        return this.resourceLoader.getResource(withPrefix(resource));
    }

    @Override
    public InputStream getResourceAsStream(String resource) throws IOException {
        return this.resourceLoader.getResourceAsStream(withPrefix(resource));
    }

    @Override
    public long getResourceSize(String resource) throws IOException {
        return this.resourceLoader.getResourceSize(withPrefix(resource));
    }

    @Override
    public List<URL> getResources(String resource) throws IOException {
        return this.resourceLoader.getResources(withPrefix(resource));
    }

    @Override
    public List<InputStream> getResourcesAsStream(String resource) throws IOException {
        return this.resourceLoader.getResourcesAsStream(withPrefix(resource));
    }

    @Override
    public boolean exist(String resource) {
        return this.resourceLoader.exist(withPrefix(resource));
    }

    @Override
    public Manifest getManifest(String resource) throws IOException {
        return this.resourceLoader.getManifest(withPrefix(resource));
    }

    @Override
    public void close() throws IOException {
        this.resourceLoader.close();
    }
}
