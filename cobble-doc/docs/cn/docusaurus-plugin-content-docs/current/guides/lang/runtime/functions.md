---
slug: /guides/functions
sidebar_position: 6
title: "传递函数异常 · EFunction"
sidebar_label: "传递函数异常"
description: "Cobble EFunction · 直接调用 eApply 时可以声明受检异常。适配到 Function.apply 后异常会被包装，捕获运行时异常后可检查原因。"
keywords: ["Cobble", "Java 17", "运行环境", "运行诊断", "传递函数异常", "cobble-lang", "EFunction", "isEmpty", "eApply", "apply", "可抛异常的函数", "Callable", "EConsumer", "eAccept", "eGet"]
---

## 运行示例 {#example}

保存为 `src/main/java/FunctionsDemo.java`。

```java
import java.io.IOException;
import net.hasor.cobble.function.EFunction;

public class FunctionsDemo {
    public static void main(String[] args) throws Exception {
        EFunction<String, Integer, IOException> size = s -> {
            if (s.isEmpty()) {
                throw new IOException("empty");
            }
            return s.length();
        };
        System.out.println(size.eApply("abc"));
        try {
            size.apply("");
        } catch (RuntimeException ex) {
            System.out.println(ex.getCause().getMessage());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FunctionsDemo
```

## 结果说明 {#result}

```text
3
empty
```

适配到 Function.apply 后异常会被包装，捕获运行时异常后可检查原因。

## 可抛异常的函数 {#checked-actions}

将读值、消费和执行封装为三个步骤。比较显式声明异常的入口与标准函数接口入口。

保存为 `src/main/java/CheckedActions.java`。

```java
import java.io.IOException;
import net.hasor.cobble.function.Callable;
import net.hasor.cobble.function.EConsumer;
import net.hasor.cobble.function.ESupplier;

public class CheckedActions {
    public static void main(String[] args) throws Exception {
        ESupplier<String, IOException> source = () -> "ok";
        EConsumer<String, IOException> sink = value -> System.out.println(value);
        Callable task = () -> sink.eAccept(source.eGet());
        task.run();
        sink.accept(source.get());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CheckedActions
```

```text
ok
ok
```

## 方法参考 {#api}

### 受检异常和释放 {#api-checked-exceptions-and-release}

带 e 前缀的函数入口允许传递受检异常。适配普通函数接口时关注异常包装。Release 由资源拥有者在清理阶段调用。

`net.hasor.cobble.function.EConsumer`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `EConsumer.accept(T)` | `t` | `void` |
| `EConsumer.eAccept(T)` | `t` | `void` |

`net.hasor.cobble.function.EFunction`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `EFunction.apply(T)` | `t` | `R` |
| `EFunction.eApply(T)` | `t` | `R` |

`net.hasor.cobble.function.ESupplier`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ESupplier.eGet()` | — | `T` |
| `ESupplier.get()` | — | `T` |

`net.hasor.cobble.function.Callable`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Callable.run()` | — | `void` |

`net.hasor.cobble.function.Release`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Release.release()` | — | `void` |

## 延伸阅读 {#related}

- [选择日志实现](logs.md)
- [提取异常原因](exceptions.md)
- [读取系统属性](system.md)
