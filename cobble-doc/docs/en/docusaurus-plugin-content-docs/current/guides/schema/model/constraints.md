---
slug: /guides/schema-constraints
sidebar_position: 3
title: "Constraints · Constraint"
sidebar_label: "Constraints"
description: "Use Constraint to model rules on types, fields and structures. Map database constraints into the model, extend Constraint for foreign keys and locate their declarations."
keywords: ["Cobble", "Java 17", "cobble-schema", "Constraints", "Constraint", "Constrained", "TypeLinks", "Custom constraints", "Composite unique constraint", "Foreign key"]
---

A `Constraint` describes a condition that data must satisfy. A quantity must be nonnegative, line numbers must be unique within an order, and each order line must refer to an existing order.

**You define the constraint kinds.** When integrating an existing system, you can keep its rule names and arguments. The model stores the declarations. The code that uses them decides how to check each condition.

## Parts of a constraint {#constraints}

`new Constraint("lowerBound", "nonNegative", 0)` declares a named constraint. You choose all three arguments when defining the model.

| Part | Accessor | Example |
| --- | --- | --- |
| Kind | `getKind()` | `"lowerBound"` |
| Optional name | `getName()` | `"nonNegative"` |
| Argument | `getValue()` | `0` |

Use `Constraint(kind, value)` to omit the name. In that case `getName()` returns `null`.

## Constraint ownership {#quantity}

Any declaration that implements `Constrained` can hold a rule through `addConstraint()`. Choose the owner according to the scope of the rule.

| Scope | Owner | Example |
| --- | --- | --- |
| Every use of a shared type | `Type` | Quantities must be nonnegative |
| One field | `Property` | The order ID is read-only after creation |
| A relationship between fields | `Structure` | The shipped quantity cannot exceed the ordered quantity |

The fields `ordered` and `shipped` share the integer type `Quantity`. Declare a lower bound of `0` on that type and a separate lower bound of `1` on `ordered`. Both constraints use the kind `lowerBound` in this model.

Save as `src/main/java/QuantityConstraints.java`.

```java
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;

public class QuantityConstraints {
    public static void main(String[] args) {
        BasicType quantity = new BasicType("Quantity", BasicType.INTEGER);
        quantity.addConstraint(new Constraint("lowerBound", "nonNegative", 0));

        Structure order = new Structure("Order");
        Property ordered = order.addProperty("ordered", quantity);
        Property shipped = order.addProperty("shipped", quantity);
        ordered.addConstraint(new Constraint("lowerBound", "atLeastOne", 1));

        Constraint local = ordered.getConstraints("lowerBound").get(0);
        System.out.println(local.getName() + " = " + local.getValue());
        System.out.println(shipped.getConstraints().size());

        Constraint shared = shipped.getType().getConstraints("lowerBound").get(0);
        System.out.println(shared.getName() + " = " + shared.getValue());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=QuantityConstraints
```

```text
atLeastOne = 1
0
nonNegative = 0
```

## Reading constraints {#read}

`shipped.getConstraints()` returns an empty list because the field has no constraints of its own. The shared constraint belongs to `Quantity`. Both fields refer to it through `getType()`.

`getConstraints()` returns the current declaration’s constraints in declaration order. `getConstraints(kind)` selects those of the given kind. If several constraints have that kind, use `getName()` to distinguish them.

## Mapping database constraints {#database}

Map the `order_lines` table to a `Structure` and each column to a `Property`. The table definition supplies two rules.

| Database constraint | Meaning | Owner in the model |
| --- | --- | --- |
| `UNIQUE (order_id, line_no)` | Different orders can each have a first line. A single order can have only one first line. | The `order_lines` structure |
| `FOREIGN KEY (order_id) REFERENCES orders(id)` | The order ID on each line references the primary key of the orders table. | The `order_id` property |

Keep both columns together in one unique constraint. Declaring each column unique separately would limit each order to one line and prevent different orders from reusing the same line number.

## Extending a constraint {#extension}

An ordered list of column names captures the composite unique constraint, so you can create a `Constraint` directly. A foreign key needs a target table and column. A `ForeignKey` subclass can encapsulate how to store and read both arguments.

This example defines the kinds `db:unique` and `db:foreignKey`. The `db:` prefix distinguishes database rules from other rules. The names `uk_order_line` and `fk_order` come from the database.

Save as `src/main/java/TableConstraints.java`.

```java
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.search.FindResult;
import net.hasor.cobble.schema.struct.types.BasicType;

public class TableConstraints {
    static final class ForeignKey extends Constraint {
        ForeignKey(String name, String table, String column) {
            super("db:foreignKey", name, Map.of("table", table, "column", column));
        }

        String target() {
            Map<?, ?> ref = (Map<?, ?>) getValue();
            return ref.get("table") + "." + ref.get("column");
        }
    }

    public static void main(String[] args) {
        Structure lines = new Structure("order_lines");
        Property orderId = lines.addProperty("order_id", BasicType.INTEGER);
        lines.addProperty("line_no", BasicType.INTEGER);

        lines.addConstraint(new Constraint("db:unique", "uk_order_line",
                List.of("order_id", "line_no")));
        orderId.addConstraint(new ForeignKey("fk_order", "orders", "id"));

        Constraint unique = lines.getConstraints("db:unique").get(0);
        System.out.println(unique.getName() + " " + unique.getValue());

        for (FindResult<ForeignKey> hit : lines.find(ForeignKey.class, key -> true)) {
            ForeignKey key = hit.getTarget();
            System.out.println(hit.getPath() + " " + key.getName() + " -> " + key.target());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TableConstraints
```

```text
uk_order_line [order_id, line_no]
order_id.@constraint[0] fk_order -> orders.id
```

The first line shows the unique constraint retrieved by kind, with both columns in order. The second shows the foreign key found by its subclass. The path `order_id.@constraint[0]` identifies the first constraint on `order_id`. The target column is `orders.id`.

This example captures the table definition. Checking for duplicate line numbers or missing orders requires access to the data or enforcement by the database.

## Type references in constraints {#api-type-links}

The foreign key above stores table and column names, so lookup stops at the foreign key declaration. If a custom constraint refers directly to another `Type` and lookup should follow that reference, implement `TypeLinks` on the subclass. Freezing the model also freezes the linked type.

`linkedTypes` provides each type and its relative path segment within the constraint. `position()` describes its relationship to the current declaration.

| Position | Meaning |
| --- | --- |
| `REFERENCE` | A reference to another type. This is the default. |
| `CURRENT` | The types describe the current position together. |
| `CONDITIONAL` | The types may describe the current position under conditions defined by the constraint. |

Continue with [Attribute bag](attributes.md).

## Method reference {#api}

### Constrained {#api-constrained}

`net.hasor.cobble.schema.struct.Constrained`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Constrained.getConstraints()` | `—` | `List<Constraint>` |
| `Constrained.getConstraints(String)` | `kind` | `List<Constraint>` |
| `Constrained.addConstraint(Constraint)` | `constraint` | `void` |

### Constraint {#api-constraint}

`net.hasor.cobble.schema.struct.Constraint`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Constraint.getKind()` | `—` | `String` |
| `Constraint.getName()` | `—` | `String` |
| `Constraint.getValue()` | `—` | `Object` |

### TypeLinks {#api-type-links-methods}

`net.hasor.cobble.schema.struct.TypeLinks`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `TypeLinks.linkedTypes(BiConsumer<PathSegment, Type>)` | `target` | `void` |
| `TypeLinks.position()` | `—` | `Position` |
