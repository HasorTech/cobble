---
slug: /guides/bytecode
sidebar_position: 3
title: "JVM type descriptors · ByteCodeTools"
sidebar_label: "JVM type descriptors"
description: "ByteCodeTools converts Java types to JVM descriptors. A method descriptor encloses argument types in parentheses and appends the return type to distinguish overloads."
keywords: ["Cobble", "Java 17", "cobble-lang", "Reflection", "JVM type descriptors", "ByteCodeTools", "toAsmType", "toAsmDesc", "Signatures and descriptors", "toAsmFullDesc"]
---

## Run the example {#example}

Save as `src/main/java/BytecodeGuide.java`.

```java
import net.hasor.cobble.reflect.ByteCodeTools;

public class BytecodeGuide {
    public static void main(String[] args) throws Exception {
        var method = String.class.getMethod("length");
        System.out.println(ByteCodeTools.toAsmType(int.class));
        System.out.println(ByteCodeTools.toAsmType(int[].class));
        System.out.println(ByteCodeTools.toAsmDesc(method));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BytecodeGuide
```

## Output {#result}

```text
I
[I
()I
```

## Signatures and descriptors {#type-descriptors}

Compare a generic signature with its erased descriptor. Split parameter descriptors at type boundaries while preserving array dimensions.

Save as `src/main/java/TypeDescriptors.java`.

```java
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.reflect.ByteCodeTools;

public class TypeDescriptors {
    public static void main(String[] args) throws Exception {
        var m = TypeDescriptors.class.getMethod("names", List.class);
        System.out.println(ByteCodeTools.toAsmFullDesc(m));
        System.out.println(ByteCodeTools.toAsmSignature(m));
        String type = ByteCodeTools.toAsmType(String.class);
        System.out.println(Arrays.asList(
                ByteCodeTools.toJavaType(type), ByteCodeTools.asmTypeToType(type)));
        System.out.println(ByteCodeTools.replaceClassName("java.lang.String"));
        System.out.println(Arrays.toString(ByteCodeTools.splitAsmType("I[ILjava/lang/String;")));
    }

    public static List<String> names(List<Integer> ids) { return List.of("a"); }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TypeDescriptors
```

```text
names(Ljava/util/List;)Ljava/util/List;
(Ljava/util/List;)Ljava/util/List;
[java.lang.String, java/lang/String]
java/lang/String
[I, [I, Ljava/lang/String;]
```

## Method reference {#api}

### Descriptor conversion {#api-descriptor-conversion}

Distinguish internal class names, field descriptors and method descriptors. toAsmDesc builds the parameter and return portion. Preserve a prefix for every array dimension.

`net.hasor.cobble.reflect.ByteCodeTools`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ByteCodeTools.asmTypeToType(String)` | `asmType` | `String` |
| `ByteCodeTools.replaceClassName(Class<?>)` | `targetClass` | `String` |
| `ByteCodeTools.replaceClassName(Class<?>[])` | `exceptionTypes` | `String[]` |
| `ByteCodeTools.replaceClassName(String)` | `targetClass` | `String` |
| `ByteCodeTools.splitAsmType(String)` | `asmTypes` | `String[]` |
| `ByteCodeTools.toAsmDesc(Method)` | `method` | `String` |
| `ByteCodeTools.toAsmFullDesc(Method)` | `method` | `String` |
| `ByteCodeTools.toAsmSignature(Method)` | `targetMethod` | `String` |
| `ByteCodeTools.toAsmType(Class<?>)` | `classType` | `String` |
| `ByteCodeTools.toAsmType(Class<?>[])` | `classType` | `String` |
| `ByteCodeTools.toJavaType(String)` | `asmType` | `String` |

## Related guides {#related}

- [Assignability and boxing](type-match.md)
- [Reflection](index.md)
