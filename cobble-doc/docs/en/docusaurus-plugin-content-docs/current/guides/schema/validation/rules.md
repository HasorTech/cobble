---
slug: /guides/schema-rules
sidebar_position: 2
title: "Add a validation rule · Validator"
sidebar_label: "Add a validation rule"
description: "Share a user model between reads and writes. On writes, use a custom validator to reject a client-supplied read-only ID and report its path."
keywords: ["Cobble", "Java 17", "cobble-schema", "Add a validation rule", "Validator", "ValidationContext"]
---

## Run the example {#example}

Save as `src/main/java/ReadOnlyId.java`.

```java
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.processor.validate.Validator;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;

public class ReadOnlyId {
    public static void main(String[] args) {
        Structure user = new Structure("User");
        user.addProperty("id", BasicType.INTEGER).addConstraint(new Constraint("readOnly", true));
        user.addProperty("name", BasicType.STRING);
        TreeTraverser reader = TreeTraverser.of(new StructureType(user));
        Validator denyWrites = (rule, ctx) -> {
            if (Boolean.TRUE.equals(rule.getValue())) {
                ctx.reject(rule.getKind(), "Server-managed field");
            }
        };
        ValidateProcessor read = ValidateProcessor.validate();
        ValidateProcessor write = read.with("readOnly", denyWrites);
        Map<String, Object> data = Map.of("id", 7, "name", "Ada");
        System.out.println(reader.visit(data, read).isValid());
        System.out.println(reader.visit(data, write).firstError().path());
        System.out.println(reader.visit(Map.of("name", "Ada"), write).isValid());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReadOnlyId
```

## Output {#result}

```text
true
/id
true
```

`with` returns a new validator and preserves the read policy. `rule.getValue()` is the declared argument. `ctx.value()` is the current data. `ctx.reject` associates the error with the current path. A missing field has no data node, so enforce presence on its containing object.

In an object-level rule, use `ctx.require("name")` to require a field or `ctx.forbid("id")` to reject it. Both report errors at the child path. For diagnostics, `ctx.path()` identifies the data, `ctx.location()` the model declaration and `ctx.sourceLocation()` the rule in the source document.

`result.findings()` holds up to 100 distinct findings. `truncated()` signals omitted reports. `firstError()` still exposes the first error.

Continue with [Validate alternative shapes](branches.md).

## Method reference {#api}

### Validator {#api-validator}

`net.hasor.cobble.schema.processor.validate.Validator`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Validator.validate(Constraint, ValidationContext)` | `constraint, context` | `void` |

### ValidationContext {#api-validation-context}

`net.hasor.cobble.schema.processor.validate.ValidationContext`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ValidationContext.declaration()` | `—` | `Declaration` |
| `ValidationContext.type()` | `—` | `Type` |
| `ValidationContext.property()` | `—` | `Property` |
| `ValidationContext.rootInput()` | `—` | `Object` |
| `ValidationContext.source()` | `—` | `Object` |
| `ValidationContext.hasSource()` | `—` | `boolean` |
| `ValidationContext.value()` | `—` | `Object` |
| `ValidationContext.path()` | `—` | `String` |
| `ValidationContext.location()` | `—` | `SchemaPath` |
| `ValidationContext.sourceLocation()` | `—` | `String` |
| `ValidationContext.constraints()` | `—` | `List<Constraint>` |
| `ValidationContext.scope()` | `—` | `List<Type>` |
| `ValidationContext.report(Violation)` | `violation` | `void` |
| `ValidationContext.override(String, Object)` | `kind, argument` | `boolean` |
| `ValidationContext.deny()` | `—` | `void` |
| `ValidationContext.reject(String, String, Object...)` | `kind, message, args` | `void` |
| `ValidationContext.require(String)` | `name` | `void` |
| `ValidationContext.forbid(String)` | `name` | `void` |
| `ValidationContext.forbid(String, String)` | `name, address` | `void` |
| `ValidationContext.cover(Object)` | `key` | `void` |
| `ValidationContext.directlyCovered(Object)` | `key` | `boolean` |
| `ValidationContext.covered(Object)` | `key` | `boolean` |
| `ValidationContext.childPath(Object)` | `key` | `String` |
| `ValidationContext.evaluate(Type, Object)` | `candidate, data` | `ValidationResult` |
| `ValidationContext.evaluate(Constraint, Object, Type)` | `origin, key, candidate` | `ValidationResult` |
| `ValidationContext.evaluate(String, Object, Type)` | `kind, key, candidate` | `ValidationResult` |
| `ValidationContext.include(ValidationResult)` | `branch` | `void` |
| `ValidationContext.apply(Constraint, Object, Type)` | `origin, key, candidate` | `void` |
| `ValidationContext.evaluateChild(Object, Type, Object, String)` | `key, candidate, data, address` | `ValidationResult` |
| `ValidationContext.checkChild(Object, Type, Object, String)` | `key, candidate, data, address` | `void` |
| `ValidationContext.local()` | `—` | `boolean` |
