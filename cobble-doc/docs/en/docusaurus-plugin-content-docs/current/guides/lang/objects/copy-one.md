---
slug: /guides/copy-one
sidebar_position: 12
title: "Copy one property · BeanUtils"
sidebar_label: "Copy one property"
description: "Cobble BeanUtils · Use copyProperty to update one allowed field. Pass the destination first and the source second, followed by the property name."
keywords: ["Cobble", "Java 17", "Basic utilities", "Objects", "JavaBean", "Copy one property", "cobble-lang", "BeanUtils", "copyProperty", "setName"]
---

## Run the example {#example}

Save the class as `src/main/java/CopyOneDemo.java`.

```java
import net.hasor.cobble.BeanUtils;

public class CopyOneDemo {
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
        var source = new User();
        source.setName("Ada");
        var target = new User();
        BeanUtils.copyProperty(target, source, "name");
        System.out.println(target.getName());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CopyOneDemo
```

## Reading the result {#result}

```text
Ada
```

Pass the destination first and the source second, followed by the property name.

## Method reference {#api}

### Copy one value {#api-copy-one-value}

Pass the target first and source second. Choose the allowed property explicitly for partial updates.

`net.hasor.cobble.BeanUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanUtils.copyProperty(Object, Object, String)` | `dest, orig, property` | `void` |

## Related guides {#related}

- [Copy bean properties](copy-all.md)
- [Access bean properties](beans.md)
- [Expose a bean as a map](bean-map.md)
