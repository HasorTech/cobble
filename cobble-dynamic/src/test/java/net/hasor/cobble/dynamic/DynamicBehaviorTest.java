/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.dynamic;
import java.beans.PropertyChangeEvent;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import net.hasor.cobble.BeanUtils;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DynamicBehaviorTest {
    @Test
    public void notifyingPropertyUpdatesBeforeCallingListener() {
        NotifyDynamicProperty property = new NotifyDynamicProperty("initial");
        List<PropertyChangeEvent> events = new ArrayList<>();
        property.addListener(event -> {
            assertEquals(event.getNewValue(), property.getValue());
            events.add(event);
        });

        property.setValue("updated");
        property.set(this, "updated");
        property.set(this, null);

        assertEquals(2, events.size());
        assertEquals("initial", events.get(0).getOldValue());
        assertEquals("updated", events.get(1).getOldValue());
        assertNull(events.get(1).getNewValue());
    }

    @Test
    public void ordinaryPropertiesBelongToEachInstance() throws Exception {
        DynamicConfig config = new DynamicConfig();
        config.addProperty("title", String.class);
        config.addProperty("total", long.class);
        config.addProperty("flags", boolean[].class);
        Class<?> type = Proxy.buildProxyClass(config);
        Object first = type.getConstructor().newInstance();
        Object second = type.getConstructor().newInstance();

        BeanUtils.writeProperty(first, "title", "first");
        BeanUtils.writeProperty(first, "total", 42L);
        BeanUtils.writeProperty(first, "flags", new boolean[] { true });
        assertNull(BeanUtils.readProperty(second, "title"));
        assertEquals(0L, BeanUtils.readProperty(second, "total"));
        assertNull(BeanUtils.readProperty(second, "flags"));

        BeanUtils.writeProperty(second, "title", "second");
        assertEquals("first", BeanUtils.readProperty(first, "title"));
        assertEquals(42L, BeanUtils.readProperty(first, "total"));
        assertArrayEquals(new boolean[] { true }, (boolean[]) BeanUtils.readProperty(first, "flags"));
    }

    @Test
    public void invalidPropertyTypeFailsDuringConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new DynamicConfig().addProperty("missing", void.class));
    }

    public interface Parent {
        String echo(String text);
    }

    public interface Service extends Parent {
    }

    public static class Echo implements Service {
        @Override
        public String echo(String text) {
            return text;
        }

        public String echo(int number) {
            return Integer.toString(number);
        }
    }

    @Test
    public void interfaceFilterMatchesImplementationWithoutOtherOverloads() throws Exception {
        MethodInterceptor prefix = invocation -> "handled-" + invocation.proceed();
        Class<?>[] types = { Service.class };
        Echo wrapped = Proxy.newProxyInstance(new Echo(), types, prefix);
        assertEquals("handled-value", wrapped.echo("value"));
        assertEquals("7", wrapped.echo(7));

        Echo enhanced = (Echo) Proxy.newProxyClass(Echo.class, types, prefix).getConstructor().newInstance();
        assertEquals("handled-value", enhanced.echo("value"));
        assertEquals("7", enhanced.echo(7));
    }

    public static class TextBase {
        public String echo(String text) {
            return text;
        }
    }

    public static class InheritedService extends TextBase implements Service {
    }

    @Test
    public void interfaceMatcherDistinguishesAnInheritedImplementationFromAnUnrelatedClass() throws Exception {
        var filter = Matchers.anyMethod(Service.class);
        assertFalse(filter.test(TextBase.class.getMethod("echo", String.class)));
        assertTrue(filter.test(Service.class.getMethod("echo", String.class)));
        assertTrue(filter.test(Echo.class.getMethod("echo", String.class)));

        Class<?>[] interfaces = { Service.class };
        InheritedService wrapped = Proxy.newProxyInstance(new InheritedService(), interfaces, call -> "handled-" + call.proceed());
        assertEquals("handled-value", wrapped.echo("value"));
    }

    @Test
    public void publicInterfaceLoadedByAChildLoaderRetainsItsIdentity() throws Exception {
        // 同名接口在两个加载器里是两个类型，代理必须实现调用者传入的那一个。
        String name = Parent.class.getName();
        Class<?> pluginApi;
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(name.replace('.', '/') + ".class")) {
            byte[] bytes = in.readAllBytes();
            pluginApi = new ClassLoader(getClass().getClassLoader()) {
                Class<?> loadApi() {
                    return defineClass(name, bytes, 0, bytes.length);
                }
            }.loadApi();
        }

        Object instance = Proxy.newProxyInstance(new Class<?>[] { pluginApi }, (target, method, args) -> args[0]);
        assertTrue(pluginApi.isInstance(instance));
        assertEquals("value", pluginApi.getMethod("echo", String.class).invoke(instance, "value"));
    }

    @Test
    public void interfaceConstructorUsesItsInvocationHandler() throws Exception {
        DynamicConfig config = new DynamicConfig(Service.class, (proxy, method, args) -> "handled-" + args[0]);
        Object instance = Proxy.buildProxyClass(config).getConstructor().newInstance();
        assertEquals("handled-value", assertInstanceOf(Service.class, instance).echo("value"));
    }

    public static class Repeated {
        @Aop({})
        @Aop({})
        public void run() {
        }
    }

    @Test
    public void methodMatcherRecognizesRepeatableAnnotations() throws Exception {
        assertTrue(Matchers.annotatedWithMethod(Aop.class).test(Repeated.class.getMethod("run")));
    }
}
