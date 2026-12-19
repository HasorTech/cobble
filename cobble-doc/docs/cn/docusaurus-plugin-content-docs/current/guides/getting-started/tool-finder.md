---
slug: /guides/tool-finder
sidebar_position: 3
title: "查找索引 · Java 工具库"
sidebar_label: "查找索引"
description: "按 Java 类名查找 Cobble 工具和可运行示例，定位字符串、集合、文件、并发、配置、类加载及动态代理的具体用法。"
keywords: ["Cobble", "Java 17", "快速入门", "查找索引", "StringUtils", "BytesIO", "DefaultSettings", "Proxy"]
---

知道类名时用浏览器页内查找。一个类对应多种操作时，按目标选择示例。

## A {#classes-a}

- `AbstractBytesIO` — [选择缓冲区类型](../lang/buffers/bytes-io.md#api-underlying-storage)、[标记读写位置](../lang/buffers/cursor.md#api-cursor-implementation)、[字节序和无符号读取](../lang/buffers/byte-order.md#api-field-width-and-position)、[传递字节块](../lang/buffers/buffer-copy.md#api-block-transfer)
- `AbstractConverter` — [转换请求参数](../lang/conversion/type-conversion.md#api-target-and-failure-policy)
- `AbstractResourceLoader` — [按条件筛选类名](../loader/class-loading.md#class-names)、[加载匹配的类](../loader/class-loading.md#load-classes)
- `AggregateTranslator` — [转义特殊字符](../lang/strings/text-escape.md#api-composing-translators)
- `Annotation` — [读取注解](../lang/reflection/annotations.md#api-reading-attribute-values)
- `Annotations` — [读取注解](../lang/reflection/annotations.md)
- `Aop` — [@Aop 注解](../dynamic/method-interception.md#aop-annotation)
- `ArrayConverter` — [转换分隔列表](../lang/conversion/convert-list.md#api-array-conversion-settings)
- `ArrayUtils` — [拼接字符串](../lang/strings/join.md)、[数组装箱](../lang/conversion/boxing.md)、[定位元素](../lang/arrays/arrays.md)、[判断空数组](../lang/arrays/array-empty.md)、[追加元素](../lang/arrays/array-add.md)、[移除元素](../lang/arrays/array-remove.md)、[截取子数组](../lang/arrays/array-slice.md)、[原地反转和复制](../lang/arrays/array-slice.md#reverse)、[键值对转为映射](../lang/arrays/array-slice.md#mapping)、[数组类型和长度](../lang/arrays/array-shape.md#api-length-and-runtime-type)、[空数组归一化](../lang/arrays/array-null.md#api-preserving-the-array-type)
- `AsyncBusListener` — [处理异步背压](../lang/event-bus/event-backpressure.md#api-backpressure-notifications)
- `AsyncSubscription` — [处理异步背压](../lang/event-bus/event-backpressure.md#api-resuming-delivery)
- `AttributeEvent` — [逐个读取元素](../lang/xml/xml-stream.md#api-elements-and-attributes)
- `AutoCloseInputStream` — [复制流](../lang/streams/streams.md#api-input-wrappers)
- `AutoCloseReader` — [复制流](../lang/streams/streams.md#api-input-wrappers)

## B {#classes-b}

- `Base64` — [Base64 编解码](../lang/codecs/codecs.md)
- `Base64InputStream` — [流式 Base64](../lang/codecs/base64-stream.md)
- `Base64OutputStream` — [流式 Base64](../lang/codecs/base64-stream.md)
- `BasicFuture` — [等待异步结果](../lang/concurrency/concurrency.md)、[注册完成回调](../lang/concurrency/future-callbacks.md)
- `BeanMap` — [映射为 Map](../lang/objects/bean-map.md)
- `BeanUtils` — [读写属性](../lang/objects/beans.md)、[复制单个属性](../lang/objects/copy-one.md)、[批量复制属性](../lang/objects/copy-all.md)、[添加动态属性](../dynamic/extensions/dynamic-properties.md)、[检查属性元数据](../lang/objects/bean-model.md#api-methods-and-defaults)、[直接访问字段](../lang/objects/bean-field.md#api-finding-fields)、[复用属性访问器](../lang/objects/property-access.md#api-field-and-property-handles)
- `BitUtils` — [位操作](../lang/codecs/bits.md)
- `BlackHoleAppendable` — [复制流](../lang/streams/streams.md#api-discarding-output)
- `BlackHoleDataOutput` — [复制流](../lang/streams/streams.md#api-discarding-output)
- `BlackHoleObjectOutput` — [复制流](../lang/streams/streams.md#api-discarding-output)
- `BlackHoleOutputStream` — [丢弃输出](../lang/streams/streams.md#discard)
- `BlackHoleWriter` — [复制流](../lang/streams/streams.md#api-discarding-output)
- `BooleanUtils` — [转换布尔值](../lang/conversion/bool.md)、[布尔值输出格式](../lang/conversion/bool-output.md#api-formatting-and-logic)
- `BufferedIterator` — [回退读取和队首消费](../lang/collections/iteration.md)
- `BusCaller` — [发布事件](../lang/event-bus/event-bus.md#api-names-and-listeners)
- `BusContext` — [发布事件](../lang/event-bus/event-bus.md#api-names-and-listeners)、[选择主题派发模式](../lang/event-bus/event-topics.md#api-topic-context)
- `BusListener` — [发布事件](../lang/event-bus/event-bus.md#api-names-and-listeners)
- `ByteArrayOutputStream` — [复用内存输出流](../lang/streams/memory-stream.md#api-in-memory-results)
- `ByteBufInputStream` — [缓冲区流适配](../lang/buffers/buffer-stream.md#api-input-stream-view)
- `ByteBufOutputStream` — [缓冲区流适配](../lang/buffers/buffer-stream.md#api-output-stream-view)
- `ByteCodeTools` — [JVM 类型描述符](../lang/reflection/bytecode.md#api-descriptor-conversion)
- `BytesIO` — [选择缓冲区类型](../lang/buffers/bytes-io.md)、[包装已有数据](../lang/buffers/wrap.md)、[标记读写位置](../lang/buffers/cursor.md)、[读取完整行](../lang/buffers/buffer-line.md)、[按位置读取整数](../lang/buffers/cursor.md#binary)、[字节序和无符号读取](../lang/buffers/byte-order.md#api-field-width-and-position)、[传递字节块](../lang/buffers/buffer-copy.md#api-block-transfer)、[按分隔符读取](../lang/buffers/buffer-delim.md#api-search-and-consumption)
- `ByteUtils` — [转换为字节数组](../lang/codecs/byte-array.md)

## C {#classes-c}

- `Callable` — [传递函数异常](../lang/runtime/functions.md#api-checked-exceptions-and-release)
- `CancelFutureCallback` — [注册完成回调](../lang/concurrency/future-callbacks.md#api-callback-roles)
- `Cancellable` — [等待异步结果](../lang/concurrency/concurrency.md#api-waiting-and-inspecting)
- `CharSequenceTranslator` — [转义特殊字符](../lang/strings/text-escape.md#api-composing-translators)
- `Charsets` — [将 Reader 转为输入流](../lang/streams/stream-adapters.md#api-character-encoding)
- `CharUtils` — [判断字符类型](../lang/strings/chars.md)
- `ClassMatchers` — [按条件筛选类名](../loader/class-loading.md#class-names)、[加载匹配的类](../loader/class-loading.md#load-classes)
- `ClassPathResourceLoader` — [定位类路径资源](../loader/resource-loaders/classpath.md#locate)、[读取资源内容](../loader/resource-loaders/classpath.md#read)、[隔离同名类](../loader/class-isolation.md#class-identity)
- `ClassUtils` — [查询继承关系](../lang/reflection/class-inspection.md)、[拆分类名](../lang/reflection/class-inspection.md#names)、[类型兼容和装箱](../lang/reflection/type-match.md#api-boxing-and-compatibility)
- `ClosedInputStream` — [定长读取和跳过](../lang/streams/stream-boundary.md#api-exact-lengths)
- `ClosedReader` — [复制流](../lang/streams/streams.md#api-input-wrappers)、[定长读取和跳过](../lang/streams/stream-boundary.md#api-exact-lengths)
- `CobbleClassLoader` — [隔离同名类](../loader/class-isolation.md#class-identity)
- `CobbleClassScanner` — [加载匹配的类](../loader/class-loading.md#load-classes)
- `CobbleResourceScanner` — [按条件筛选类名](../loader/class-loading.md#class-names)
- `CodePointTranslator` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `CollectionUtils` — [分批处理订单号](../lang/collections/strings-collections.md)、[列表分批](../lang/collections/collections.md)、[按键分组](../lang/collections/group.md)、[构建树形结构](../lang/collections/tree.md)、[合并迭代器](../lang/collections/merge-iterator.md)、[转换遍历结果](../lang/collections/convert-iterator.md)、[构造列表和映射](../lang/collections/collection-create.md#api-accepted-inputs)、[适配 Enumeration](../lang/collections/enumerations.md#api-enumeration-adapters)
- `ConcurrentReferenceHashMap` — [按引用保存映射](../lang/collections/ref-map.md)
- `ConstructorUtils` — [调用构造器](../lang/reflection/members.md)
- `ConsumeStatus` — [处理异步背压](../lang/event-bus/event-backpressure.md)
- `ContextClassLoaderLocal` — [选择实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `ConversionException` — [转换请求参数](../lang/conversion/type-conversion.md#api-target-and-failure-policy)
- `Converter` — [注册自定义转换器](../lang/conversion/custom-converter.md#api-registration-scope)
- `ConverterBean` — [转换请求参数](../lang/conversion/type-conversion.md#api-target-and-failure-policy)、[注册自定义转换器](../lang/conversion/custom-converter.md#api-registration-scope)
- `ConverterFacade` — [转换请求参数](../lang/conversion/type-conversion.md#api-target-and-failure-policy)
- `ConverterUtils` — [转换请求参数](../lang/conversion/type-conversion.md)、[注册自定义转换器](../lang/conversion/custom-converter.md)
- `CursorArrayList` — [回退读取和队首消费](../lang/collections/iteration.md)

## D {#classes-d}

- `DateTimeConverter` — [转换格式和默认值](../lang/conversion/convert-format.md#api-locales-and-patterns)
- `DateTimeFormat` — [按格式解析日期](../lang/date-time/date-format.md)
- `DateTimeUtils` — [提取时区](../lang/date-time/date-zone.md)、[按日历单位偏移](../lang/date-time/date-time.md)、[按时间单位偏移](../lang/date-time/time-offset.md)、[拆分时间字段](../lang/date-time/time-parts.md#api-timestamp-components)、[转换 Java 时间类型](../lang/date-time/time-convert.md#api-local-and-offset-values)
- `DefaultSettings` — [快速入门](../settings/quickstart.md)、[文件加载](../settings/settings-sources.md)、[配置取值](../settings/setting-values.md)、[YAML](../settings/formats/yaml.md)、[Properties](../settings/formats/properties.md)、[XML](../settings/formats/xml-settings.md)、[多值配置](../settings/structure/setting-multiple.md)、[配置节点](../settings/structure/setting-nodes.md)、[命名空间](../settings/structure/setting-namespace.md)、[环境变量](../settings/environment/setting-env.md)、[配置合并](../settings/environment/configuration.md)、[配置修改](../settings/updates/setting-updates.md)、[配置刷新](../settings/updates/setting-refresh.md)、[文本加载](../settings/settings-sources.md#text-loading)、[输入流加载](../settings/settings-sources.md#stream-loading)
- `DeferredFileOutputStream` — [超过阈值后写入文件](../lang/streams/deferred-stream.md)
- `DynamicConfig` — [代理工厂](../dynamic/proxy-factory.md)、[添加接口](../dynamic/extensions/dynamic-interfaces.md)、[添加动态属性](../dynamic/extensions/dynamic-properties.md)、[诊断代理生成失败](../dynamic/proxy-diagnostics.md#generation-failure)

## E {#classes-e}

- `EConsumer` — [传递函数异常](../lang/runtime/functions.md#api-checked-exceptions-and-release)
- `EFunction` — [传递函数异常](../lang/runtime/functions.md)
- `EndDocumentEvent` — [逐个读取元素](../lang/xml/xml-stream.md#api-document-and-text-events)
- `EndElementEvent` — [注册元素回调](../lang/xml/xml-hooks.md)、[逐个读取元素](../lang/xml/xml-stream.md#api-elements-and-attributes)
- `EntityArrays` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `ESupplier` — [传递函数异常](../lang/runtime/functions.md#api-checked-exceptions-and-release)
- `EventBus` — [发布事件](../lang/event-bus/event-bus.md)、[选择主题派发模式](../lang/event-bus/event-topics.md)、[取消事件订阅](../lang/event-bus/subscribe.md)、[处理异步背压](../lang/event-bus/event-backpressure.md)
- `ExceptionUtils` — [提取异常原因](../lang/runtime/exceptions.md)、[定位异常链位置](../lang/runtime/error-chain.md#api-searching-the-cause-chain)
- `ExportResourceLoader` — [控制资源可见性](../loader/resource-loaders/visibility.md#resource-visibility)

## F {#classes-f}

- `FieldUtils` — [读写字段](../lang/reflection/fields.md)
- `FilenameUtils` — [解析文件名](../lang/files/filename.md)、[规范化路径](../lang/files/filename.md#normalize)
- `FileUtils` — [遍历目录](../lang/files/files.md)、[读写文本文件](../lang/files/file-text.md)、[目录加载器](../loader/resource-loaders/external.md)、[资源扫描](../loader/scan-match.md#match-rule)、[组合多个加载器](../loader/resource-loaders/resource-composition.md#lookup-order)、[限定资源前缀](../loader/resource-loaders/prefix.md#prefix)、[控制资源可见性](../loader/resource-loaders/visibility.md#resource-visibility)、[清理临时目录](../lang/files/clean-dir.md#api-deletion-scope)、[按行追加文件](../lang/files/file-lines.md#api-line-operations)
- `Future` — [等待异步结果](../lang/concurrency/concurrency.md)、[注册完成回调](../lang/concurrency/future-callbacks.md#api-completion-notifications)
- `FutureCallback` — [注册完成回调](../lang/concurrency/future-callbacks.md#api-callback-roles)
- `FutureListener` — [注册完成回调](../lang/concurrency/future-callbacks.md#api-callback-roles)
- `Futures` — [预先完成的异步结果](../lang/concurrency/future-state.md#api-ready-made-outcomes)

## G {#classes-g}

- `GenericTokenParser` — [替换模板占位符](../lang/strings/tokens.md)

## H {#classes-h}

- `HashedWheelTimer` — [调度延时任务](../lang/concurrency/timer.md)
- `HexUtils` — [十六进制编解码](../lang/codecs/hex.md)、[读取资源内容](../loader/resource-loaders/classpath.md#read)

## I {#classes-i}

- `I18nResource` — [注解加载](../lang/i18n/i18n-resource.md)
- `I18nResourceSet` — [注解加载](../lang/i18n/i18n-resource.md#api-resource-annotations)
- `I18nUtils` — [快速入门](../lang/i18n/i18n.md)、[资源文件](../lang/i18n/i18n-files.md)、[注解加载](../lang/i18n/i18n-resource.md)、[语言切换](../lang/i18n/i18n-locale.md)、[消息格式化](../lang/i18n/i18n-arguments.md)、[变量替换](../lang/i18n/i18n-variables.md)、[自定义消息源](../lang/i18n/i18n-source.md)、[完整性检查](../lang/i18n/i18n-check.md)
- `I18nUtils.I18nMessageSource` — [自定义消息源](../lang/i18n/i18n-source.md)
- `ImportResourceLoader` — [控制资源可见性](../loader/resource-loaders/visibility.md#resource-visibility)
- `InstanceProvider` — [选择实例作用域](../lang/objects/providers.md#api-factories-and-wrappers)
- `IntHashMap` — [使用整数键](../lang/collections/int-map.md)
- `IOUtils` — [复制流](../lang/streams/streams.md)、[逐行读取](../lang/streams/line-iterator.md)、[忽略换行差异](../lang/streams/streams.md#comparison)、[丢弃输出](../lang/streams/streams.md#discard)、[定长读取和跳过](../lang/streams/stream-boundary.md#api-exact-lengths)、[转换流和文本](../lang/streams/stream-convert.md#api-conversion-direction)

## J {#classes-j}

- `JarResourceLoader` — [JAR 加载器](../loader/resource-loaders/resource-loading.md#scan-jar)、[按条件筛选类名](../loader/class-loading.md#class-names)、[加载匹配的类](../loader/class-loading.md#load-classes)
- `JavaUnicodeEscaper` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `Jdk14LoggingImpl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `JsseUtils` — [加载证书](../lang/network/tls.md)、[校验主机名](../lang/network/hostname.md)

## L {#classes-l}

- `LineIterator` — [逐行读取](../lang/streams/line-iterator.md#api-streaming-or-collecting-lines)
- `LinkedCaseInsensitiveMap` — [忽略键的大小写](../lang/collections/maps.md)
- `LoaderSingleProvider` — [选择实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `Logger` — [选择日志实现](../lang/runtime/logs.md#api-selecting-a-logger)
- `Logger4J2AbstractLoggerImpl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `Logger4J2Impl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `Logger4J2LoggerImpl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `LoggerFactory` — [选择日志实现](../lang/runtime/logs.md)
- `LookupTranslator` — [转义特殊字符](../lang/strings/text-escape.md#api-composing-translators)

## M {#classes-m}

- `Matchers` — [匹配目标方法](../dynamic/method-interception.md#match-methods)
- `MatchType` — [JAR 加载器](../loader/resource-loaders/resource-loading.md#scan-jar)、[资源扫描](../loader/scan-match.md#match-rule)
- `MatchUtils` — [通配符匹配](../lang/strings/match.md)
- `MD5` — [兼容旧格式的摘要文本](../lang/codecs/hex.md#digest)
- `MethodInterceptor` — [执行拦截器链](../dynamic/method-interception.md#interceptor-chain)、[@Aop 注解](../dynamic/method-interception.md#aop-annotation)
- `MethodInvocation` — [@Aop 注解](../dynamic/method-interception.md#aop-annotation)
- `MethodUtils` — [调用重载方法](../lang/reflection/methods.md)
- `MultiResourceLoader` — [组合多个加载器](../loader/resource-loaders/resource-composition.md#lookup-order)

## N {#classes-n}

- `NameSpace` — [按命名空间解析](../lang/xml/xml-namespace.md#api-namespace-dispatch)
- `NetworkUtils` — [转换国际化域名](../lang/network/io-network.md)、[转换 IP 地址](../lang/network/ip-addresses.md)、[计算子网掩码](../lang/network/mask.md)、[选择绑定地址](../lang/network/bind.md)、[检查端口可用性](../lang/network/port.md)
- `NoLoggingImpl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `NotifyDynamicProperty` — [监听属性变更](../dynamic/extensions/property-change.md)
- `NumberConverter` — [转换格式和默认值](../lang/conversion/convert-format.md#api-locales-and-patterns)
- `NumberUtils` — [判断数字文本](../lang/numbers/numcheck.md)、[创建数值对象](../lang/numbers/numparse.md)、[混合类型运算](../lang/numbers/math.md)、[数值舍入](../lang/numbers/round.md)、[比较数值和取最值](../lang/numbers/math.md#compare)、[整数位运算](../lang/numbers/number-bits.md)、[识别数值类型](../lang/numbers/numeric-types.md#api-classes-and-values)、[高精度数值](../lang/numbers/exact-numbers.md#api-large-and-unsigned-values)、[除法和余数](../lang/numbers/quotient.md#api-quotient-and-remainder)
- `NumericEntityEscaper` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `NumericEntityUnescaper` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)

## O {#classes-o}

- `ObjectUtils` — [安全转换对象](../lang/conversion/convert-fallback.md)、[处理空对象](../lang/objects/values.md)、[参数校验](../lang/objects/values.md#checks)、[比较对象和数组哈希](../lang/objects/object-hash.md#api-equality-and-ordering)
- `OctalUnescaper` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)

## P {#classes-p}

- `PathResourceLoader` — [目录加载器](../loader/resource-loaders/external.md)、[资源扫描](../loader/scan-match.md#match-rule)、[限定资源前缀](../loader/resource-loaders/prefix.md#prefix)、[组合多个加载器](../loader/resource-loaders/resource-composition.md#lookup-order)、[按条件筛选类名](../loader/class-loading.md#class-names)、[加载匹配的类](../loader/class-loading.md#load-classes)、[控制资源可见性](../loader/resource-loaders/visibility.md#resource-visibility)
- `PrefixResourceLoader` — [限定资源前缀](../loader/resource-loaders/prefix.md#prefix)
- `Property` — [复用属性访问器](../lang/objects/property-access.md#api-invoking-property-handles)
- `PrototypeScope` — [选择实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `Provider` — [选择实例作用域](../lang/objects/providers.md)
- `Proxy` — [动态代理](../dynamic/proxy-class.md)、[对象代理](../dynamic/dynamic-proxy.md)、[代理工厂](../dynamic/proxy-factory.md)、[方法拦截](../dynamic/method-interception.md)、[添加接口](../dynamic/extensions/dynamic-interfaces.md)、[添加动态属性](../dynamic/extensions/dynamic-properties.md)、[代理诊断](../dynamic/proxy-diagnostics.md)
- `ProxyFactory` — [代理工厂](../dynamic/proxy-factory.md)
- `ProxyInputStream` — [复制流](../lang/streams/streams.md#api-input-wrappers)、[定长读取和跳过](../lang/streams/stream-boundary.md#api-exact-lengths)
- `ProxyReader` — [复制流](../lang/streams/streams.md#api-input-wrappers)、[定长读取和跳过](../lang/streams/stream-boundary.md#api-exact-lengths)

## Q {#classes-q}

- `QoSBucket` — [限制请求速率](../lang/concurrency/rate-limiting.md)

## R {#classes-r}

- `RandomFile` — [分段读取文件](../lang/files/large-files.md)
- `RandomRatio` — [按权重抽取](../lang/numbers/ratio.md)
- `RandomUtils` — [生成随机数](../lang/numbers/random.md)
- `Range` — [判断区间交集](../lang/numbers/range-tuple.md)
- `ReaderInputStream` — [将 Reader 转为输入流](../lang/streams/stream-adapters.md)
- `ReadWriteType` — [添加动态属性](../dynamic/extensions/dynamic-properties.md)
- `RecycleObjectPool` — [对象池化](../lang/objects/object-pool.md)
- `Release` — [传递函数异常](../lang/runtime/functions.md#api-checked-exceptions-and-release)
- `ResolvableType` — [解析泛型参数](../lang/reflection/generics.md)
- `ResourcesUtils` — [定位类路径资源](../loader/resource-loaders/classpath.md#locate)、[类路径中的资源名](../lang/files/filename.md#resource)
- `ReversedLinesFileReader` — [倒序读取日志](../lang/files/reverse-lines.md)

## S {#classes-s}

- `ScanEvent` — [JAR 加载器](../loader/resource-loaders/resource-loading.md#scan-jar)、[资源扫描](../loader/scan-match.md#match-rule)
- `Scope` — [选择实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `SettingNode` — [Properties](../settings/formats/properties.md)、[配置节点](../settings/structure/setting-nodes.md)
- `Settings` — [配置取值](../settings/setting-values.md)、[多值配置](../settings/structure/setting-multiple.md)、[命名空间](../settings/structure/setting-namespace.md)、[环境变量](../settings/environment/setting-env.md)、[配置修改](../settings/updates/setting-updates.md)、[配置刷新](../settings/updates/setting-refresh.md)
- `SimpleLRU` — [LRU 缓存淘汰](../lang/objects/cache.md)
- `SingleProvider` — [选择实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `SingletonScope` — [选择实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `Slf4jImpl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `SpaceHashMap` — [使用命名空间](../lang/collections/space-map.md)
- `StartDocumentEvent` — [逐个读取元素](../lang/xml/xml-stream.md#api-document-and-text-events)
- `StartElementEvent` — [注册元素回调](../lang/xml/xml-hooks.md)、[逐个读取元素](../lang/xml/xml-stream.md#api-elements-and-attributes)
- `StdOutImpl` — [选择日志实现](../lang/runtime/logs.md#api-backend-adapters)
- `StreamType` — [YAML](../settings/formats/yaml.md)、[Properties](../settings/formats/properties.md)、[XML](../settings/formats/xml-settings.md)、[配置节点](../settings/structure/setting-nodes.md)、[配置合并](../settings/environment/configuration.md)、[文本加载](../settings/settings-sources.md#text-loading)、[输入流加载](../settings/settings-sources.md#stream-loading)
- `StringBuilderWriter` — [将输出流接到 Writer](../lang/streams/writer-stream.md#api-output-targets)
- `StringEscapeUtils` — [转义特殊字符](../lang/strings/text-escape.md)、[CSV 字段转义](../lang/strings/csv-escape.md#api-individual-csv-fields)
- `StringEscapeUtils.Builder` — [转义特殊字符](../lang/strings/text-escape.md#api-target-syntax)
- `StringUtils` — [分批处理订单号](../lang/collections/strings-collections.md)、[判断空白字符串](../lang/strings/strings.md)、[清理空白](../lang/strings/trim.md)、[转换命名风格](../lang/strings/case.md)、[按分隔符拆分](../lang/strings/split.md)、[按标记截取子串](../lang/strings/substring.md)、[拼接字符串](../lang/strings/join.md)、[批量替换文本](../lang/strings/replace.md)、[比较文本差异](../lang/strings/text-compare.md)、[定位重复分隔符](../lang/strings/substring.md#search)、[文本补齐和缩写](../lang/strings/text-layout.md)、[空值回退](../lang/strings/defaults.md#api-fallback-conditions)、[校验字符串组成](../lang/strings/text-check.md#api-allowing-and-excluding)、[前缀和后缀](../lang/strings/prefixes.md#api-boundary-matches)、[查找字符位置](../lang/strings/text-find.md#api-direction-and-occurrence)、[去除行尾](../lang/strings/line-end.md#api-removing-a-suffix)、[首字母和大小写](../lang/strings/letter-case.md#api-scope-of-case-conversion)、[反转和重复](../lang/strings/text-reverse.md#api-reversal-unit)、[多字符分隔符](../lang/strings/split-rules.md#api-whole-separators)、[按字符类型切词](../lang/strings/split-words.md#api-character-boundaries)、[按位置截取](../lang/strings/text-window.md#api-indices-and-lengths)、[删除和覆盖文本](../lang/strings/text-remove.md#api-removal-boundaries)、[转义特殊字符](../lang/strings/text-escape.md#api-composing-translators)
- `Subscription` — [取消事件订阅](../lang/event-bus/subscribe.md#api-subscription-lifetime)
- `SystemUtils` — [读取系统属性](../lang/runtime/system.md)、[注册退出钩子](../lang/runtime/shutdown.md)

## T {#classes-t}

- `TextEvent` — [逐个读取元素](../lang/xml/xml-stream.md#api-document-and-text-events)
- `ThreadLocalCoders` — [转义特殊字符](../lang/strings/text-escape.md#api-composing-translators)
- `ThreadSingleProvider` — [选择实例作用域](../lang/objects/providers.md#api-scope-and-cleanup)
- `ThreadUtils` — [创建线程工厂](../lang/concurrency/thread-factory.md)、[创建固定线程池](../lang/concurrency/thread-pool.md)
- `ThresholdingOutputStream` — [超过阈值后写入文件](../lang/streams/deferred-stream.md#api-threshold-and-storage)
- `Timeout` — [调度延时任务](../lang/concurrency/timer.md#api-task-handles)
- `Timer` — [调度延时任务](../lang/concurrency/timer.md#api-task-handles)
- `TimerTask` — [调度延时任务](../lang/concurrency/timer.md#api-task-handles)
- `TokenHandler` — [替换模板占位符](../lang/strings/tokens.md#api-parser-callback)
- `Topic` — [选择主题派发模式](../lang/event-bus/event-topics.md#api-topic-modes)、[取消事件订阅](../lang/event-bus/subscribe.md#api-subscription-lifetime)、[处理异步背压](../lang/event-bus/event-backpressure.md#api-backpressure-notifications)
- `Tuple` — [元组类型（Tuple）](../lang/objects/tuple.md)
- `TypeReference` — [解析泛型参数](../lang/reflection/generics.md#api-type-sources)

## U {#classes-u}

- `UnicodeEscaper` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `UnicodeUnescaper` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `UnicodeUnpairedSurrogateRemover` — [按码点转义](../lang/strings/unicode-escape.md#api-code-point-ranges)

## W {#classes-w}

- `WalkFilter` — [遍历目录](../lang/files/files.md#api-traversal-direction)
- `WeakArrayList` — [弱引用列表](../lang/collections/weak-list.md#api-references-and-capacity)
- `WeakHashSet` — [弱引用集合](../lang/collections/weak-set.md)
- `WriterOutputStream` — [将输出流接到 Writer](../lang/streams/writer-stream.md)

## X {#classes-x}

- `XmlAccept` — [逐个读取元素](../lang/xml/xml-stream.md)
- `XmlAttributeHook` — [注册元素回调](../lang/xml/xml-hooks.md#api-hook-selection)
- `XmlDocumentHook` — [注册元素回调](../lang/xml/xml-hooks.md#api-hook-selection)
- `XmlElementHook` — [注册元素回调](../lang/xml/xml-hooks.md)
- `XmlNamespaceParser` — [按命名空间解析](../lang/xml/xml-namespace.md#api-namespace-dispatch)
- `XmlParserKit` — [注册元素回调](../lang/xml/xml-hooks.md)、[按命名空间解析](../lang/xml/xml-namespace.md)
- `XmlParserKitManager` — [注册元素回调](../lang/xml/xml-hooks.md)、[按命名空间解析](../lang/xml/xml-namespace.md)
- `XmlReader` — [逐个读取元素](../lang/xml/xml-stream.md)、[写出 XML](../lang/xml/xml-write.md)、[注册元素回调](../lang/xml/xml-hooks.md)、[按命名空间解析](../lang/xml/xml-namespace.md)
- `XmlStackDecorator` — [注册元素回调](../lang/xml/xml-hooks.md)
- `XmlStreamEvent` — [逐个读取元素](../lang/xml/xml-stream.md)
- `XmlTextHook` — [按命名空间解析](../lang/xml/xml-namespace.md)、[注册元素回调](../lang/xml/xml-hooks.md#api-hook-selection)
- `XmlWriter` — [写出 XML](../lang/xml/xml-write.md)

## 延伸阅读 {#related}

- [认识 Cobble](overview.md)
- [引入依赖](modules.md)
- [分批处理订单号](../lang/collections/strings-collections.md)
