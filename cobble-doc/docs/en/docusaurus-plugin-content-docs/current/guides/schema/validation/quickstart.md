---
slug: /guides/schema-quickstart
sidebar_position: 1
title: "Validate JSON · ValidateProcessor"
sidebar_label: "Validate JSON"
description: "Order quantities must be at least one. Validate an entire array with one JSON Schema and report the first failing position and rule."
keywords: ["Cobble", "Java 17", "cobble-schema", "Validate JSON", "ValidateProcessor", "Violation"]
---

`ValidateProcessor.validate()` supplies the built-in rules. The processor checks each retained value against its type, property and constraints, then reports errors through `VisitResult`. For an order quantity below one, you can locate both the input value and the violated rule.

## Choose built-in rules {#builtin-rules}

| Value | Common rules | What they check |
| --- | --- | --- |
| Number | `minimum`, `maximum`, `multipleOf`, `fractionDigits` | Bounds, multiples and decimal places |
| String | `minLength`, `maxLength`, `pattern`, `notBlank` | Length, format and blank content |
| Array | `minItems`, `maxItems`, `uniqueItems` | Item count and duplicates |
| Object | `required`, `dependentRequired` | Required fields and dependencies between fields |
| Allowed values | `enum`, `const` | Membership in a set or equality to a fixed value |

Attach a rule to the value it checks. For example, put `required` on the order and `minimum` on the quantity. The array below puts `minimum` inside `items` so every quantity shares the same rule.

## Run the example {#example}

Use Java 17 and the [Schema dependency](../index.md#dependency). For a new project, start with the [sample project](../../getting-started/index.md#project).

Save as `src/main/java/CheckQuantities.java`.

```java
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.processor.validate.Violation;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;

public class CheckQuantities {
    public static void main(String[] args) {
        var schema = JsonSchemaProvider.read("""
                {"type":"array","items":{"minimum":1}}
                """);
        var result = JsonTraverser.of(schema)
            .visit("[3,0,2]", ValidateProcessor.validate());
        if (result.firstError() instanceof Violation error) {
            System.out.println(error.path());
            System.out.println(error.keyword());
            System.out.println(error.schemaLocation());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CheckQuantities
```

## Output {#result}

```text
/1
minimum
#/items
```

Array indices start at zero. `/1` identifies the second number, `0`. The address `#/items` points to the definition shared by every element. Replace `0` with `1` and `result.isValid()` returns `true` while `firstError()` returns `null`. Check for an error before reading its path in production.

`JsonSchemaProvider.read` loads the rules. `JsonTraverser.of(schema)` binds the model. Pass `ValidateProcessor` to run validation. Calling `visit(data)` alone traverses the data.

`minimum` applies only to numbers. When `Type.isInferred()` is `true`, the inferred type alone does not exclude values of other shapes. Add `"type":"integer"` to `items` to reject strings and fractional values as well.

To inspect all reported errors, iterate over `result.findings()` and select entries with `instanceof Violation`. A combined visit can also include default and pruning reports. Check `truncated()` for omitted entries.

## Why the shipped quantity can be zero {#quantity}

The validator checks [constraints declared on both the field and its type](../model/constraints.md). An order must contain at least one item. When the order is placed, nothing may have shipped yet. The minimum for `ordered` is therefore `1`, while `shipped` can be `0`.

Use the built-in rule `minimum`. Both fields use the integer type `Quantity`. Attach the **nonnegative** rule to `Quantity`, then add a **minimum of 1** to `ordered` alone.

| `ordered` | `shipped` | Result | Reason |
| --- | --- | --- | --- |
| `1` | `0` | Pass | Both quantities are nonnegative and the order meets its minimum |
| `0` | `0` | Error at `/ordered` | The field's own minimum is violated |
| `1` | `-1` | Error at `/shipped` | The shared type's minimum is violated |

Setting the minimum to `1` on the shared type would also reject the first row, preventing a new order from passing validation.

Save as `src/main/java/CheckQuantity.java`.

```java
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;

public class CheckQuantity {
    public static void main(String[] args) {
        BasicType quantity = new BasicType("Quantity", BasicType.INTEGER);
        quantity.addConstraint(new Constraint("minimum", "nonNegative", 0));

        Structure order = new Structure("Order");
        Property ordered = order.addProperty("ordered", quantity);
        Property shipped = order.addProperty("shipped", quantity);
        ordered.addConstraint(new Constraint("minimum", "atLeastOne", 1));

        System.out.println("quantity minimum = " + quantity.getConstraints("minimum").get(0).getValue());
        System.out.println("ordered minimum = " + ordered.getConstraints("minimum").get(0).getValue());
        System.out.println("shipped rules = " + shipped.getConstraints("minimum").size());

        TreeTraverser reader = TreeTraverser.of(new StructureType(order));
        ValidateProcessor check = ValidateProcessor.validate();
        System.out.println("valid = " + reader.visit(Map.of("ordered", 1, "shipped", 0), check).isValid());
        System.out.println(reader.visit(Map.of("ordered", 0, "shipped", 0), check).firstError().path());
        System.out.println(reader.visit(Map.of("ordered", 1, "shipped", -1), check).firstError().path());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CheckQuantity
```

The first three lines describe the declared rules. The last three show the validation results for the orders above.

```text
quantity minimum = 0
ordered minimum = 1
shipped rules = 0
valid = true
/ordered
/shipped
```

Continue with [Add a validation rule](rules.md).

## Method reference {#api}

### ValidateProcessor {#api-validate-processor}

`net.hasor.cobble.schema.processor.validate.ValidateProcessor`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ValidateProcessor.with(String, Validator)` | `kind, validator` | `ValidateProcessor` |
| `ValidateProcessor.validate()` | `—` | `ValidateProcessor` |
| `ValidateProcessor.validate(Map<String, ? extends Validator>)` | `validators` | `ValidateProcessor` |
| `ValidateProcessor.processed(Type, Object, String, VisitContext)` | `at, value, path, ctx` | `void` |

### Violation {#api-violation}

`net.hasor.cobble.schema.processor.validate.Violation`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Violation.kind()` | `—` | `String` |
| `Violation.isError()` | `—` | `boolean` |
| `Violation.path()` | `—` | `String` |
| `Violation.schemaLocation()` | `—` | `String` |
| `Violation.keyword()` | `—` | `String` |
| `Violation.message()` | `—` | `String` |
| `Violation.args()` | `—` | `Object[]` |
| `Violation.equals(Object)` | `other` | `boolean` |
| `Violation.hashCode()` | `—` | `int` |
| `Violation.toString()` | `—` | `String` |
