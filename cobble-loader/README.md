# Cobble Loader

Cobble Loader 用于扫描和加载资源，也支持按来源隔离类。依赖坐标为 `net.hasor:cobble-loader`，版本选择见[引入依赖](../README.md#引入依赖)。

## 选择加载器

| 资源来源或需求 | 加载器 |
| --- | --- |
| 应用类路径 | `ClassPathResourceLoader` |
| 本地目录 | `PathResourceLoader` |
| JAR、ZIP 和嵌套 JAR | `JarResourceLoader` |
| 将子目录作为资源根目录 | `PrefixResourceLoader` |
| 合并多个来源 | `MultiResourceLoader` |
| 限制导入或导出的资源范围 | `ImportResourceLoader`、`ExportResourceLoader` |

## 扫描目录

递归查找 `config/` 下的 Properties 文件，打印相对于该目录的路径。例如，`config/db/app.properties` 会输出 `db/app.properties`。

```java
import java.io.File;
import java.io.IOException;
import net.hasor.cobble.loader.MatchType;
import net.hasor.cobble.loader.ScanEvent;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class ScanDemo {
    public static void main(String[] args) throws IOException {
        try (var loader = new PathResourceLoader(new File("config"))) {
            var files = loader.scanResources(MatchType.Suffix, ScanEvent::getName, new String[] { ".properties" });
            files.forEach(System.out::println);
        }
    }
}
```

扫描类路径时须指定[匹配方式](src/main/java/net/hasor/cobble/loader/MatchType.java)和非空路径，不能使用 `MatchType.None`。

更多用法见[嵌套 JAR](src/test/java/net/hasor/cobble/loader/providers/JarResourceLoaderTests.java)和[类加载隔离](src/test/java/net/hasor/cobble/loader/providers/MultiResourceLoaderTests.java)。
