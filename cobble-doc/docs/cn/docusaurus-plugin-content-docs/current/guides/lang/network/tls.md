---
slug: /guides/tls
sidebar_position: 6
title: "加载证书 · JsseUtils"
sidebar_label: "加载证书"
description: "Cobble JsseUtils · 用 loadKeyStore 从本地 PKCS12 文件加载测试证书。按别名检查证书类型，加载成功只说明文件可读，信任策略仍需单独配置。"
keywords: ["Cobble", "Java 17", "网络", "TLS", "加载证书", "cobble-lang", "JsseUtils", "loadKeyStore", "getInstance", "newInputStream", "containsAlias", "getCertificate", "密钥管理和对端检查", "toCharArray"]
---

## 运行示例 {#example}

保存为 `src/main/java/TlsDemo.java`。

在空的示例工程根目录用 JDK 生成一次性测试证书。密码仅用于本地演示，完成后删除 demo.p12。

```bash
keytool -genkeypair -alias demo -keyalg EC -keystore demo.p12 -storetype PKCS12 -storepass changeit -dname CN=docs.test -ext SAN=dns:docs.test -validity 1
```

```java
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import net.hasor.cobble.JsseUtils;

public class TlsDemo {
    public static void main(String[] args) throws Exception {
        var store = KeyStore.getInstance("PKCS12");
        try (var in = Files.newInputStream(Path.of("demo.p12"))) {
            JsseUtils.loadKeyStore(store, in, "changeit".toCharArray());
        }
        System.out.println(store.containsAlias("demo"));
        System.out.println(store.getCertificate("demo").getType());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TlsDemo
```

## 结果说明 {#result}

```text
true
X.509
```

按别名检查证书类型，加载成功只说明文件可读，信任策略仍需单独配置。

## 密钥管理和对端检查 {#tls-managers}

复用上面的测试证书。未握手的引擎没有对端证书，身份检查应失败。实际连接须完成可信握手并验证主机名。

保存为 `src/main/java/TlsManagers.java`。

```java
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.util.Arrays;
import net.hasor.cobble.JsseUtils;

public class TlsManagers {
    public static void main(String[] args) throws Exception {
        char[] password = "changeit".toCharArray();
        var store = KeyStore.getInstance("PKCS12");
        try (var in = Files.newInputStream(Path.of("demo.p12"))) {
            store.load(in, password);
        }
        var keys = JsseUtils.buildKeyManagerFactory(store, password, null);
        var trust = JsseUtils.buildTrustManagerFactory(store, null);
        var wrapped = JsseUtils.wrapTrustManagers(trust.getTrustManagers());
        System.out.println(Arrays.asList(
                keys.getKeyManagers().length > 0, wrapped.getTrustManagers().length > 0));
        System.out.println(Arrays.asList(JsseUtils.isIpHost("127.0.0.1"), JsseUtils.isIpHost("docs.test")));
        var engine = javax.net.ssl.SSLContext.getDefault().createSSLEngine("docs.test", 443);
        engine.setUseClientMode(true);
        var options = engine.getSSLParameters();
        options.setEndpointIdentificationAlgorithm("HTTPS");
        engine.setSSLParameters(options);
        try {
            JsseUtils.verifyHttpsEndpointIdentity(engine);
        } catch (javax.net.ssl.SSLException expected) {
            System.out.println("unverified peer");
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TlsManagers
```

```text
[true, true]
[true, false]
unverified peer
```

## 方法参考 {#api}

### 密钥库和管理器 {#api-stores-and-managers}

密钥管理器负责本地身份材料，信任管理器用于验证对端。读取密钥库成功只表明文件可访问。

`net.hasor.cobble.JsseUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `JsseUtils.buildKeyManagerFactory(KeyStore, char[], KeyManagerFactory)` | `keyStore, passwordChars, kmf` | `KeyManagerFactory` |
| `JsseUtils.buildTrustManagerFactory(KeyStore, TrustManagerFactory)` | `keyStore, tmf` | `TrustManagerFactory` |
| `JsseUtils.loadKeyStore(KeyStore, InputStream, char[])` | `keyStore, keyStoreInputStream, passwordChars` | `void` |
| `JsseUtils.loadKeyStore(KeyStore, X509Certificate[], PrivateKey, char[])` | `keyStore, certChain, key, passwordChars` | `void` |
| `JsseUtils.wrapTrustManagers(TrustManager...)` | `trustManagers` | `TrustManagerFactory` |

## 延伸阅读 {#related}

- [校验主机名](hostname.md)
- [转换国际化域名](io-network.md)
- [转换 IP 地址](ip-addresses.md)
