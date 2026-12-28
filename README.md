# Cobble

Cobble 是一套 Java 17+ 工具库。可以按需引入单个模块，也可以用 `cobble-all` 一次引入全部功能。

## 选择模块

| 模块                                         | 适用场景                                                   |
|----------------------------------------------|------------------------------------------------------------|
| [cobble-lang](cobble-lang/README.md)         | 处理字符串、集合、文件和域名，使用反射、并发工具和事件总线 |
| [cobble-dynamic](cobble-dynamic/README.md)   | 拦截方法调用，为对象添加接口或属性                         |
| [cobble-loader](cobble-loader/README.md)     | 扫描目录和 JAR，加载资源，隔离插件类                       |
| [cobble-settings](cobble-settings/README.md) | 读取和合并 Properties、XML、YAML 配置                      |
| [cobble-schema](cobble-schema/README.md)     | 数据结构描述：建模、JSON Schema / OpenAPI / XSD 编解码、遍历校验 |

## 引入依赖

各模块的 Maven `groupId` 均为 `net.hasor`。将 `cobble.version` 设为所需的版本(https://www.hasor.net/cobble) 。

```xml

<dependency>
    <groupId>net.hasor</groupId>
    <artifactId>cobble-all</artifactId>
    <version>${cobble.version}</version>
</dependency>
```

`cobble-all` 已包含上表全部模块，避免在同一项目中重复引入。

## 本地构建

在仓库根目录运行 `./build.sh package` 打包，或运行 `./build.sh package test` 同时执行单元测试。当前开发版本见 [gradle.properties](gradle.properties)。

文档预览与构建见 [Cobble 文档站](cobble-doc/README.md)。

## 许可

项目采用 [Apache License 2.0](LICENSE.txt)。部分代码源自 MyBatis、Netty、Spring、Spring Boot、JDK 和 Apache Commons 等项目，相关许可见各源文件头部。
