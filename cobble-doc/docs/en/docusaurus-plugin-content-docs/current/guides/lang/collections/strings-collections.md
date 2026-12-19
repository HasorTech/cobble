---
slug: /guides/strings-collections
sidebar_position: 3
title: "Batch order IDs · StringUtils"
sidebar_label: "Batch order IDs"
description: "Split comma-separated order IDs with StringUtils, discard blank entries and partition the remaining IDs with CollectionUtils."
keywords: ["Cobble", "Java 17", "Basic utilities", "Collections", "Batch order IDs", "cobble-lang", "StringUtils", "isBlank", "CollectionUtils", "splitList", "split", "isNotBlank"]
---

A line of order IDs contains extra spaces and a blank entry. An API accepts up to two IDs per request. Clean the input before splitting it into batches.

## Clean and group the IDs {#batch-ids}

`StringUtils.isBlank` recognizes empty strings, whitespace-only strings and `null`. Use `isNotBlank` to keep valid entries, then trim the surrounding spaces.

Save this as `src/main/java/BatchDemo.java`.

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

## Inspect the batches {#run}

```bash
mvn -q compile exec:java -Dexec.mainClass=BatchDemo
```

```text
[A1, B2]
[C3]
```

In `splitList(ids, 2)`, the second argument limits each batch to two items. The last batch contains just `C3`. Each batch is a view of the input list. Avoid adding or removing items from that list while processing the batches.

## Related guides {#related}

- [Split by delimiter](../strings/split.md)
- [Partition a list](collections.md)
- [Configuration quick start](../../settings/quickstart.md)
