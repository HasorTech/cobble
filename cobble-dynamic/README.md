# Cobble Dynamic

Cobble Dynamic 基于 ASM 生成 Java 代理类。依赖坐标为 `net.hasor:cobble-dynamic`，版本选择见[引入依赖](../README.md#引入依赖)。

## 选择代理方式

| 需求 | 入口 |
| --- | --- |
| 拦截已有对象的方法调用 | `Proxy.newProxyInstance` |
| 生成增强类，再按需创建实例 | `Proxy.newProxyClass` |
| 为代理添加接口或属性 | `DynamicConfig.addImplements`、`DynamicConfig.addProperty` |

## 拦截已有对象的方法

下面只拦截 `greet`，调用 `proceed()` 执行原方法，再给返回值加上感叹号。

```java
import net.hasor.cobble.dynamic.Proxy;

public class GreetingDemo {
    public static class Greeter {
        public String greet(String name) {
            return "你好，" + name;
        }
    }

    public static void main(String[] args) {
        Greeter proxy = Proxy.newProxyInstance(new Greeter(),
                method -> method.getName().equals("greet"),
                call -> call.proceed() + "！");
        System.out.println(proxy.greet("小林")); // 你好，小林！
    }
}
```

包装已有对象时，目标类须为可继承的公开类，并提供可访问的无参构造方法。`final` 方法无法拦截。

更多用法见[注解拦截](src/test/java/net/hasor/cobble/dynamic/AnnoTest.java)和[动态属性](src/test/java/net/hasor/cobble/dynamic/PropertyTest.java)。
