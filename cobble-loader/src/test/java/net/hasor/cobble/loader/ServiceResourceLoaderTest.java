/*
 * Copyright 2012-2020 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.loader;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import net.hasor.cobble.loader.providers.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ServiceResourceLoaderTest {
    private static final String SPI = "META-INF/services/";
    @TempDir
                         Path   root;

    private void write(String name, String value) throws IOException {
        Path path = this.root.resolve(name);
        Files.createDirectories(path.getParent());
        Files.writeString(path, value);
    }

    @Test
    void parsesDeclarationsWithoutValidatingClassNames() throws IOException {
        write(SPI + "api.service-name", "  impl.provider-name # note\nimpl.provider-name\n");
        try (var loader = new PathResourceLoader(this.root.toFile())) {
            assertEquals(Map.of("api.service-name", Set.of("impl.provider-name")), loader.scanServices("api."));
        }
    }

    @Test
    void mergesProvidersAcrossDirectoriesAndJarsInDiscoveryOrder() throws Exception {
        write("dir/" + SPI + "api.Service", "# comment\n  impl.First  # note\r\n\nimpl.First");
        write("dir/" + SPI + "api.Empty", " # ignored");
        write("dir/" + SPI + "api.sub/Other", "ignored");
        write("dir/" + SPI + "other.Service", "impl.Private");
        Path jar = this.root.resolve("plugin.jar");
        try (JarOutputStream out = new JarOutputStream(Files.newOutputStream(jar))) {
            out.putNextEntry(new JarEntry(SPI + "api.Service"));
            out.write("impl.First\nimpl.Outer$内部".getBytes(StandardCharsets.UTF_8));
        }
        Path dir = this.root.resolve("dir");
        try (MultiResourceLoader loader = new MultiResourceLoader(new PathResourceLoader(dir.toFile()), new JarResourceLoader(jar.toFile()))) {
            var found = loader.scanServices("api.");
            assertEquals(Set.of("api.Service"), found.keySet());
            assertEquals(List.of("impl.First", "impl.Outer$内部"), List.copyOf(found.get("api.Service")));
            assertEquals(Set.of("api.Service", "other.Service"), loader.scanServices("").keySet());
        }
        try (URLClassLoader urls = new URLClassLoader(new URL[] { dir.toUri().toURL() }, null)) {
            assertEquals(Map.of("api.Service", Set.of("impl.First")), new ClassPathResourceLoader(urls).scanServices("api."));
        }
    }

    @Test
    void exposesOnlySelectedDescriptorsAndProviderClasses() throws Exception {
        write("dir/" + SPI + "api.Service", "impl.Provider");
        write("dir/" + SPI + "api.Other", "impl.Provider");
        write("dir/" + SPI + "other.Service", "impl.Private");
        write("dir/impl/Provider.class", "public");
        write("dir/impl/Private.class", "private");
        var source = new PrefixResourceLoader(new PathResourceLoader(this.root.toFile()), "dir");
        var exports = new ExportResourceLoader(source);
        try (ImportResourceLoader imports = new ImportResourceLoader()) {
            assertFalse(exports.exportServices("missing."));
            assertTrue(exports.exportServices("api."));
            assertFalse(imports.importServices("other.", exports));
            assertTrue(imports.importServices("api.", exports));
            assertTrue(imports.importServices("api.", exports));
            for (ResourceLoader view : List.of(exports, imports)) {
                assertEquals(source.scanServices("api."), view.scanServices(""));
                assertTrue(view.exist("impl/Provider.class"));
                assertEquals(1, view.getResources(SPI + "api.Service").size());
                assertNull(view.getResource("impl/Private.class"));
                assertFalse(view.exist(SPI + "other.Service"));
            }
        }
    }

    @Test
    void closesOnlyImportedLoadersAndOnlyOnce() throws Exception {
        write(SPI + "api.Service", "impl.First\nimpl.Second");
        var source = new PathResourceLoader(this.root.toFile()) {
            int closes;

            @Override
            public void close() {
                this.closes++;
            }
        };
        try (var imports = new ImportResourceLoader()) {
            assertFalse(imports.importServices("other.", source));
        }
        assertEquals(0, source.closes);
        try (var imports = new ImportResourceLoader()) {
            assertTrue(imports.importServices("api.", source));
            assertTrue(imports.importServices("api.", source));
        }
        assertEquals(1, source.closes);
    }

    @Test
    void failsBeforeImportingAnyConflictingOrMalformedResources() throws Exception {
        write("one/" + SPI + "api.Service", "impl.Same");
        write("two/" + SPI + "api.More", "impl.New\nimpl.Same");
        try (var imports = new ImportResourceLoader(); var other = new PathResourceLoader(this.root.resolve("two").toFile())) {
            imports.importServices("api.", new PathResourceLoader(this.root.resolve("one").toFile()));
            var failure = assertThrows(IOException.class, () -> imports.importServices("api.", other));
            assertTrue(failure.getMessage().contains("impl.Same"));
            write("two/" + SPI + "api.More", "impl.New\n../invalid");
            assertEquals(Set.of("impl.New", "../invalid"), other.scanServices("api.").get("api.More"));
            assertThrows(IOException.class, () -> imports.importServices("api.", other));
            assertEquals(Set.of(SPI + "api.Service", "impl/Same.class"), imports.getAllPackages());
        }
    }
}
