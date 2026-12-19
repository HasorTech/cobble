---
slug: /guides/copy-one
sidebar_position: 12
title: "复制单个属性 · BeanUtils"
sidebar_label: "复制单个属性"
description: "Cobble BeanUtils · 只允许更新指定属性时，用 copyProperty 传入属性名。第一个参数是接收数据的目标对象，第二个是来源。"
keywords: ["Cobble", "Java 17", "基础工具", "对象", "JavaBean", "复制单个属性", "cobble-lang", "BeanUtils", "copyProperty", "setName"]
---

## 运行示例 {#example}

保存为 `src/main/java/CopyOneDemo.java`。

```java
import net.hasor.cobble.BeanUtils;

public class CopyOneDemo {
    public static class User {
        private String name;
        public String getName() {
            return name;
        }
        public void setName(String value) {
            name = value;
        }
    }

    public static void main(String[] args) throws Exception {
        var source = new User();
        source.setName("Ada");
        var target = new User();
        BeanUtils.copyProperty(target, source, "name");
        System.out.println(target.getName());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CopyOneDemo
```

## 结果说明 {#result}

```text
Ada
```

第一个参数是接收数据的目标对象，第二个是来源。

## 方法参考 {#api}

### 单项复制 {#api-copy-one-value}

目标参数在前，源参数在后。局部更新时传入经过筛选的属性名称。

`net.hasor.cobble.BeanUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BeanUtils.copyProperty(Object, Object, String)` | `dest, orig, property` | `void` |

## 延伸阅读 {#related}

- [批量复制属性](copy-all.md)
- [读写属性](beans.md)
- [映射为 Map](bean-map.md)
