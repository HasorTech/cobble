---
slug: /guides/convert-fallback
sidebar_position: 8
title: "安全转换对象 · ObjectUtils"
sidebar_label: "安全转换对象"
description: "Cobble ObjectUtils · tryCast 只检查运行时类型。tryCastConvert 在类型匹配时执行回调，适合从未知对象安全提取字符串长度。"
keywords: ["Cobble", "Java 17", "基础工具", "类型转换", "安全转换对象", "cobble-lang", "ObjectUtils", "tryCast", "tryCastConvert"]
---

## 运行示例 {#example}

保存为 `src/main/java/ConvertFallbackDemo.java`。

```java
import net.hasor.cobble.ObjectUtils;

public class ConvertFallbackDemo {
    public static void main(String[] args) throws Exception {
        Object data = "abc";
        System.out.println(ObjectUtils.tryCast(data, Integer.class));
        System.out.println(ObjectUtils.tryCastConvert(data, String.class, String::length));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ConvertFallbackDemo
```

## 结果说明 {#result}

```text
null
3
```

tryCastConvert 在类型匹配时执行回调，适合从未知对象安全提取字符串长度。

## 方法参考 {#api}

### 检查和映射 {#api-check-and-map}

tryCast 先检查运行时类型，tryCastConvert 在匹配时执行转换函数。需要从文本解析数值时使用类型转换器。

`net.hasor.cobble.ObjectUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ObjectUtils.doConvert(T, Function<? super T, ? extends S>)` | `obj, function` | `S` |
| `ObjectUtils.tryCast(Object, Class<T>)` | `obj, clazz` | `T` |
| `ObjectUtils.tryCastConvert(Object, Class<T>, Function<? super T, ? extends S>)` | `obj, clazz, convertor` | `S` |

## 延伸阅读 {#related}

- [注册自定义转换器](custom-converter.md)
- [转换请求参数](type-conversion.md)
- [转换布尔值](bool.md)
