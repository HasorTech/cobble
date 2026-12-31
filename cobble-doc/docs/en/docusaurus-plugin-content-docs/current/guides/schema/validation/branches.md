---
slug: /guides/schema-branches
sidebar_position: 3
title: "Validate alternative shapes · ValidateProcessor"
sidebar_label: "Validate alternative shapes"
description: "Compare anyOf, oneOf and allOf constraints with ValidateProcessor. Check order IDs individually and apply constraints to array elements or entire arrays."
keywords: ["Cobble", "Java 17", "cobble-schema", "Validate alternative shapes", "ValidateProcessor", "anyOf", "oneOf", "allOf", "ChildMapping", "ValidationResult", "JsonValidation"]
---

import {TypeSets} from '@site/src/components/SchemaDiagrams';

An order ID can be an integer such as `42` or a string such as `"A7"`. List both definitions under `anyOf` in [JSON Schema](../construction/jsonschema.md#composition). `JsonSchemaProvider` reads the constraint and `ValidateProcessor` checks how many definitions the input matches.

## Accept two types for one field {#example}

[Add cobble-schema](../index.md#dependency) and save the code as `src/main/java/CheckOrderId.java`. Each example runs independently.

```java
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;

public class CheckOrderId {
    public static void main(String[] args) {
        Schema order = JsonSchemaProvider.read("""
                {"type":"object","required":["id"],"properties":{
                  "id":{"anyOf":[{"type":"integer"},{"type":"string"}]}
                }}
                """);
        TreeTraverser reader = TreeTraverser.of(order);
        ValidateProcessor check = ValidateProcessor.validate();
        System.out.println(reader.visit(Map.of("id", 42), check).isValid());
        System.out.println(reader.visit(Map.of("id", "A7"), check).isValid());

        VisitResult result = reader.visit(Map.of("id", false), check);
        System.out.println(result.isValid());
        System.out.println(result.firstError().path());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CheckOrderId
```

```text
true
true
false
/id
```

The first two orders pass. The third order has a Boolean `id` of `false`. Neither alternative matches, so the error points to `/id`.

Keep `"required":["id"]` and add `{"type":"null"}` to `anyOf`. Now `{"id":null}` passes, while `{}` still lacks the required field.

## Choose a matching rule {#matching}

A value can match more than one type. Suppose A accepts multiples of 2 and B accepts multiples of 3. Should the combination accept `6`, which matches both?

| Constraint | Required matches | Result for `6` |
| --- | --- | --- |
| `anyOf` | At least one | Pass |
| `oneOf` | Exactly one | Fail |
| `allOf` | All | Pass |

<TypeSets />

## Compare validation results {#result}

Save as `src/main/java/CompareTypes.java`.

```java
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.traverse.TreeTraverser;

public class CompareTypes {
    public static void main(String[] args) {
        List<Map<String, Object>> pair = List.of(
                Map.of("type", "integer", "multipleOf", 2),
                Map.of("type", "integer", "multipleOf", 3));
        Schema any = JsonSchemaProvider.read(Map.of("anyOf", pair));
        Schema one = JsonSchemaProvider.read(Map.of("oneOf", pair));
        Schema all = JsonSchemaProvider.read(Map.of("allOf", pair));

        ValidateProcessor check = ValidateProcessor.validate();
        for (int value : new int[]{4, 9, 6, 5}) {
            System.out.printf("%d  any=%b  one=%b  all=%b%n", value,
                    TreeTraverser.of(any).visit(value, check).isValid(),
                    TreeTraverser.of(one).visit(value, check).isValid(),
                    TreeTraverser.of(all).visit(value, check).isValid());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CompareTypes
```

```text
4  any=true  one=true  all=false
9  any=true  one=true  all=false
6  any=true  one=false  all=true
5  any=false  one=false  all=false
```

`4` and `9` each match one rule. The value `6` matches both, so `oneOf` rejects it. The value `5` matches neither and fails all three checks.

## Scope of composition {#scope}

Can a batch of IDs mix formats? The answer depends on where `anyOf` appears.

- Put `anyOf` inside `items` to let each element use either format.
- Put `anyOf` at the root with two array definitions to require one format for the entire batch.

Save as `src/main/java/CheckIdList.java`.

```java
import java.util.List;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.traverse.TreeTraverser;

public class CheckIdList {
    public static void main(String[] args) {
        Schema mixed = JsonSchemaProvider.read("""
                {"type":"array","items":{"anyOf":[{"type":"integer"},{"type":"string"}]}}
                """);
        Schema uniform = JsonSchemaProvider.read("""
                {"anyOf":[
                  {"type":"array","items":{"type":"integer"}},
                  {"type":"array","items":{"type":"string"}}
                ]}
                """);

        List<Object> ids = List.of(42, "A7");
        ValidateProcessor check = ValidateProcessor.validate();
        System.out.println(TreeTraverser.of(mixed).visit(ids, check).isValid());
        System.out.println(TreeTraverser.of(uniform).visit(ids, check).isValid());
        System.out.println(TreeTraverser.of(uniform).visit(List.of(42, 43), check).isValid());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CheckIdList
```

```text
true
false
true
```

The first two lines check the same input, `[42, "A7"]`. Each element is valid individually, but the array as a whole contains neither all integers nor all strings. The third check passes because `[42, 43]` matches the integer array alternative.

## Evaluating branches {#evaluation}

The traverser exposes candidates and the validator evaluates them. When writing a composite rule, call `ValidationContext.evaluate` to check a candidate in isolation. Inspect the returned `ValidationResult` and call `include` to merge its outcome when appropriate.

<details>
<summary>Choose a branch by shipping method</summary>

Delivery requires an address and a recipient. Pickup forbids an address. With explicit delivery, `apply` merges the address check immediately. If the method is missing, `evaluate` tries delivery in isolation. The rule accepts this branch only if it checked a valid address. Otherwise the order must specify a method.

Save as `src/main/java/CheckShipping.java`.

```java
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;

public class CheckShipping {
    public static void main(String[] args) {
        Structure delivery = new Structure("Delivery");
        delivery.addProperty("address", BasicType.STRING).setRequired(true);
        Structure order = new Structure("Order");
        order.addConstraint(new Constraint("shipping", new StructureType(delivery)));
        var check = ValidateProcessor.validate().with("shipping", (rule, ctx) -> {
            if (!(ctx.value() instanceof Map<?, ?> data)) {
                return;
            }
            StructureType shipping = (StructureType) rule.getValue();
            if ("delivery".equals(data.get("mode"))) {
                ctx.apply(rule, null, shipping);
            } else if ("pickup".equals(data.get("mode"))) {
                ctx.forbid("address");
            } else if (data.containsKey("mode")) {
                ctx.deny();
            } else {
                var trial = ctx.evaluate(rule, null, shipping);
                if (trial.isValid() && trial.covered().contains("address")) {
                    ctx.include(trial);
                } else {
                    ctx.require("mode");
                }
            }
            if (ctx.covered("address")) {
                ctx.require("recipient");
            }
        });
        var reader = TreeTraverser.of(new StructureType(order));
        for (var data : List.of(
                Map.of("mode", "delivery"),
                Map.of("mode", "pickup", "address", "A"),
                Map.of("mode", "other"),
                Map.of("address", "A"),
                Map.of("address", "A", "recipient", "Ada"))) {
            var result = reader.visit(data, check);
            System.out.println(result.isValid() ? "ok" : result.firstError());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CheckShipping
```

```text
#/address [required] Missing property
#/address [false] Value not allowed
# [false] Value not allowed
#/recipient [required] Missing property
ok
```

The first three orders omit a delivery address, supply an address for pickup and specify an unsupported method, respectively. The last two omit the method. Once the address passes, `ctx.covered("address")` is true and the validator requires a recipient.

</details>

Continue with [Use Bean Validation](jsr380.md).

## Method reference {#api}

### ChildMapping {#api-child-mapping}

`net.hasor.cobble.schema.struct.ChildMapping`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ChildMapping.match(Object, BiConsumer<PathSegment, Type>)` | `key, target` | `void` |
| `ChildMapping.fallback()` | `—` | `boolean` |

### ValidationResult {#api-validation-result}

`net.hasor.cobble.schema.processor.validate.ValidationResult`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ValidationResult.isValid()` | `—` | `boolean` |
| `ValidationResult.violations()` | `—` | `List<Violation>` |
| `ValidationResult.covered()` | `—` | `Set<Object>` |

### JsonValidation {#api-json-validation}

`net.hasor.cobble.schema.processor.validate.jsonschema.JsonValidation`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JsonValidation.overriddenMapping(Declaration, Set<String>)` | `at, overrides` | `boolean` |
| `JsonValidation.check(ValidationContext, List<Constraint>)` | `ctx, rules` | `void` |
