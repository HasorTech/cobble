---
slug: /guides/object-hash
sidebar_position: 2
title: "Compare objects and hash arrays · ObjectUtils"
sidebar_label: "Compare objects and hash arrays"
description: "Compare nullable objects with equals. Use nullSafeHashCode on arrays with identical content to compare their content-based hashes."
keywords: ["Cobble", "Java 17", "cobble-lang", "Objects", "Compare objects and hash arrays", "ObjectUtils", "equals", "compare", "nullSafeHashCode", "Values and identity", "notEqual", "hashCode"]
---

## Run the example {#example}

Save as `src/main/java/ObjectHashGuide.java`.

```java
import net.hasor.cobble.ObjectUtils;

public class ObjectHashGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(ObjectUtils.equals(null, null));
        System.out.println(ObjectUtils.compare(2, 3) < 0);
        int a = ObjectUtils.nullSafeHashCode(new int[]{1, 2});
        int b = ObjectUtils.nullSafeHashCode(new int[]{1, 2});
        System.out.println(a == b);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ObjectHashGuide
```

## Output {#result}

```text
true
true
true
```

## Values and identity {#object-label}

Equal strings have equal hashes. Identity text is diagnostic and varies by instance.

Save as `src/main/java/ObjectLabel.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ObjectUtils;

public class ObjectLabel {
    public static void main(String[] args) throws Exception {
        String a = new String("id");
        System.out.println(Arrays.asList(
                ObjectUtils.notEqual(a, "id"), ObjectUtils.hashCode(a) == ObjectUtils.hashCode("id")));
        System.out.println(Arrays.asList(
                ObjectUtils.toString(a), ObjectUtils.identityToString(a).contains("@")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ObjectLabel
```

```text
[false, true]
[id, true]
```

## Method reference {#api}

### Equality and ordering {#api-equality-and-ordering}

The boolean compare option selects null ordering. Choose the matching hash overload for the array type. Equal hashes alone cannot establish equality.

<details>
<summary>ObjectUtils · 17 signatures</summary>

`net.hasor.cobble.ObjectUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ObjectUtils.compare(Comparable, Comparable)` | `c1, c2` | `int` |
| `ObjectUtils.compare(Comparable, Comparable, boolean)` | `c1, c2, nullGreater` | `int` |
| `ObjectUtils.equals(Object, Object)` | `object1, object2` | `boolean` |
| `ObjectUtils.hashCode(Object)` | `obj` | `int` |
| `ObjectUtils.max(Comparable, Comparable)` | `c1, c2` | `Object` |
| `ObjectUtils.min(Comparable, Comparable)` | `c1, c2` | `Object` |
| `ObjectUtils.notEqual(Object, Object)` | `object1, object2` | `boolean` |
| `ObjectUtils.nullSafeHashCode(Object)` | `obj` | `int` |
| `ObjectUtils.nullSafeHashCode(Object[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(boolean[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(byte[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(char[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(double[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(float[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(int[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(long[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(short[])` | `array` | `int` |

</details>

## Related guides {#related}

- [Handle null objects](values.md)
- [Objects](index.md)
