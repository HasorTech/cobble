/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.dynamic;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DynamicGenerationTest {
    public interface Calculator {
        long apply(long value, double factor, int... offsets);

        String apply(String value);
    }

    public static class Counter {
        private int value;

        public int getValue() {
            return this.value;
        }

        public void setValue(int value) {
            this.value = value;
        }
    }

    @Test
    public void instanceProxyCanAddAnInterfaceAndInterceptTheOriginal() throws Exception {
        DynamicConfig config = new DynamicConfig(Counter.class);
        config.addAopInterceptor(method -> method.getName().equals("getValue"), invocation -> (int) invocation.proceed() + 1);
        config.addImplements(Calculator.class, (proxy, method, args) -> {
            assertEquals(Calculator.class, method.getDeclaringClass());
            if (method.getReturnType() == long.class) {
                return (long) ((long) args[0] * (double) args[1]) + ((int[]) args[2])[0];
            }
            return "result=" + args[0];
        });
        Counter original = new Counter();
        original.setValue(5);
        Counter proxy = Proxy.<Counter>newProxyFactory(config).apply(original);
        assertSame(original, ((DynamicObject) proxy).getOriginalObject());
        assertEquals(6, proxy.getValue());
        assertEquals(13L, ((Calculator) proxy).apply(4L, 2.5, 3));
        assertTrue(proxy.getClass().getMethod("apply", long.class, double.class, int[].class).isVarArgs());
        assertEquals("result=5", ((Calculator) proxy).apply("5"));
    }

    public interface WithStatic {
        static String create() {
            return "static";
        }

        String read();
    }

    @Test
    public void staticInterfaceMethodsAreNotInstanceMethods() {
        WithStatic instance = (WithStatic) Proxy.newProxyInstance(new Class<?>[] { WithStatic.class }, (proxy, method, args) -> "instance");
        assertEquals("instance", instance.read());
        assertThrows(NoSuchMethodException.class, () -> instance.getClass().getMethod("create"));
    }

    public abstract static class Greeting {
        protected abstract String name();

        public String greet() {
            return "Hello " + name();
        }
    }

    public abstract static class GreetingChild extends Greeting {
    }

    @Test
    public void inheritedProtectedAbstractMethodReachesItsHandler() {
        GreetingChild greeting = (GreetingChild) Proxy.newProxyInstance(new Class<?>[] { GreetingChild.class }, (proxy, method, args) -> {
            assertEquals(Greeting.class.getDeclaredMethod("name"), method);
            return "Java";
        });
        assertEquals("Hello Java", greeting.greet());
    }

    public static class WithConstructor {
        final String value;

        protected WithConstructor(long id, double weight, String... tags) {
            this.value = id + "/" + weight + "/" + tags[0];
        }

        private WithConstructor(String tag) {
            this(0L, 0.0, tag);
        }
    }

    @Test
    public void protectedConstructorForwardsWideAndArrayArguments() throws Exception {
        Class<?> type = Proxy.buildProxyClass(new DynamicConfig(WithConstructor.class));
        WithConstructor instance = (WithConstructor) type.getConstructor(long.class, double.class, String[].class).newInstance(23L, 1.5, new String[] { "abc" });
        assertEquals("23/1.5/abc", instance.value);
        assertTrue(type.getConstructor(long.class, double.class, String[].class).isVarArgs());
        assertThrows(NoSuchMethodException.class, () -> type.getConstructor(String.class));
        assertThrows(NoSuchMethodException.class, type::getConstructor);
    }

    @Test
    public void instanceWrapperRequiresAnAccessibleNoArgConstructor() {
        DynamicConfig config = new DynamicConfig(WithConstructor.class);
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> Proxy.buildInstanceClass(config));
        assertTrue(error.getMessage().contains(WithConstructor.class.getName()));
    }

    @Test
    public void jdkSuperClassCanBeEnhancedOutsideItsOwnPackage() throws Exception {
        Class<?> type = Proxy.newProxyClass(ArrayList.class, method -> method.getName().equals("size"), invocation -> (int) invocation.proceed() + 1);
        ArrayList<?> instance = (ArrayList<?>) type.getConstructor(int.class).newInstance(8);
        assertEquals(1, instance.size());
    }

    @Test
    public void nonInterceptedGetterReadsFromTheWrappedInstance() {
        Counter original = new Counter();
        Counter wrapped = Proxy.newProxyInstance(original, method -> method.getName().equals("setValue"), MethodInvocation::proceed);
        wrapped.setValue(7);
        assertEquals(7, original.getValue());
        assertEquals(7, wrapped.getValue());
    }

    @Test
    public void nonInterceptedSetterWritesToTheWrappedInstance() {
        Counter original = new Counter();
        Counter wrapped = Proxy.newProxyInstance(original, method -> method.getName().equals("getValue"), MethodInvocation::proceed);
        wrapped.setValue(7);
        assertEquals(7, wrapped.getValue());
        assertEquals(7, original.getValue());
    }

    public static class InitializingCounter extends Counter {
        public InitializingCounter() {
            setValue(1);
        }
    }

    @Test
    public void parentConstructorDoesNotDispatchToAnUninitializedDelegate() {
        InitializingCounter original = new InitializingCounter();
        original.setValue(7);
        InitializingCounter wrapped = Proxy.newProxyInstance(original, method -> method.getName().equals("setValue"), MethodInvocation::proceed);
        assertEquals(7, original.getValue());
        assertEquals(7, wrapped.getValue());
    }

    public static class FinalReader {
        public final String read() {
            return "original";
        }
    }

    @Test
    public void addedInterfaceHonorsAFinalImplementation() {
        WithStatic instance = (WithStatic) Proxy.newProxyInstance(new Class<?>[] { FinalReader.class, WithStatic.class }, (proxy, method, args) -> "instance");
        assertEquals("original", instance.read());
    }

    public static class WithOriginalAccessor {
        public Object getOriginalObject() {
            return "business value";
        }
    }

    @Test
    public void instanceProxyEmitsOnlyOneOriginalAccessor() {
        WithOriginalAccessor original = new WithOriginalAccessor();
        WithOriginalAccessor wrapped = Proxy.newProxyInstance(original, method -> true, MethodInvocation::proceed);
        assertSame(original, ((DynamicObject) wrapped).getOriginalObject());
    }

    public interface Store<T> {
        T get();

        void put(T value);
    }

    public static class StringStore implements Store<String> {
        private String text;
        private int    putCalls;

        @Override
        public String get() {
            return this.text;
        }

        @Override
        @Aop(CountCalls.class)
        public void put(String value) {
            this.text = value;
        }

        public void put(Integer number) {
            this.text = number.toString();
        }
    }

    @Test
    public void genericBridgeAndTypedImplementationAreInterceptedOnlyOnce() throws Exception {
        List<String> calls = new ArrayList<>();
        Class<?> type = Proxy.newProxyClass(StringStore.class, Matchers.anyMethod(), invocation -> {
            calls.add(invocation.getMethod().getName());
            return invocation.proceed();
        });
        Store<String> store = (StringStore) type.getConstructor().newInstance();
        store.put("first");
        assertEquals("first", store.get());
        assertEquals(List.of("put", "get"), calls);
    }

    @Test
    public void genericInterfaceFilterAppliesToTypedCallsAndSkipsUnrelatedOverloads() throws Exception {
        List<String> calls = new ArrayList<>();
        MethodInterceptor interceptor = invocation -> {
            calls.add(invocation.getMethod().getName());
            return invocation.proceed();
        };
        Class<?> type = Proxy.newProxyClass(StringStore.class, Matchers.anyMethod(Store.class), interceptor);
        StringStore enhanced = (StringStore) type.getConstructor().newInstance();
        StringStore wrapped = Proxy.newProxyInstance(new StringStore(), Matchers.anyMethod(Store.class), interceptor);
        for (StringStore typed : List.of(enhanced, wrapped)) {
            Store<String> erased = typed;
            typed.put(5);
            typed.put("a");
            assertEquals("a", erased.get());
            erased.put("b");
            assertEquals("b", typed.get());
            assertEquals(List.of("put", "get", "put", "get"), calls);
            calls.clear();
        }
    }

    public static class CountCalls implements MethodInterceptor {
        @Override
        public Object invoke(MethodInvocation invocation) throws Throwable {
            ((StringStore) invocation.getThis()).putCalls++;
            return invocation.proceed();
        }
    }

    @Test
    public void annotationCopiedToBridgeDoesNotRegisterTwice() throws Exception {
        StringStore store = (StringStore) Proxy.newProxyClass(StringStore.class).getConstructor().newInstance();
        Store<String> erased = store;
        erased.put("value");
        assertEquals(1, store.putCalls);
    }
}
