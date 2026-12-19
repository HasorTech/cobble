/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.loader;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Loader 基类
 * @author 赵永春 (zyc@hasor.net)
 * @version : 2021-09-29
 */
public abstract class AbstractResourceLoader implements ResourceLoader {
    private static final String SERVICES = "META-INF/services/";

    @Override
    public Map<String, Set<String>> scanServices(String servicePrefix) throws IOException {
        Map<String, Set<String>> services = new LinkedHashMap<>();
        String prefix = SERVICES + Objects.requireNonNull(servicePrefix, "servicePrefix");
        scanResources(MatchType.Prefix, event -> {
            String service = event.getName().substring(SERVICES.length());
            if (service.contains("/")) {
                return null;
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(event.getStream(), StandardCharsets.UTF_8))) {
                for (String line; (line = reader.readLine()) != null; ) {
                    int comment = line.indexOf('#');
                    String provider = (comment < 0 ? line : line.substring(0, comment)).trim();
                    if (provider.isEmpty()) {
                        continue;
                    }
                    services.computeIfAbsent(service, key -> new LinkedHashSet<>()).add(provider);
                }
            }
            return null;
        }, new String[] { prefix });
        return services;
    }

    protected static Set<String> serviceResources(String servicePrefix, ResourceLoader loader) throws IOException {
        Set<String> resources = new LinkedHashSet<>();
        for (var entry : loader.scanServices(servicePrefix).entrySet()) {
            resources.add(SERVICES + entry.getKey());
            for (String provider : entry.getValue()) {
                if (provider.indexOf('/') >= 0 || provider.indexOf('\\') >= 0 || provider.startsWith(".")) {
                    throw new IOException("Invalid SPI resource path: " + provider);
                }
                resources.add(provider.replace('.', '/') + ".class");
            }
        }
        return resources;
    }

    public <T> List<T> scanResources(MatchType matchType, Scanner<T> scanner, String[] scanPaths) throws IOException {
        return this.scanResources(matchType, t -> true, scanner, scanPaths);
    }

    public <T> T scanOneResource(MatchType matchType, Scanner<T> scanner, String[] scanPaths) throws IOException {
        return this.scanOneResource(matchType, t -> true, scanner, scanPaths);
    }

    protected <T> Predicate<T>[] buildPredicate(MatchType matchType, String[] scanPaths, Function<T, String> nameFunc) {
        if (matchType == null) {
            throw new IllegalStateException("missing matchType.");
        }
        Predicate<T>[] tests = new Predicate[scanPaths.length];
        for (int i = 0; i < scanPaths.length; i++) {
            final String matchExpr = scanPaths[i];
            tests[i] = switch (matchType) {
                case None -> e -> true;
                case Match -> e -> nameFunc.apply(e).equals(matchExpr);
                case Regex -> e -> nameFunc.apply(e).matches(matchExpr);
                case ContainsAny -> e -> nameFunc.apply(e).contains(matchExpr);
                case Prefix -> e -> nameFunc.apply(e).startsWith(matchExpr);
                case Suffix -> e -> nameFunc.apply(e).endsWith(matchExpr);
                default -> e -> false;
            };
        }
        return tests;
    }

    @Override
    public CobbleClassLoader toClassLoader(ClassLoader parent) {
        return new CobbleClassLoader(parent, this);
    }

    @Override
    public void close() throws IOException {
        // no-op
    }
}
