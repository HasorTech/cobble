---
slug: /guides/copy-all
sidebar_position: 13
title: "批量复制属性 · BeanUtils"
sidebar_label: "批量复制属性"
description: "Cobble BeanUtils · 使用 copyProperties 将来源的多个同名属性写入目标。目标已有值可能被覆盖，局部更新时应明确选择要复制的属性。"
keywords: ["Cobble", "Java 17", "基础工具", "对象", "JavaBean", "批量复制属性", "cobble-lang", "BeanUtils", "setAge", "copyProperties", "getAge", "setName"]
---

## 运行示例 {#example}

保存为 `src/main/java/CopyAllDemo.java`。

```java
import net.hasor.cobble.BeanUtils;

public class CopyAllDemo {
    public static class User {
        private String name;
        private int age;
        public String getName() {
            return name;
        }
        public void setName(String value) {
            name = value;
        }
        public int getAge() {
            return age;
        }
        public void setAge(int value) {
            age = value;
        }
    }

    public static void main(String[] args) throws Exception {
        var source = new User();
        source.setName("Ada");
        source.setAge(20);
        var target = new User();
        BeanUtils.copyProperties(target, source);
        System.out.println(target.getName() + "/" + target.getAge());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CopyAllDemo
```

## 结果说明 {#result}

```text
Ada/20
```

目标已有值可能被覆盖，局部更新时应明确选择要复制的属性。

## 方法参考 {#api}

### 批量写入 {#api-bulk-copying}

复制前确认哪些同名属性允许覆盖。需要保留目标对象的部分状态时改用逐项复制。

`net.hasor.cobble.BeanUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BeanUtils.copyProperties(Object, Object)` | `dest, orig` | `void` |

## 延伸阅读 {#related}

- [复制单个属性](copy-one.md)
- [读写属性](beans.md)
- [映射为 Map](bean-map.md)
