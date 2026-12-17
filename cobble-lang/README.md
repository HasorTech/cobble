# Cobble Lang

Cobble Lang 是 Java 17+ 基础工具库。依赖坐标为 `net.hasor:cobble-lang`，版本选择见[引入依赖](../README.md#引入依赖)。

## 常用工具

| 用途 | 主要类 |
| --- | --- |
| 字符串、数组与集合 | `StringUtils`、`ArrayUtils`、`CollectionUtils` |
| Bean 属性、反射与类型转换 | `BeanUtils`、`ClassUtils`、`ResolvableType`、`ConverterUtils` |
| 文件、流与编解码 | `FileUtils`、`IOUtils`、`Base64`、`HexUtils` |
| 网络、域名与证书 | `NetworkUtils`、`JsseUtils` |
| 并发、定时与限流 | `Future`、`HashedWheelTimer`、`QoSBucket` |
| 数据结构与缓存 | `BeanMap`、`LinkedCaseInsensitiveMap`、`SimpleLRU` |
| 对象创建与作用域 | `Provider`、`Scope` |
| 进程内事件发布与订阅 | `EventBus`、`Topic`、`Subscription` |

## 国际化域名

[NetworkUtils](src/main/java/net/hasor/cobble/NetworkUtils.java) 支持 Unicode 域名与 Punycode 双向转换。请传入域名，省略协议和路径。非法域名会抛出 `IllegalArgumentException`。

```java
import net.hasor.cobble.NetworkUtils;

String ascii = NetworkUtils.toDNSAscii("中国.中国"); // xn--fiqs8s.xn--fiqs8s
String name = NetworkUtils.toDNSUnicode(ascii);    // 中国.中国
```

## 事件总线

`new EventBus()` 创建独立总线，`EventBus.global()` 共享当前类加载器内的总线。`publish(...).get()` 等待所有回调完成，退出 `try` 块后自动取消订阅。

```java
import net.hasor.cobble.bus.EventBus;

var topic = new EventBus().topic("lifecycle", String.class);
try (var subscription = topic.subscribe(System.out::println)) {
    topic.publish("started").get(); // 输出 started
}
```

更多用法见[串行与并行派发](src/test/java/net/hasor/cobble/bus/EventBusTest.java)和[有界异步订阅与背压](src/test/java/net/hasor/cobble/bus/BackpressureTest.java)。
