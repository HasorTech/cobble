---
slug: /guides/copy-all
sidebar_position: 13
title: "Copy bean properties · BeanUtils"
sidebar_label: "Copy bean properties"
description: "Copy matching properties into an existing destination with copyProperties. Existing values may be overwritten. Select individual names for partial updates."
keywords: ["Cobble", "Java 17", "Basic utilities", "Objects", "JavaBean", "Copy bean properties", "cobble-lang", "BeanUtils", "setAge", "copyProperties", "getAge", "setName"]
---

## Run the example {#example}

Save the class as `src/main/java/CopyAllDemo.java`.

```java
import net.hasor.cobble.BeanUtils;

public class CopyAllDemo {
    public static class User {
        private String name;
        private int age;
        public String getName() {
            return name;
        }
        public void setName(String value) {
            name = value;
        }
        public int getAge() {
            return age;
        }
        public void setAge(int value) {
            age = value;
        }
    }

    public static void main(String[] args) throws Exception {
        var source = new User();
        source.setName("Ada");
        source.setAge(20);
        var target = new User();
        BeanUtils.copyProperties(target, source);
        System.out.println(target.getName() + "/" + target.getAge());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CopyAllDemo
```

## Reading the result {#result}

```text
Ada/20
```

Existing values may be overwritten. Select individual names for partial updates.

## Method reference {#api}

### Bulk copying {#api-bulk-copying}

Check which matching properties may be overwritten. Copy selectively when target state must be preserved.

`net.hasor.cobble.BeanUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanUtils.copyProperties(Object, Object)` | `dest, orig` | `void` |

## Related guides {#related}

- [Copy one property](copy-one.md)
- [Access bean properties](beans.md)
- [Expose a bean as a map](bean-map.md)
