---
slug: /guides/io-network
sidebar_position: 1
title: "转换国际化域名 · NetworkUtils"
sidebar_label: "转换国际化域名"
description: "使用 IOUtils 按 UTF-8 逐行读取域名列表，用 NetworkUtils 在 Unicode 域名和 DNS 使用的 ASCII 域名之间双向转换。"
keywords: ["Cobble", "Java 17", "网络", "地址处理", "转换国际化域名", "cobble-lang", "IOUtils", "NetworkUtils", "Punycode", "toDNSAscii", "readLines"]
---

导入域名清单时，把中文域名转为 DNS 使用的 ASCII 形式，显示给用户时再转回 Unicode。输入只包含域名，省略协议、端口和路径。

## 读取 UTF-8 文本 {#read-domains}

例子用内存流模拟一份两行的清单。`IOUtils.readLines` 会一次读完整份清单，返回每行对应的字符串。

把代码保存为 `src/main/java/DomainDemo.java`。

```java
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import net.hasor.cobble.NetworkUtils;
import net.hasor.cobble.io.IOUtils;

public class DomainDemo {
    public static void main(String[] args) throws IOException {
        String names = "中国.中国\nexample.org";
        try (var input = IOUtils.toInputStream(names, StandardCharsets.UTF_8)) {
            for (String name : IOUtils.readLines(input, StandardCharsets.UTF_8)) {
                String ascii = NetworkUtils.toDNSAscii(name);
                System.out.println(ascii + " -> " + NetworkUtils.toDNSUnicode(ascii));
            }
        }
    }
}
```

## 比较两种表示 {#run}

```bash
mvn -q compile exec:java -Dexec.mainClass=DomainDemo
```

```text
xn--fiqs8s.xn--fiqs8s -> 中国.中国
example.org -> example.org
```

`toDNSAscii` 把中文标签编码为以 `xn--` 开头的形式，`toDNSUnicode` 还原可读名称。两次转换都在本地完成，无需向 DNS 服务器发送查询。

## 方法参考 {#api}

### 域名转换 {#api-domain-conversion}

只把主机名传给 DNS 转换函数。包含协议、路径或端口的地址应先拆分，再对主机部分编码或解码。

`net.hasor.cobble.NetworkUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NetworkUtils.toDNSAscii(String)` | `name` | `String` |
| `NetworkUtils.toDNSUnicode(String)` | `name` | `String` |

## 延伸阅读 {#related}

- [逐行读取](../streams/line-iterator.md)
- [转换 IP 地址](ip-addresses.md)
- [计算子网掩码](mask.md)
