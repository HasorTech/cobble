---
slug: /guides/beans
sidebar_position: 7
title: "Access bean properties · BeanUtils"
sidebar_label: "Access bean properties"
description: "Cobble BeanUtils · Access a named JavaBean property through its accessor methods. Check writability before binding external values to avoid assigning a read-only property."
keywords: ["Cobble", "Java 17", "Basic utilities", "Objects", "JavaBean", "Access bean properties", "cobble-lang", "BeanUtils", "writeProperty", "readProperty", "canWriteProperty"]
---

## Run the example {#example}

Save the class as `src/main/java/BeansDemo.java`.

```java
import net.hasor.cobble.BeanUtils;

public class BeansDemo {
    public static class User {
        private String name;
        public String getName() {
            return name;
        }
        public void setName(String value) {
            name = value;
        }
    }

    public static void main(String[] args) throws Exception {
        var user = new User();
        System.out.println(BeanUtils.canWriteProperty(User.class, "name"));
        BeanUtils.writeProperty(user, "name", "Ada");
        System.out.println(BeanUtils.readProperty(user, "name"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BeansDemo
```

## Reading the result {#result}

```text
true
Ada
```

Check writability before binding external values to avoid assigning a read-only property.

## Method reference {#api}

### Property names {#api-property-names}

Check canReadProperty and canWriteProperty before access. A property write can trigger validation inside its setter.

`net.hasor.cobble.BeanUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanUtils.canReadProperty(Class<?>, String)` | `target, property` | `boolean` |
| `BeanUtils.canWriteProperty(Class<?>, String)` | `target, property` | `boolean` |
| `BeanUtils.readProperty(Object, String)` | `object, property` | `Object` |
| `BeanUtils.writeProperty(Object, String, Object)` | `object, property, value` | `boolean` |

## Related guides {#related}

- [Access fields](../reflection/fields.md)
- [Expose a bean as a map](bean-map.md)
- [Copy one property](copy-one.md)
