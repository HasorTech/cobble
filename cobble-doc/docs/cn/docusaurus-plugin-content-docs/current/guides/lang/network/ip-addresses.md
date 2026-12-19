---
slug: /guides/ip-addresses
sidebar_position: 2
title: "转换 IP 地址 · NetworkUtils"
sidebar_label: "转换 IP 地址"
description: "Cobble NetworkUtils · 将 IPv4 地址转为 int 后，最高位为 1 时数值会显示为负数。用 ipDataToString 可还原点分十进制形式。"
keywords: ["Cobble", "Java 17", "网络", "地址处理", "转换 IP 地址", "cobble-lang", "NetworkUtils", "ipStrToBytes", "ipDataByBytes", "ipDataToString"]
---

## 运行示例 {#example}

保存为 `src/main/java/IpAddressesDemo.java`。

```java
import net.hasor.cobble.NetworkUtils;

public class IpAddressesDemo {
    public static void main(String[] args) throws Exception {
        byte[] bytes = NetworkUtils.ipStrToBytes("192.0.2.1");
        int value = NetworkUtils.ipDataByBytes(bytes);
        System.out.println(value);
        System.out.println(NetworkUtils.ipDataToString(value));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=IpAddressesDemo
```

## 结果说明 {#result}

```text
-1073741311
192.0.2.1
```

用 ipDataToString 可还原点分十进制形式。

## 方法参考 {#api}

### 地址表示 {#api-address-formats}

按输入选择点分字符串、整数或字节表示。Java 的 int 有符号，判断地址是否相同时应比较位模式或还原后的地址。

`net.hasor.cobble.NetworkUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NetworkUtils.ipDataByBytes(byte[])` | `ipData` | `int` |
| `NetworkUtils.ipDataByInt(int)` | `ipData` | `byte[]` |
| `NetworkUtils.ipDataToString(byte[])` | `ipData` | `String` |
| `NetworkUtils.ipDataToString(int)` | `ipData` | `String` |
| `NetworkUtils.ipStrToBytes(String)` | `ipData` | `byte[]` |

## 延伸阅读 {#related}

- [转换国际化域名](io-network.md)
- [计算子网掩码](mask.md)
- [选择绑定地址](bind.md)
