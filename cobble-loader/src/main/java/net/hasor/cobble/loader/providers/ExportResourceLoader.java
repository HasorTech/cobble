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
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.jar.Manifest;
import net.hasor.cobble.loader.AbstractResourceLoader;
import net.hasor.cobble.loader.MatchType;
import net.hasor.cobble.loader.ResourceLoader;
import net.hasor.cobble.loader.Scanner;

/**
 * 仅允许将 ResourceLoader 的中的一部分资源设置为 '可见'
 * -- 与 ImportResourceLoader 不同的是 ExportResourceLoader 是对某个特定 ResourceLoader 的增强。
 * -- 可以通过 setExportAll 方法开放所有资源被访问。
 * @author 赵永春 (zyc@hasor.net)
 * @version : 2021-10-10
 */
public class ExportResourceLoader extends AbstractResourceLoader {
    private       boolean        exportAll     = false;
    private final Set<String>    exportPathSet = new HashSet<>();
    private final ResourceLoader resourceLoader;

    public ExportResourceLoader(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    public boolean isExportAll() {
        return this.exportAll;
    }

    public void setExportAll(boolean exportAll) {
        this.exportAll = exportAll;
    }

    /** 仅导出匹配的 SPI 描述文件和实现类，保留已有导出规则。 */
    public boolean exportServices(String servicePrefix) throws IOException {
        Set<String> resources = serviceResources(servicePrefix, this.resourceLoader);
        this.exportPathSet.addAll(resources);
        return !resources.isEmpty();
    }

    public void addExport(String exportResources) {
        if (exportResources != null && exportResources.length() > 0) {
            if (exportResources.charAt(exportResources.length() - 1) != '/') {
                exportResources = exportResources + '/';
            }
            this.exportPathSet.add(fmtDirPath(exportResources));
        }
    }

    public Set<String> getExportSet() {
        return this.exportPathSet;
    }

    private static String fmtDirPath(String dirPath) {
        if (dirPath.startsWith("/")) {
            dirPath = dirPath.substring(1);
        }
        // Looking for org/codehaus/werkflow/personality/basic/../common/core-idioms.xml
        //                                               |    i  |
        //                                               +-------+ remove
        int i = dirPath.indexOf("/..");
        // Can't be at the beginning because we have no root to refer to so we start at 1.
        if (i > 0) {
            int j = dirPath.lastIndexOf("/", i - 1);
            if (j >= 0) {
                dirPath = dirPath.substring(0, j) + dirPath.substring(i + 3);
            }
        }

        int j = dirPath.lastIndexOf("/");
        if (j > 0) {
            dirPath = dirPath.substring(0, j);
        }

        dirPath = dirPath.replace("\\", "/");
        if (!dirPath.isEmpty() && dirPath.charAt(0) == '/') {
            dirPath = dirPath.substring(1);
        }
        return dirPath;
    }

    protected boolean testPath(String dirPath) {
        if (this.exportAll) {
            return true;
        } else if (this.exportPathSet.isEmpty()) {
            return false;
        }

        if (this.exportPathSet.contains(dirPath.startsWith("/") ? dirPath.substring(1) : dirPath)) {
            return true;
        }
        dirPath = fmtDirPath(dirPath);
        if (this.exportPathSet.contains(dirPath)) {
            return true;
        }
        int index = dirPath.length();
        while (true) {
            index = dirPath.lastIndexOf("/", index);
            if (index == -1) {
                break;
            }
            dirPath = dirPath.substring(0, index);
            if (this.exportPathSet.contains(dirPath)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public <T> List<T> scanResources(MatchType matchType, Predicate<URI> matcher, Scanner<T> scanner, String[] scanPaths) throws IOException {
        if (!this.exportAll && this.exportPathSet.isEmpty()) {
            return Collections.emptyList();
        }
        if (!this.exportAll && scanPaths.length == 0) {
            matchType = MatchType.Prefix;
            scanPaths = this.exportPathSet.toArray(new String[0]);
        }
        return this.resourceLoader.scanResources(matchType, matcher, event -> testPath(event.getName()) ? scanner.found(event) : null, scanPaths);
    }

    @Override
    public <T> T scanOneResource(MatchType matchType, Predicate<URI> matcher, Scanner<T> scanner, String[] scanPaths) throws IOException {
        if (!this.exportAll && this.exportPathSet.isEmpty()) {
            return null;
        }
        if (!this.exportAll && scanPaths.length == 0) {
            matchType = MatchType.Prefix;
            scanPaths = this.exportPathSet.toArray(new String[0]);
        }
        return this.resourceLoader.scanOneResource(matchType, matcher, event -> testPath(event.getName()) ? scanner.found(event) : null, scanPaths);
    }

    @Override
    public URL getResource(String resource) throws IOException {
        if (!testPath(resource)) {
            return null;
        }
        return this.resourceLoader.getResource(resource);
    }

    @Override
    public InputStream getResourceAsStream(String resource) throws IOException {
        if (!testPath(resource)) {
            return null;
        }
        return this.resourceLoader.getResourceAsStream(resource);
    }

    @Override
    public long getResourceSize(String resource) throws IOException {
        if (!testPath(resource)) {
            return -1;
        }
        return this.resourceLoader.getResourceSize(resource);
    }

    @Override
    public List<URL> getResources(String resource) throws IOException {
        if (!testPath(resource)) {
            return Collections.emptyList();
        }
        return this.resourceLoader.getResources(resource);
    }

    @Override
    public List<InputStream> getResourcesAsStream(String resource) throws IOException {
        if (!testPath(resource)) {
            return Collections.emptyList();
        }
        return this.resourceLoader.getResourcesAsStream(resource);
    }

    @Override
    public boolean exist(String resource) {
        if (!testPath(resource)) {
            return false;
        }
        return this.resourceLoader.exist(resource);
    }

    @Override
    public Manifest getManifest(String resource) throws IOException {
        return testPath(resource) ? this.resourceLoader.getManifest(resource) : null;
    }

    @Override
    public void close() throws IOException {
        this.resourceLoader.close();
    }
}
