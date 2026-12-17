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
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import net.hasor.cobble.loader.MatchType;
import net.hasor.cobble.loader.ScanEvent;
import net.hasor.cobble.loader.jar.JarFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class ArchiveResourceLoaderTests {
    private static final String RESOURCE = "docs/指南 + 50% #1?.txt";

    @TempDir
    Path tempDir;

    private Path createJar() throws IOException {
        Path archive = tempDir.resolve("example + 1.jar");
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        manifest.getMainAttributes().put(Attributes.Name.IMPLEMENTATION_TITLE, "archive");
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(archive), manifest)) {
            jar.putNextEntry(new JarEntry("docs/"));
            jar.closeEntry();
            for (String name : List.of("docs/a.txt", RESOURCE)) {
                jar.putNextEntry(new JarEntry(name));
                jar.write(name.getBytes(UTF_8));
                jar.closeEntry();
            }
        }
        return archive;
    }

    @Test
    void failedNestedSelectionClosesTheArchive() throws IOException {
        Path archive = createJar();
        AtomicReference<JarEntry> selected = new AtomicReference<>();
        IllegalArgumentException failure = new IllegalArgumentException("selection failed");
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> new JarResourceLoader(archive.toFile(), entry -> {
            if ("docs/a.txt".equals(entry.getName())) {
                selected.set(entry);
                throw failure;
            }
            return entry.isDirectory();
        }));
        assertSame(failure, thrown);
        assertThrows(IllegalStateException.class, selected.get()::getAttributes);
        assertArchiveReleased(archive);
    }

    @Test
    void malformedNestedJarClosesTheArchive() throws IOException {
        Path archive = tempDir.resolve("outer.jar");
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(archive))) {
            jar.putNextEntry(new JarEntry("classes/"));
            jar.closeEntry();
            JarEntry empty = new JarEntry("empty.jar");
            empty.setMethod(JarEntry.STORED);
            empty.setSize(0);
            empty.setCrc(0);
            jar.putNextEntry(empty);
            jar.closeEntry();
        }
        IOException thrown = assertThrows(IOException.class, () -> new JarResourceLoader(archive.toFile(), List.of("classes/", "empty.jar")));
        assertTrue(thrown.getMessage().contains("empty.jar"));
        assertArchiveReleased(archive);
    }

    private void assertArchiveReleased(Path archive) throws IOException {
        Path descriptors = Path.of("/proc/self/fd");
        if (Files.isDirectory(descriptors)) {
            try (var handles = Files.newDirectoryStream(descriptors, file -> Files.isRegularFile(file) && Files.isSameFile(file, archive))) {
                assertFalse(handles.iterator().hasNext(), "Archive is still open");
            }
        }
        Files.delete(archive);
    }

    @Test
    void manifestBelongsToTheJarContainingTheResource() throws Exception {
        try (JarResourceLoader loader = new JarResourceLoader(createJar().toFile())) {
            assertEquals(loader.getManifest(), loader.getManifest("docs/a.txt"));
            assertNull(loader.getManifest("missing.txt"));
        }
        Path nested = Path.of(getClass().getResource("/nested-jars/nested-package-all.jar").toURI());
        try (JarResourceLoader loader = new JarResourceLoader(nested.toFile(), List.of("app-1.jar", "app-2.zip"))) {
            assertEquals(loader.getManifest(), loader.getManifest("app-1.jar"));
            assertNotNull(loader.getManifest("app/onlyjar/FooOnlyJar.class"));
            assertNull(loader.getManifest("app/onlyzip/FooOnlyZip.class"));
        }
    }

    @Test
    void jarLookupAndScanPreserveTheCompleteEntryName() throws Exception {
        try (JarResourceLoader loader = new JarResourceLoader(createJar().toFile())) {
            URL url = loader.getResource(RESOURCE);
            try (InputStream input = url.openStream()) {
                assertEquals(RESOURCE, new String(input.readAllBytes(), UTF_8));
            }
            assertEquals(List.of(url), loader.getResources(RESOURCE));
            assertEquals(List.of(url.toURI()), loader.scanResources(MatchType.Match, ScanEvent::getResource, new String[] { RESOURCE }));
        }
    }

    @Test
    void classPathManifestIsResolvedForEachResource() throws Exception {
        Path classes = Files.createDirectory(tempDir.resolve("classes"));
        Files.createDirectory(classes.resolve("META-INF"));
        Files.writeString(classes.resolve("META-INF/MANIFEST.MF"), "Manifest-Version: 1.0\nImplementation-Title: classes\n");
        Files.writeString(classes.resolve("local.txt"), "local");
        URL[] urls = { classes.toUri().toURL(), createJar().toUri().toURL() };
        try (URLClassLoader classLoader = new URLClassLoader(urls, null)) {
            ClassPathResourceLoader loader = new ClassPathResourceLoader(classLoader);
            assertEquals("classes", loader.getManifest("local.txt").getMainAttributes().getValue(Attributes.Name.IMPLEMENTATION_TITLE));
            assertEquals("archive", loader.getManifest("docs/a.txt").getMainAttributes().getValue(Attributes.Name.IMPLEMENTATION_TITLE));
            assertNull(loader.getManifest("missing.txt"));
        }
    }

    @Test
    void classPathScanUsesTheJarDirectoryAsItsRoot() throws Exception {
        URL root = new URL("jar:" + createJar().toUri().toURL() + "!/docs/");
        try (URLClassLoader classLoader = new URLClassLoader(new URL[] { root }, null)) {
            ClassPathResourceLoader loader = new ClassPathResourceLoader(classLoader);
            assertNotNull(loader.getResource("a.txt"));
            try (InputStream input = loader.scanOneResource(MatchType.Match, ScanEvent::getStream, new String[] { "a.txt" })) {
                assertNotNull(input);
                assertEquals("docs/a.txt", new String(input.readAllBytes(), UTF_8));
            }
            assertTrue(loader.scanResources(MatchType.Prefix, ScanEvent::getName, new String[] { "META-INF/" }).isEmpty());
        }
    }

    @Test
    void classPathScanKeepsTheCallerOwnedJarOpen() throws Exception {
        try (JarFile archive = new JarFile(createJar().toFile())) {
            try (URLClassLoader classLoader = new URLClassLoader(new URL[] { archive.getUrl() }, null)) {
                ClassPathResourceLoader loader = new ClassPathResourceLoader(classLoader);
                assertEquals(archive.getManifest(), loader.getManifest("docs/a.txt"));
                try (InputStream input = loader.scanOneResource(MatchType.Match, ScanEvent::getStream, new String[] { "docs/a.txt" })) {
                    assertEquals("docs/a.txt", new String(input.readAllBytes(), UTF_8));
                }
            }
            try (InputStream input = archive.getInputStream(archive.getEntry("docs/a.txt"))) {
                assertEquals("docs/a.txt", new String(input.readAllBytes(), UTF_8));
            }
        }
    }

    @Test
    void classPathScanMatchesEscapedEntryNames() throws Exception {
        try (URLClassLoader classLoader = new URLClassLoader(new URL[] { createJar().toUri().toURL() }, null)) {
            ClassPathResourceLoader loader = new ClassPathResourceLoader(classLoader);
            List<ScanEvent> events = loader.scanResources(MatchType.Match, event -> event, new String[] { RESOURCE });
            assertEquals(1, events.size());
            ScanEvent event = events.get(0);
            assertEquals(RESOURCE, event.getName());
            try (InputStream input = event.getResource().toURL().openStream()) {
                assertEquals(RESOURCE, new String(input.readAllBytes(), UTF_8));
            }
        }
    }

    @Test
    void classPathScanReturnsReadableStreamsAndEvents() throws Exception {
        Path archive = Files.move(createJar(), Files.createDirectory(tempDir.resolve("library!")).resolve("example.jar"));
        try (URLClassLoader classLoader = new URLClassLoader(new URL[] { archive.toUri().toURL() }, null)) {
            ClassPathResourceLoader loader = new ClassPathResourceLoader(classLoader);
            String[] paths = { "docs/a.txt" };
            try (InputStream input = loader.scanOneResource(MatchType.Match, ScanEvent::getStream, paths)) {
                assertEquals("docs/a.txt", new String(input.readAllBytes(), UTF_8));
            }
            List<ScanEvent> events = loader.scanResources(MatchType.Match, event -> event, paths);
            try (InputStream input = events.get(0).getStream()) {
                assertEquals("docs/a.txt", new String(input.readAllBytes(), UTF_8));
            }
        }
    }

    @Test
    void classPathScanPropagatesScannerFailures() throws Exception {
        try (URLClassLoader classLoader = new URLClassLoader(new URL[] { createJar().toUri().toURL() }, null)) {
            ClassPathResourceLoader loader = new ClassPathResourceLoader(classLoader);
            IOException failure = new IOException("scanner failed");
            IOException thrown = assertThrows(IOException.class, () -> loader.scanResources(MatchType.Match, event -> {
                throw failure;
            }, new String[] { "docs/a.txt" }));
            assertSame(failure, thrown);
        }
    }

    @Test
    void classPathClosesEarlierStreamsWhenAnotherResourceFailsToOpen() throws IOException {
        URL missing = tempDir.resolve("missing.txt").toUri().toURL();
        try (InputStream first = InputStream.nullInputStream()) {
            URL present = new URL(null, "memory:example", new URLStreamHandler() {
                @Override
                protected URLConnection openConnection(URL url) {
                    return new URLConnection(url) {
                        @Override
                        public void connect() {
                        }

                        @Override
                        public InputStream getInputStream() {
                            return first;
                        }
                    };
                }
            });
            ClassLoader classLoader = new ClassLoader(null) {
                @Override
                protected Enumeration<URL> findResources(String name) {
                    return name.isEmpty() ? Collections.emptyEnumeration() : Collections.enumeration(List.of(present, missing));
                }
            };
            ClassPathResourceLoader loader = new ClassPathResourceLoader(classLoader);
            assertThrows(IOException.class, () -> loader.getResourcesAsStream("example"));
            assertThrows(IOException.class, first::read);
        }
    }
}
