---
slug: /guides/logs
sidebar_position: 3
title: "选择日志实现 · LoggerFactory"
sidebar_label: "选择日志实现"
description: "用 LoggerFactory 选择日志实现，比较 JDK、SLF4J、Log4j 2、标准输出和无日志适配器的级别判断及消息分发，附独立运行示例。"
keywords: ["Cobble", "Java 17", "运行环境", "运行诊断", "选择日志实现", "cobble-lang", "LoggerFactory", "useJdkLogger", "getLogger", "日志适配器和级别", "Logger", "nullOutputStream", "setOut"]
---

## 运行示例 {#example}

保存为 `src/main/java/LogsDemo.java`。

```java
import net.hasor.cobble.logging.LoggerFactory;

public class LogsDemo {
    public static void main(String[] args) throws Exception {
        LoggerFactory.useJdkLogger();
        var log = LoggerFactory.getLogger(LogsDemo.class);
        System.out.println(log.getClass().getSimpleName());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LogsDemo
```

## 结果说明 {#result}

```text
Jdk14LoggingImpl
```

工厂选择会影响后续调用，应用应在初始化时统一设置。

## 日志适配器和级别 {#log-adapters}

先引入[日志示例依赖](../index.md#logging)。在独立进程中切换工厂并向各实现发送相同的五级消息。这里单独收集标准输出，只列出经过验证的适配器，实际日志由各后端配置决定。

保存为 `src/main/java/LogAdapters.java`。

```java
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import net.hasor.cobble.logging.Logger;
import net.hasor.cobble.logging.LoggerFactory;
import net.hasor.cobble.logging.log4j2.Logger4J2AbstractLoggerImpl;
import net.hasor.cobble.logging.log4j2.Logger4J2LoggerImpl;
import net.hasor.cobble.logging.stdout.StdOutImpl;

public class LogAdapters {
    public static void main(String[] args) throws Exception {
        var names = new ArrayList<String>();
        var console = System.out;
        try (var capture = new PrintStream(OutputStream.nullOutputStream())) {
            System.setOut(capture);
            LoggerFactory.useNoLogger();
            check(Logger.getLogger("quiet"), names);
            LoggerFactory.useCustomLogger(StdOutImpl.class);
            check(Logger.getLogger("console"), names);
            LoggerFactory.useJdkLogger();
            check(Logger.getLogger("jul"), names);
            LoggerFactory.useSlf4jLogger();
            check(Logger.getLogger("slf"), names);
            LoggerFactory.useLog4J2Logger();
            check(Logger.getLogger("log4j"), names);
            var nativeLog = org.apache.logging.log4j.LogManager.getLogger("native");
            check(new Logger4J2LoggerImpl(nativeLog), names);
            if (nativeLog instanceof org.apache.logging.log4j.spi.AbstractLogger base) {
                check(new Logger4J2AbstractLoggerImpl(base), names);
            }
        } finally {
            System.setOut(console);
        }
        names.forEach(System.out::println);
    }

    static void check(Logger logger, List<String> names) {
        boolean trace = logger.isTraceEnabled();
        boolean debug = logger.isDebugEnabled();
        logger.trace("trace=" + trace);
        logger.debug("debug=" + debug);
        logger.info("start");
        logger.warn("retry");
        logger.error("sample failure");
        names.add(logger.getClass().getSimpleName());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LogAdapters
```

```text
NoLoggingImpl
StdOutImpl
Jdk14LoggingImpl
Slf4jImpl
Logger4J2Impl
Logger4J2LoggerImpl
Logger4J2AbstractLoggerImpl
```

## 方法参考 {#api}

### 记录器选择 {#api-selecting-a-logger}

先确定后端，再按名称或类型取得记录器。构造昂贵的调试信息之前先检查相应日志级别是否启用。

`net.hasor.cobble.logging.Logger`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Logger.debug(String)` | `s` | `void` |
| `Logger.error(String)` | `s` | `void` |
| `Logger.error(String, Throwable)` | `s, e` | `void` |
| `Logger.getLogger(Class<?>)` | `clazz` | `Logger` |
| `Logger.getLogger(String)` | `logger` | `Logger` |
| `Logger.info(String)` | `s` | `void` |
| `Logger.isDebugEnabled()` | — | `boolean` |
| `Logger.isTraceEnabled()` | — | `boolean` |
| `Logger.trace(String)` | `s` | `void` |
| `Logger.warn(String)` | `s` | `void` |
| `Logger.warn(String, Throwable)` | `s, e` | `void` |

`net.hasor.cobble.logging.LoggerFactory`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `LoggerFactory.getLogger(Class<?>)` | `clazz` | `Logger` |
| `LoggerFactory.getLogger(String)` | `logger` | `Logger` |
| `LoggerFactory.useCustomLogger(Class<? extends Logger>)` | `clazz` | `void` |
| `LoggerFactory.useJdkLogger()` | — | `void` |
| `LoggerFactory.useLog4J2Logger()` | — | `void` |
| `LoggerFactory.useNoLogger()` | — | `void` |
| `LoggerFactory.useSlf4jLogger()` | — | `void` |
| `LoggerFactory.useStdOutLogger()` | — | `void` |

### 日志后端适配 {#api-backend-adapters}

同一日志级别在各适配器中对应不同后端。异常作为独立参数传递可保留堆栈；无日志实现会忽略输出。

`net.hasor.cobble.logging.jdk14.Jdk14LoggingImpl`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Jdk14LoggingImpl.debug(String)` | `s` | `void` |
| `Jdk14LoggingImpl.error(String)` | `s` | `void` |
| `Jdk14LoggingImpl.error(String, Throwable)` | `s, e` | `void` |
| `Jdk14LoggingImpl.info(String)` | `s` | `void` |
| `Jdk14LoggingImpl.isDebugEnabled()` | — | `boolean` |
| `Jdk14LoggingImpl.isTraceEnabled()` | — | `boolean` |
| `Jdk14LoggingImpl.trace(String)` | `s` | `void` |
| `Jdk14LoggingImpl.warn(String)` | `s` | `void` |
| `Jdk14LoggingImpl.warn(String, Throwable)` | `s, e` | `void` |

`net.hasor.cobble.logging.log4j2.Logger4J2AbstractLoggerImpl`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Logger4J2AbstractLoggerImpl.debug(String)` | `s` | `void` |
| `Logger4J2AbstractLoggerImpl.error(String)` | `s` | `void` |
| `Logger4J2AbstractLoggerImpl.error(String, Throwable)` | `s, e` | `void` |
| `Logger4J2AbstractLoggerImpl.info(String)` | `s` | `void` |
| `Logger4J2AbstractLoggerImpl.isDebugEnabled()` | — | `boolean` |
| `Logger4J2AbstractLoggerImpl.isTraceEnabled()` | — | `boolean` |
| `Logger4J2AbstractLoggerImpl.trace(String)` | `s` | `void` |
| `Logger4J2AbstractLoggerImpl.warn(String)` | `s` | `void` |
| `Logger4J2AbstractLoggerImpl.warn(String, Throwable)` | `s, e` | `void` |

`net.hasor.cobble.logging.log4j2.Logger4J2Impl`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Logger4J2Impl.debug(String)` | `s` | `void` |
| `Logger4J2Impl.error(String)` | `s` | `void` |
| `Logger4J2Impl.error(String, Throwable)` | `s, e` | `void` |
| `Logger4J2Impl.info(String)` | `s` | `void` |
| `Logger4J2Impl.isDebugEnabled()` | — | `boolean` |
| `Logger4J2Impl.isTraceEnabled()` | — | `boolean` |
| `Logger4J2Impl.trace(String)` | `s` | `void` |
| `Logger4J2Impl.warn(String)` | `s` | `void` |
| `Logger4J2Impl.warn(String, Throwable)` | `s, e` | `void` |

`net.hasor.cobble.logging.log4j2.Logger4J2LoggerImpl`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Logger4J2LoggerImpl.debug(String)` | `s` | `void` |
| `Logger4J2LoggerImpl.error(String)` | `s` | `void` |
| `Logger4J2LoggerImpl.error(String, Throwable)` | `s, e` | `void` |
| `Logger4J2LoggerImpl.info(String)` | `s` | `void` |
| `Logger4J2LoggerImpl.isDebugEnabled()` | — | `boolean` |
| `Logger4J2LoggerImpl.isTraceEnabled()` | — | `boolean` |
| `Logger4J2LoggerImpl.trace(String)` | `s` | `void` |
| `Logger4J2LoggerImpl.warn(String)` | `s` | `void` |
| `Logger4J2LoggerImpl.warn(String, Throwable)` | `s, e` | `void` |

`net.hasor.cobble.logging.nologging.NoLoggingImpl`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NoLoggingImpl.debug(String)` | `s` | `void` |
| `NoLoggingImpl.error(String)` | `s` | `void` |
| `NoLoggingImpl.error(String, Throwable)` | `s, e` | `void` |
| `NoLoggingImpl.info(String)` | `s` | `void` |
| `NoLoggingImpl.isDebugEnabled()` | — | `boolean` |
| `NoLoggingImpl.isTraceEnabled()` | — | `boolean` |
| `NoLoggingImpl.trace(String)` | `s` | `void` |
| `NoLoggingImpl.warn(String)` | `s` | `void` |
| `NoLoggingImpl.warn(String, Throwable)` | `s, e` | `void` |

`net.hasor.cobble.logging.slf4j.Slf4jImpl`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Slf4jImpl.debug(String)` | `s` | `void` |
| `Slf4jImpl.error(String)` | `s` | `void` |
| `Slf4jImpl.error(String, Throwable)` | `s, e` | `void` |
| `Slf4jImpl.info(String)` | `s` | `void` |
| `Slf4jImpl.isDebugEnabled()` | — | `boolean` |
| `Slf4jImpl.isTraceEnabled()` | — | `boolean` |
| `Slf4jImpl.trace(String)` | `s` | `void` |
| `Slf4jImpl.warn(String)` | `s` | `void` |
| `Slf4jImpl.warn(String, Throwable)` | `s, e` | `void` |

`net.hasor.cobble.logging.stdout.StdOutImpl`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StdOutImpl.debug(String)` | `s` | `void` |
| `StdOutImpl.error(String)` | `s` | `void` |
| `StdOutImpl.error(String, Throwable)` | `s, e` | `void` |
| `StdOutImpl.info(String)` | `s` | `void` |
| `StdOutImpl.isDebugEnabled()` | — | `boolean` |
| `StdOutImpl.isTraceEnabled()` | — | `boolean` |
| `StdOutImpl.trace(String)` | `s` | `void` |
| `StdOutImpl.warn(String)` | `s` | `void` |
| `StdOutImpl.warn(String, Throwable)` | `s, e` | `void` |

## 延伸阅读 {#related}

- [提取异常原因](exceptions.md)
- [传递函数异常](functions.md)
- [读取系统属性](system.md)
