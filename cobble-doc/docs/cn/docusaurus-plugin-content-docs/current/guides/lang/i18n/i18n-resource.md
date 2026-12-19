---
slug: /guides/i18n-resource
sidebar_position: 3
title: "注解加载消息资源 · I18nResource"
sidebar_label: "注解加载"
description: "用 @I18nResource 声明资源基础名，通过 loadResources 按类注册消息文件，检查加载结果并定位类路径问题。"
keywords: ["Cobble", "Java 17", "国际化 (I18n)", "注解加载", "cobble-lang", "I18nUtils", "I18nResource", "loadResources", "getI18nSources", "重复资源声明", "I18nResourceSet", "getAnnotation", "value"]
---

把资源名放在编辑器类上，启动时只传入这个类。这样编辑器可以自己声明所需的词典，启动代码只负责注册。

## 运行示例 {#example}

以 UTF-8 编码创建 `src/main/resources/labels.properties`。

```properties
save=Save
```

保存为 `src/main/java/I18nResourceDemo.java`。

```java
import net.hasor.cobble.i18n.I18nResource;
import net.hasor.cobble.i18n.I18nUtils;

public class I18nResourceDemo {
    @I18nResource("labels")
    public static class Editor {}

    public static void main(String[] args) throws Exception {
        var messages = I18nUtils.initI18n();
        messages.loadResources(Editor.class);
        System.out.println(messages.getI18nSources().contains("labels"));
        System.out.println(messages.getMessage("save"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=I18nResourceDemo
```

## 结果说明 {#result}

```text
true
Save
```

第一行确认基础名已经登记，第二行用实际消息验证资源可读。即使文件不存在，基础名也可能已经登记，因此只检查 `getI18nSources()` 还不够。

## 类加载器 {#class-loader}

仅声明 `@I18nResource` 不会读取文件。调用 `loadResources(Editor.class)` 时，Cobble 还会检查接口和父类，并使用声明注解的类型所对应的类加载器查找资源。插件中的译文应放在该加载器可见的路径。

## 重复资源声明 {#resource-declarations}

重复声明资源时，容器注解保留两组基础名。这里只读取元数据，无需创建第二个资源文件。

保存为 `src/main/java/ResourceDeclarations.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.i18n.I18nResource;
import net.hasor.cobble.i18n.I18nResourceSet;

public class ResourceDeclarations {
    public static void main(String[] args) throws Exception {
        var group = Screen.class.getAnnotation(I18nResourceSet.class);
        for (var declaration : group.value()) {
            System.out.println(Arrays.toString(declaration.value()));
        }
    }

    @I18nResource("labels")
    @I18nResource("buttons")
    static class Screen {}
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ResourceDeclarations
```

```text
[labels]
[buttons]
```

## 方法参考 {#api}

### 注解声明 {#api-resource-annotations}

单个注解记录资源基础名。重复声明时容器注解返回一组声明，加载时应传入带注解的类。

`net.hasor.cobble.i18n.I18nResource`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `I18nResource.value()` | — | `String[]` |

`net.hasor.cobble.i18n.I18nResourceSet`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `I18nResourceSet.value()` | — | `I18nResource[]` |

## 延伸阅读 {#related}

- [资源文件](i18n-files.md)
- [自定义消息源](i18n-source.md)
