# Cobble Schema

用 Java 对象描述数据结构、字段约束和函数签名。一个结构可以同时用于请求体、集合元素、返回值和数据库字段。查找定义能得到所有使用路径，校验数据时能得到具体的错误位置。

使用 Java 17。单独引入 `net.hasor:cobble-schema`，或使用已包含它的 `net.hasor:cobble-all`。版本见[引入依赖](../README.md#引入依赖)。

## 可运行示例

每个测试方法都是独立的 JUnit Jupiter 示例，断言给出预期结果。可以在 IDE 中直接运行方法，或在 `cobble` 目录执行以下命令。

```bash
# 运行全部示例
./gradlew :cobble-schema:test --tests 'net.hasor.cobble.schema.example.*'

# 只运行从 Bean 注解生成结构并校验两种输入的示例
./gradlew :cobble-schema:test --tests '*ProviderExampleTest.useBeanAnnotationsForBeanAndJson'
```

| 使用场景       | 示例源码                                                                                        | 可以看到的结果                                                                                                   |
|----------------|-------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------|
| 手工定义结构   | [ModelExampleTest](src/test/java/net/hasor/cobble/schema/example/ModelExampleTest.java)         | 地址字段的所有引用路径、金额和枚举约束、属性袋读写、递归关系、函数与存储过程签名                                 |
| 读取和输出规范 | [ProviderExampleTest](src/test/java/net/hasor/cobble/schema/example/ProviderExampleTest.java)   | 从 Bean 得到类型，写出三种文件，在 JSON Schema、OpenAPI、XSD 间转换，按名称选择目录入口                          |
| 遍历数据       | [TraversalExampleTest](src/test/java/net/hasor/cobble/schema/example/TraversalExampleTest.java) | 同一结构读取 Java 集合、JSON、XML、YAML 和 Bean，比较两种遍历模式，取得同一位置的多个声明                        |
| 输出数据       | [OutputExampleTest](src/test/java/net/hasor/cobble/schema/example/OutputExampleTest.java) | 按 JSON Schema 读取 XML，生成 Java Bean、集合、数组和 JSON、XML、YAML 文本 |
| 校验和修改数据 | [ProcessorExampleTest](src/test/java/net/hasor/cobble/schema/example/ProcessorExampleTest.java) | 错误位置、默认值和裁剪结果、写入时的只读检查、自定义多条错误、按属性去除首尾空白、独立组合裁剪、默认值填充和校验 |

`writeSchemaFiles` 使用 JUnit 临时目录。应用中可将 `dir` 换成已有的输出目录，例如 `Path.of(".")`。函数和存储过程示例只描述签名。

## 建模、查找和校验

下面的两个字段共用一份地址结构。修改城市定义会同时影响两处使用，字段各自保留自己的列名和必填设置。

```java
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.search.FindResult;
import net.hasor.cobble.schema.struct.types.*;
import net.hasor.cobble.schema.traverse.TreeTraverser;

public class CustomerExample {
    public static void main(String[] args) {
        Structure address = new Structure("Address");
        Property city = address.addProperty("city", BasicType.STRING);
        city.setRequired(true);
        city.addConstraint(new Constraint("minLength", 2));

        Structure user = new Structure("User");
        Property home = user.addProperty("home", address);
        home.setRequired(true);
        home.setAttribute("column", "home_addr");
        user.addProperty("work", address).setAttribute("column", "work_addr");
        user.addProperty("history", new ArrayType("LIST", new StructureType(address)));
        user.addProperty("byCode", new MapType(BasicType.STRING, new StructureType(address)));

        Schema schema = new Schema("shop");
        schema.addStructure(address);
        schema.addStructure(user);
        schema.setRootType(user);
        schema.freeze();

        System.out.println(schema.findPaths(city));
        for (FindResult<Property> hit : schema.findProperty("city")) {
            if (schema.getProperty(hit.getPath()) != city) {
                throw new IllegalStateException(hit.getPath().toString());
            }
        }

        var input = Map.of("home", Map.of("city", "杭州"), "history", List.of(Map.of("city", "A")));
        var result = TreeTraverser.of(schema).visit(input, ValidateProcessor.validate());
        System.out.println(result.findings().get(0).path());

        String json = JsonSchemaProvider.write(schema);
        Schema restored = JsonSchemaProvider.read(json);
        System.out.println(restored.getProperty("home.city") == restored.getProperty("work.city"));
    }
}
```

输出如下。

```text
[home.city, work.city, history[].city, byCode{}.city]
/history/0/city
true
```

## 定义和所有权

`net.hasor.cobble.schema.struct` 保存结构、成员、`Type` 基类、属性袋和约束。具体类型、枚举项和函数参数在 `struct.types`，查找结果和路径在 `struct.search`。模型引用关系由 `struct.search.ModelLinks` 维护。属性、默认值和约束在写入时复制容器字面值。

| 模型         | 用途                                                                                                    |
|--------------|---------------------------------------------------------------------------------------------------------|
| `Schema`     | 命名结构、类型和独立函数的目录。可选的根类型表示数据入口。通过 `findStructure` 和 `findType` 直接查目录 |
| `Structure`  | 按声明顺序保存成员。属性名唯一，函数支持重载                                                            |
| `Member`     | 属性和函数的抽象基类。成员只能挂载一次，成员指向的类型可以共享                                          |
| `Property`   | 字段类型、必填、默认值和约束。`hasDefaultValue()` 区分没有默认值和显式 null                             |
| `Type`       | 基本类型、任意值、结构类型、数组、映射、引用类型、枚举和函数签名                                        |
| `Constraint` | 约束类别、可选名称和参数。同一类别可多次声明，读写权限可用 `readOnly` 和 `writeOnly` 约束表达           |

结构引用通过 `StructureType` 直接指向目标。把结构传给 `addProperty` 会创建新的引用，传入已有的 `Type` 会共享该类型。内置的 `BasicType` 常量只读。可用 `new BasicType("Money", BasicType.DECIMAL)` 声明派生类型。浮点值可使用 `BasicType.FLOAT`，具名枚举项用 `EnumType` 和 `EnumElement` 描述。

目录、结构、成员、类型、参数、枚举项和约束分别持有自己的属性袋。用 `setAttribute` 保存扩展信息。`getAttributes()` 返回只读的 `Map<String, Object>` 视图，后续修改会反映在视图中。`hasAttribute` 可以判断键是否存在，包括显式设为 `null` 的键。`removeAttribute` 删除键，`target.mergeAttributes(source)` 复制来源属性并覆盖目标的同名键。属性袋、默认值和约束参数会复制嵌套容器。自定义对象应使用不可变值。构建完成后调用 `schema.freeze()`，全部可达节点和已登记定义一同冻结，包括未被根使用的定义。共用的对象随第一次冻结一起只读。

### 组合约束

订单编号允许整数或字符串时，可用 JSON Schema 声明这两种选择。`JsonSchemaProvider` 将下面的定义读成带 `anyOf` 约束的 `AnyType`。直接声明 `type` 时，组合约束可以附加在已有类型或结构上。

```java
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.traverse.TreeTraverser;

public class OrderIdExample {
    public static void main(String[] args) {
        Schema id = JsonSchemaProvider.read("""
                {"anyOf":[{"type":"integer"},{"type":"string"}]}
                """);
        TreeTraverser reader = TreeTraverser.of(id);
        ValidateProcessor check = ValidateProcessor.validate();
        System.out.println(reader.visit(42, check).isValid());    // true
        System.out.println(reader.visit("A7", check).isValid());  // true
        System.out.println(reader.visit(false, check).isValid()); // false
    }
}
```

`anyOf` 要求至少匹配一项，`oneOf` 要求恰好匹配一项，`allOf` 要求全部匹配。各规范的 Provider 定义约束，`ValidateProcessor` 负责检查匹配结果。

## 查找路径

`findProperty` 接受名字或谓词。`find(Class, predicate)` 也可查找自定义子类。结果按声明顺序深度优先返回，每个命中都有 `getTarget()` 和 `getPath()`。目录查询从数据根和独立函数进入。仅登记的结构可从该结构自身开始查找。

| 模型路径                               | 所指位置                                       |
|----------------------------------------|------------------------------------------------|
| `home.city`                            | 嵌套字段                                       |
| `history[].city`、`byCode{}.city`      | 数组元素、映射值中的字段                       |
| `["a.b"]`                              | 名称含点号的字段                               |
| `@global[0].@arg[1]`、`@fn[0].@return` | 独立函数的第二个参数、结构方法的返回类型       |
| `id.@constraint[0]`                    | 当前位置的第一个约束                           |
| `items.@constraint[0]<0>.id`           | 第一个约束的列表参数中，第一个子类型的 id 字段 |

`Structure.getProperty(String)` 按字面名称查直接成员。相对路径使用 `structure.getProperty(new SchemaPath("home.city"))`。递归结构默认在当前分支再次遇到同一定义时停止展开。指定深度如 `schema.findProperty("name", 3)` 可展开多层。精确路径 `schema.getProperty("manager.manager.name")` 按给定段数查找。

## 函数与存储过程

`Function` 保存名称，`FunctionType` 保存有序参数与返回类型。将函数加入目录得到独立声明，加入结构得到方法。也可以用签名作为属性的类型。以下方法构建一个没有直接返回值的过程。

```java
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.*;

public class ProcedureExample {
    public Schema catalog() {
        FunctionType signature = new FunctionType(BasicType.VOID);
        signature.addParameter(new Parameter("id", BasicType.INTEGER));
        signature.addParameter(new Parameter("name", BasicType.STRING, ParameterMode.OUT));
        signature.addParameter(new Parameter("balance", BasicType.DECIMAL, ParameterMode.INOUT));
        Function procedure = new Function("query_user", signature);
        procedure.setAttribute("language", "SQL");
        Schema catalog = new Schema("routines");
        catalog.addFunction(procedure);
        return catalog.freeze();
    }
}
```

`VOID` 仅用于函数的无返回值声明，`NULL` 表示值为空。签名描述不执行方法或数据库调用。导出 JSON Schema 遇到函数会报告无法表达的位置。

## 规范之间的转换

`SchemaProvider` 用 `decode` 把文档读成冻结的 `Schema`，用 `encode` 将模型写成目标文档。要同时输出多种格式，可以读取一次，将同一个模型交给多个目标。

```java
import net.hasor.cobble.schema.provider.SchemaProvider;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.provider.openapi.OpenApiProvider;
import net.hasor.cobble.schema.provider.xsd.XsdProvider;
import net.hasor.cobble.schema.struct.Schema;

public class ConversionExample {
    public static void main(String[] args) {
        SchemaProvider json = new JsonSchemaProvider();
        SchemaProvider api = new OpenApiProvider("Order");
        SchemaProvider xsd = new XsdProvider("Order");
        String source = """
                {"title":"Order","type":"object","properties":{"id":{"type":"integer"}},"required":["id"]}
                """;
        Schema order = json.decode(source);
        String contract = api.encode(order);
        String xml = xsd.encode(order);
        System.out.println(api.decode(contract).getProperty("id").isRequired());
        System.out.println(xsd.decode(xml).getProperty("id").isRequired());
    }
}
```

两行输出均为 `true`，表示从 OpenAPI 和 XSD 文档读回的订单结构都保留了 `id` 的必填设置。

| 提供者               | 入口和输出                                                                                                                                                                                         |
|----------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `JsonSchemaProvider` | 将不同草案的关键字转换为 2020-12 语义。命名定义使用 `$defs`，共享引用使用 `$ref`                                                                                                                   |
| `OpenApiProvider`    | 读取 JSON 格式的 OpenAPI 3.0、3.1、3.2。构造参数指定 `components.schemas` 中的组件。未指定时优先采用 `x-cobble-root`，单组件自动选中，多组件可作为无根目录读取。输出为 OpenAPI 3.1.1，`paths` 为空 |
| `XsdProvider`        | 构造参数指定全局元素，多入口文档需显式选择。读取命名类型、元素、属性、序列、选择组和常用简单类型限制。XML 属性使用 `@名称`，根数组用可重复的 `item` 子元素包装                                     |

### 专有属性和转换边界

属性键继承自 `SchemaAttribute<T>`，各提供者定义自己的命名空间。例如 `OpenApiAttribute.TITLE.get(order)` 读取 API 标题，`JsonSchemaAttribute.TITLE.get(order.getRootType())` 读取根类型标题。自定义键如 `new OpenApiAttribute<>("x-label", String.class)` 可通过 `set` 写入可变节点。共享类型的专有信息放在类型上，字段自身的信息放在 `Property` 上。必填、默认值和读写限制仍使用模型提供的字段和约束。

JSON Schema 的 `$document`、`$attributes`、`$structure`、`$member` 分别保存目录、类型、结构和字段的扩展属性。OpenAPI 通过 `x-cobble-document` 保留目录扩展，XSD 用分位置的 `xs:appinfo` 保存扩展数据。第三方工具移除这些信息后，原格式的专有属性可能无法还原。

转换只保证支持范围内的语义。导出 XSD 遇到映射、元组、未解析的引用等无法表达的结构会抛出带位置的 `IllegalArgumentException`。部分无法执行的约束，如 `dependentRequired`，会在对应节点的 `xs:documentation` 中标注名称和位置。校验这些约束需要保留原模型或原规范文档。

## 格式和处理器

- `JsonSchemaProvider.read` 支持 draft-03、04、06、07、2019-09 和 2020-12。读取时编译方言，返回已冻结模型。引用仅使用当前文档和显式注册的资源。外部资源通过 `JsonSchemaProvider.withResource(schema, uri, resource)` 注册，使用其返回值。
- `JsonSchemaProvider.write` 输出 JSON 文本。`toValue` 保留布尔 Schema，`toMap` 仅适用于对象。提供者用扩展关键字保留属性袋和具名约束。条件、元组和动态引用等声明保存在模型的约束中。子模式直接引用 `Type`，也会参与 `findProperty` 查找和 `freeze` 冻结。
- `JsonPointers.rewrite` 只处理 Schema 位置的本地引用，保留示例等字面数据。
- `BeanProvider.of` 接受 Java 类型、参数或字段。支持常用 Bean Validation 注解。使用字段访问策略时，用 `BeanProvider.of(type, options)` 生成模型，再用 `BeanTraverser.of(model, options.fieldsOnly())` 读取数据。两者共用 `BeanUtils.getDeclaredReadableProperties`。默认优先读取 getter，字段模式只读取 public 或 protected 实例字段。record 在两种模式下都按组件读取。

## 包依赖

| 包                   | 可依赖的包或模块                    | 职责                                   |
|----------------------|-------------------------------------|----------------------------------------|
| `struct`             | 无                                  | 描述结构，持有约束和属性               |
| `provider`           | `struct`、`cobble-lang`             | 读写规范文档，从规范和注解产生约束     |
| `traverse`           | `struct`、`cobble-lang`             | 遍历数据，定位每项数据的声明，派发事件 |
| `processor.prune`    | `traverse`、`struct`                | 裁剪没有声明的字段和数组项             |
| `processor.defaults` | `traverse`、`struct`                | 补入缺失属性的默认值                   |
| `processor.validate` | `traverse`、`struct`、`cobble-lang` | 解释校验约束并报告错误                 |

Provider 和 Traverser 可以独立使用。三个处理器互相独立。`InnerJsonUtils` 仅供模块内的 Provider、Traverser 和校验器使用。

## 遍历数据

Bean、Map、集合和数组按层读取。处理器进入对象后，遍历器才开始读取成员。对某个容器执行 `drop()` 或 `replace()` 会跳过原容器内部的 getter。读取父对象上的属性本身仍会调用对应的 getter。文本输入先由各自的解析器解析，XML 还会根据入口类型对齐数组和标量。

`TreeTraverser`、`JsonTraverser`、`BeanTraverser`、`XmlTraverser` 和 `YmlTraverser` 依据实际数据的嵌套顺序回调处理器。遍历器直接读取传入的 `Schema` 或 `Type`。手工构建的模型在两次访问之间更换根类型、添加字段或修改约束，下次访问就会使用新定义。遍历器可以复用，每次调用 `visit` 或 `visitAt` 时都能选择范围。无根目录可用 `visitAt("Row", data, mode, processor)` 从命名结构或类型开始。导入的文档还支持通过引用选择入口。

| 模式                         | 访问范围                                                                           |
|------------------------------|------------------------------------------------------------------------------------|
| `TraversalMode.FULL`（默认） | 访问全部数据，包括未声明字段里的对象、数组和标量                                   |
| `TraversalMode.SCHEMA_ONLY`  | 只访问有定义的位置，包括有类型的动态键和数组项。跳过的字段和数组项仍保留在返回值中 |

```java
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.*;
import net.hasor.cobble.schema.traverse.*;

public class TraversalExample {
    public static void main(String[] args) {
        Structure row = new Structure("Row");
        row.addProperty("id", BasicType.INTEGER);
        Schema schema = new Schema("Orders");
        schema.setRootType(row);
        var visitor = TreeTraverser.of(schema.freeze());
        var data = Map.of("id", 1, "extra", Map.of("tags", List.of("new")));
        Processor trace = new Processor() {
            @Override
            public void enter(Type type, Object value, String path, VisitContext ctx) {
                if (type == null) {
                    System.out.println(path);
                }
            }
        };
        visitor.visit(data, TraversalMode.FULL, trace);
        visitor.visit(data, TraversalMode.SCHEMA_ONLY, trace);
    }
}
```

第一次调用依次输出 `/extra`、`/extra/tags` 和 `/extra/tags/0`。第二次只访问根和 `/id`，没有输出。

数据路径 `path` 标识本次输入中的值，例如 `/users/0/name`。`ctx.location()` 返回相对当前入口的模型路径 `SchemaPath`，例如 `users[].name`。对从根开始的遍历，可用 `schema.getProperty(ctx.location())` 找回相应字段。JSON Schema 提供者另行记录规范文档中的位置，校验错误的 `schemaLocation()` 会优先使用该地址。

没有匹配定义时，`ctx.type()` 和 `ctx.location()` 返回 `null`。通过 `ctx.property()` 获取具名字段。根、数组项和动态键可以有类型，同时没有对应的 `Property`。`ctx.parent()` 和 `ctx.key()` 可用于查找父数据位置和当前键名或下标。

`VisitContext.rootInput()` 和自定义校验规则的 `ValidationContext.rootInput()` 返回调用 `visit` 或 `visitAt` 时传入的原始根对象。传入 Bean 时可以取得同一个 Bean，传入 JSON 文本时取得原始字符串。整个遍历期间请只读访问该引用。裁剪、补值和根值替换只影响遍历结果。

### 取得原始值

`ctx.source()` 返回当前输入位置的原始值。对 JSON、YAML 和 XML 文本，它返回解析后的节点。可以通过 `ctx.parent().source()` 取得父对象，根节点的 `parent()` 为 `null`。原始对象按只读约定使用，修改数据请使用 `Transformer.Edits`。

| 输入位置              | `source()` | `hasSource()` | `processed` 收到的值     |
|-----------------------|------------|---------------|--------------------------|
| Bean 中的 `LocalDate` | 日期对象   | `true`        | 日期字符串               |
| Map 中的显式空值      | `null`     | `true`        | `null`                   |
| 原有字段被替换        | 替换前的值 | `true`        | 替换后的值               |
| 新增属性及其子节点    | `null`     | `false`       | 新增的数据经过处理后的值 |

Bean 的空属性沿用原有的缺失语义。非空的 `Optional` 对象保留在 `source()` 中，实际遍历会展开它。数组裁剪后，回调路径和 `ctx.key()` 保留输入下标，元组声明按保留后的下标匹配。

```java
Processor observer = new Processor() {
    @Override
    public void processed(Type type, Object value, String path, VisitContext ctx) {
        if (ctx.source() instanceof LocalDate date) {
            System.out.println(path + " " + date.getYear() + " " + value);
        }
    }
};
```

`VisitContext.dataKind()` 表示输入在当前层的实际形态，取值为 `OBJECT`、`ARRAY`、`SCALAR` 或 `NULL`。它独立于声明类型 `ctx.type()`。自定义校验器通过 `ValidationContext.source()` 和 `hasSource()` 读取当前事件的来源。同一位置的分支试算沿用来源。仅由校验器在父值上重新试算的子项没有对应的当前事件，`hasSource()` 返回 `false`。可运行示例见 [NodeSourceTest](src/test/java/net/hasor/cobble/schema/traverse/NodeSourceTest.java)。

### 处理器事件

`enter` 和 `transform` 收到当前层容器或标准化标量。`leave` 和 `processed` 可以读取保留节点的标准化结果。删除节点跳过子项和 `processed`，其 `leave` 收到尚未展开的输入。替换节点跳过子项和 `leave`，其 `processed` 收到替换结果。`visit` 始终返回完整的只读容器结果，因此 `SCHEMA_ONLY` 跳过回调的子树也可能被读取。

`VisitResult.output()` 返回只读数据树 `DataTree`。`tree.root()` 与 `result.data()` 共享同一份结果。`tree.type()` 引用 `visit` 或 `visitAt` 选中的模型入口。遍历结束后可以多次转换同一棵树。

- `tree.to(new JavaTarget<>(User.class).bind("@id", "id"))` 将 XML 属性映射到 Bean。对元素目标调用 `list()` 或 `map()` 可得到列表或以字符串为键的 Map。数组使用 `new JavaTarget<>(User[].class)`。
- `tree.to(new JsonTarget())`、`tree.to(new XmlTarget("user"))` 和 `tree.to(new YmlTarget())` 分别返回 JSON、XML 和 YAML 字符串。
- `DataTarget<T>` 定义自选的返回类型。映射失败时，`DataMappingException.path()` 和 `targetType()` 标明数据位置和目标类型。

`tree.writeTo(writer)` 依次将对象、字段名、数组和标量交给 `DataWriter`。容器大小以处理后的内容为准。写出时完整数据树仍在内存中。

Provider 把源文档或 Bean 注解中的约束写入模型。遍历器负责定位声明和派发事件。仅挂载普通观察器时，遍历器不会执行校验规则。

| 接口              | 接收的事件                                                                                                                             |
|-------------------|----------------------------------------------------------------------------------------------------------------------------------------|
| `Processor`       | 访问数据节点时收到 `enter`、`object`、`property`、`array`、`item` 和 `leave`。保留的值在转换后触发 `processed`，包括跳过子节点的替换值 |
| `Transformer`     | 在 `transform` 回调中通过 `Edits` 替换当前值、删除字段或数组项、补充缺失字段。回调返回后修改权限失效                                   |
| `ResultProcessor` | 只接收一次 `finish(type, value, reference, ctx)`，取得本次选中的类型、转换后的完整数据、入口位置和根上下文。即使根值被替换也会触发     |

组合和条件约束可以为一个位置提供多个候选定义。遍历器通过 `ctx.declarations()` 提供全部候选，每个数据位置只触发一次 `enter`。`ChildMapping` 按键名或下标定位子类型，约束通过 `TypeLinks` 显式提供关联类型，普通约束参数不参与结构查找和冻结。即使挂载了校验和裁剪处理器，观察器仍能访问未命中条件的候选声明。删除和替换操作会跳过原值的子节点。

普通观察器可以通过 `ctx.report(...)` 报告消息。需要修改数据时实现 `Transformer`。例如，以下处理器去掉字符串首尾的空白。

```java
Transformer trim = (type, value, path, ctx, edits) -> {
    if (value instanceof String text) {
        edits.replace(text.strip());
    }
};
```

处理器默认在多次访问之间复用。需要暂存本次访问状态时，可覆盖 `Processor.forVisit()`，为每次访问返回独立实例。

### 裁剪、默认值和校验

三个处理器可以单独使用，也可以挂到同一次遍历上。以下订单示例中，结构只声明了币种。输入中的内部编号被裁掉，缺失的币种补为 CNY，最后由业务规则检查币种。

```java
Structure order = new Structure("Order");
Property currency = order.addProperty("currency", BasicType.STRING);
currency.

setDefaultValue("CNY");
currency.

addConstraint(new Constraint("order:currency", List.of("CNY", "USD")));

ValidateProcessor validate = new ValidateProcessor().with("order:currency", (rule, ctx) -> {
    if (!((List<?>) rule.getValue()).contains(ctx.value())) {
        ctx.reject(rule.getKind(), "不支持该币种");
    }
});
TreeTraverser visitor = TreeTraverser.of(new StructureType(order));
VisitResult result = visitor.visit(Map.of("internalId", 7), new PruneProcessor(), new DefaultProcessor(), validate);

assertTrue(result.isValid());

assertEquals(Map.of("currency", "CNY"),result.

data());

assertFalse(visitor.visit(Map.of("currency", "EUR"),validate).

isValid());
```

可运行示例见 [ProcessorExampleTest.processOrder](src/test/java/net/hasor/cobble/schema/example/ProcessorExampleTest.java)。

| 处理器                                 | 行为                                                                              | 消息                               |
|----------------------------------------|-----------------------------------------------------------------------------------|------------------------------------|
| `processor.prune.PruneProcessor`       | 删除当前结构没有声明的字段或数组项。已声明的字段即使类型错误也保留                | `prune.drop`                       |
| `processor.defaults.DefaultProcessor`  | 补入无条件声明的缺失属性的默认值，包括可选属性。已有值和显式 `null` 保持原样      | `default.fill`、`default.conflict` |
| `processor.validate.ValidateProcessor` | 在 `processed` 事件中校验保留的值，包括补入的默认值和替换值。必填项缺失也由它报告 | `violation`                        |

**裁剪使用完整遍历。** 默认模式 `FULL` 会派发未声明位置的事件。`SCHEMA_ONLY` 跳过这些位置，裁剪器也就无法删除它们。即使 JSON Schema 允许额外字段，缺少对应声明的字段仍会被裁掉。Map 值类型、匹配键名的动态字段和数组元素类型都属于声明，`AnyType` 可以接收任意内容。

**默认值由属性声明提供。** 处理器用 `edits.addProperty(...)` 登记补值，用 `edits.reportIfAbsent(...)` 登记缺失时的消息。遍历器读取完实际成员后才处理这些请求，因此同层裁剪消息先于补值消息。被裁剪的已有属性不会再次补入。 相同位置有多个相同的默认值时只填一次。不同声明的默认值冲突时，字段保持缺失并报告冲突。缺少默认值的字段保持原样。新增的对象和数组会继续参与遍历。

**每个处理器独立使用遍历器提供的声明。** 例如 `then` 声明了 `companyName`，`else` 声明了 `personName`。如果输入同时包含两个字段，裁剪器会保留两者，校验器自行判断应执行哪个分支的约束。只有当前生效的约束禁止某个字段时，它才会因此产生校验错误。

默认值处理器会合并 `allOf` 中的默认值。它跳过条件分支、`anyOf` 和 `oneOf` 的候选及其子字段，避免在数据中写入未经确认的默认值。业务已经选定具体类型时，可以直接使用 `TreeTraverser.of(type).visit(input, new DefaultProcessor())`。示例见 [DefaultProcessorTest](src/test/java/net/hasor/cobble/schema/processor/defaults/DefaultProcessorTest.java)。

### 自定义校验

在 `processor.validate` 中实现 `Validator`。校验器从 `Constraint` 读取约束声明，从 `ValidationContext` 读取当前值、路径和字段。每次调用 `ctx.reject(...)` 都会报告一条错误。

```java
BasicType sku = new BasicType("SKU", BasicType.STRING);
sku.

addConstraint(new Constraint("x-sku", "SKU-"));
Validator check = (rule, ctx) -> {
    if (!(ctx.value() instanceof String text)) {
        return;
    }
    if (!text.startsWith((String) rule.getValue())) {
        ctx.reject(rule.getKind(), "编码必须以 {0} 开头", rule.getValue());
    }
    if (text.contains(" ")) {
        ctx.reject(rule.getKind(), "编码不能包含空格");
    }
};
var validate = new ValidateProcessor(Map.of("x-sku", check));
var visitor = TreeTraverser.of(sku);

assertTrue(visitor.visit("SKU-123", validate).

isValid());
var result = visitor.visit("A 1", validate);

assertEquals(List.of("编码必须以 SKU- 开头", "编码不能包含空格"),result.

findings().

stream().

map(Finding::text).

toList());
```

`ValidateProcessor.with(kind, validator)` 返回配置了新规则的处理器，原实例保持原样。也可以通过构造方法批量传入规则。同名规则覆盖内置校验，重复声明逐条执行，未识别的约束留在模型中。

需要试算候选时，`ctx.evaluate(...)` 返回独立结果，`ctx.include(...)` 才会合并其错误和有效覆盖范围。JSON Schema 组合校验、条件和覆盖范围处理位于 `processor.validate.jsonschema`。参见 [ValidationExtensionTest](src/test/java/net/hasor/cobble/schema/processor/validate/ValidationExtensionTest.java) 和 [处理器组合测试](src/test/java/net/hasor/cobble/schema/processor/ProcessorCompositionTest.java)。

Bean 注解由 Bean Provider 读取并转换为结构约束。内置校验器提供常用的 Bean Validation 风格检查。数值和长度约束取各声明的交集。`@Digits` 分别限制整数位和小数位，保留输入的小数精度。日期、时间和本地日期时间按系统时区比较，带时区偏移的时间戳按时间线比较。

### 使用 JSR 380 校验原始 Bean

导出 Schema 或校验绑定前的 JSON 时，`BeanProvider.of(User.class)` 默认把可映射的注解转换成结构约束。这个过程只需要注解 API。需要分组、`@Valid` 级联、自定义约束或消息插值时，把应用的 `javax.validation.Validator` 传给 `Jsr380Processor`。

`cobble-schema` 和 `cobble-all` 均不传递验证 API 或实现。独立应用可使用以下依赖组合。

```groovy
implementation 'javax.validation:validation-api:2.0.1.Final'
runtimeOnly('org.hibernate.validator:hibernate-validator:6.2.5.Final') {
    exclude group: 'jakarta.validation', module: 'jakarta.validation-api'
}
runtimeOnly 'org.glassfish:javax.el:3.0.1-b12'
```

```java
import javax.validation.Validation;
import javax.validation.ValidatorFactory;
import javax.validation.constraints.Min;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.processor.validate.jsr380.Jsr380Processor;
import net.hasor.cobble.schema.provider.bean.BeanProvider;
import net.hasor.cobble.schema.provider.bean.BeanSemantics;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.traverse.VisitResult;
import net.hasor.cobble.schema.traverse.bean.BeanTraverser;

class User {
    @Min(value = 18, message = "年龄至少为 {value} 岁")
    public int age = 12;

    public static void main(String[] args) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Jsr380Processor jsr = new Jsr380Processor(factory.getValidator());
            Type type = BeanProvider.of(User.class, BeanSemantics.Options.defaults().withoutValidationAnnotations());
            VisitResult result = BeanTraverser.of(type).visit(new User(), new ValidateProcessor(), jsr);
            System.out.println(result.firstError());
        }
    }
}
```

输出为 `#/age [Min] 年龄至少为 18 岁`。这里关闭了注解映射，避免同一条注解在两处执行。`ValidateProcessor` 校验处理后的数据结构，`Jsr380Processor` 在遍历结束时对原始 Bean 调用一次标准验证器。传入分组可用 `new Jsr380Processor(validator, Update.class)`。空根对象会跳过 Bean 校验。

只需校验 Java 对象时，直接调用 `jsr.validate(bean)` 取得 `List<Violation>`。这个入口跳过标准化，适用于循环引用。JSON 文本需要先绑定成 Bean 才能校验 Bean 注解。根集合中的元素也不会自动级联，级联关系应声明在 Bean 的关联属性上。参见 [Jsr380ProcessorTest](src/test/java/net/hasor/cobble/schema/processor/validate/jsr380/Jsr380ProcessorTest.java)。

### 迁移已有调用

- 原来直接构造联合或交集类型的代码，改为读取规范定义，见[组合约束](#组合约束)。自定义约束需要让模型看见引用的类型时，实现 `TypeLinks`。
- 候选类型的模型路径现在包含所属约束。如 `contact.@constraint[0]<1>.id` 表示第一条约束的第二个候选中的 `id`。按序号读取引用使用 `PathKind.INDEX`。数据路径仍为 `/contact/id`。

- 进入节点时判断对象或数组请使用 `ctx.dataKind()`。需要完整结果的逻辑移至 `processed` 或 `finish`。
- 自定义遍历器用 `decode` 解码根输入，用 `read`、`kind`、`properties` 和 `items` 按层读取，原 `canonicalize` 已移除。

- 将原有的 `processor.validate.annotation` 注解迁移到 `javax.validation.constraints`。自定义的同名注解不会被当成标准约束。
- `ResultProcessor.finish` 的最后一个参数改为 `VisitContext`，将 `report.accept(finding)` 改为 `ctx.report(finding)`。自定义 `VisitContext` 实现需要提供 `rootInput()`。
- `PruneProcessor.prune()` 仍可使用。之前依靠它补默认值的调用，需要单独挂载 `new DefaultProcessor()`。原来的两个布尔开关由处理器组合取代。
- 裁剪和补值均使用无参构造方法，原先传入的分支匹配回调已移除。需要针对某个确定分支补值时，请传入该分支的类型作为遍历入口。
- 旧的单条和多条错误回调都迁移为 `Validator`。在 `validate(constraint, context)` 中用 `context.reject(...)` 或 `context.report(...)` 直接报告错误。
- 通过 `data()` 取得处理后的数据。`findings()` 最多展示 100 条消息，`truncated()` 表示有消息截断，`Finding.isError()` 由报告消息的处理器定义。`firstError()` 返回首条错误，即使它被截断也能获取。没有错误时该方法返回 `null`，`isValid()` 返回 `true`。校验错误类型为 `processor.validate.Violation`。
