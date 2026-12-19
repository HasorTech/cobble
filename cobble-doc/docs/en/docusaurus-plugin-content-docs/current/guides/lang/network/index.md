---
slug: /category/network
sidebar_position: 16
title: "Networking"
sidebar_label: "Networking"
description: "Explore IP addresses, masks, bind addresses and ports, then review TLS and hostname verification examples."
keywords: ["Cobble", "Java", "Networking", "NetworkUtils", "JsseUtils", "IP", "TLS"]
omitLead: true
---

Network utilities handle names and IP addresses, help select a local bind address and inspect TLS certificates. They support local port checks and matching host names against certificate identities.

## Classes and usage {#usage}

- `NetworkUtils` — Convert internationalized domain names to and from ASCII. [Convert internationalized domains](io-network.md)
- `NetworkUtils` — Convert IPv4 representations and calculate masks from prefix lengths. [Convert IP addresses](ip-addresses.md) · [Calculate subnet masks](mask.md)
- `NetworkUtils` — Select a bind address and probe local port availability. [Choose a bind address](bind.md) · [Check port availability](port.md)
- `JsseUtils` — Load keystores, build key and trust managers and check host identity. [Load certificates](tls.md) · [Verify hostnames](hostname.md)
