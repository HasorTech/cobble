---
slug: /guides/tool-finder
sidebar_position: 3
title: "Class index · Java toolkit"
description: "Find Cobble Java examples by class name, from string and collection helpers to configuration, resource loaders, event handling, dynamic proxies and schema validation."
keywords: ["Cobble", "Java 17", "Getting started", "Class index", "StringUtils", "BytesIO", "DefaultSettings", "Proxy", "Schema", "JsonTraverser"]
---

Use the browser find command for a class name. Choose the task when a class has multiple examples.

## A {#classes-a}

- `AbstractBytesIO` — [Choose a buffer](../lang/buffers/bytes-io.md#api-underlying-storage), [Mark buffer positions](../lang/buffers/cursor.md#api-cursor-implementation), [Byte order and unsigned reads](../lang/buffers/byte-order.md#api-field-width-and-position), [Transfer byte blocks](../lang/buffers/buffer-copy.md#api-block-transfer)
- `AbstractConverter` — [Convert request parameters](../lang/conversion/type-conversion.md#api-target-and-failure-policy)
- `AbstractResourceLoader` — [Filter class names](../loader/class-loading.md#class-names), [Load matching classes](../loader/class-loading.md#load-classes)
- `AbstractTraverser` — [API usage](../schema/traversal/events.md#api-abstract-traverser)
- `AggregateTranslator` — [Escape special characters](../lang/strings/text-escape.md#api-composing-translators)
- `Annotation` — [Read annotations](../lang/reflection/annotations.md#api-reading-attribute-values)
- `Annotations` — [Read annotations](../lang/reflection/annotations.md)
- `AnyType` — [Type system](../schema/model/types.md#any)
- `Aop` — [@Aop annotations](../dynamic/method-interception.md#aop-annotation)
- `ArrayConverter` — [Convert delimited lists](../lang/conversion/convert-list.md#api-array-conversion-settings)
- `ArrayType` — [Type system](../schema/model/types.md#array)
- `ArrayUtils` — [Join strings](../lang/strings/join.md), [Box array elements](../lang/conversion/boxing.md), [Locate an element](../lang/arrays/arrays.md), [Check for empty arrays](../lang/arrays/array-empty.md), [Append elements](../lang/arrays/array-add.md), [Remove elements](../lang/arrays/array-remove.md), [Slice an array](../lang/arrays/array-slice.md), [Reversal and copying](../lang/arrays/array-slice.md#reverse), [Turn pairs into a map](../lang/arrays/array-slice.md#mapping), [Compare array shapes](../lang/arrays/array-shape.md#api-length-and-runtime-type), [Normalize null arrays](../lang/arrays/array-null.md#api-preserving-the-array-type)
- `AsyncBusListener` — [Handle backpressure](../lang/event-bus/event-backpressure.md#api-backpressure-notifications)
- `AsyncSubscription` — [Handle backpressure](../lang/event-bus/event-backpressure.md#api-resuming-delivery)
- `AttributeBag` — [Attribute bag](../schema/model/attributes.md#api-attribute-bag)
- `AttributeEvent` — [Read XML elements](../lang/xml/xml-stream.md#api-elements-and-attributes)
- `AutoCloseInputStream` — [Copy streams](../lang/streams/streams.md#api-input-wrappers)
- `AutoCloseReader` — [Copy streams](../lang/streams/streams.md#api-input-wrappers)

## B {#classes-b}

- `Base64` — [Base64 encoding](../lang/codecs/codecs.md)
- `Base64InputStream` — [Stream Base64 data](../lang/codecs/base64-stream.md)
- `Base64OutputStream` — [Stream Base64 data](../lang/codecs/base64-stream.md)
- `BasicFuture` — [Await a result](../lang/concurrency/concurrency.md), [Register completion callbacks](../lang/concurrency/future-callbacks.md)
- `BasicType` — [Type system](../schema/model/types.md#basic)
- `BeanMap` — [Expose a bean as a map](../lang/objects/bean-map.md)
- `BeanMetadataResolver` — [Modeling from Java types](../schema/construction/bean.md#api-bean-metadata-resolver)
- `BeanProperty` — [Modeling from Java types](../schema/construction/bean.md#api-bean-property)
- `BeanProvider` — [Modeling from Java types](../schema/construction/bean.md#api-bean-provider)
- `BeanSemantics` — [Modeling from Java types](../schema/construction/bean.md)
- `BeanSemantics.Options` — [Modeling from Java types](../schema/construction/bean.md#api-bean-semantics-options)
- `BeanTraverser` — [Traverse a Java Bean](../schema/traversal/bean-input.md#api-bean-traverser)
- `BeanUtils` — [Access bean properties](../lang/objects/beans.md), [Copy one property](../lang/objects/copy-one.md), [Copy bean properties](../lang/objects/copy-all.md), [Add dynamic properties](../dynamic/extensions/dynamic-properties.md), [Inspect bean metadata](../lang/objects/bean-model.md#api-methods-and-defaults), [Access fields by name](../lang/objects/bean-field.md#api-finding-fields), [Reuse property accessors](../lang/objects/property-access.md#api-field-and-property-handles)
- `BitUtils` — [Manipulate bits](../lang/codecs/bits.md)
- `BlackHoleAppendable` — [Copy streams](../lang/streams/streams.md#api-discarding-output)
- `BlackHoleDataOutput` — [Copy streams](../lang/streams/streams.md#api-discarding-output)
- `BlackHoleObjectOutput` — [Copy streams](../lang/streams/streams.md#api-discarding-output)
- `BlackHoleOutputStream` — [Discard output](../lang/streams/streams.md#discard)
- `BlackHoleWriter` — [Copy streams](../lang/streams/streams.md#api-discarding-output)
- `BooleanUtils` — [Convert booleans](../lang/conversion/bool.md), [Format boolean flags](../lang/conversion/bool-output.md#api-formatting-and-logic)
- `BufferedIterator` — [Replay and consume elements](../lang/collections/iteration.md)
- `BusContext` — [Publish events](../lang/event-bus/event-bus.md#api-names-and-listeners), [Select a dispatch mode](../lang/event-bus/event-topics.md#api-topic-context)
- `BusListener` — [Publish events](../lang/event-bus/event-bus.md#api-names-and-listeners)
- `ByteArrayOutputStream` — [Reuse an in-memory stream](../lang/streams/memory-stream.md#api-in-memory-results)
- `ByteBufInputStream` — [Use buffer-backed streams](../lang/buffers/buffer-stream.md#api-input-stream-view)
- `ByteBufOutputStream` — [Use buffer-backed streams](../lang/buffers/buffer-stream.md#api-output-stream-view)
- `ByteCodeTools` — [JVM type descriptors](../lang/reflection/bytecode.md#api-descriptor-conversion)
- `BytesIO` — [Choose a buffer](../lang/buffers/bytes-io.md), [Wrap existing data](../lang/buffers/wrap.md), [Mark buffer positions](../lang/buffers/cursor.md), [Read complete lines](../lang/buffers/buffer-line.md), [Read integers by position](../lang/buffers/cursor.md#binary), [Byte order and unsigned reads](../lang/buffers/byte-order.md#api-field-width-and-position), [Transfer byte blocks](../lang/buffers/buffer-copy.md#api-block-transfer), [Read delimited messages](../lang/buffers/buffer-delim.md#api-search-and-consumption)
- `ByteUtils` — [Convert to bytes](../lang/codecs/byte-array.md)

## C {#classes-c}

- `Callable` — [Propagate callback exceptions](../lang/runtime/functions.md#api-checked-exceptions-and-release)
- `CancelFutureCallback` — [Register completion callbacks](../lang/concurrency/future-callbacks.md#api-callback-roles)
- `Cancellable` — [Await a result](../lang/concurrency/concurrency.md#api-waiting-and-inspecting)
- `CharSequenceTranslator` — [Escape special characters](../lang/strings/text-escape.md#api-composing-translators)
- `Charsets` — [Adapt a Reader](../lang/streams/stream-adapters.md#api-character-encoding)
- `CharUtils` — [Classify characters](../lang/strings/chars.md)
- `ChildMapping` — [Validate alternative shapes](../schema/validation/branches.md#api-child-mapping)
- `ClassMatchers` — [Filter class names](../loader/class-loading.md#class-names), [Load matching classes](../loader/class-loading.md#load-classes)
- `ClassPathResourceLoader` — [Locate a classpath resource](../loader/resource-loaders/classpath.md#locate), [Read the resource](../loader/resource-loaders/classpath.md#read), [Isolate same-named classes](../loader/class-isolation.md#class-identity)
- `ClassUtils` — [Inspect inheritance](../lang/reflection/class-inspection.md), [Inspect a class name](../lang/reflection/class-inspection.md#names), [Assignability and boxing](../lang/reflection/type-match.md#api-boxing-and-compatibility)
- `ClosedInputStream` — [Read exact lengths](../lang/streams/stream-boundary.md#api-exact-lengths)
- `ClosedReader` — [Copy streams](../lang/streams/streams.md#api-input-wrappers), [Read exact lengths](../lang/streams/stream-boundary.md#api-exact-lengths)
- `CobbleClassLoader` — [Isolate same-named classes](../loader/class-isolation.md#class-identity)
- `CobbleClassScanner` — [Load matching classes](../loader/class-loading.md#load-classes)
- `CobbleResourceScanner` — [Filter class names](../loader/class-loading.md#class-names)
- `CodePointTranslator` — [Escape selected code points](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `CollectionUtils` — [Batch order IDs](../lang/collections/strings-collections.md), [Partition a list](../lang/collections/collections.md), [Group by key](../lang/collections/group.md), [Build a tree](../lang/collections/tree.md), [Merge iterators](../lang/collections/merge-iterator.md), [Transform an iterator](../lang/collections/convert-iterator.md), [Create lists and maps](../lang/collections/collection-create.md#api-accepted-inputs), [Adapt enumerations](../lang/collections/enumerations.md#api-enumeration-adapters)
- `ConcurrentReferenceHashMap` — [Store entries by reference](../lang/collections/ref-map.md)
- `Constrained` — [Constraints](../schema/model/constraints.md#api-constrained)
- `Constraint` — [Constraints](../schema/model/constraints.md#api-constraint)
- `ConstructorUtils` — [Invoke a constructor](../lang/reflection/members.md)
- `ConsumeStatus` — [Handle backpressure](../lang/event-bus/event-backpressure.md)
- `ContextClassLoaderLocal` — [Choose a provider scope](../lang/objects/providers.md#api-scope-and-cleanup)
- `ConversionException` — [Convert request parameters](../lang/conversion/type-conversion.md#api-target-and-failure-policy)
- `Converter` — [Register a converter](../lang/conversion/custom-converter.md#api-registration-scope)
- `ConverterBean` — [Convert request parameters](../lang/conversion/type-conversion.md#api-target-and-failure-policy), [Register a converter](../lang/conversion/custom-converter.md#api-registration-scope)
- `ConverterFacade` — [Convert request parameters](../lang/conversion/type-conversion.md#api-target-and-failure-policy)
- `ConverterUtils` — [Convert request parameters](../lang/conversion/type-conversion.md), [Register a converter](../lang/conversion/custom-converter.md)
- `CursorArrayList` — [Replay and consume elements](../lang/collections/iteration.md)

## D {#classes-d}

- `DataKind` — [API usage](../schema/traversal/events.md)
- `DataMappingException` — [Mapping errors](/docs/guides/schema-mapping-errors/#api-data-mapping-exception)
- `DataTarget` — [Custom output](/docs/guides/schema-output/#api-data-target)
- `DataTree` — [Custom output](/docs/guides/schema-output/#api-data-tree)
- `DataWriter` — [Custom output](/docs/guides/schema-output/#api-data-writer)
- `DateTimeConverter` — [Formats and conversion defaults](../lang/conversion/convert-format.md#api-locales-and-patterns)
- `DateTimeFormat` — [Parse a date pattern](../lang/date-time/date-format.md)
- `DateTimeUtils` — [Extract time zones](../lang/date-time/date-zone.md), [Shift calendar dates](../lang/date-time/date-time.md), [Shift clock time](../lang/date-time/time-offset.md), [Extract time fields](../lang/date-time/time-parts.md#api-timestamp-components), [Convert Java time types](../lang/date-time/time-convert.md#api-local-and-offset-values)
- `Declaration` — [API usage](../schema/traversal/events.md#api-declaration)
- `Defaulted` — [Apply defaults](../schema/processing/defaults.md#api-defaulted)
- `DefaultProcessor` — [Apply defaults](../schema/processing/defaults.md#api-default-processor)
- `DefaultSettings` — [Quick start](../settings/quickstart.md), [File loading](../settings/settings-sources.md), [Reading values](../settings/setting-values.md), [YAML](../settings/formats/yaml.md), [Properties](../settings/formats/properties.md), [XML](../settings/formats/xml-settings.md), [Multiple values](../settings/structure/setting-multiple.md), [Configuration nodes](../settings/structure/setting-nodes.md), [Namespaces](../settings/structure/setting-namespace.md), [Environment variables](../settings/environment/setting-env.md), [Merging settings](../settings/environment/configuration.md), [Modifying settings](../settings/updates/setting-updates.md), [Refreshing settings](../settings/updates/setting-refresh.md), [Text loading](../settings/settings-sources.md#text-loading), [Stream loading](../settings/settings-sources.md#stream-loading)
- `DeferredFileOutputStream` — [Spill data to disk](../lang/streams/deferred-stream.md)
- `DynamicConfig` — [Proxy factory](../dynamic/proxy-factory.md), [Add an interface](../dynamic/extensions/dynamic-interfaces.md), [Add dynamic properties](../dynamic/extensions/dynamic-properties.md), [Diagnose proxy generation](../dynamic/proxy-diagnostics.md#generation-failure)

## E {#classes-e}

- `EConsumer` — [Propagate callback exceptions](../lang/runtime/functions.md#api-checked-exceptions-and-release)
- `EFunction` — [Propagate callback exceptions](../lang/runtime/functions.md)
- `EndDocumentEvent` — [Read XML elements](../lang/xml/xml-stream.md#api-document-and-text-events)
- `EndElementEvent` — [Register element hooks](../lang/xml/xml-hooks.md), [Read XML elements](../lang/xml/xml-stream.md#api-elements-and-attributes)
- `EntityArrays` — [Escape selected code points](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `EnumElement` — [Type system](../schema/model/types.md#enum)
- `EnumType` — [Type system](../schema/model/types.md#enum)
- `ESupplier` — [Propagate callback exceptions](../lang/runtime/functions.md#api-checked-exceptions-and-release)
- `EventBus` — [Publish events](../lang/event-bus/event-bus.md), [Select a dispatch mode](../lang/event-bus/event-topics.md), [Cancel a subscription](../lang/event-bus/subscribe.md), [Handle backpressure](../lang/event-bus/event-backpressure.md)
- `ExceptionUtils` — [Inspect exception causes](../lang/runtime/exceptions.md), [Locate a cause in a chain](../lang/runtime/error-chain.md#api-searching-the-cause-chain)
- `ExportResourceLoader` — [Control resource visibility](../loader/resource-loaders/visibility.md#resource-visibility)

## F {#classes-f}

- `FieldUtils` — [Access fields](../lang/reflection/fields.md)
- `FilenameUtils` — [Parse file names](../lang/files/filename.md), [Normalize a path](../lang/files/filename.md#normalize)
- `FileUtils` — [Walk directories](../lang/files/files.md), [Access text files](../lang/files/file-text.md), [Directory loader](../loader/resource-loaders/external.md), [Resource scanning](../loader/scan-match.md#match-rule), [Prioritize multiple loaders](../loader/resource-loaders/resource-composition.md#lookup-order), [Set a resource prefix](../loader/resource-loaders/prefix.md#prefix), [Control resource visibility](../loader/resource-loaders/visibility.md#resource-visibility), [Clean a temporary directory](../lang/files/clean-dir.md#api-deletion-scope), [Append lines to a file](../lang/files/file-lines.md#api-line-operations)
- `Finding` — [API usage](../schema/traversal/events.md#api-finding)
- `FindResult` — [Definition lookup](../schema/model/lookup.md#api-find-result)
- `Function` — [Model structure](../schema/model/model.md#function)
- `FunctionType` — [Type system](../schema/model/types.md#function)
- `Future` — [Await a result](../lang/concurrency/concurrency.md), [Register completion callbacks](../lang/concurrency/future-callbacks.md#api-completion-notifications)
- `FutureCallback` — [Register completion callbacks](../lang/concurrency/future-callbacks.md#api-callback-roles)
- `FutureListener` — [Register completion callbacks](../lang/concurrency/future-callbacks.md#api-callback-roles)
- `Futures` — [Pre-completed futures](../lang/concurrency/future-state.md#api-ready-made-outcomes)

## G {#classes-g}

- `GenericTokenParser` — [Expand placeholders](../lang/strings/tokens.md)

## H {#classes-h}

- `HashedWheelTimer` — [Schedule delayed tasks](../lang/concurrency/timer.md)
- `HexUtils` — [Hexadecimal encoding](../lang/codecs/hex.md), [Read the resource](../loader/resource-loaders/classpath.md#read)

## I {#classes-i}

- `I18nResource` — [Annotation-based loading](../lang/i18n/i18n-resource.md)
- `I18nResourceSet` — [Annotation-based loading](../lang/i18n/i18n-resource.md#api-resource-annotations)
- `I18nUtils` — [Quick start](../lang/i18n/i18n.md), [Resource files](../lang/i18n/i18n-files.md), [Annotation-based loading](../lang/i18n/i18n-resource.md), [Switching locales](../lang/i18n/i18n-locale.md), [Message formatting](../lang/i18n/i18n-arguments.md), [Variable substitution](../lang/i18n/i18n-variables.md), [Custom message sources](../lang/i18n/i18n-source.md), [Translation completeness checks](../lang/i18n/i18n-check.md)
- `I18nUtils.I18nMessageSource` — [Custom message sources](../lang/i18n/i18n-source.md)
- `ImportResourceLoader` — [Control resource visibility](../loader/resource-loaders/visibility.md#resource-visibility)
- `InstanceProvider` — [Choose a provider scope](../lang/objects/providers.md#api-factories-and-wrappers)
- `IntHashMap` — [Use integer keys](../lang/collections/int-map.md)
- `IOUtils` — [Copy streams](../lang/streams/streams.md), [Iterate over lines](../lang/streams/line-iterator.md), [Ignore line-ending differences](../lang/streams/streams.md#comparison), [Discard output](../lang/streams/streams.md#discard), [Read exact lengths](../lang/streams/stream-boundary.md#api-exact-lengths), [Convert streams and text](../lang/streams/stream-convert.md#api-conversion-direction)

## J {#classes-j}

- `JarResourceLoader` — [JAR loader](../loader/resource-loaders/resource-loading.md#scan-jar), [Filter class names](../loader/class-loading.md#class-names), [Load matching classes](../loader/class-loading.md#load-classes)
- `JavaTarget` — [Map to a Java Bean](/docs/guides/schema-bean-output/#api-java-target), [Output collections and arrays](/docs/guides/schema-collection-output/#api-java-collections)
- `JavaUnicodeEscaper` — [Escape selected code points](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `Jdk14LoggingImpl` — [Select a logger](../lang/runtime/logs.md#api-backend-adapters)
- `JsonPointers` — [Modeling from JSON Schema](../schema/construction/jsonschema.md#api-json-pointers)
- `JsonSchemaAttribute` — [Modeling from JSON Schema](../schema/construction/jsonschema.md#metadata)
- `JsonSchemaProvider` — [Modeling from JSON Schema](../schema/construction/jsonschema.md#api-json-schema-provider)
- `JsonTarget` — [Write JSON, XML and YAML](/docs/guides/schema-text-output/#api-json-target)
- `JsonTraverser` — [Traverse JSON data](../schema/traversal/json.md#api-json-traverser)
- `JsonValidation` — [Validate alternative shapes](../schema/validation/branches.md#api-json-validation)
- `Jsr380Processor` — [Use Bean Validation](../schema/validation/jsr380.md#api-jsr380processor)
- `JsseUtils` — [Load certificates](../lang/network/tls.md), [Verify hostnames](../lang/network/hostname.md)

## L {#classes-l}

- `LineIterator` — [Iterate over lines](../lang/streams/line-iterator.md#api-streaming-or-collecting-lines)
- `LinkedCaseInsensitiveMap` — [Ignore key case](../lang/collections/maps.md)
- `LoaderSingleProvider` — [Choose a provider scope](../lang/objects/providers.md#api-scope-and-cleanup)
- `Logger` — [Select a logger](../lang/runtime/logs.md#api-selecting-a-logger)
- `Logger4J2AbstractLoggerImpl` — [Select a logger](../lang/runtime/logs.md#api-backend-adapters)
- `Logger4J2Impl` — [Select a logger](../lang/runtime/logs.md#api-backend-adapters)
- `Logger4J2LoggerImpl` — [Select a logger](../lang/runtime/logs.md#api-backend-adapters)
- `LoggerFactory` — [Select a logger](../lang/runtime/logs.md)
- `LookupTranslator` — [Escape special characters](../lang/strings/text-escape.md#api-composing-translators)

## M {#classes-m}

- `MapType` — [Type system](../schema/model/types.md#map)
- `Matchers` — [Match target methods](../dynamic/method-interception.md#match-methods)
- `MatchType` — [JAR loader](../loader/resource-loaders/resource-loading.md#scan-jar), [Resource scanning](../loader/scan-match.md#match-rule)
- `MatchUtils` — [Match wildcards](../lang/strings/match.md)
- `MD5` — [Legacy digest text](../lang/codecs/hex.md#digest)
- `Member` — [Model structure](../schema/model/model.md#api-member)
- `MethodInterceptor` — [Run an interceptor chain](../dynamic/method-interception.md#interceptor-chain), [@Aop annotations](../dynamic/method-interception.md#aop-annotation)
- `MethodInvocation` — [@Aop annotations](../dynamic/method-interception.md#aop-annotation)
- `MethodUtils` — [Invoke overloaded methods](../lang/reflection/methods.md)
- `ModelLinks` — [Definition lookup](../schema/model/lookup.md#api-model-links)
- `MultiResourceLoader` — [Prioritize multiple loaders](../loader/resource-loaders/resource-composition.md#lookup-order)

## N {#classes-n}

- `NameSpace` — [Parse by namespace](../lang/xml/xml-namespace.md#api-namespace-dispatch)
- `NetworkUtils` — [Convert internationalized domains](../lang/network/io-network.md), [Convert IP addresses](../lang/network/ip-addresses.md), [Calculate subnet masks](../lang/network/mask.md), [Choose a bind address](../lang/network/bind.md), [Check port availability](../lang/network/port.md)
- `NoLoggingImpl` — [Select a logger](../lang/runtime/logs.md#api-backend-adapters)
- `NotifyDynamicProperty` — [Observe property changes](../dynamic/extensions/property-change.md)
- `NumberConverter` — [Formats and conversion defaults](../lang/conversion/convert-format.md#api-locales-and-patterns)
- `NumberUtils` — [Validate numeric text](../lang/numbers/numcheck.md), [Parse numbers](../lang/numbers/numparse.md), [Mix numeric types](../lang/numbers/math.md), [Round numbers](../lang/numbers/round.md), [Comparisons and extrema](../lang/numbers/math.md#compare), [Integer bit operations](../lang/numbers/number-bits.md), [Inspect numeric types](../lang/numbers/numeric-types.md#api-classes-and-values), [Parse exact numbers](../lang/numbers/exact-numbers.md#api-large-and-unsigned-values), [Division and remainder](../lang/numbers/quotient.md#api-quotient-and-remainder)
- `NumericEntityEscaper` — [Escape selected code points](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `NumericEntityUnescaper` — [Escape selected code points](../lang/strings/unicode-escape.md#api-code-point-ranges)

## O {#classes-o}

- `ObjectUtils` — [Convert objects safely](../lang/conversion/convert-fallback.md), [Handle null objects](../lang/objects/values.md), [Validate arguments](../lang/objects/values.md#checks), [Compare objects and hash arrays](../lang/objects/object-hash.md#api-equality-and-ordering)
- `OctalUnescaper` — [Escape selected code points](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `OpenApiAttribute` — [Modeling from OpenAPI](../schema/construction/openapi.md#metadata)
- `OpenApiProvider` — [Modeling from OpenAPI](../schema/construction/openapi.md#api-open-api-provider)

## P {#classes-p}

- `Parameter` — [Type system](../schema/model/types.md#function)
- `ParameterMode` — [Type system](../schema/model/types.md#function)
- `PathKind` — [Modeling in code](../schema/construction/build.md#paths)
- `PathResourceLoader` — [Directory loader](../loader/resource-loaders/external.md), [Resource scanning](../loader/scan-match.md#match-rule), [Set a resource prefix](../loader/resource-loaders/prefix.md#prefix), [Prioritize multiple loaders](../loader/resource-loaders/resource-composition.md#lookup-order), [Filter class names](../loader/class-loading.md#class-names), [Load matching classes](../loader/class-loading.md#load-classes), [Control resource visibility](../loader/resource-loaders/visibility.md#resource-visibility)
- `PathSegment` — [Modeling in code](../schema/construction/build.md#api-path-segment)
- `PrefixResourceLoader` — [Set a resource prefix](../loader/resource-loaders/prefix.md#prefix)
- `Processor` — [API usage](../schema/traversal/events.md#api-processor)
- `Property` — [Reuse property accessors](../lang/objects/property-access.md#api-invoking-property-handles), [Model structure](../schema/model/model.md#api-property)
- `PrototypeScope` — [Choose a provider scope](../lang/objects/providers.md#api-scope-and-cleanup)
- `Provider` — [Choose a provider scope](../lang/objects/providers.md)
- `Proxy` — [Dynamic proxy](../dynamic/proxy-class.md), [Object proxy](../dynamic/dynamic-proxy.md), [Proxy factory](../dynamic/proxy-factory.md), [Method interception](../dynamic/method-interception.md), [Add an interface](../dynamic/extensions/dynamic-interfaces.md), [Add dynamic properties](../dynamic/extensions/dynamic-properties.md), [Proxy diagnostics](../dynamic/proxy-diagnostics.md)
- `ProxyFactory` — [Proxy factory](../dynamic/proxy-factory.md)
- `ProxyInputStream` — [Copy streams](../lang/streams/streams.md#api-input-wrappers), [Read exact lengths](../lang/streams/stream-boundary.md#api-exact-lengths)
- `ProxyReader` — [Copy streams](../lang/streams/streams.md#api-input-wrappers), [Read exact lengths](../lang/streams/stream-boundary.md#api-exact-lengths)
- `Pruned` — [Prune fields](../schema/processing/prune.md#api-pruned)
- `PruneProcessor` — [Prune fields](../schema/processing/prune.md#api-prune-processor)

## Q {#classes-q}

- `QoSBucket` — [Limit request rates](../lang/concurrency/rate-limiting.md)

## R {#classes-r}

- `RandomFile` — [Read file segments](../lang/files/large-files.md)
- `RandomRatio` — [Sample by weight](../lang/numbers/ratio.md)
- `RandomUtils` — [Generate random numbers](../lang/numbers/random.md)
- `Range` — [Check range overlap](../lang/numbers/range-tuple.md)
- `ReaderInputStream` — [Adapt a Reader](../lang/streams/stream-adapters.md)
- `ReadWriteType` — [Add dynamic properties](../dynamic/extensions/dynamic-properties.md)
- `RecycleObjectPool` — [Object pooling](../lang/objects/object-pool.md)
- `ReferenceType` — [Type system](../schema/model/types.md#reference), [Modeling from JSON Schema](../schema/construction/jsonschema.md#api-reference-type)
- `Release` — [Propagate callback exceptions](../lang/runtime/functions.md#api-checked-exceptions-and-release)
- `ResolvableType` — [Resolve generic types](../lang/reflection/generics.md)
- `ResourcesUtils` — [Locate a classpath resource](../loader/resource-loaders/classpath.md#locate), [Classpath resource names](../lang/files/filename.md#resource)
- `ResultProcessor` — [Custom transforms](../schema/processing/transform.md#api-result-processor)
- `ReversedLinesFileReader` — [Read logs backwards](../lang/files/reverse-lines.md)

## S {#classes-s}

- `ScanEvent` — [JAR loader](../loader/resource-loaders/resource-loading.md#scan-jar), [Resource scanning](../loader/scan-match.md#match-rule)
- `Schema` — [Model structure](../schema/model/model.md#api-schema)
- `SchemaAttribute` — [Modeling from OpenAPI](../schema/construction/openapi.md#api-schema-attribute)
- `SchemaDraft` — [Modeling from JSON Schema](../schema/construction/jsonschema.md#api-schema-draft)
- `SchemaPath` — [Modeling in code](../schema/construction/build.md#api-schema-path)
- `SchemaProvider` — [Modeling from JSON Schema](../schema/construction/jsonschema.md#api-schema-provider)
- `Scope` — [Choose a provider scope](../lang/objects/providers.md#api-scope-and-cleanup)
- `Searchable` — [Definition lookup](../schema/model/lookup.md#api-searchable)
- `SettingNode` — [Properties](../settings/formats/properties.md), [Configuration nodes](../settings/structure/setting-nodes.md)
- `Settings` — [Reading values](../settings/setting-values.md), [Multiple values](../settings/structure/setting-multiple.md), [Namespaces](../settings/structure/setting-namespace.md), [Environment variables](../settings/environment/setting-env.md), [Modifying settings](../settings/updates/setting-updates.md), [Refreshing settings](../settings/updates/setting-refresh.md)
- `SimpleLRU` — [Evict LRU entries](../lang/objects/cache.md)
- `SingleProvider` — [Choose a provider scope](../lang/objects/providers.md#api-scope-and-cleanup)
- `SingletonScope` — [Choose a provider scope](../lang/objects/providers.md#api-scope-and-cleanup)
- `Slf4jImpl` — [Select a logger](../lang/runtime/logs.md#api-backend-adapters)
- `SpaceHashMap` — [Use namespaced keys](../lang/collections/space-map.md)
- `StartDocumentEvent` — [Read XML elements](../lang/xml/xml-stream.md#api-document-and-text-events)
- `StartElementEvent` — [Register element hooks](../lang/xml/xml-hooks.md), [Read XML elements](../lang/xml/xml-stream.md#api-elements-and-attributes)
- `StdOutImpl` — [Select a logger](../lang/runtime/logs.md#api-backend-adapters)
- `StreamType` — [YAML](../settings/formats/yaml.md), [Properties](../settings/formats/properties.md), [XML](../settings/formats/xml-settings.md), [Configuration nodes](../settings/structure/setting-nodes.md), [Merging settings](../settings/environment/configuration.md), [Text loading](../settings/settings-sources.md#text-loading), [Stream loading](../settings/settings-sources.md#stream-loading)
- `StringBuilderWriter` — [Adapt a Writer](../lang/streams/writer-stream.md#api-output-targets)
- `StringEscapeUtils` — [Escape special characters](../lang/strings/text-escape.md), [Escape CSV fields](../lang/strings/csv-escape.md#api-individual-csv-fields)
- `StringEscapeUtils.Builder` — [Escape special characters](../lang/strings/text-escape.md#api-target-syntax)
- `StringUtils` — [Batch order IDs](../lang/collections/strings-collections.md), [Check for blank strings](../lang/strings/strings.md), [Normalize whitespace](../lang/strings/trim.md), [Convert naming styles](../lang/strings/case.md), [Split by delimiter](../lang/strings/split.md), [Extract delimited text](../lang/strings/substring.md), [Join strings](../lang/strings/join.md), [Replace multiple patterns](../lang/strings/replace.md), [Compare strings](../lang/strings/text-compare.md), [Locate repeated delimiters](../lang/strings/substring.md#search), [Pad and abbreviate text](../lang/strings/text-layout.md), [Choose fallback text](../lang/strings/defaults.md#api-fallback-conditions), [Validate character sets](../lang/strings/text-check.md#api-allowing-and-excluding), [Test prefixes and suffixes](../lang/strings/prefixes.md#api-boundary-matches), [Locate text](../lang/strings/text-find.md#api-direction-and-occurrence), [Remove line endings](../lang/strings/line-end.md#api-removing-a-suffix), [Change letter case](../lang/strings/letter-case.md#api-scope-of-case-conversion), [Reverse and repeat](../lang/strings/text-reverse.md#api-reversal-unit), [Split on a complete separator](../lang/strings/split-rules.md#api-whole-separators), [Split words by character type](../lang/strings/split-words.md#api-character-boundaries), [Slice text by position](../lang/strings/text-window.md#api-indices-and-lengths), [Remove and overlay text](../lang/strings/text-remove.md#api-removal-boundaries), [Escape special characters](../lang/strings/text-escape.md#api-composing-translators)
- `Structure` — [Model structure](../schema/model/model.md#api-structure)
- `StructureType` — [Type system](../schema/model/types.md#structure), [Model structure](../schema/model/model.md#api-structure-type)
- `Subscription` — [Cancel a subscription](../lang/event-bus/subscribe.md#api-subscription-lifetime)
- `SystemUtils` — [Read system properties](../lang/runtime/system.md), [Register shutdown hooks](../lang/runtime/shutdown.md)

## T {#classes-t}

- `TextEvent` — [Read XML elements](../lang/xml/xml-stream.md#api-document-and-text-events)
- `ThreadLocalCoders` — [Escape special characters](../lang/strings/text-escape.md#api-composing-translators)
- `ThreadSingleProvider` — [Choose a provider scope](../lang/objects/providers.md#api-scope-and-cleanup)
- `ThreadUtils` — [Create a thread factory](../lang/concurrency/thread-factory.md), [Create a fixed thread pool](../lang/concurrency/thread-pool.md)
- `ThresholdingOutputStream` — [Spill data to disk](../lang/streams/deferred-stream.md#api-threshold-and-storage)
- `Timeout` — [Schedule delayed tasks](../lang/concurrency/timer.md#api-task-handles)
- `Timer` — [Schedule delayed tasks](../lang/concurrency/timer.md#api-task-handles)
- `TimerTask` — [Schedule delayed tasks](../lang/concurrency/timer.md#api-task-handles)
- `TokenHandler` — [Expand placeholders](../lang/strings/tokens.md#api-parser-callback)
- `Topic` — [Select a dispatch mode](../lang/event-bus/event-topics.md#api-topic-modes), [Cancel a subscription](../lang/event-bus/subscribe.md#api-subscription-lifetime), [Handle backpressure](../lang/event-bus/event-backpressure.md#api-backpressure-notifications)
- `Transformer` — [Custom transforms](../schema/processing/transform.md#api-transformer)
- `Transformer.Edits` — [Custom transforms](../schema/processing/transform.md#api-transformer-edits)
- `TraversalMode` — [API usage](../schema/traversal/events.md)
- `Traverser` — [API usage](../schema/traversal/events.md#api-traverser)
- `TreeTraverser` — [Traverse a Map](../schema/traversal/inputs.md#api-tree-traverser)
- `Tuple` — [Tuple](../lang/objects/tuple.md)
- `Type` — [Type system](../schema/model/types.md)
- `TypeLinks` — [Constraints](../schema/model/constraints.md#api-type-links)
- `TypeReference` — [Resolve generic types](../lang/reflection/generics.md#api-type-sources)
- `TypeResolver` — [Modeling from JSON Schema](../schema/construction/jsonschema.md#api-type-resolver)

## U {#classes-u}

- `UnicodeEscaper` — [Escape selected code points](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `UnicodeUnescaper` — [Escape selected code points](../lang/strings/unicode-escape.md#api-code-point-ranges)
- `UnicodeUnpairedSurrogateRemover` — [Escape selected code points](../lang/strings/unicode-escape.md#api-code-point-ranges)

## V {#classes-v}

- `ValidateProcessor` — [Validate JSON](../schema/validation/quickstart.md#api-validate-processor)
- `ValidationContext` — [Add a validation rule](../schema/validation/rules.md#api-validation-context)
- `ValidationResult` — [Validate alternative shapes](../schema/validation/branches.md#api-validation-result)
- `Validator` — [Add a validation rule](../schema/validation/rules.md#api-validator)
- `Violation` — [Validate JSON](../schema/validation/quickstart.md#api-violation)
- `VisitContext` — [API usage](../schema/traversal/events.md#api-visit-context)
- `VisitResult` — [Combine processors](../schema/processing/clean.md#api-visit-result)

## W {#classes-w}

- `WalkFilter` — [Walk directories](../lang/files/files.md#api-traversal-direction)
- `WeakArrayList` — [Weak reference lists](../lang/collections/weak-list.md#api-references-and-capacity)
- `WeakHashSet` — [Use a weak set](../lang/collections/weak-set.md)
- `WriterOutputStream` — [Adapt a Writer](../lang/streams/writer-stream.md)

## X {#classes-x}

- `XmlAccept` — [Read XML elements](../lang/xml/xml-stream.md)
- `XmlAttributeHook` — [Register element hooks](../lang/xml/xml-hooks.md#api-hook-selection)
- `XmlDocumentHook` — [Register element hooks](../lang/xml/xml-hooks.md#api-hook-selection)
- `XmlElementHook` — [Register element hooks](../lang/xml/xml-hooks.md)
- `XmlNamespaceParser` — [Parse by namespace](../lang/xml/xml-namespace.md#api-namespace-dispatch)
- `XmlParserKit` — [Register element hooks](../lang/xml/xml-hooks.md), [Parse by namespace](../lang/xml/xml-namespace.md)
- `XmlParserKitManager` — [Register element hooks](../lang/xml/xml-hooks.md), [Parse by namespace](../lang/xml/xml-namespace.md)
- `XmlReader` — [Read XML elements](../lang/xml/xml-stream.md), [Write XML](../lang/xml/xml-write.md), [Register element hooks](../lang/xml/xml-hooks.md), [Parse by namespace](../lang/xml/xml-namespace.md)
- `XmlStackDecorator` — [Register element hooks](../lang/xml/xml-hooks.md)
- `XmlStreamEvent` — [Read XML elements](../lang/xml/xml-stream.md)
- `XmlTextHook` — [Parse by namespace](../lang/xml/xml-namespace.md), [Register element hooks](../lang/xml/xml-hooks.md#api-hook-selection)
- `XmlTarget` — [Write JSON, XML and YAML](/docs/guides/schema-text-output/#api-xml-target)
- `XmlTraverser` — [Traverse XML data](../schema/traversal/xml.md#api-xml-traverser)
- `XmlWriter` — [Write XML](../lang/xml/xml-write.md)
- `XsdAttribute` — [Modeling from XSD](../schema/construction/xsd.md#metadata)
- `XsdProvider` — [Modeling from XSD](../schema/construction/xsd.md#api-xsd-provider)

## Y {#classes-y}

- `YmlTarget` — [Write JSON, XML and YAML](/docs/guides/schema-text-output/#api-yml-target)
- `YmlTraverser` — [Traverse YAML data](../schema/traversal/yaml.md#api-yml-traverser)

## Related guides {#related}

- [What is Cobble?](overview.md)
- [Add dependencies](modules.md)
- [Batch order IDs](../lang/collections/strings-collections.md)
