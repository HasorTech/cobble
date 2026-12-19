---
slug: /guides/custom-converter
sidebar_position: 7
title: "注册自定义转换器 · Converter"
sidebar_label: "注册自定义转换器"
description: "Cobble Converter · 按目标类型注册转换逻辑后，convert 会使用它处理输入。例子在独立进程中运行，最后移除注册，避免影响后续转换。"
keywords: ["Cobble", "Java 17", "基础工具", "类型转换", "注册自定义转换器", "cobble-lang", "ConverterUtils", "register", "trim", "convert", "deregister", "Converter", "独立注册表", "ConversionException", "isUseDefault"]
---

## 运行示例 {#example}

保存为 `src/main/java/CustomConverterDemo.java`。

```java
import net.hasor.cobble.convert.ConverterUtils;

public class CustomConverterDemo {
    public static void main(String[] args) throws Exception {
        ConverterUtils.register((type, value) -> new StringBuilder(value.toString().trim()), StringBuilder.class);
        try {
            System.out.println(ConverterUtils.convert(StringBuilder.class, "  OK "));
        } finally {
            ConverterUtils.deregister(StringBuilder.class);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CustomConverterDemo
```

## 结果说明 {#result}

```text
OK
```

例子在独立进程中运行，最后移除注册，避免影响后续转换。

## 独立注册表 {#local-registry}

在独立注册表中添加带默认值的整数转换器，再撤销注册。全局注册表只用于查询。

保存为 `src/main/java/LocalRegistry.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.convert.ConversionException;
import net.hasor.cobble.convert.Converter;
import net.hasor.cobble.convert.ConverterBean;
import net.hasor.cobble.convert.ConverterUtils;
import net.hasor.cobble.convert.convert.AbstractConverter;
import net.hasor.cobble.convert.convert.ConverterFacade;
import net.hasor.cobble.convert.convert.IntegerConverter;

public class LocalRegistry {
    public static void main(String[] args) throws Exception {
        var local = new ConverterBean();
        AbstractConverter parser = new IntegerConverter(-1);
        System.out.println(Arrays.asList(parser.isUseDefault(), !parser.toString().isEmpty()));
        var facade = new ConverterFacade(parser);
        System.out.println(Arrays.asList(
                facade.convert(Integer.class, "12"), !facade.toString().isEmpty()));
        local.register(facade, Integer.class);
        Converter converter = local.lookup(Integer.class);
        System.out.println(Arrays.asList(converter.convert(Integer.class, "bad"), local.convert(42)));
        local.deregister(Integer.class);
        System.out.println(local.lookup(Integer.class) == null);
        System.out.println(Arrays.asList(
                ConverterBean.getInstance() != null, ConverterUtils.lookup(Integer.class) != null));
        try {
            Integer.parseInt("bad");
        } catch (NumberFormatException cause) {
            System.out.println(new ConversionException("id", cause).getCause() == cause);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LocalRegistry
```

```text
[true, true]
[12, true]
[-1, 42]
true
[true, true]
true
```

## 方法参考 {#api}

### 注册范围 {#api-registration-scope}

覆盖前先 lookup 原转换器。共享注册表的修改会影响后续调用，需要隔离时使用自己的 ConverterBean。清除特定类型和清空注册表影响范围不同。

`net.hasor.cobble.convert.ConverterBean`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ConverterBean.deregister()` | — | `void` |
| `ConverterBean.deregister(Class<?>)` | `clazz` | `void` |
| `ConverterBean.getInstance()` | — | `ConverterBean` |
| `ConverterBean.lookup(Class<?>)` | `clazz` | `Converter` |
| `ConverterBean.lookup(Class<?>, Class<?>)` | `sourceType, targetType` | `Converter` |
| `ConverterBean.register(Converter, Class<?>)` | `converter, clazz` | `void` |
| `ConverterBean.register(boolean, boolean, int)` | `throwException, defaultNull, defaultArraySize` | `void` |

`net.hasor.cobble.convert.ConverterUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ConverterUtils.deregister()` | — | `void` |
| `ConverterUtils.deregister(Class)` | `clazz` | `void` |
| `ConverterUtils.lookup(Class)` | `clazz` | `Converter` |
| `ConverterUtils.lookup(Class, Class)` | `sourceType, targetType` | `Converter` |
| `ConverterUtils.register(Converter, Class)` | `converter, clazz` | `void` |

`net.hasor.cobble.convert.Converter`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Converter.convert(Class<?>, Object)` | `type, value` | `Object` |

## 延伸阅读 {#related}

- [安全转换对象](convert-fallback.md)
- [转换请求参数](type-conversion.md)
- [转换布尔值](bool.md)
