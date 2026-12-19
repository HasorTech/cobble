---
slug: /guides/tls
sidebar_position: 6
title: "Load certificates · JsseUtils"
sidebar_label: "Load certificates"
description: "Load a PKCS12 test store with loadKeyStore. Check the certificate type by alias. Successful loading confirms file access only. Trust policy is a separate decision."
keywords: ["Cobble", "Java 17", "Networking", "TLS", "Load certificates", "cobble-lang", "JsseUtils", "loadKeyStore", "getInstance", "newInputStream", "containsAlias", "getCertificate", "Key managers and peer checks", "toCharArray"]
---

## Run the example {#example}

Save the class as `src/main/java/TlsDemo.java`.

Generate a disposable test certificate in a fresh project with the JDK. The password is for this local example only. Remove demo.p12 afterwards.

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

## Reading the result {#result}

```text
true
X.509
```

Check the certificate type by alias. Successful loading confirms file access only. Trust policy is a separate decision.

## Key managers and peer checks {#tls-managers}

Reuse the test store above. An engine before handshake lacks a peer certificate and must fail identity verification. Real connections require a trusted handshake and hostname verification.

Save as `src/main/java/TlsManagers.java`.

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

## Method reference {#api}

### Stores and managers {#api-stores-and-managers}

Key managers supply local credentials while trust managers validate peers. Successfully opening a store only confirms access to its contents.

`net.hasor.cobble.JsseUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JsseUtils.buildKeyManagerFactory(KeyStore, char[], KeyManagerFactory)` | `keyStore, passwordChars, kmf` | `KeyManagerFactory` |
| `JsseUtils.buildTrustManagerFactory(KeyStore, TrustManagerFactory)` | `keyStore, tmf` | `TrustManagerFactory` |
| `JsseUtils.loadKeyStore(KeyStore, InputStream, char[])` | `keyStore, keyStoreInputStream, passwordChars` | `void` |
| `JsseUtils.loadKeyStore(KeyStore, X509Certificate[], PrivateKey, char[])` | `keyStore, certChain, key, passwordChars` | `void` |
| `JsseUtils.wrapTrustManagers(TrustManager...)` | `trustManagers` | `TrustManagerFactory` |

## Related guides {#related}

- [Verify hostnames](hostname.md)
- [Convert internationalized domains](io-network.md)
- [Convert IP addresses](ip-addresses.md)
