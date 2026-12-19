---
slug: /guides/exceptions
sidebar_position: 4
title: "提取异常原因 · ExceptionUtils"
sidebar_label: "提取异常原因"
description: "Cobble ExceptionUtils · 保存失败时，getRootCause 找到最底层的磁盘错误。保留外层异常堆栈，可以同时定位失败的业务动作。"
keywords: ["Cobble", "Java 17", "运行环境", "运行诊断", "提取异常原因", "cobble-lang", "ExceptionUtils", "getRootCause", "getStackTrace", "根因和公共栈帧", "getMessage", "getRootCauseMessage"]
---

## 运行示例 {#example}

保存为 `src/main/java/ExceptionsDemo.java`。

```java
import java.io.IOException;
import net.hasor.cobble.ExceptionUtils;

public class ExceptionsDemo {
    public static void main(String[] args) throws Exception {
        var cause = new IOException("disk full");
        var error = new IllegalStateException("save failed", cause);
        System.out.println(ExceptionUtils.getRootCause(error).getMessage());
        System.out.println(ExceptionUtils.getStackTrace(error).contains("save failed"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ExceptionsDemo
```

## 结果说明 {#result}

```text
disk full
true
```

保留外层异常堆栈，可以同时定位失败的业务动作。

## 根因和公共栈帧 {#trace-details}

保留两层异常，分别查看外层和根因。把堆栈写到内存中检查消息，避免依赖源文件行号。

保存为 `src/main/java/TraceDetails.java`。

```java
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.ExceptionUtils;

public class TraceDetails {
    public static void main(String[] args) throws Exception {
        var root = new IOException("disk");
        var ex = new IllegalStateException("save", root);
        System.out.println(Arrays.asList(
                ExceptionUtils.getMessage(ex), ExceptionUtils.getRootCauseMessage(ex)));
        System.out.println(Arrays.asList(
                ExceptionUtils.getThrowableList(ex).size(), ExceptionUtils.getThrowables(ex).length,
                ExceptionUtils.toRuntime(ex) == ex));
        System.out.println(Arrays.asList(
                ExceptionUtils.getStackFrames(ex).length > 0,
                ExceptionUtils.getRootCauseStackTrace(ex).length > 0));
        var text = new StringWriter();
        ExceptionUtils.printRootCauseStackTrace(ex, new PrintWriter(text));
        System.out.println(text.toString().contains("disk"));
        var frames = new ArrayList<>(List.of("read", "main"));
        ExceptionUtils.removeCommonFrames(frames, List.of("save", "main"));
        System.out.println(frames);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TraceDetails
```

```text
[IllegalStateException: save, IOException: disk]
[2, 2, true]
[true, true]
true
[read]
```

## 方法参考 {#api}

### 消息和堆栈 {#api-messages-and-traces}

根因用于定位原始错误，完整堆栈用于保留调用上下文。移除公共栈帧会改变传入的列表，需要完整记录时先复制。

<details>
<summary>ExceptionUtils 的 13 个方法签名</summary>

`net.hasor.cobble.ExceptionUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ExceptionUtils.getMessage(Throwable)` | `th` | `String` |
| `ExceptionUtils.getRootCause(Throwable)` | `throwable` | `Throwable` |
| `ExceptionUtils.getRootCauseMessage(Throwable)` | `th` | `String` |
| `ExceptionUtils.getRootCauseStackTrace(Throwable)` | `throwable` | `String[]` |
| `ExceptionUtils.getStackFrames(Throwable)` | `throwable` | `String[]` |
| `ExceptionUtils.getStackTrace(Throwable)` | `throwable` | `String` |
| `ExceptionUtils.printRootCauseStackTrace(Throwable)` | `throwable` | `void` |
| `ExceptionUtils.printRootCauseStackTrace(Throwable, PrintStream)` | `throwable, stream` | `void` |
| `ExceptionUtils.printRootCauseStackTrace(Throwable, PrintWriter)` | `throwable, writer` | `void` |
| `ExceptionUtils.removeCommonFrames(List<String>, List<String>)` | `causeFrames, wrapperFrames` | `void` |
| `ExceptionUtils.toRuntime(Throwable)` | `proxy` | `RuntimeException` |
| `ExceptionUtils.toRuntime(Throwable, Class<?>[])` | `proxy, exceptionTypes` | `Throwable` |
| `ExceptionUtils.toRuntime(Throwable, Function<Throwable, RuntimeException>)` | `proxy, convert` | `RuntimeException` |

</details>

## 延伸阅读 {#related}

- [选择日志实现](logs.md)
- [传递函数异常](functions.md)
- [读取系统属性](system.md)
