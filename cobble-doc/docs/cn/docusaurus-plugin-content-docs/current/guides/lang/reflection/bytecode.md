---
slug: /guides/bytecode
sidebar_position: 3
title: "JVM 类型描述符 · ByteCodeTools"
sidebar_label: "JVM 类型描述符"
description: "ByteCodeTools 可以把 Java 类型转换为 JVM 描述符。方法描述符把参数类型放在括号内，返回类型放在括号后，可以据此区分同名重载。"
keywords: ["Cobble", "Java 17", "cobble-lang", "反射", "JVM 类型描述符", "ByteCodeTools", "toAsmType", "toAsmDesc", "方法签名和描述符", "toAsmFullDesc"]
---

## 运行示例 {#example}

保存为 `src/main/java/BytecodeGuide.java`。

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

## 运行结果 {#result}

```text
I
[I
()I
```

## 方法签名和描述符 {#type-descriptors}

对比泛型签名和擦除后的方法描述符。拆分参数时保留数组维度和引用类型边界。

保存为 `src/main/java/TypeDescriptors.java`。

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

## 方法参考 {#api}

### 描述符转换 {#api-descriptor-conversion}

区分类内部名、字段类型描述符和方法描述符。toAsmDesc 生成参数和返回类型部分，处理数组时保留每一维的前缀。

`net.hasor.cobble.reflect.ByteCodeTools`

| 方法签名 | 参数名 | 返回类型 |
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

## 延伸阅读 {#related}

- [类型兼容和装箱](type-match.md)
- [反射](index.md)
