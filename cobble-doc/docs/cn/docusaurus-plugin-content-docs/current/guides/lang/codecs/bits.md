---
slug: /guides/bits
sidebar_position: 1
title: "位操作 · BitUtils"
sidebar_label: "位操作"
description: "Cobble BitUtils · 判断权限位时，checkAnd 要求列出的掩码全部匹配。checkOr 只要求至少一个匹配，适合检查多选能力。"
keywords: ["Cobble", "Java 17", "编解码", "二进制表示", "位操作", "cobble-lang", "BitUtils", "checkAnd", "checkOr"]
---

## 运行示例 {#example}

保存为 `src/main/java/BitsDemo.java`。

```java
import net.hasor.cobble.BitUtils;

public class BitsDemo {
    public static void main(String[] args) throws Exception {
        int flags = 0b0101;
        System.out.println(BitUtils.checkAnd(flags, 1, 4));
        System.out.println(BitUtils.checkAnd(flags, 1, 2));
        System.out.println(BitUtils.checkOr(flags, 1, 2));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BitsDemo
```

## 结果说明 {#result}

```text
true
false
true
```

checkOr 只要求至少一个匹配，适合检查多选能力。

## 方法参考 {#api}

### 掩码组合 {#api-combining-masks}

需要全部权限时用 checkAnd，任意权限即可时用 checkOr。为零的掩码没有设置任何权限位。

`net.hasor.cobble.BitUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BitUtils.checkAnd(int, int...)` | `data, check` | `boolean` |
| `BitUtils.checkOr(int, int...)` | `data, check` | `boolean` |

## 延伸阅读 {#related}

- [转换为字节数组](byte-array.md)
- [Base64 编解码](codecs.md)
- [流式 Base64](base64-stream.md)
