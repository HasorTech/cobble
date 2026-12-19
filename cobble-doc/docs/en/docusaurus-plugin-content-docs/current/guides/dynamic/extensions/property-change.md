---
slug: /guides/property-change
sidebar_position: 3
title: "Observe property changes · NotifyDynamicProperty"
sidebar_label: "Observe property changes"
description: "Observe old and new values with NotifyDynamicProperty in the Cobble development build, remove the listener and verify that later writes still update state."
keywords: ["Cobble", "Java 17", "Dynamic proxies", "Type extensions", "Observe property changes", "cobble-dynamic", "NotifyDynamicProperty", "addListener", "listener removal", "removeListener", "PropertyChangeListener"]
---

Register a `PropertyChangeListener` on `NotifyDynamicProperty` to log transitions. Keep a reference so you can call `removeListener` when the subscription ends.

## Run the preview example {#example}

Changing the value in the release can cause `set` to recurse until a `StackOverflowError` occurs. This example requires the [development build](../index.md#development).

Save the class as `src/main/java/PropertyChangeDemo.java`.

```java
import java.beans.PropertyChangeListener;
import net.hasor.cobble.dynamic.NotifyDynamicProperty;

public class PropertyChangeDemo {
    public static void main(String[] args) throws Exception {
        var prop = new NotifyDynamicProperty("draft");
        PropertyChangeListener listener = e ->
                System.out.println(e.getOldValue() + " -> " + e.getNewValue());
        prop.addListener(listener);
        Object target = new Object();
        prop.set(target, "sent");
        System.out.println(prop.get(target));
        prop.removeListener(listener);
        prop.set(target, "done");
        System.out.println(prop.get(target));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PropertyChangeDemo
```

## Reading the result {#result}

```text
draft -> sent
sent
done
```

The first write emits `draft -> sent` and the next read returns `sent`. After removal the second write produces only the current value `done`, with no second event line.

## Where the listener lives {#listener-lifecycle}

The example operates directly on a `NotifyDynamicProperty` instance. Registering a regular property through `DynamicConfig.addProperty` does not install this listener.

## Method reference {#api}

### Listener lifecycle {#api-listeners}

Register and remove the listener on the same property instance and change its value to trigger notification. Follow the development dependency note above.

`net.hasor.cobble.dynamic.NotifyDynamicProperty`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NotifyDynamicProperty.addListener(PropertyChangeListener)` | `listener` | `void` |
| `NotifyDynamicProperty.removeListener(PropertyChangeListener)` | `listener` | `void` |
| `NotifyDynamicProperty.set(Object, Object)` | `target, newValue` | `void` |

## Related guides {#related}

- [Add an interface](dynamic-interfaces.md)
- [Add dynamic properties](dynamic-properties.md)
- [Object proxy](../dynamic-proxy.md)
