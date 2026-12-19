---
slug: /guides/strings-collections
sidebar_position: 3
title: "分批处理订单号 · StringUtils"
sidebar_label: "分批处理订单号"
description: "用 StringUtils 拆分逗号分隔的订单号并去掉空白项，再用 CollectionUtils 按固定大小分批，保留最后一批数据。"
keywords: ["Cobble", "Java 17", "基础工具", "集合", "分批处理订单号", "cobble-lang", "StringUtils", "isBlank", "CollectionUtils", "splitList", "isNotBlank"]
---

一行订单号里混有多余空格和空白项。接口每次最多接收两个订单号，先清理输入，再分批提交。

## 清理输入并分组 {#batch-ids}

`StringUtils.isBlank` 能识别空字符串、纯空白文本和 `null`。这里用 `isNotBlank` 保留有效项，再去掉两端空格。

把代码保存为 `src/main/java/BatchDemo.java`。

```java
import java.util.ArrayList;
import java.util.List;
import net.hasor.cobble.CollectionUtils;
import net.hasor.cobble.StringUtils;

public class BatchDemo {
    public static void main(String[] args) {
        List<String> ids = new ArrayList<>();
        for (String item : StringUtils.split(" A1,  ,B2,C3 ", ',')) {
            if (StringUtils.isNotBlank(item)) {
                ids.add(item.trim());
            }
        }

        for (List<String> batch : CollectionUtils.splitList(ids, 2)) {
            System.out.println(batch);
        }
    }
}
```

## 查看每批订单号 {#run}

```bash
mvn -q compile exec:java -Dexec.mainClass=BatchDemo
```

```text
[A1, B2]
[C3]
```

`splitList(ids, 2)` 中的 `2` 是每批的最大条数。最后一批只有 `C3`。每批都是原列表的视图，处理这些批次时请勿在原列表中增删元素。

## 延伸阅读 {#related}

- [按分隔符拆分](../strings/split.md)
- [列表分批](collections.md)
- [配置文件快速入门](../../settings/quickstart.md)
