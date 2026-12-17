# Cobble Settings

Cobble Settings 用统一的接口读取和合并 Properties、XML、YAML 配置。依赖坐标为 `net.hasor:cobble-settings`，版本选择见[引入依赖](../README.md#引入依赖)。

## 选择配置来源

| 来源 | 入口 |
| --- | --- |
| 类路径资源 | `new DefaultSettings("app.yaml")` |
| 本地文件 | `new DefaultSettings(new File("config/app.properties"))` |
| 配置文本 | `settings.loadStringBody(text, type)` |

## 合并配置

先用 Properties 设置默认端口，再用 YAML 覆盖。读取单值时取最后加载的值，读取数组时按加载顺序保留所有值。

```java
import java.io.IOException;
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.provider.StreamType;

public class SettingsDemo {
    public static void main(String[] args) throws IOException {
        var settings = new DefaultSettings();
        settings.loadStringBody("server.port=8080", StreamType.Properties);
        settings.loadStringBody("server:\n  port: 9090", StreamType.Yaml);

        System.out.println(settings.getInteger("server.port"));                       // 9090
        System.out.println(Arrays.toString(settings.getIntegerArray("server.port"))); // [8080, 9090]
    }
}
```

更多用法见[配置读取与合并](src/test/java/net/hasor/cobble/setting/SettingsTest.java)和 [XML 配置](src/test/java/net/hasor/cobble/setting/XmlProviderTest.java)。
