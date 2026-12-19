---
slug: /guides/error-chain
sidebar_position: 5
title: "定位异常链位置 · ExceptionUtils"
sidebar_label: "定位异常链位置"
description: "按异常类型查找时，indexOfType 可以匹配子类，indexOfThrowable 检查具体类型。记录异常链长度有助于识别额外的包装层。"
keywords: ["Cobble", "Java 17", "cobble-lang", "运行环境", "定位异常链位置", "ExceptionUtils", "getThrowableCount", "indexOfType", "indexOfThrowable"]
---

## 运行示例 {#example}

保存为 `src/main/java/ErrorChainGuide.java`。

```java
import net.hasor.cobble.ExceptionUtils;

public class ErrorChainGuide {
    public static void main(String[] args) throws Exception {
        var error = new RuntimeException(new java.io.EOFException("short"));
        System.out.println(ExceptionUtils.getThrowableCount(error));
        System.out.println(ExceptionUtils.indexOfType(error, java.io.IOException.class));
        System.out.println(ExceptionUtils.indexOfThrowable(error, java.io.IOException.class));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ErrorChainGuide
```

## 运行结果 {#result}

```text
2
1
-1
```

## 方法参考 {#api}

### 按类型定位 {#api-searching-the-cause-chain}

先从外层异常开始查找。带起点参数的重载可以跳过已检查的包装层，未命中时检查返回的负下标。

`net.hasor.cobble.ExceptionUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ExceptionUtils.getThrowableCount(Throwable)` | `throwable` | `int` |
| `ExceptionUtils.getThrowableList(Throwable)` | `throwable` | `List<Throwable>` |
| `ExceptionUtils.getThrowables(Throwable)` | `throwable` | `Throwable[]` |
| `ExceptionUtils.indexOfThrowable(Throwable, Class<?>)` | `throwable, clazz` | `int` |
| `ExceptionUtils.indexOfThrowable(Throwable, Class<?>, int)` | `throwable, clazz, fromIndex` | `int` |
| `ExceptionUtils.indexOfType(Throwable, Class<?>)` | `throwable, type` | `int` |
| `ExceptionUtils.indexOfType(Throwable, Class<?>, int)` | `throwable, type, fromIndex` | `int` |

## 延伸阅读 {#related}

- [提取异常原因](exceptions.md)
- [运行环境](index.md)
