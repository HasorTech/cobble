---
slug: /guides/beans
sidebar_position: 7
title: "读写属性 · BeanUtils"
sidebar_label: "读写属性"
description: "Cobble BeanUtils · 按名称读写 JavaBean 属性时，使用访问器方法。动态绑定前先检查属性是否可写，避免给只读属性赋值。"
keywords: ["Cobble", "Java 17", "基础工具", "对象", "JavaBean", "读写属性", "cobble-lang", "BeanUtils", "writeProperty", "readProperty", "canWriteProperty"]
---

## 运行示例 {#example}

保存为 `src/main/java/BeansDemo.java`。

```java
import net.hasor.cobble.BeanUtils;

public class BeansDemo {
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
        var user = new User();
        System.out.println(BeanUtils.canWriteProperty(User.class, "name"));
        BeanUtils.writeProperty(user, "name", "Ada");
        System.out.println(BeanUtils.readProperty(user, "name"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BeansDemo
```

## 结果说明 {#result}

```text
true
Ada
```

动态绑定前先检查属性是否可写，避免给只读属性赋值。

## 方法参考 {#api}

### 按属性名访问 {#api-property-names}

动态读取前检查 canReadProperty，更新前检查 canWriteProperty。属性写入走访问器，可能触发 setter 内部校验。

`net.hasor.cobble.BeanUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BeanUtils.canReadProperty(Class<?>, String)` | `target, property` | `boolean` |
| `BeanUtils.canWriteProperty(Class<?>, String)` | `target, property` | `boolean` |
| `BeanUtils.readProperty(Object, String)` | `object, property` | `Object` |
| `BeanUtils.writeProperty(Object, String, Object)` | `object, property, value` | `boolean` |

## 延伸阅读 {#related}

- [读写字段](../reflection/fields.md)
- [映射为 Map](bean-map.md)
- [复制单个属性](copy-one.md)
