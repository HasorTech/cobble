---
slug: /guides/i18n-resource
sidebar_position: 3
title: "Loading bundles with @I18nResource"
sidebar_label: "Annotation-based loading"
description: "Declare a bundle with @I18nResource, register the annotated class with loadResources and verify that the class loader can read the message file."
keywords: ["Cobble", "Java 17", "Internationalization (I18n)", "Annotation-based loading", "cobble-lang", "I18nUtils", "I18nResource", "loadResources", "getI18nSources", "Repeated resource declarations", "I18nResourceSet", "getAnnotation", "value"]
---

Let the editor declare its own dictionary. Startup code can then register the editor class without knowing where its messages live.

## Run the example {#example}

Create the following UTF-8 file at `src/main/resources/labels.properties`.

```properties
save=Save
```

Save as `src/main/java/I18nResourceDemo.java`.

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

## Output {#result}

```text
true
Save
```

The first line confirms registration. The second verifies that the label can be read. A base name can be registered even when its file is missing, so check a real key as well as `getI18nSources()`.

## Class loaders {#class-loader}

The annotation takes effect when you call `loadResources(Editor.class)`. Cobble also examines interfaces and superclasses. Each annotated type supplies its own class loader, so a plugin must place its files where that loader can see them.

## Repeated resource declarations {#resource-declarations}

The container retains both base names. Inspecting metadata alone requires no second resource file.

Save as `src/main/java/ResourceDeclarations.java`.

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

## Method reference {#api}

### Resource annotations {#api-resource-annotations}

One annotation identifies a base name. The container exposes repeated declarations. Supply the annotated class to the loader.

`net.hasor.cobble.i18n.I18nResource`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `I18nResource.value()` | — | `String[]` |

`net.hasor.cobble.i18n.I18nResourceSet`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `I18nResourceSet.value()` | — | `I18nResource[]` |

## Related guides {#related}

- [Resource files](i18n-files.md)
- [Custom message sources](i18n-source.md)
