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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.hasor.cobble.loader.MatchType;
import net.hasor.cobble.loader.ScanEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ResourceProviderRegressionTests {
    @TempDir
    Path root;

    private Path write(String name, String content) throws IOException {
        Path file = root.resolve(name);
        Files.createDirectories(file.getParent());
        return Files.writeString(file, content);
    }

    @Test
    void pathMatchesFilesBelowNonMatchingParentDirectories() throws IOException {
        String file = "app/config/application.xml";
        write(file, "value");
        write("app/config/other.txt", "other");
        PathResourceLoader loader = new PathResourceLoader(root.toFile());
        assertEquals(List.of(file), loader.scanResources(MatchType.Suffix, ScanEvent::getName, new String[] { ".xml" }));
        assertEquals(file, loader.scanOneResource(MatchType.Match, ScanEvent::getName, new String[] { file }));
        assertEquals(file, loader.scanOneResource(MatchType.Prefix, ScanEvent::getName, new String[] { "app/config/app" }));
    }

    @Test
    void manifestComesFromTheFirstDirectoryContainingTheResource() throws IOException {
        write("first/META-INF/MANIFEST.MF", "Manifest-Version: 1.0\nImplementation-Title: first\n\n");
        write("second/META-INF/MANIFEST.MF", "Manifest-Version: 1.0\nImplementation-Title: second\n\n");
        write("first/shared.txt", "first");
        write("second/shared.txt", "second");
        write("second/other.txt", "other");
        PathResourceLoader loader = new PathResourceLoader(root.resolve("first").toFile());
        loader.addPath(root.resolve("second").toFile());
        assertEquals("first", loader.getManifest("shared.txt").getMainAttributes().getValue("Implementation-Title"));
        assertEquals("second", loader.getManifest("other.txt").getMainAttributes().getValue("Implementation-Title"));
        assertNull(loader.getManifest("absent.txt"));
    }

    @Test
    void prefixMatchesRelativeNamesAndPreservesTheResourceUri() throws IOException {
        Path file = write("static/js/main.js", "script");
        write("static/js/other.css", "style");
        write("other/js/main.js", "outside");
        PrefixResourceLoader loader = new PrefixResourceLoader(new PathResourceLoader(root.toFile()), "/static/");
        assertEquals(List.of("js/main.js"), loader.scanResources(MatchType.Suffix, ScanEvent::getName, new String[] { ".js" }));
        assertEquals("js/main.js", loader.scanOneResource(MatchType.Regex, ScanEvent::getName, new String[] { "^js/main\\.js$" }));
        assertEquals(file.toUri(), loader.scanOneResource(MatchType.ContainsAny, ScanEvent::getResource, new String[] { "main" }));
        assertEquals("js/main.js", loader.scanOneResource(MatchType.Match, ScanEvent::getName, new String[] { "/js/main.js" }));
    }

    @Test
    void prefixLimitsUnfilteredScansToItsRoot() throws IOException {
        write("static/index.html", "page");
        write("other/index.html", "outside");
        PrefixResourceLoader loader = new PrefixResourceLoader(new PathResourceLoader(root.toFile()), "static");
        assertEquals(List.of("index.html"), loader.scanResources(MatchType.None, ScanEvent::getName, new String[0]));
        assertEquals(List.of("index.html"), loader.scanResources(MatchType.Prefix, ScanEvent::getName, new String[0]));
    }

    @Test
    void slashPrefixActsAsTheResourceRoot() throws IOException {
        write("index.html", "page");
        PrefixResourceLoader loader = new PrefixResourceLoader(new PathResourceLoader(root.toFile()), "/");
        assertEquals("index.html", loader.scanOneResource(MatchType.Match, ScanEvent::getName, new String[] { "/index.html" }));
    }

    @Test
    void prefixedJarScansDoNotExposeTheRootAsAnEmptyName() throws Exception {
        Path jar = Path.of(getClass().getResource("/jars/app-1.jar").toURI());
        try (PrefixResourceLoader loader = new PrefixResourceLoader(new JarResourceLoader(jar.toFile()), "app/onlyjar")) {
            List<String> names = loader.scanResources(MatchType.None, ScanEvent::getName, new String[0]);
            assertEquals(List.of("FooOnlyJar.class", "FooOnlyJar.java"), names.stream().sorted().toList());
        }
    }

    @Test
    void exportsLimitManifestLookupToVisibleResources() throws IOException {
        write("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\n\n");
        write("app/visible.txt", "visible");
        write("other/hidden.txt", "outside");
        ExportResourceLoader loader = new ExportResourceLoader(new PathResourceLoader(root.toFile()));
        loader.addExport("app");
        assertNull(loader.getManifest("other/hidden.txt"));
        assertNotNull(loader.getManifest("app/visible.txt"));
    }

    @Test
    void exportsFilterActualResourceNamesForAllMatchTypes() throws IOException {
        write("app/visible.txt", "visible");
        write("application/other.txt", "outside");
        ExportResourceLoader loader = new ExportResourceLoader(new PathResourceLoader(root.toFile()));
        loader.addExport("app");
        assertEquals(List.of("app/visible.txt"), loader.scanResources(MatchType.None, ScanEvent::getName, new String[0]));
        assertEquals(List.of("app/visible.txt"), loader.scanResources(MatchType.Prefix, ScanEvent::getName, new String[] { "app" }));
        assertEquals("app/visible.txt", loader.scanOneResource(MatchType.Suffix, ScanEvent::getName, new String[] { ".txt" }));
    }

    @Test
    void exportAllDoesNotRequireAnExplicitExportPath() throws IOException {
        write("app.txt", "content");
        ExportResourceLoader loader = new ExportResourceLoader(new PathResourceLoader(root.toFile()));
        loader.setExportAll(true);
        assertEquals("app.txt", loader.scanOneResource(MatchType.None, ScanEvent::getName, new String[0]));
        assertEquals(List.of("app.txt"), loader.scanResources(MatchType.None, ScanEvent::getName, new String[0]));
    }

    @Test
    void importsMatchFullDirectoryAndFileNames() throws IOException {
        write("app/visible.txt", "visible");
        write("application/other.txt", "outside");
        write("version.txt.bak", "backup");
        PathResourceLoader files = new PathResourceLoader(root.toFile());
        ImportResourceLoader loader = new ImportResourceLoader();
        loader.importResources("/app", files);
        loader.importResources("version.txt", files);
        assertFalse(loader.exist("application/other.txt"));
        assertNull(loader.getResource("version.txt.bak"));
        assertEquals(loader.getResource("app/visible.txt"), loader.getResource("/app/visible.txt"));
        assertEquals(List.of("app/visible.txt"), loader.scanResources(MatchType.None, ScanEvent::getName, new String[0]));
    }

    @Test
    void importsOnlyExposeTheNamesRegisteredForEachLoader() throws IOException {
        write("first/one.txt", "first");
        write("first/two.txt", "unlisted");
        write("second/one.txt", "unlisted");
        write("second/two.txt", "second");
        ImportResourceLoader loader = new ImportResourceLoader();
        loader.importResources(2, "one.txt", new PathResourceLoader(root.resolve("first").toFile()));
        loader.importResources(1, "two.txt", new PathResourceLoader(root.resolve("second").toFile()));
        assertEquals(List.of("two.txt", "one.txt"), loader.scanResources(MatchType.None, ScanEvent::getName, new String[0]));
        assertEquals("two.txt", loader.scanOneResource(MatchType.None, ScanEvent::getName, new String[0]));
    }

    @Test
    void duplicateImportsDoNotDuplicateScanCallbacks() throws IOException {
        write("app/main.txt", "main");
        PathResourceLoader files = new PathResourceLoader(root.toFile());
        ImportResourceLoader loader = new ImportResourceLoader();
        loader.importResources("app", files);
        loader.importResources("app/main.txt", files);
        assertEquals(1, loader.getResources("app/main.txt").size());
        AtomicInteger visits = new AtomicInteger();
        assertEquals(List.of("app/main.txt"), loader.scanResources(MatchType.None, uri -> {
            visits.incrementAndGet();
            return true;
        }, ScanEvent::getName, new String[0]));
        assertEquals(1, visits.get());
    }

    @Test
    void scansFollowImportOrderForSameNameInMultipleLoaders() throws IOException {
        Path first = write("first/main.txt", "first");
        Path second = write("second/main.txt", "second");
        ImportResourceLoader loader = new ImportResourceLoader();
        PathResourceLoader fallback = new PathResourceLoader(first.getParent().toFile());
        loader.importResources(10, fallback);
        loader.importResources(20, "main.txt", fallback);
        loader.importResources(1, new PathResourceLoader(second.getParent().toFile()));
        assertEquals(List.of(second.toUri(), first.toUri()), loader.scanResources(MatchType.None, ScanEvent::getResource, new String[0]));
        assertEquals(second.toUri(), loader.scanOneResource(MatchType.None, ScanEvent::getResource, new String[0]));
        assertEquals(2, loader.getResources("main.txt").size());
    }

    @Test
    void failedEnumerationClosesStreamsFromEarlierLoaders() throws IOException {
        Path file = write("readme.txt", "content");
        try (InputStream stream = Files.newInputStream(file)) {
            PathResourceLoader first = new PathResourceLoader() {
                @Override
                public List<InputStream> getResourcesAsStream(String resource) {
                    return List.of(stream);
                }
            };
            PathResourceLoader second = new PathResourceLoader() {
                @Override
                public List<InputStream> getResourcesAsStream(String resource) throws IOException {
                    throw new IOException("Cannot open " + resource);
                }
            };
            MultiResourceLoader loader = new MultiResourceLoader(first, second);
            assertThrows(IOException.class, () -> loader.getResourcesAsStream("readme.txt"));
            assertThrows(IOException.class, stream::read);
        }
    }
}
