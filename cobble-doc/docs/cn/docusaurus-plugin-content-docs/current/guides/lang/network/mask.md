---
slug: /guides/mask
sidebar_position: 3
title: "计算子网掩码 · NetworkUtils"
sidebar_label: "计算子网掩码"
description: "Cobble NetworkUtils · 把 IPv4 前缀长度传给 maskToStringByPrefixLength 得到点分掩码。比较 24 位和 16 位前缀对应的网络位数。"
keywords: ["Cobble", "Java 17", "网络", "地址处理", "计算子网掩码", "cobble-lang", "NetworkUtils", "maskToStringByPrefixLength", "掩码字节顺序", "maskByPrefixLength", "ipDataByInt"]
---

## 运行示例 {#example}

保存为 `src/main/java/MaskDemo.java`。

```java
import net.hasor.cobble.NetworkUtils;

public class MaskDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(NetworkUtils.maskToStringByPrefixLength(24));
        System.out.println(NetworkUtils.maskToStringByPrefixLength(16));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MaskDemo
```

## 结果说明 {#result}

```text
255.255.255.0
255.255.0.0
```

比较 24 位和 16 位前缀对应的网络位数。

## 掩码字节顺序 {#mask-bytes}

将前缀长度转换为整数和字节数组。用无符号方式展示每个字节，本机地址只检查地址族。

保存为 `src/main/java/MaskBytes.java`。

```java
import net.hasor.cobble.NetworkUtils;

public class MaskBytes {
    public static void main(String[] args) throws Exception {
        int mask = NetworkUtils.maskByPrefixLength(24);
        for (byte b : NetworkUtils.ipDataByInt(mask)) {
            System.out.println(Byte.toUnsignedInt(b));
        }
        System.out.println(NetworkUtils.localAddrForIPv4().stream().noneMatch(ip -> ip.contains(":")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MaskBytes
```

```text
255
255
255
0
true
```

## 方法参考 {#api}

### 前缀长度 {#api-prefix-lengths}

需要显示时取得点分文本，做位运算时使用数值表示。IPv4 的前缀长度应在 0 到 32 之间。

`net.hasor.cobble.NetworkUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NetworkUtils.maskByPrefixLength(int)` | `length` | `int` |
| `NetworkUtils.maskToStringByPrefixLength(int)` | `length` | `String` |

## 延伸阅读 {#related}

- [转换国际化域名](io-network.md)
- [转换 IP 地址](ip-addresses.md)
- [选择绑定地址](bind.md)
