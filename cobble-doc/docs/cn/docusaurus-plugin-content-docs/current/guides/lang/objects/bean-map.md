---
slug: /guides/bean-map
sidebar_position: 11
title: "映射为 Map · BeanMap"
sidebar_label: "映射为 Map"
description: "BeanMap 提供原对象的属性视图。通过 Map 写入会调用 setter，随后直接修改对象也会反映在视图里。"
keywords: ["Cobble", "Java 17", "基础工具", "对象", "JavaBean", "映射为 Map", "cobble-lang", "BeanMap", "复制可写属性", "setBean"]
---

## 运行示例 {#example}

保存为 `src/main/java/BeanMapDemo.java`。

```java
import net.hasor.cobble.ref.BeanMap;

public class BeanMapDemo {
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
        var view = new BeanMap(user);
        view.put("name", "Ada");
        System.out.println(user.getName());
        user.setName("Bo");
        System.out.println(view.get("name"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BeanMapDemo
```

## 结果说明 {#result}

```text
Ada
Bo
```

通过 Map 写入会调用 setter，随后直接修改对象也会反映在视图里。

## 复制可写属性 {#mapped-user}

把一个 Bean 的可写值复制到另一个 Bean。对照键、值和条目视图，检查克隆对象与原对象的关系。

保存为 `src/main/java/MappedUser.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ref.BeanMap;

public class MappedUser {
    public static void main(String[] args) throws Exception {
        var src = new BeanMap(new User());
        src.put("id", 7);
        var dst = new BeanMap();
        dst.setBean(new User());
        dst.setTransformConvert(src.getTransformConvert());
        dst.putAllWriteable(src);
        System.out.println(Arrays.asList(
                dst.getType("id"), dst.getReadMethod("id").getName(), dst.getWriteMethod("id").getName()));
        System.out.println(Arrays.asList(dst.containsKey("id"), dst.containsValue(7), dst.size()));
        System.out.println(Arrays.asList(dst.keySet().size(), dst.values().size(), dst.entrySet().size()));
        System.out.println(Arrays.asList(
                dst.keyIterator().hasNext(), dst.valueIterator().hasNext(), dst.entryIterator().hasNext()));
        var copy = (BeanMap) dst.clone();
        System.out.println(Arrays.asList(copy.getBean() == dst.getBean(), dst.toString().isEmpty()));
        dst.clear();
        System.out.println(dst.get("id"));
    }

    public static class User {
        private int id;
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MappedUser
```

```text
[int, getId, setId]
[true, true, 2]
[2, 2, 2]
[true, true, true]
[false, false]
0
```

## 方法参考 {#api}

### 遍历视图 {#api-iterating-a-view}

键代表属性名，值来自当前 Bean。遍历前确认对象已绑定，读取值时会涉及属性访问。

`net.hasor.cobble.ref.BeanMap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BeanMap.containsKey(Object)` | `name` | `boolean` |
| `BeanMap.containsValue(Object)` | `value` | `boolean` |
| `BeanMap.entryIterator()` | — | `Iterator<Map.Entry<String, Object>>` |
| `BeanMap.entrySet()` | — | `Set<Map.Entry<String, Object>>` |
| `BeanMap.keyIterator()` | — | `Iterator<String>` |
| `BeanMap.keySet()` | — | `Set<String>` |
| `BeanMap.size()` | — | `int` |
| `BeanMap.valueIterator()` | — | `Iterator<Object>` |
| `BeanMap.values()` | — | `Collection<Object>` |

### 视图绑定 {#api-binding-a-view}

重新绑定会改变后续读写的目标。clear 可能重建绑定对象，调用前检查构造条件。批量复制只处理可写属性。

<details>
<summary>BeanMap 的 13 个方法签名</summary>

`net.hasor.cobble.ref.BeanMap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BeanMap.clear()` | — | `void` |
| `BeanMap.clone()` | — | `Object` |
| `BeanMap.get(Object)` | `name` | `Object` |
| `BeanMap.getBean()` | — | `Object` |
| `BeanMap.getReadMethod(String)` | `name` | `Method` |
| `BeanMap.getTransformConvert()` | — | `ConverterBean` |
| `BeanMap.getType(String)` | `name` | `Class<?>` |
| `BeanMap.getWriteMethod(String)` | `name` | `Method` |
| `BeanMap.put(String, Object)` | `name, value` | `Object` |
| `BeanMap.putAllWriteable(BeanMap)` | `map` | `void` |
| `BeanMap.setBean(Object)` | `newBean` | `void` |
| `BeanMap.setTransformConvert(ConverterBean)` | `transformConvert` | `void` |
| `BeanMap.toString()` | — | `String` |

</details>

## 延伸阅读 {#related}

- [读写属性](beans.md)
- [复制单个属性](copy-one.md)
- [批量复制属性](copy-all.md)
