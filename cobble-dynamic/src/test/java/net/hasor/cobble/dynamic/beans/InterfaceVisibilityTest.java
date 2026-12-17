/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.dynamic.beans;
import net.hasor.cobble.dynamic.Proxy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

public class InterfaceVisibilityTest {
    interface LocalService {
        String message();
    }

    static class LocalValue {
    }

    public interface Service {
        LocalValue echo(LocalValue value);
    }

    @Test
    public void packagePrivateInterfaceIsAccessibleToItsProxy() {
        LocalService service = (LocalService) Proxy.newProxyInstance(new Class<?>[] { LocalService.class }, (proxy, method, args) -> "hello");
        assertEquals("hello", service.message());
    }

    @Test
    public void packagePrivateParameterAndReturnTypeAreAccessibleToTheProxy() {
        Service service = (Service) Proxy.newProxyInstance(new Class<?>[] { Service.class }, (proxy, method, args) -> args[0]);
        LocalValue value = new LocalValue();
        assertSame(value, service.echo(value));
    }
}
