---
slug: /guides/hostname
sidebar_position: 7
title: "Verify hostnames · JsseUtils"
sidebar_label: "Verify hostnames"
description: "Use matchesCertificateIdentity to compare a DNS name with the certificate. This isolates name matching. A connection still requires normal chain and validity checks."
keywords: ["Cobble", "Java 17", "Networking", "TLS", "Verify hostnames", "cobble-lang", "JsseUtils", "loadKeyStore", "getInstance", "newInputStream", "getCertificate", "matchesCertificateIdentity"]
---

## Run the example {#example}

Save the class as `src/main/java/HostnameDemo.java`.

Generate a disposable test certificate in a fresh project with the JDK. The password is for this local example only. Remove demo.p12 afterwards.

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

## Reading the result {#result}

```text
true
false
```

This isolates name matching. A connection still requires normal chain and validity checks.

## Method reference {#api}

### Host identity {#api-host-identity}

Distinguish IP literals from DNS names. Check the endpoint against the intended address while retaining normal certificate chain verification.

`net.hasor.cobble.JsseUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JsseUtils.isIpHost(String)` | `host` | `boolean` |
| `JsseUtils.matchesCertificateIdentity(X509Certificate, String)` | `certificate, host` | `boolean` |
| `JsseUtils.verifyHttpsEndpointIdentity(SSLEngine)` | `engine` | `void` |

## Related guides {#related}

- [Load certificates](tls.md)
- [Convert internationalized domains](io-network.md)
- [Convert IP addresses](ip-addresses.md)
