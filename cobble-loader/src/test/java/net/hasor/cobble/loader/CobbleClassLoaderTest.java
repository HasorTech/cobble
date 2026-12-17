/*
 * Copyright 2012-2020 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.loader;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.Attributes;
import java.util.jar.Manifest;
import net.hasor.cobble.loader.providers.MultiResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

public class CobbleClassLoaderTest {
    @Test
    public void enablingIsolationTwicePreservesLoadedClassIdentity() throws Exception {
        File root = new File(getClass().getResource("/dir/basic.jar/").toURI());
        MultiResourceLoader resources = new MultiResourceLoader(new PathResourceLoader(root));
        CobbleClassLoader loader = resources.toClassLoader(getClass().getClassLoader());
        loader.asIsolation();
        Class<?> first = loader.loadClass("app.lib.Foo");
        loader.asIsolation();
        assertSame(first, loader.loadClass("app.lib.Foo"));
    }

    @Test
    public void delegationRulesRespectPackageAndClassNameBoundaries() throws Exception {
        Class<?> type = CobbleClassLoaderTest.class;
        File root = new File(type.getProtectionDomain().getCodeSource().getLocation().toURI());
        PathResourceLoader resources = new PathResourceLoader(root);
        CobbleClassLoader parentFirst = resources.toClassLoader(type.getClassLoader());
        parentFirst.addIncludePackages("net.hasor.cobble.load");
        assertSame(type, parentFirst.loadClass(type.getName()));

        CobbleClassLoader localFirst = resources.toClassLoader(type.getClassLoader());
        localFirst.addIncludePackages(type.getPackageName());
        localFirst.addExcludePackages("net.hasor.cobble.loader.CobbleClassLoader");
        assertSame(localFirst, localFirst.loadClass(type.getName()).getClassLoader());
    }

    @Test
    public void resourceStreamsFallBackToParent() throws Exception {
        CobbleClassLoader loader = new PathResourceLoader().toClassLoader(getClass().getClassLoader());
        String name = "dir/basic.jar/META-INF/ReadMe.txt";
        assertNotNull(loader.getResource(name));
        try (InputStream fromParent = getClass().getClassLoader().getResourceAsStream(name); InputStream fromChild = loader.getResourceAsStream(name)) {
            assertNotNull(fromChild);
            assertArrayEquals(fromParent.readAllBytes(), fromChild.readAllBytes());
        }
    }

    @Test
    public void packageAttributesOverrideManifestDefaults() {
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.IMPLEMENTATION_TITLE, "default");
        manifest.getMainAttributes().put(Attributes.Name.IMPLEMENTATION_VERSION, "1.2");
        Attributes overrides = new Attributes();
        overrides.put(Attributes.Name.IMPLEMENTATION_TITLE, "specific");
        manifest.getEntries().put("sample/api/", overrides);

        CobbleClassLoader loader = new PathResourceLoader().toClassLoader(getClass().getClassLoader());
        Package pkg = loader.definePackage("sample.api", manifest);
        assertEquals("specific", pkg.getImplementationTitle());
        assertEquals("1.2", pkg.getImplementationVersion());
    }

    @Test
    public void nativeResourceCanBeExtractedWithoutAnExistingCobbleTempDirectory(@TempDir Path root) throws Exception {
        String name = "cobbleTest";
        byte[] bytes = { 1, 2, 3 };
        Path nested = Files.createDirectories(root.resolve("native"));
        Files.write(nested.resolve(System.mapLibraryName(name)), bytes);
        CobbleClassLoader loader = new PathResourceLoader(root.toFile()).toClassLoader(getClass().getClassLoader());

        Path extracted = Path.of(loader.findLibrary(name));
        try {
            assertTrue(extracted.isAbsolute());
            assertArrayEquals(bytes, Files.readAllBytes(extracted));
        } finally {
            Files.deleteIfExists(extracted);
        }
    }
}
