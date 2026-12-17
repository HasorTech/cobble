/*
 * Copyright 2012-2020 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.loader;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.hasor.cobble.loader.providers.ClassPathResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import static org.junit.jupiter.api.Assertions.*;

public class CobbleScannerTest {
    public interface Marker {
    }

    public interface Left extends Marker {
    }

    public interface Right extends Marker {
    }

    public static class Base implements Left, Right {
    }

    public static class Child extends Base {
    }

    @Test
    public void interfaceScanIncludesInheritedImplementations() {
        CobbleClassScanner scanner = new CobbleClassScanner(getClass().getClassLoader());
        String[] packages = { getClass().getPackageName() };
        Set<Class<?>> matches = scanner.getClassSet(packages, Marker.class);
        assertEquals(Set.of(Left.class, Right.class, Base.class, Child.class), matches);
        assertEquals(matches, scanner.getClassSet(packages, ClassMatchers.subClassesOf(Marker.class)));
    }

    @Test
    public void scanUsesTheSuppliedClassLoaderForDiscoveryAndLoading() throws Exception {
        URL api = getClass().getResource("/dir/basic.jar/");
        URL implementation = getClass().getResource("/dir/app-1.jar/");
        try (URLClassLoader plugin = new URLClassLoader(new URL[] { api, implementation }, ClassLoader.getPlatformClassLoader())) {
            CobbleClassScanner scanner = new CobbleClassScanner(plugin);
            Class<?> type = plugin.loadClass("app.onlyjar.FooOnlyJar");
            assertEquals(Set.of(type), scanner.getClassSet(new String[] { "app.onlyjar" }, plugin.loadClass("app.lib.Foo")));
        }
    }

    @Test
    public void packageScanDoesNotMatchSiblingPrefixes() {
        CobbleResourceScanner scanner = new CobbleResourceScanner(new ClassPathResourceLoader());
        assertTrue(scanner.getClassNamesSet(new String[] { "net.hasor.cobble.load" }, context -> true).isEmpty());
        assertTrue(scanner.getClassNamesSet(new String[] { " /net/hasor/cobble/loader/ " }, context -> true).contains(Child.class.getName()));
        assertThrows(IllegalArgumentException.class, () -> scanner.getClassNamesSet(new String[] { " / " }, context -> true));
    }

    @Test
    public void invalidParentCycleDoesNotOverflowTheStack(@TempDir Path root) throws IOException {
        for (String name : new String[] { "First", "Second" }) {
            ClassWriter writer = new ClassWriter(0);
            String parent = name.equals("First") ? "Second" : "First";
            writer.visit(Opcodes.V17, Opcodes.ACC_PUBLIC, name, null, parent, null);
            writer.visitEnd();
            Files.write(root.resolve(name + ".class"), writer.toByteArray());
        }
        CobbleResourceScanner scanner = new CobbleResourceScanner(new PathResourceLoader(root.toFile()));
        assertThrows(IOException.class, () -> scanner.loadClassInfo("First"));
    }

    @Test
    public void sharedAncestorIsReadOnceForBothBranches() throws Exception {
        AtomicInteger reads = new AtomicInteger();
        String resource = Marker.class.getName().replace('.', '/') + ".class";
        ClassPathResourceLoader loader = new ClassPathResourceLoader() {
            @Override
            public InputStream getResourceAsStream(String name) {
                if (resource.equals(name)) {
                    reads.incrementAndGet();
                }
                return super.getResourceAsStream(name);
            }
        };

        ClassMatcher.ClassInfo info = new CobbleResourceScanner(loader).loadClassInfo(Child.class.getName());
        assertTrue(Set.of(info.castType).contains(Marker.class.getName()));
        assertEquals(1, reads.get());
    }
}
