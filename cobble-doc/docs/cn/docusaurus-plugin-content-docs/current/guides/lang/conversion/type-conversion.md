---
slug: /guides/type-conversion
sidebar_position: 1
title: "转换请求参数 · ConverterUtils"
sidebar_label: "转换请求参数"
description: "用 ConverterUtils 将分页参数转为整数，将多个订单号从字符串数组转为 long 数组，区分单值与数组的转换方式。"
keywords: ["Cobble", "Java 17", "基础工具", "类型转换", "转换请求参数", "cobble-lang", "ConverterUtils", "convert", "Integer", "long[]"]
---

请求 `?page=3&id=101&id=102` 带有一个页码和两个订单号。参数解析后，页码是一个字符串，订单号是一组字符串。

## 指定目标类型 {#convert-parameters}

给页码传入 `Integer.class`，给订单号传入 `long[].class`。这两个 `convert` 重载均返回 `Object`，在接收结果时转为对应类型。

把代码保存为 `src/main/java/ConversionDemo.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.convert.ConverterUtils;

public class ConversionDemo {
    public static void main(String[] args) {
        int page = (Integer) ConverterUtils.convert("3", Integer.class);
        String[] values = {"101", "102"};
        long[] ids = (long[]) ConverterUtils.convert(values, long[].class);

        System.out.println("page = " + page);
        System.out.println("ids = " + Arrays.toString(ids));
    }
}
```

## 核对转换结果 {#run}

```bash
mvn -q compile exec:java -Dexec.mainClass=ConversionDemo
```

```text
page = 3
ids = [101, 102]
```

若接口要求页码从 1 开始，还要在转换后检查 `page >= 1`。类型转换本身不会校验业务范围。

## 方法参考 {#api}

### 目标类型和失败处理 {#api-target-and-failure-policy}

目标类型是转换规则的查找依据。注意字符串重载和通用对象重载的参数次序。带默认值的转换器可能回退，捕获转换异常时可读取其原因。

`net.hasor.cobble.convert.ConverterBean`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ConverterBean.convert(Object)` | `value` | `String` |
| `ConverterBean.convert(String, Class<?>)` | `value, clazz` | `Object` |
| `ConverterBean.convert(String[], Class<?>)` | `values, clazz` | `Object` |
| `ConverterBean.convert(T, Class<? extends T>)` | `value, targetType` | `T` |

`net.hasor.cobble.convert.ConverterUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ConverterUtils.convert(Object)` | `value` | `String` |
| `ConverterUtils.convert(Class<?>, Object)` | `targetType, value` | `Object` |
| `ConverterUtils.convert(String, Class)` | `value, clazz` | `Object` |
| `ConverterUtils.convert(String[], Class)` | `values, clazz` | `Object` |

`net.hasor.cobble.convert.convert.AbstractConverter`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractConverter.convert(Class<?>, Object)` | `type, value` | `Object` |
| `AbstractConverter.isUseDefault()` | — | `boolean` |
| `AbstractConverter.toString()` | — | `String` |
| `AbstractConverter.toString(Class<?>)` | `type` | `String` |

`net.hasor.cobble.convert.convert.ConverterFacade`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ConverterFacade.convert(Class<?>, Object)` | `type, value` | `Object` |
| `ConverterFacade.toString()` | — | `String` |

`net.hasor.cobble.convert.ConversionException`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ConversionException.getCause()` | — | `Throwable` |

## 延伸阅读 {#related}

- [注册自定义转换器](custom-converter.md)
- [转换布尔值](bool.md)
- [数组装箱](boxing.md)
