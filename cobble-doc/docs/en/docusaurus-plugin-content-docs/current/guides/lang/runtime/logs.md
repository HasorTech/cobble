---
slug: /guides/logs
sidebar_position: 3
title: "Select a logger · LoggerFactory"
sidebar_label: "Select a logger"
description: "Choose a LoggerFactory backend and exercise level checks and message delivery with JUL, SLF4J, Log4j 2, standard output and silent adapters."
keywords: ["Cobble", "Java 17", "Runtime", "Diagnostics", "Select a logger", "cobble-lang", "LoggerFactory", "useJdkLogger", "getLogger", "Log adapters and levels", "Logger", "nullOutputStream", "setOut"]
---

## Run the example {#example}

Save the class as `src/main/java/LogsDemo.java`.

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

## Reading the result {#result}

```text
Jdk14LoggingImpl
```

The factory setting affects later calls, so choose it during initialization.

## Log adapters and levels {#log-adapters}

Add the [logging dependencies](../index.md#logging) first. Switch factories in an isolated process and send the same five levels to each adapter. Capture standard output and list the adapters tested. Backend configuration controls emitted log lines.

Save as `src/main/java/LogAdapters.java`.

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

## Method reference {#api}

### Selecting a logger {#api-selecting-a-logger}

Choose a backend before obtaining a logger by name or class. Check the level before constructing expensive diagnostics.

`net.hasor.cobble.logging.Logger`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `LoggerFactory.getLogger(Class<?>)` | `clazz` | `Logger` |
| `LoggerFactory.getLogger(String)` | `logger` | `Logger` |
| `LoggerFactory.useCustomLogger(Class<? extends Logger>)` | `clazz` | `void` |
| `LoggerFactory.useJdkLogger()` | — | `void` |
| `LoggerFactory.useLog4J2Logger()` | — | `void` |
| `LoggerFactory.useNoLogger()` | — | `void` |
| `LoggerFactory.useSlf4jLogger()` | — | `void` |
| `LoggerFactory.useStdOutLogger()` | — | `void` |

### Backend adapters {#api-backend-adapters}

Adapters forward equivalent levels to different backends. Pass exceptions separately to retain stack traces. The no-op adapter discards output.

`net.hasor.cobble.logging.jdk14.Jdk14LoggingImpl`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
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

## Related guides {#related}

- [Inspect exception causes](exceptions.md)
- [Propagate callback exceptions](functions.md)
- [Read system properties](system.md)
