/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.loader.jar;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JarLifecycleTests {
    private final File file = new File("src/test/resources/nested-jars/nested-package-all.jar");

    @Test
    void closedArchivesRejectFurtherAccess() throws Exception {
        JarFile jar = new JarFile(file);
        Enumeration<java.util.jar.JarEntry> entries = jar.entries();
        ZipEntry entry = jar.getEntry("basic.jar");
        jar.close();
        assertAll(() -> assertThrows(IllegalStateException.class, entries::nextElement), () -> assertThrows(IllegalStateException.class, jar::entries), () -> assertThrows(IllegalStateException.class, jar::getManifest), () -> assertThrows(IllegalStateException.class, () -> jar.containsEntry("basic.jar")), () -> assertThrows(IllegalStateException.class, () -> jar.getJarEntry(new StringBuilder("basic.jar"))), () -> assertThrows(IllegalStateException.class, () -> jar.getNestedJarFile(entry)));
    }

    @Test
    void openEntryStreamCannotReopenClosedArchive() throws Exception {
        try (JarFile jar = new JarFile(file); InputStream stream = jar.getInputStream(jar.getEntry("basic.jar"))) {
            jar.close();
            assertThrows(IOException.class, stream::read);
        }
    }

    @Test
    void closedRootIsReplacedInHandlerCache() throws Exception {
        Handler handler = new Handler();
        URL root = new URL(null, "jar:" + file.toURI() + "!/", handler);
        handler.getRootJarFileFromUrl(root).close();
        try (JarFile reopened = handler.getRootJarFileFromUrl(root)) {
            assertNotNull(reopened.getEntry("basic.jar"));
        }
    }

    @Test
    void failedDirectoryReadClosesBackingFile() throws Exception {
        FailingRandomFile source = new FailingRandomFile(file);
        try {
            assertThrows(IOException.class, () -> new JarFile(source));
            assertTrue(source.closed);
        } finally {
            source.close();
        }
    }

    @Test
    void archiveContentLengthIsMeasuredInBytes() throws Exception {
        try (JarFile jar = new JarFile(file)) {
            URLConnection root = jar.getUrl().openConnection();
            URLConnection nested = new URL(jar.getUrl(), "basic.jar!/").openConnection();
            assertAll(() -> assertEquals(Files.size(file.toPath()), root.getContentLengthLong()), () -> assertEquals(jar.getEntry("basic.jar").getSize(), nested.getContentLengthLong()));
        }
    }

    @Test
    void largeEntryLengthIsNotNarrowedToInt() throws Exception {
        try (JarFile jar = new JarFile(file)) {
            java.net.JarURLConnection connection = (java.net.JarURLConnection) new URL(jar.getUrl(), "basic.jar").openConnection();
            connection.getJarEntry().setSize(Integer.MAX_VALUE + 1L);
            assertEquals(Integer.MAX_VALUE + 1L, connection.getContentLengthLong());
            assertEquals(-1, connection.getContentLength());
        }
    }

    private static class FailingRandomFile extends RandomFile {
        private boolean closed;

        FailingRandomFile(File file) {
            super(file);
        }

        @Override
        public byte[] read(long offset, long length) throws IOException {
            throw new IOException("could not read directory");
        }

        @Override
        public void close() throws IOException {
            this.closed = true;
            super.close();
        }
    }
}
