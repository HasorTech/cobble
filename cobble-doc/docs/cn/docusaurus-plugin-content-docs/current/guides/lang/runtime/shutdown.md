---
slug: /guides/shutdown
sidebar_position: 2
title: "注册退出钩子 · SystemUtils"
sidebar_label: "注册退出钩子"
description: "Cobble SystemUtils · 注册 JVM 退出任务后保存返回的句柄。提前完成清理时关闭句柄即可撤销注册，示例结束时不会再次执行清理逻辑。"
keywords: ["Cobble", "Java 17", "运行环境", "JVM", "注册退出钩子", "cobble-lang", "SystemUtils", "registerShutdownHook", "按任务撤销", "unregisterShutdownHook"]
---

## 运行示例 {#example}

保存为 `src/main/java/ShutdownDemo.java`。

```java
import net.hasor.cobble.SystemUtils;

public class ShutdownDemo {
    public static void main(String[] args) throws Exception {
        var hook = SystemUtils.registerShutdownHook(() -> {
            System.out.println("shutdown");
            return null;
        });
        hook.close();
        System.out.println("removed");
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ShutdownDemo
```

## 结果说明 {#result}

```text
removed
```

提前完成清理时关闭句柄即可撤销注册，示例结束时不会再次执行清理逻辑。

## 按任务撤销 {#remove-task}

保留同一个任务引用用于撤销，检查第一次和重复撤销的返回值。

保存为 `src/main/java/RemoveTask.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.SystemUtils;

public class RemoveTask {
    public static void main(String[] args) throws Exception {
        java.util.concurrent.Callable<Void> task = () -> null;
        SystemUtils.registerShutdownHook(task);
        System.out.println(Arrays.asList(
                SystemUtils.unregisterShutdownHook(task), SystemUtils.unregisterShutdownHook(task)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RemoveTask
```

```text
[true, false]
```

## 方法参考 {#api}

### 退出回调 {#api-shutdown-hooks}

注册后保存返回句柄。资源提前释放时取消退出回调，避免在关闭阶段重复清理同一资源。

`net.hasor.cobble.SystemUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SystemUtils.registerShutdownHook(Callable<?>)` | `shutdownHook` | `AutoCloseable` |
| `SystemUtils.unregisterShutdownHook(Callable<?>)` | `shutdownHook` | `boolean` |

## 延伸阅读 {#related}

- [读取系统属性](system.md)
- [选择日志实现](logs.md)
- [提取异常原因](exceptions.md)
