/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.loader.jar;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class JarEntryAccessTests {
    @TempDir
    Path directory;

    @Test
    void nonAsciiDirectoryUsesItsActualName() throws Exception {
        try (JarFile jar = createJar("目录/", "目录/file"); JarFile nested = jar.getNestedJarFile(jar.getEntry("目录/"))) {
            assertEquals("!/目录", nested.getPathFromRoot());
            assertArrayEquals(new byte[] { 1 }, read(new URL(nested.getUrl(), "file")));
        }
    }

    @Test
    void nestedDirectoryRetainsParentScope() throws Exception {
        try (JarFile jar = createJar("outer/", "outer/inner/", "outer/inner/file", "inner/file")) {
            assertArrayEquals(new byte[] { 2 }, read(new URL(jar.getUrl(), "outer!/inner!/file")));
        }
    }

    @Test
    void nestedAndEntryUrlsPreserveReservedCharacters() throws Exception {
        String folder = "a #%?+";
        String name = "b #%?+";
        try (JarFile jar = createJar(folder + "/", folder + "/" + name); JarFile nested = jar.getNestedJarFile(jar.getEntry(folder))) {
            URL url = nested.getJarEntry(name).getUrl();
            assertEquals("jar", url.toURI().getScheme());
            assertArrayEquals(new byte[] { 1 }, read(url));
            assertArrayEquals(new byte[] { 1 }, read(new URL(jar.getUrl(), url.toExternalForm())));
        }
    }

    @Test
    void literalExclamationDoesNotSplitArchiveOrEntryPath() throws Exception {
        this.directory = Files.createDirectory(this.directory.resolve("outer!"));
        String name = "inner!/file";
        try (JarFile jar = createJar(name)) {
            assertArrayEquals(new byte[] { 0 }, read(jar.getJarEntry(name).getUrl()));
        }
    }

    @Test
    void encodedSpaceAlongsideSupplementaryCharacter() throws Exception {
        try (JarFile jar = createJar("😀 file")) {
            assertArrayEquals(new byte[] { 0 }, read(new URL(jar.getUrl(), "😀%20file")));
        }
    }

    @Test
    void nestedFileAcceptsOrdinaryZipEntry() throws Exception {
        try (JarFile jar = createJar("dir/", "dir/file"); JarFile nested = jar.getNestedJarFile(new ZipEntry("dir/"))) {
            assertNotNull(nested.getEntry("file"));
            assertThrows(IOException.class, () -> jar.getNestedJarFile(new ZipEntry("missing")));
        }
    }

    @Test
    void entryFromAnotherArchiveResolvesByName() throws Exception {
        try (JarFile first = createJar("file"); JarFile second = createJar("unrelated", "file"); InputStream stream = second.getInputStream(first.getEntry("file"))) {
            assertEquals(1, stream.read());
            assertNull(first.getInputStream(second.getEntry("unrelated")));
        }
    }

    @Test
    void logicalNameDoesNotReplacePhysicalNameInMultiReleaseArchive() throws Exception {
        String physical = "META-INF/versions/9/file";
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().putValue("Manifest-Version", "1.0");
        manifest.getMainAttributes().putValue("Multi-Release", "true");
        try (JarFile jar = createJar(manifest, "file", physical)) {
            assertEquals("file", jar.getEntry("file").getName());
            assertEquals(physical, jar.getJarEntry("file").getRealName());
            assertEquals(physical, jar.getEntry(physical).getName());
            assertEquals(List.of("META-INF/MANIFEST.MF", "file", physical), jar.stream().map(ZipEntry::getName).toList());
            jar.clearCache();
            assertEquals(physical, jar.getEntry(physical).getName());
            assertEquals("file", jar.getEntry("file").getName());
            assertArrayEquals(new byte[] { 1 }, read(new URL(jar.getUrl(), "file")));
        }
    }

    private JarFile createJar(String... entries) throws IOException {
        return createJar(null, entries);
    }

    private JarFile createJar(Manifest manifest, String... entries) throws IOException {
        Path path = Files.createTempFile(directory, "test", ".jar");
        try (JarOutputStream out = new JarOutputStream(Files.newOutputStream(path))) {
            if (manifest != null) {
                out.putNextEntry(new ZipEntry("META-INF/MANIFEST.MF"));
                manifest.write(out);
                out.closeEntry();
            }
            for (int i = 0; i < entries.length; i++) {
                out.putNextEntry(new ZipEntry(entries[i]));
                if (!entries[i].endsWith("/")) {
                    out.write(i);
                }
                out.closeEntry();
            }
        }
        return new JarFile(path.toFile());
    }

    private byte[] read(URL url) throws IOException {
        try (InputStream input = url.openStream()) {
            return input.readAllBytes();
        }
    }
}
