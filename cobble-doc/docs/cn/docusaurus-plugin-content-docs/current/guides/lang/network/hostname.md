---
slug: /guides/hostname
sidebar_position: 7
title: "校验主机名 · JsseUtils"
sidebar_label: "校验主机名"
description: "Cobble JsseUtils · 用 matchesCertificateIdentity 检查证书中声明的 DNS 名称。这里仅演示名称匹配，建立连接时仍须正常验证证书链和有效期。"
keywords: ["Cobble", "Java 17", "网络", "TLS", "校验主机名", "cobble-lang", "JsseUtils", "loadKeyStore", "getInstance", "newInputStream", "getCertificate", "matchesCertificateIdentity"]
---

## 运行示例 {#example}

保存为 `src/main/java/HostnameDemo.java`。

在空的示例工程根目录用 JDK 生成一次性测试证书。密码仅用于本地演示，完成后删除 demo.p12。

```bash
keytool -genkeypair -alias demo -keyalg EC -keystore demo.p12 -storetype PKCS12 -storepass changeit -dname CN=docs.test -ext SAN=dns:docs.test -validity 1
```

```java
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import net.hasor.cobble.JsseUtils;

public class HostnameDemo {
    public static void main(String[] args) throws Exception {
        var store = KeyStore.getInstance("PKCS12");
        try (var in = Files.newInputStream(Path.of("demo.p12"))) {
            JsseUtils.loadKeyStore(store, in, "changeit".toCharArray());
        }
        var cert = (X509Certificate) store.getCertificate("demo");
        System.out.println(JsseUtils.matchesCertificateIdentity(cert, "docs.test"));
        System.out.println(JsseUtils.matchesCertificateIdentity(cert, "other.test"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=HostnameDemo
```

## 结果说明 {#result}

```text
true
false
```

这里仅演示名称匹配，建立连接时仍须正常验证证书链和有效期。

## 方法参考 {#api}

### 主机身份 {#api-host-identity}

区分 IP 地址和 DNS 名称。端点名称核对依赖实际目标地址，仍应保留连接中的证书链验证。

`net.hasor.cobble.JsseUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `JsseUtils.isIpHost(String)` | `host` | `boolean` |
| `JsseUtils.matchesCertificateIdentity(X509Certificate, String)` | `certificate, host` | `boolean` |
| `JsseUtils.verifyHttpsEndpointIdentity(SSLEngine)` | `engine` | `void` |

## 延伸阅读 {#related}

- [加载证书](tls.md)
- [转换国际化域名](io-network.md)
- [转换 IP 地址](ip-addresses.md)
