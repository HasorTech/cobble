---
slug: /guides/schema-constraints
sidebar_position: 3
title: "约束声明"
description: "用 Constraint 表达字段、类型和结构上的约束。以数据库联合唯一约束和外键为例，学习如何接入已有规则、扩展约束并查找声明位置。"
keywords: ["Cobble", "Java 17", "cobble-schema", "约束", "Constraint", "Constrained", "TypeLinks", "自定义约束", "联合唯一约束", "外键"]
---

`Constraint` 描述数据需要满足的条件。数量不能为负、同一订单内行号不能重复、订单明细必须引用已有订单，都可以声明为约束。

**约束的种类由建模者定义。** 接入已有系统时，可以保留原有规则的名称和参数。模型负责保存这些声明，具体如何检查由使用规则的一方决定。

## 约束的组成 {#constraints}

`new Constraint("lowerBound", "nonNegative", 0)` 声明了一条具名约束。这三个参数由建模者指定。

| 内容 | 方法 | 示例 |
| --- | --- | --- |
| 种类 | `getKind()` | `"lowerBound"` |
| 可选名称 | `getName()` | `"nonNegative"` |
| 参数 | `getValue()` | `0` |

省略名称时使用 `Constraint(kind, value)`，此时 `getName()` 返回 `null`。

## 约束的归属 {#quantity}

实现 `Constrained` 的声明都可以通过 `addConstraint()` 持有约束。选择归属时，先看规则限制的是哪一部分数据。

| 规则的作用范围 | 归属 | 示例 |
| --- | --- | --- |
| 所有引用同一类型的位置 | `Type` | 数量不能为负 |
| 某个字段 | `Property` | 订单编号创建后只读 |
| 多个字段之间的关系 | `Structure` | 发货数量不能超过下单数量 |

订单的下单数量 `ordered` 和发货数量 `shipped` 共用整数类型 `Quantity`。在类型上声明下限 `0`，再给 `ordered` 单独声明下限 `1`。这里用 `lowerBound` 作为两条约束的种类。

保存为 `src/main/java/QuantityConstraints.java`。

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

## 读取约束 {#read}

`shipped.getConstraints()` 返回空列表，因为字段本身没有声明约束。共享约束保存在 `Quantity` 上，两个字段都能通过 `getType()` 找到它。

`getConstraints()` 按声明顺序返回当前声明的全部约束。`getConstraints(kind)` 只保留指定种类的约束。同一种类可以有多条约束，可再按 `getName()` 区分。

## 接入数据库约束 {#database}

把订单明细表 `order_lines` 映射为 `Structure`，每一列映射为一个 `Property`。从表定义中读到以下两条规则。

| 数据库约束 | 业务含义 | 在模型中的归属 |
| --- | --- | --- |
| `UNIQUE (order_id, line_no)` | 不同订单可以都有第 1 行，同一订单只能有一个第 1 行 | 表结构 `order_lines` |
| `FOREIGN KEY (order_id) REFERENCES orders(id)` | 明细中的订单编号引用订单表的主键 | 字段 `order_id` |

联合唯一约束需要把两列作为一组保存。若在两列上各声明一条唯一约束，就会限制每个订单只能有一条明细，且不同订单也不能使用相同的行号。

## 扩展约束 {#extension}

联合唯一约束用一份有序列名列表就能表达，可以直接创建 `Constraint`。外键需要同时记录目标表和目标列，可以继承 `Constraint` 定义 `ForeignKey`，把参数的组织和读取封装在子类中。

下面的 `db:unique` 和 `db:foreignKey` 是示例自定义的种类。`db:` 前缀用来区分数据库规则和其他规则。`uk_order_line`、`fk_order` 则沿用数据库中的约束名。

保存为 `src/main/java/TableConstraints.java`。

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

第一行按种类取出联合唯一约束，保留了两列的顺序。第二行按子类查找外键。`order_id.@constraint[0]` 表示外键是 `order_id` 字段上的第一条约束，`orders.id` 是它引用的目标列。

这里记录的是表定义。判断行号是否重复、目标订单是否存在，还需要查询实际数据或由数据库执行检查。

## 约束引用的类型 {#api-type-links}

上例中的外键只保存表名和列名，查找定义时会停在外键声明处。若扩展约束直接引用另一个 `Type`，并希望模型沿着引用继续查找，可以让约束子类实现 `TypeLinks`。冻结模型时，被引用的类型也会一起冻结。

`linkedTypes` 给出每个类型和它在约束中的相对路径段。`position()` 表明这些类型与当前声明的关系。

| 位置 | 含义 |
| --- | --- |
| `REFERENCE` | 仅引用其他类型，默认值 |
| `CURRENT` | 类型共同描述当前位置 |
| `CONDITIONAL` | 类型可能描述当前位置，适用条件由约束定义 |

接下来阅读[属性袋](attributes.md)。

## 方法参考 {#api}

### Constrained {#api-constrained}

`net.hasor.cobble.schema.struct.Constrained`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Constrained.getConstraints()` | `—` | `List<Constraint>` |
| `Constrained.getConstraints(String)` | `kind` | `List<Constraint>` |
| `Constrained.addConstraint(Constraint)` | `constraint` | `void` |

### Constraint {#api-constraint}

`net.hasor.cobble.schema.struct.Constraint`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Constraint.getKind()` | `—` | `String` |
| `Constraint.getName()` | `—` | `String` |
| `Constraint.getValue()` | `—` | `Object` |

### TypeLinks {#api-type-links-methods}

`net.hasor.cobble.schema.struct.TypeLinks`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `TypeLinks.linkedTypes(BiConsumer<PathSegment, Type>)` | `target` | `void` |
| `TypeLinks.position()` | `—` | `Position` |
