---
slug: /guides/tool-finder
sidebar_position: 3
title: "类名索引"
description: "按 Java 类名查找 Cobble 工具和可运行示例，定位字符串、集合、文件、并发、配置、类加载、动态代理及数据校验的具体用法。"
keywords: ["Cobble", "Java 17", "快速入门", "查找索引", "StringUtils", "BytesIO", "DefaultSettings", "Proxy", "Schema", "JsonTraverser"]
---

知道类名时用浏览器页内查找。一个类对应多种操作时，按目标选择示例。

## A {#classes-a}

- `AbstractBytesIO` — [缓冲区类型](../lang/buffers/bytes-io.md#api-underlying-storage)、[标记读写位置](../lang/buffers/cursor.md#api-cursor-implementation)、[字节序与符号](../lang/buffers/byte-order.md#api-field-width-and-position)、[传递字节块](../lang/buffers/buffer-copy.md#api-block-transfer)
- `AbstractConverter` — [转换请求参数](../lang/conversion/type-conversion.md#api-target-and-failure-policy)
- `AbstractResourceLoader` — [按条件筛选类名](../loader/class-loading.md#class-names)、[加载匹配的类](../loader/class-loading.md#load-classes)
- `AbstractTraverser` — [遍历器用法](../schema/traversal/events.md#api-abstract-traverser)
- `AggregateTranslator` — [转义特殊字符](../lang/strings/text-escape.md#api-composing-translators)
- `Annotation` — [读取注解](../lang/reflection/annotations.md#api-reading-attribute-values)
- `Annotations` — [读取注解](../lang/reflection/annotations.md)
- `AnyType` — [类型体系](../schema/model/types.md#any)
- `Aop` — [@Aop 注解](../dynamic/method-interception.md#aop-annotation)
- `ArrayConverter` — [文本数组互转](../lang/conversion/convert-list.md#api-array-conversion-settings)
- `ArrayType` — [类型体系](../schema/model/types.md#array)
- `ArrayUtils` — [拼接字符串](../lang/strings/join.md)、[数组装箱](../lang/conversion/boxing.md)、[定位元素](../lang/arrays/arrays.md)、[判断空数组](../lang/arrays/array-empty.md)、[追加元素](../lang/arrays/array-add.md)、[移除元素](../lang/arrays/array-remove.md)、[截取子数组](../lang/arrays/array-slice.md)、[原地反转和复制](../lang/arrays/array-slice.md#reverse)、[键值对转为映射](../lang/arrays/array-slice.md#mapping)、[类型与长度](../lang/arrays/array-shape.md#api-length-and-runtime-type)、[数组空值处理](../lang/arrays/array-null.md#api-preserving-the-array-type)
- `AsyncBusListener` — [处理异步背压](../lang/event-bus/event-backpressure.md#api-backpressure-notifications)
- `AsyncSubscription` — [处理异步背压](../lang/event-bus/event-backpressure.md#api-resuming-delivery)
- `AttributeBag` — [属性袋](../schema/model/attributes.md#api-attribute-bag)
- `AttributeEvent` — [逐个读取元素](../lang/xml/xml-stream.md#api-elements-and-attributes)
- `AutoCloseInputStream` — [复制流](../lang/streams/streams.md#api-input-wrappers)
- `AutoCloseReader` — [复制流](../lang/streams/streams.md#api-input-wrappers)

## B {#classes-b}

- `Base64` — [二进制转文本](../lang/codecs/codecs.md)
- `Base64InputStream` — [流式编解码](../lang/codecs/base64-stream.md)
- `Base64OutputStream` — [流式编解码](../lang/codecs/base64-stream.md)
- `BasicFuture` — [等待异步结果](../lang/concurrency/concurrency.md)、[注册完成回调](../lang/concurrency/future-callbacks.md)
- `BasicType` — [类型体系](../schema/model/types.md#basic)
- `BeanMap` — [属性映射视图](../lang/objects/bean-map.md)
- `BeanMetadataResolver` — [反射建模](../schema/construction/bean.md#api-bean-metadata-resolver)
- `BeanProperty` — [反射建模](../schema/construction/bean.md#api-bean-property)
- `BeanProvider` — [反射建模](../schema/construction/bean.md#api-bean-provider)
- `BeanSemantics` — [反射建模](../schema/construction/bean.md)
- `BeanSemantics.Options` — [反射建模](../schema/construction/bean.md#api-bean-semantics-options)
- `BeanTraverser` — [遍历对象属性](../schema/traversal/bean-input.md#api-bean-traverser)
- `BeanUtils` — [读写属性](../lang/objects/beans.md)、[复制单个属性](../lang/objects/copy-one.md)、[批量复制属性](../lang/objects/copy-all.md)、[添加动态属性](../dynamic/extensions/dynamic-properties.md)、[属性元数据](../lang/objects/bean-model.md#api-methods-and-defaults)、[直接访问字段](../lang/objects/bean-field.md#api-finding-fields)、[属性访问器](../lang/objects/property-access.md#api-field-and-property-handles)
- `BitUtils` — [位掩码判断](../lang/codecs/bits.md)
- `BlackHoleAppendable` — [复制流](../lang/streams/streams.md#api-discarding-output)
- `BlackHoleDataOutput` — [复制流](../lang/streams/streams.md#api-discarding-output)
- `BlackHoleObjectOutput` — [复制流](../lang/streams/streams.md#api-discarding-output)
- `BlackHoleOutputStream` — [丢弃输出](../lang/streams/streams.md#discard)
- `BlackHoleWriter` — [复制流](../lang/streams/streams.md#api-discarding-output)
- `BooleanUtils` — [转换布尔值](../lang/conversion/bool.md)、[布尔值输出](../lang/conversion/bool-output.md#api-formatting-and-logic)
- `BufferedIterator` — [缓冲遍历](../lang/collections/iteration.md)
- `BusContext` — [发布事件](../lang/event-bus/event-bus.md#api-names-and-listeners)、[主题派发模式](../lang/event-bus/event-topics.md#api-topic-context)
- `BusListener` — [发布事件](../lang/event-bus/event-bus.md#api-names-and-listeners)
- `ByteArrayOutputStream` — [复用内存流](../lang/streams/memory-stream.md#api-in-memory-results)
- `ByteBufInputStream` — [缓冲区流适配](../lang/buffers/buffer-stream.md#api-input-stream-view)
- `ByteBufOutputStream` — [缓冲区流适配](../lang/buffers/buffer-stream.md#api-output-stream-view)
- `ByteCodeTools` — [类型描述符](../lang/reflection/bytecode.md#api-descriptor-conversion)
- `BytesIO` — [缓冲区类型](../lang/buffers/bytes-io.md)、[包装字节数组](../lang/buffers/wrap.md)、[标记读写位置](../lang/buffers/cursor.md)、[读取完整行](../lang/buffers/buffer-line.md)、[按位置读取整数](../lang/buffers/cursor.md#binary)、[字节序与符号](../lang/buffers/byte-order.md#api-field-width-and-position)、[传递字节块](../lang/buffers/buffer-copy.md#api-block-transfer)、[按分隔符读取](../lang/buffers/buffer-delim.md#api-search-and-consumption)
- `ByteUtils` — [数值转字节](../lang/codecs/byte-array.md)

## C {#classes-c}

- `Callable` — [传递函数异常](../lang/runtime/functions.md#api-checked-exceptions-and-release)
- `CancelFutureCallback` — [注册完成回调](../lang/concurrency/future-callbacks.md#api-callback-roles)
- `Cancellable` — [等待异步结果](../lang/concurrency/concurrency.md#api-waiting-and-inspecting)
- `CharSequenceTranslator` — [转义特殊字符](../lang/strings/text-escape.md#api-composing-translators)
- `Charsets` — [字符转字节](../lang/streams/stream-adapters.md#api-character-encoding)
- `CharUtils` — [判断字符类型](../lang/strings/chars.md)
- `ChildMapping` — [组合约束校验](../schema/validation/branches.md#api-child-mapping)
- `ClassMatchers` — [按条件筛选类名](../loader/class-loading.md#class-names)、[加载匹配的类](../loader/class-loading.md#load-classes)
- `ClassPathResourceLoader` — [定位类路径资源](../loader/resource-loaders/classpath.md#locate)、[读取资源内容](../loader/resource-loaders/classpath.md#read)、[隔离同名类](../loader/class-isolation.md#class-identity)
- `ClassUtils` — [查询继承关系](../lang/reflection/class-inspection.md)、[拆分类名](../lang/reflection/class-inspection.md#names)、[类型兼容性](../lang/reflection/type-match.md#api-boxing-and-compatibility)
- `ClosedInputStream` — [读取与跳过](../lang/streams/stream-boundary.md#api-exact-lengths)
- `ClosedReader` — [复制流](../lang/streams/streams.md#api-input-wrappers)、[读取与跳过](../lang/streams/stream-boundary.md#api-exact-lengths)
- `CobbleClassLoader` — [隔离同名类](../loader/class-isolation.md#class-identity)
- `CobbleClassScanner` — [加载匹配的类](../loader/class-loading.md#load-classes)
- `CobbleResourceScanner` — [按条件筛选类名](../loader/class-loading.md#class-names)
- `CodePointTranslator` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `CollectionUtils` — [拆分与分批](../lang/collections/strings-collections.md)、[列表分批](../lang/collections/collections.md)、[按键分组](../lang/collections/group.md)、[构建树形结构](../lang/collections/tree.md)、[合并迭代器](../lang/collections/merge-iterator.md)、[转换遍历结果](../lang/collections/convert-iterator.md)、[创建集合](../lang/collections/collection-create.md#api-accepted-inputs)、[枚举接口适配](../lang/collections/enumerations.md#api-enumeration-adapters)
- `ConcurrentReferenceHashMap` — [引用映射](../lang/collections/ref-map.md)
- `Constrained` — [约束声明](../schema/model/constraints.md#api-constrained)
- `Constraint` — [约束声明](../schema/model/constraints.md#api-constraint)
- `ConstructorUtils` — [调用构造器](../lang/reflection/members.md)
- `ConsumeStatus` — [处理异步背压](../lang/event-bus/event-backpressure.md)
- `ContextClassLoaderLocal` — [实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `ConversionException` — [转换请求参数](../lang/conversion/type-conversion.md#api-target-and-failure-policy)
- `Converter` — [注册转换器](../lang/conversion/custom-converter.md#api-registration-scope)
- `ConverterBean` — [转换请求参数](../lang/conversion/type-conversion.md#api-target-and-failure-policy)、[注册转换器](../lang/conversion/custom-converter.md#api-registration-scope)
- `ConverterFacade` — [转换请求参数](../lang/conversion/type-conversion.md#api-target-and-failure-policy)
- `ConverterUtils` — [转换请求参数](../lang/conversion/type-conversion.md)、[注册转换器](../lang/conversion/custom-converter.md)
- `CursorArrayList` — [缓冲遍历](../lang/collections/iteration.md)

## D {#classes-d}

- `DataKind` — [遍历器用法](../schema/traversal/events.md)
- `DataMappingException` — [映射错误](/docs/guides/schema-mapping-errors/#api-data-mapping-exception)
- `DataTarget` — [自定义输出](/docs/guides/schema-output/#api-data-target)
- `DataTree` — [自定义输出](/docs/guides/schema-output/#api-data-tree)
- `DataWriter` — [自定义输出](/docs/guides/schema-output/#api-data-writer)
- `DateTimeConverter` — [格式与默认值](../lang/conversion/convert-format.md#api-locales-and-patterns)
- `DateTimeFormat` — [解析日期](../lang/date-time/date-format.md)
- `DateTimeUtils` — [提取时区](../lang/date-time/date-zone.md)、[日历偏移](../lang/date-time/date-time.md)、[时分秒偏移](../lang/date-time/time-offset.md)、[拆分时间字段](../lang/date-time/time-parts.md#api-timestamp-components)、[时间类型转换](../lang/date-time/time-convert.md#api-local-and-offset-values)
- `Declaration` — [遍历器用法](../schema/traversal/events.md#api-declaration)
- `Defaulted` — [填充默认值](../schema/processing/defaults.md#api-defaulted)
- `DefaultProcessor` — [填充默认值](../schema/processing/defaults.md#api-default-processor)
- `DefaultSettings` — [读取配置文件](../settings/quickstart.md)、[加载配置源](../settings/settings-sources.md)、[配置取值](../settings/setting-values.md)、[YAML](../settings/formats/yaml.md)、[Properties](../settings/formats/properties.md)、[XML](../settings/formats/xml-settings.md)、[多值配置](../settings/structure/setting-multiple.md)、[遍历配置节点](../settings/structure/setting-nodes.md)、[配置命名空间](../settings/structure/setting-namespace.md)、[环境变量](../settings/environment/setting-env.md)、[合并配置](../settings/environment/configuration.md)、[修改内存配置](../settings/updates/setting-updates.md)、[刷新与重载](../settings/updates/setting-refresh.md)、[文本加载](../settings/settings-sources.md#text-loading)、[输入流加载](../settings/settings-sources.md#stream-loading)
- `DeferredFileOutputStream` — [超限写入文件](../lang/streams/deferred-stream.md)
- `DynamicConfig` — [代理工厂](../dynamic/proxy-factory.md)、[添加接口](../dynamic/extensions/dynamic-interfaces.md)、[添加动态属性](../dynamic/extensions/dynamic-properties.md)、[诊断代理生成失败](../dynamic/proxy-diagnostics.md#generation-failure)

## E {#classes-e}

- `EConsumer` — [传递函数异常](../lang/runtime/functions.md#api-checked-exceptions-and-release)
- `EFunction` — [传递函数异常](../lang/runtime/functions.md)
- `EndDocumentEvent` — [逐个读取元素](../lang/xml/xml-stream.md#api-document-and-text-events)
- `EndElementEvent` — [注册元素回调](../lang/xml/xml-hooks.md)、[逐个读取元素](../lang/xml/xml-stream.md#api-elements-and-attributes)
- `EntityArrays` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `EnumElement` — [类型体系](../schema/model/types.md#enum)
- `EnumType` — [类型体系](../schema/model/types.md#enum)
- `ESupplier` — [传递函数异常](../lang/runtime/functions.md#api-checked-exceptions-and-release)
- `EventBus` — [发布事件](../lang/event-bus/event-bus.md)、[主题派发模式](../lang/event-bus/event-topics.md)、[取消事件订阅](../lang/event-bus/subscribe.md)、[处理异步背压](../lang/event-bus/event-backpressure.md)
- `ExceptionUtils` — [提取异常原因](../lang/runtime/exceptions.md)、[异常链定位](../lang/runtime/error-chain.md#api-searching-the-cause-chain)
- `ExportResourceLoader` — [控制资源可见性](../loader/resource-loaders/visibility.md#resource-visibility)

## F {#classes-f}

- `FieldUtils` — [读写字段](../lang/reflection/fields.md)
- `FilenameUtils` — [解析文件名](../lang/files/filename.md)、[规范化路径](../lang/files/filename.md#normalize)
- `FileUtils` — [遍历目录](../lang/files/files.md)、[读写文本文件](../lang/files/file-text.md)、[目录加载器](../loader/resource-loaders/external.md)、[资源扫描](../loader/scan-match.md#match-rule)、[组合多个加载器](../loader/resource-loaders/resource-composition.md#lookup-order)、[限定资源前缀](../loader/resource-loaders/prefix.md#prefix)、[控制资源可见性](../loader/resource-loaders/visibility.md#resource-visibility)、[清理临时目录](../lang/files/clean-dir.md#api-deletion-scope)、[按行追加文件](../lang/files/file-lines.md#api-line-operations)
- `Finding` — [遍历器用法](../schema/traversal/events.md#api-finding)
- `FindResult` — [查找定义](../schema/model/lookup.md#api-find-result)
- `Function` — [定义与成员](../schema/model/model.md#function)
- `FunctionType` — [类型体系](../schema/model/types.md#function)
- `Future` — [等待异步结果](../lang/concurrency/concurrency.md)、[注册完成回调](../lang/concurrency/future-callbacks.md#api-completion-notifications)
- `FutureCallback` — [注册完成回调](../lang/concurrency/future-callbacks.md#api-callback-roles)
- `FutureListener` — [注册完成回调](../lang/concurrency/future-callbacks.md#api-callback-roles)
- `Futures` — [预设异步结果](../lang/concurrency/future-state.md#api-ready-made-outcomes)

## G {#classes-g}

- `GenericTokenParser` — [替换占位符](../lang/strings/tokens.md)

## H {#classes-h}

- `HashedWheelTimer` — [调度延时任务](../lang/concurrency/timer.md)
- `HexUtils` — [十六进制转换](../lang/codecs/hex.md)、[读取资源内容](../loader/resource-loaders/classpath.md#read)

## I {#classes-i}

- `I18nResource` — [注解加载资源](../lang/i18n/i18n-resource.md)
- `I18nResourceSet` — [注解加载资源](../lang/i18n/i18n-resource.md#api-resource-annotations)
- `I18nUtils` — [多语言入门](../lang/i18n/i18n.md)、[资源文件](../lang/i18n/i18n-files.md)、[注解加载资源](../lang/i18n/i18n-resource.md)、[切换消息语言](../lang/i18n/i18n-locale.md)、[消息格式化](../lang/i18n/i18n-arguments.md)、[替换消息变量](../lang/i18n/i18n-variables.md)、[自定义消息源](../lang/i18n/i18n-source.md)、[检查翻译缺失](../lang/i18n/i18n-check.md)
- `I18nUtils.I18nMessageSource` — [自定义消息源](../lang/i18n/i18n-source.md)
- `ImportResourceLoader` — [控制资源可见性](../loader/resource-loaders/visibility.md#resource-visibility)
- `InstanceProvider` — [实例作用域](../lang/objects/providers.md#api-factories-and-wrappers)
- `IntHashMap` — [整数键映射](../lang/collections/int-map.md)
- `IOUtils` — [复制流](../lang/streams/streams.md)、[逐行读取](../lang/streams/line-iterator.md)、[忽略换行差异](../lang/streams/streams.md#comparison)、[丢弃输出](../lang/streams/streams.md#discard)、[读取与跳过](../lang/streams/stream-boundary.md#api-exact-lengths)、[文本与流互转](../lang/streams/stream-convert.md#api-conversion-direction)

## J {#classes-j}

- `JarResourceLoader` — [归档包加载器](../loader/resource-loaders/resource-loading.md#scan-jar)、[按条件筛选类名](../loader/class-loading.md#class-names)、[加载匹配的类](../loader/class-loading.md#load-classes)
- `JavaTarget` — [对象映射](/docs/guides/schema-bean-output/#api-java-target)、[集合与数组](/docs/guides/schema-collection-output/#api-java-collections)
- `JavaUnicodeEscaper` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `Jdk14LoggingImpl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `JsonPointers` — [字段约束建模](../schema/construction/jsonschema.md#api-json-pointers)
- `JsonSchemaAttribute` — [字段约束建模](../schema/construction/jsonschema.md#metadata)
- `JsonSchemaProvider` — [字段约束建模](../schema/construction/jsonschema.md#api-json-schema-provider)
- `JsonTarget` — [文本序列化](/docs/guides/schema-text-output/#api-json-target)
- `JsonTraverser` — [遍历数组字段](../schema/traversal/json.md#api-json-traverser)
- `JsonValidation` — [组合约束校验](../schema/validation/branches.md#api-json-validation)
- `Jsr380Processor` — [对象注解校验](../schema/validation/jsr380.md#api-jsr380processor)
- `JsseUtils` — [加载证书](../lang/network/tls.md)、[校验主机名](../lang/network/hostname.md)

## L {#classes-l}

- `LineIterator` — [逐行读取](../lang/streams/line-iterator.md#api-streaming-or-collecting-lines)
- `LinkedCaseInsensitiveMap` — [忽略键大小写](../lang/collections/maps.md)
- `LoaderSingleProvider` — [实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `Logger` — [选择日志实现](../lang/runtime/logs.md#api-selecting-a-logger)
- `Logger4J2AbstractLoggerImpl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `Logger4J2Impl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `Logger4J2LoggerImpl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `LoggerFactory` — [选择日志实现](../lang/runtime/logs.md)
- `LookupTranslator` — [转义特殊字符](../lang/strings/text-escape.md#api-composing-translators)

## M {#classes-m}

- `MapType` — [类型体系](../schema/model/types.md#map)
- `Matchers` — [匹配目标方法](../dynamic/method-interception.md#match-methods)
- `MatchType` — [归档包加载器](../loader/resource-loaders/resource-loading.md#scan-jar)、[资源扫描](../loader/scan-match.md#match-rule)
- `MatchUtils` — [通配符匹配](../lang/strings/match.md)
- `MD5` — [兼容旧格式的摘要文本](../lang/codecs/hex.md#digest)
- `Member` — [定义与成员](../schema/model/model.md#api-member)
- `MethodInterceptor` — [执行拦截器链](../dynamic/method-interception.md#interceptor-chain)、[@Aop 注解](../dynamic/method-interception.md#aop-annotation)
- `MethodInvocation` — [@Aop 注解](../dynamic/method-interception.md#aop-annotation)
- `MethodUtils` — [调用重载方法](../lang/reflection/methods.md)
- `ModelLinks` — [查找定义](../schema/model/lookup.md#api-model-links)
- `MultiResourceLoader` — [组合多个加载器](../loader/resource-loaders/resource-composition.md#lookup-order)

## N {#classes-n}

- `NameSpace` — [命名空间解析](../lang/xml/xml-namespace.md#api-namespace-dispatch)
- `NetworkUtils` — [国际化域名](../lang/network/io-network.md)、[地址格式转换](../lang/network/ip-addresses.md)、[计算子网掩码](../lang/network/mask.md)、[选择绑定地址](../lang/network/bind.md)、[检查端口占用](../lang/network/port.md)
- `NoLoggingImpl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `NotifyDynamicProperty` — [监听属性变更](../dynamic/extensions/property-change.md)
- `NumberConverter` — [格式与默认值](../lang/conversion/convert-format.md#api-locales-and-patterns)
- `NumberUtils` — [判断数字文本](../lang/numbers/numcheck.md)、[解析数值](../lang/numbers/numparse.md)、[混合类型运算](../lang/numbers/math.md)、[数值舍入](../lang/numbers/round.md)、[比较数值和取最值](../lang/numbers/math.md#compare)、[整数位运算](../lang/numbers/number-bits.md)、[识别数值类型](../lang/numbers/numeric-types.md#api-classes-and-values)、[高精度数值](../lang/numbers/exact-numbers.md#api-large-and-unsigned-values)、[除法与取余](../lang/numbers/quotient.md#api-quotient-and-remainder)
- `NumericEntityEscaper` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `NumericEntityUnescaper` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)

## O {#classes-o}

- `ObjectUtils` — [安全类型转换](../lang/conversion/convert-fallback.md)、[处理空对象](../lang/objects/values.md)、[参数校验](../lang/objects/values.md#checks)、[比较与哈希](../lang/objects/object-hash.md#api-equality-and-ordering)
- `OctalUnescaper` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `OpenApiAttribute` — [接口组件建模](../schema/construction/openapi.md#metadata)
- `OpenApiProvider` — [接口组件建模](../schema/construction/openapi.md#api-open-api-provider)

## P {#classes-p}

- `Parameter` — [类型体系](../schema/model/types.md#function)
- `ParameterMode` — [类型体系](../schema/model/types.md#function)
- `PathKind` — [代码建模](../schema/construction/build.md#paths)
- `PathResourceLoader` — [目录加载器](../loader/resource-loaders/external.md)、[资源扫描](../loader/scan-match.md#match-rule)、[限定资源前缀](../loader/resource-loaders/prefix.md#prefix)、[组合多个加载器](../loader/resource-loaders/resource-composition.md#lookup-order)、[按条件筛选类名](../loader/class-loading.md#class-names)、[加载匹配的类](../loader/class-loading.md#load-classes)、[控制资源可见性](../loader/resource-loaders/visibility.md#resource-visibility)
- `PathSegment` — [代码建模](../schema/construction/build.md#api-path-segment)
- `PrefixResourceLoader` — [限定资源前缀](../loader/resource-loaders/prefix.md#prefix)
- `Processor` — [遍历器用法](../schema/traversal/events.md#api-processor)
- `Property` — [属性访问器](../lang/objects/property-access.md#api-invoking-property-handles)、[定义与成员](../schema/model/model.md#api-property)
- `PrototypeScope` — [实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `Provider` — [实例作用域](../lang/objects/providers.md)
- `Proxy` — [生成代理类](../dynamic/proxy-class.md)、[对象代理](../dynamic/dynamic-proxy.md)、[代理工厂](../dynamic/proxy-factory.md)、[方法拦截](../dynamic/method-interception.md)、[添加接口](../dynamic/extensions/dynamic-interfaces.md)、[添加动态属性](../dynamic/extensions/dynamic-properties.md)、[代理诊断](../dynamic/proxy-diagnostics.md)
- `ProxyFactory` — [代理工厂](../dynamic/proxy-factory.md)
- `ProxyInputStream` — [复制流](../lang/streams/streams.md#api-input-wrappers)、[读取与跳过](../lang/streams/stream-boundary.md#api-exact-lengths)
- `ProxyReader` — [复制流](../lang/streams/streams.md#api-input-wrappers)、[读取与跳过](../lang/streams/stream-boundary.md#api-exact-lengths)
- `Pruned` — [裁剪字段](../schema/processing/prune.md#api-pruned)
- `PruneProcessor` — [裁剪字段](../schema/processing/prune.md#api-prune-processor)

## Q {#classes-q}

- `QoSBucket` — [限制请求速率](../lang/concurrency/rate-limiting.md)

## R {#classes-r}

- `RandomFile` — [分段读取文件](../lang/files/large-files.md)
- `RandomRatio` — [加权抽取](../lang/numbers/ratio.md)
- `RandomUtils` — [生成随机数](../lang/numbers/random.md)
- `Range` — [判断区间交集](../lang/numbers/range-tuple.md)
- `ReaderInputStream` — [字符转字节](../lang/streams/stream-adapters.md)
- `ReadWriteType` — [添加动态属性](../dynamic/extensions/dynamic-properties.md)
- `RecycleObjectPool` — [对象池](../lang/objects/object-pool.md)
- `ReferenceType` — [类型体系](../schema/model/types.md#reference)、[字段约束建模](../schema/construction/jsonschema.md#api-reference-type)
- `Release` — [传递函数异常](../lang/runtime/functions.md#api-checked-exceptions-and-release)
- `ResolvableType` — [解析泛型参数](../lang/reflection/generics.md)
- `ResourcesUtils` — [定位类路径资源](../loader/resource-loaders/classpath.md#locate)、[类路径中的资源名](../lang/files/filename.md#resource)
- `ResultProcessor` — [自定义转换](../schema/processing/transform.md#api-result-processor)
- `ReversedLinesFileReader` — [倒序读取日志](../lang/files/reverse-lines.md)

## S {#classes-s}

- `ScanEvent` — [归档包加载器](../loader/resource-loaders/resource-loading.md#scan-jar)、[资源扫描](../loader/scan-match.md#match-rule)
- `Schema` — [定义与成员](../schema/model/model.md#api-schema)
- `SchemaAttribute` — [接口组件建模](../schema/construction/openapi.md#api-schema-attribute)
- `SchemaDraft` — [字段约束建模](../schema/construction/jsonschema.md#api-schema-draft)
- `SchemaPath` — [代码建模](../schema/construction/build.md#api-schema-path)
- `SchemaProvider` — [字段约束建模](../schema/construction/jsonschema.md#api-schema-provider)
- `Scope` — [实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `Searchable` — [查找定义](../schema/model/lookup.md#api-searchable)
- `SettingNode` — [Properties](../settings/formats/properties.md)、[遍历配置节点](../settings/structure/setting-nodes.md)
- `Settings` — [配置取值](../settings/setting-values.md)、[多值配置](../settings/structure/setting-multiple.md)、[配置命名空间](../settings/structure/setting-namespace.md)、[环境变量](../settings/environment/setting-env.md)、[修改内存配置](../settings/updates/setting-updates.md)、[刷新与重载](../settings/updates/setting-refresh.md)
- `SimpleLRU` — [缓存淘汰](../lang/objects/cache.md)
- `SingleProvider` — [实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `SingletonScope` — [实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `Slf4jImpl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `SpaceHashMap` — [命名空间隔离](../lang/collections/space-map.md)
- `StartDocumentEvent` — [逐个读取元素](../lang/xml/xml-stream.md#api-document-and-text-events)
- `StartElementEvent` — [注册元素回调](../lang/xml/xml-hooks.md)、[逐个读取元素](../lang/xml/xml-stream.md#api-elements-and-attributes)
- `StdOutImpl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `StreamType` — [YAML](../settings/formats/yaml.md)、[Properties](../settings/formats/properties.md)、[XML](../settings/formats/xml-settings.md)、[遍历配置节点](../settings/structure/setting-nodes.md)、[合并配置](../settings/environment/configuration.md)、[文本加载](../settings/settings-sources.md#text-loading)、[输入流加载](../settings/settings-sources.md#stream-loading)
- `StringBuilderWriter` — [字节转字符](../lang/streams/writer-stream.md#api-output-targets)
- `StringEscapeUtils` — [转义特殊字符](../lang/strings/text-escape.md)、[字段引号转义](../lang/strings/csv-escape.md#api-individual-csv-fields)
- `StringEscapeUtils.Builder` — [转义特殊字符](../lang/strings/text-escape.md#api-target-syntax)
- `StringUtils` — [拆分与分批](../lang/collections/strings-collections.md)、[判断空白](../lang/strings/strings.md)、[清理空白](../lang/strings/trim.md)、[转换命名风格](../lang/strings/case.md)、[按分隔符拆分](../lang/strings/split.md)、[按标记截取](../lang/strings/substring.md)、[拼接字符串](../lang/strings/join.md)、[批量替换文本](../lang/strings/replace.md)、[比较文本差异](../lang/strings/text-compare.md)、[定位重复分隔符](../lang/strings/substring.md#search)、[补齐与缩写](../lang/strings/text-layout.md)、[空值回退](../lang/strings/defaults.md#api-fallback-conditions)、[校验字符组成](../lang/strings/text-check.md#api-allowing-and-excluding)、[前缀和后缀](../lang/strings/prefixes.md#api-boundary-matches)、[查找字符位置](../lang/strings/text-find.md#api-direction-and-occurrence)、[去除行尾](../lang/strings/line-end.md#api-removing-a-suffix)、[转换大小写](../lang/strings/letter-case.md#api-scope-of-case-conversion)、[反转与重复](../lang/strings/text-reverse.md#api-reversal-unit)、[多字符分隔符](../lang/strings/split-rules.md#api-whole-separators)、[字符分类切词](../lang/strings/split-words.md#api-character-boundaries)、[按位置截取](../lang/strings/text-window.md#api-indices-and-lengths)、[删除与覆盖](../lang/strings/text-remove.md#api-removal-boundaries)、[转义特殊字符](../lang/strings/text-escape.md#api-composing-translators)
- `Structure` — [定义与成员](../schema/model/model.md#api-structure)
- `StructureType` — [类型体系](../schema/model/types.md#structure)、[定义与成员](../schema/model/model.md#api-structure-type)
- `Subscription` — [取消事件订阅](../lang/event-bus/subscribe.md#api-subscription-lifetime)
- `SystemUtils` — [读取系统属性](../lang/runtime/system.md)、[注册退出钩子](../lang/runtime/shutdown.md)

## T {#classes-t}

- `TextEvent` — [逐个读取元素](../lang/xml/xml-stream.md#api-document-and-text-events)
- `ThreadLocalCoders` — [转义特殊字符](../lang/strings/text-escape.md#api-composing-translators)
- `ThreadSingleProvider` — [实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `ThreadUtils` — [创建线程工厂](../lang/concurrency/thread-factory.md)、[固定线程池](../lang/concurrency/thread-pool.md)
- `ThresholdingOutputStream` — [超限写入文件](../lang/streams/deferred-stream.md#api-threshold-and-storage)
- `Timeout` — [调度延时任务](../lang/concurrency/timer.md#api-task-handles)
- `Timer` — [调度延时任务](../lang/concurrency/timer.md#api-task-handles)
- `TimerTask` — [调度延时任务](../lang/concurrency/timer.md#api-task-handles)
- `TokenHandler` — [替换占位符](../lang/strings/tokens.md#api-parser-callback)
- `Topic` — [主题派发模式](../lang/event-bus/event-topics.md#api-topic-modes)、[取消事件订阅](../lang/event-bus/subscribe.md#api-subscription-lifetime)、[处理异步背压](../lang/event-bus/event-backpressure.md#api-backpressure-notifications)
- `Transformer` — [自定义转换](../schema/processing/transform.md#api-transformer)
- `Transformer.Edits` — [自定义转换](../schema/processing/transform.md#api-transformer-edits)
- `TraversalMode` — [遍历器用法](../schema/traversal/events.md)
- `Traverser` — [遍历器用法](../schema/traversal/events.md#api-traverser)
- `TreeTraverser` — [遍历键值对](../schema/traversal/inputs.md#api-tree-traverser)
- `Tuple` — [元组](../lang/objects/tuple.md)
- `Type` — [类型体系](../schema/model/types.md)
- `TypeLinks` — [约束声明](../schema/model/constraints.md#api-type-links)
- `TypeReference` — [解析泛型参数](../lang/reflection/generics.md#api-type-sources)
- `TypeResolver` — [字段约束建模](../schema/construction/jsonschema.md#api-type-resolver)

## U {#classes-u}

- `UnicodeEscaper` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `UnicodeUnescaper` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `UnicodeUnpairedSurrogateRemover` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)

## V {#classes-v}

- `ValidateProcessor` — [内置校验规则](../schema/validation/quickstart.md#api-validate-processor)
- `ValidationContext` — [扩展校验规则](../schema/validation/rules.md#api-validation-context)
- `ValidationResult` — [组合约束校验](../schema/validation/branches.md#api-validation-result)
- `Validator` — [扩展校验规则](../schema/validation/rules.md#api-validator)
- `Violation` — [内置校验规则](../schema/validation/quickstart.md#api-violation)
- `VisitContext` — [遍历器用法](../schema/traversal/events.md#api-visit-context)
- `VisitResult` — [组合处理器](../schema/processing/clean.md#api-visit-result)

## W {#classes-w}

- `WalkFilter` — [遍历目录](../lang/files/files.md#api-traversal-direction)
- `WeakArrayList` — [弱引用列表](../lang/collections/weak-list.md#api-references-and-capacity)
- `WeakHashSet` — [弱引用集合](../lang/collections/weak-set.md)
- `WriterOutputStream` — [字节转字符](../lang/streams/writer-stream.md)

## X {#classes-x}

- `XmlAccept` — [逐个读取元素](../lang/xml/xml-stream.md)
- `XmlAttributeHook` — [注册元素回调](../lang/xml/xml-hooks.md#api-hook-selection)
- `XmlDocumentHook` — [注册元素回调](../lang/xml/xml-hooks.md#api-hook-selection)
- `XmlElementHook` — [注册元素回调](../lang/xml/xml-hooks.md)
- `XmlNamespaceParser` — [命名空间解析](../lang/xml/xml-namespace.md#api-namespace-dispatch)
- `XmlParserKit` — [注册元素回调](../lang/xml/xml-hooks.md)、[命名空间解析](../lang/xml/xml-namespace.md)
- `XmlParserKitManager` — [注册元素回调](../lang/xml/xml-hooks.md)、[命名空间解析](../lang/xml/xml-namespace.md)
- `XmlReader` — [逐个读取元素](../lang/xml/xml-stream.md)、[写出文档](../lang/xml/xml-write.md)、[注册元素回调](../lang/xml/xml-hooks.md)、[命名空间解析](../lang/xml/xml-namespace.md)
- `XmlStackDecorator` — [注册元素回调](../lang/xml/xml-hooks.md)
- `XmlStreamEvent` — [逐个读取元素](../lang/xml/xml-stream.md)
- `XmlTextHook` — [命名空间解析](../lang/xml/xml-namespace.md)、[注册元素回调](../lang/xml/xml-hooks.md#api-hook-selection)
- `XmlTarget` — [文本序列化](/docs/guides/schema-text-output/#api-xml-target)
- `XmlTraverser` — [遍历文档元素](../schema/traversal/xml.md#api-xml-traverser)
- `XmlWriter` — [写出文档](../lang/xml/xml-write.md)
- `XsdAttribute` — [元素建模](../schema/construction/xsd.md#metadata)
- `XsdProvider` — [元素建模](../schema/construction/xsd.md#api-xsd-provider)

## Y {#classes-y}

- `YmlTarget` — [文本序列化](/docs/guides/schema-text-output/#api-yml-target)
- `YmlTraverser` — [映射与序列](../schema/traversal/yaml.md#api-yml-traverser)

## 延伸阅读 {#related}

- [工具库概览](overview.md)
- [引入依赖](modules.md)
- [拆分与分批](../lang/collections/strings-collections.md)
