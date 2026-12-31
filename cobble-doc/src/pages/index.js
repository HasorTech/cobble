// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import React, {useState} from 'react';
import Link from '@docusaurus/Link';
import Translate, {translate} from '@docusaurus/Translate';
import useBaseUrl from '@docusaurus/useBaseUrl';
import Layout from '@theme/Layout';
import Community from '@site/hasor-tech/Community';
import LicenseBadge from '@site/static/img/projects/icons/license.svg';
import IconArrow from '@theme/Icon/Arrow';
import IconCopy from '@theme/Icon/Copy';
import {Highlight, themes} from 'prism-react-renderer';
import styles from './index.module.css';

const modules = [
    {
        name: 'cobble-lang',
        section: '/docs/category/utilities',
        label: translate({id: 'cobble.lang.label', message: '基础工具'}),
        summary: translate({id: 'cobble.lang', message: 'Java 工具包，涵盖字符串、集合、类型转换、反射、文件读写、并发和国际化。'}),
        title: translate({id: 'cobble.lang.title', message: '按路径生成菜单树'}),
        example: '/docs/guides/tree#paths',
        code: `var docs = new LinkedHashMap<String, Object>();
docs.put("path", "/docs");
var api = new LinkedHashMap<String, Object>();
api.put("path", "/docs/api");

var menu = CollectionUtils.toTree(
    List.of(docs, api), "children", "path");
System.out.println(menu);`,
        output: '[{path=/docs, children=[{path=/docs/api}]}]',
        guides: [
            {to: '/docs/category/strings', label: translate({id: 'cobble.guide.strings', message: '字符串处理'})},
            {to: '/docs/category/conversion', label: translate({id: 'cobble.guide.conversion', message: '类型转换'})},
            {to: '/docs/guides/tree', label: translate({id: 'cobble.guide.tree', message: '列表转树'})},
            {to: '/docs/guides/bean-map', label: translate({id: 'cobble.guide.bean-map', message: '用 Map 读写 Bean'})},
        ],
    },
    {
        name: 'cobble-settings',
        section: '/docs/category/settings',
        label: translate({id: 'cobble.settings.label', message: '配置文件'}),
        summary: translate({id: 'cobble.settings', message: '统一读取 YAML、XML 和 Properties，支持合并多份配置、替换变量和设置默认值。'}),
        title: translate({id: 'cobble.settings.title', message: '用 YAML 覆盖 Properties 配置'}),
        example: '/docs/guides/configuration#merge',
        code: `var cfg = new DefaultSettings();
cfg.loadStringBody("server.port=8080",
    StreamType.Properties);
cfg.loadStringBody("server:\\n  port: 9090",
    StreamType.Yaml);

System.out.println(cfg.getInteger("server.port"));`,
        output: '9090',
        guides: [
            {to: '/docs/guides/quickstart', label: translate({id: 'cobble.guide.quickstart', message: '读取 YAML'})},
            {to: '/docs/guides/configuration', label: translate({id: 'cobble.guide.configuration', message: '合并配置'})},
            {to: '/docs/guides/setting-env', label: translate({id: 'cobble.guide.setting-env', message: '替换占位符'})},
            {to: '/docs/guides/setting-refresh', label: translate({id: 'cobble.guide.setting-refresh', message: '刷新与重载'})},
        ],
    },
    {
        name: 'cobble-loader',
        section: '/docs/category/loaders',
        label: translate({id: 'cobble.loader.label', message: '加载器'}),
        summary: translate({id: 'cobble.loader', message: '扫描类路径、目录和 JAR 中的资源，按父类或注解查找插件，隔离同名类。'}),
        title: translate({id: 'cobble.loader.title', message: '从 JAR 中查找接口实现类'}),
        example: '/docs/guides/class-loading#load-classes',
        code: `var api = MergedLoader.class;
var url = api.getProtectionDomain()
    .getCodeSource().getLocation();
var file = new File(url.toURI());
try (var jar = new JarResourceLoader(file)) {
    var scan = new CobbleClassScanner(
        api.getClassLoader(), jar);
    String[] packages = {api.getPackageName()};
    var types = scan.getClassSet(packages, api);
    System.out.println(types.stream()
        .map(Class::getSimpleName).sorted().toList());
}`,
        output: '[ImportResourceLoader, MultiResourceLoader]',
        guides: [
            {to: '/docs/guides/resource-loading#scan-jar', label: translate({id: 'cobble.guide.resource-loading', message: '扫描 JAR'})},
            {to: '/docs/guides/class-loading', label: translate({id: 'cobble.guide.class-loading', message: '发现插件'})},
            {to: '/docs/guides/resource-composition#lookup-order', label: translate({id: 'cobble.guide.resource-composition', message: '资源加载顺序'})},
            {to: '/docs/guides/class-isolation', label: translate({id: 'cobble.guide.class-isolation', message: '隔离同名类'})},
        ],
    },
    {
        name: 'cobble-dynamic',
        section: '/docs/category/proxies',
        label: translate({id: 'cobble.dynamic.label', message: '动态代理'}),
        summary: translate({id: 'cobble.dynamic', message: '为接口或已有对象创建代理，拦截方法调用，动态添加接口和属性。'}),
        title: translate({id: 'cobble.dynamic.title', message: '运行时添加 Bean 属性'}),
        example: '/docs/guides/dynamic-properties#example',
        code: `var config = new DynamicConfig();
config.addProperty("title", String.class);
var type = Proxy.buildProxyClass(config);
var book = type.getConstructor().newInstance();

BeanUtils.writeProperty(book, "title", "Cobble");
var title = BeanUtils.readProperty(book, "title");
System.out.println(title);`,
        output: 'Cobble',
        guides: [
            {to: '/docs/guides/dynamic-proxy', label: translate({id: 'cobble.guide.dynamic-proxy', message: '代理已有对象'})},
            {to: '/docs/guides/method-interception', label: translate({id: 'cobble.guide.method-interception', message: '拦截方法调用'})},
            {to: '/docs/guides/dynamic-interfaces', label: translate({id: 'cobble.guide.dynamic-interfaces', message: '添加接口'})},
            {to: '/docs/guides/dynamic-properties', label: translate({id: 'cobble.guide.dynamic-properties', message: '添加动态属性'})},
        ],
    },
    {
        name: 'cobble-schema',
        section: '/docs/category/schema',
        label: translate({id: 'cobble.schema.label', message: '数据结构'}),
        summary: translate({id: 'cobble.schema', message: '用同一份模型遍历 Java 对象、JSON、XML 和 YAML，填充默认值、裁剪字段并校验数据。'}),
        title: translate({id: 'cobble.schema.title', message: '按模型裁剪字段并填充默认值'}),
        example: '/docs/guides/schema-clean#example',
        code: `var user = new Structure("User");
user.addProperty("name", BasicType.STRING);
user.addProperty("role", BasicType.STRING)
    .setDefaultValue("guest");

var input = Map.of("name", "Ada", "debug", true);
var type = new StructureType(user);
var result = TreeTraverser.of(type).visit(input,
    PruneProcessor.prune(), new DefaultProcessor());
System.out.println(result.data());`,
        output: '{name=Ada, role=guest}',
        guides: [
            {to: '/docs/category/schema-model', label: translate({id: 'cobble.guide.schema-model', message: '模型定义'})},
            {to: '/docs/category/schema-construction', label: translate({id: 'cobble.guide.schema-construction', message: 'Schema 转换'})},
            {to: '/docs/category/schema-traversal', label: translate({id: 'cobble.guide.schema-traversal', message: '数据遍历'})},
            {
                to: '/docs/category/schema-processing',
                label: translate({id: 'cobble.guide.schema-processing', message: '数据处理'}),
                paired: {to: '/docs/category/schema-validation', label: translate({id: 'cobble.guide.schema-validation', message: '校验'})},
            },
        ],
    },
];

function Examples() {
    const [selected, select] = useState(modules[0]);
    const [message, setMessage] = useState('');
    async function copy() {
        try {
            await navigator.clipboard.writeText(selected.code);
            setMessage(translate({id: 'cobble.copied', message: '已复制'}));
        } catch {
            setMessage(translate({id: 'cobble.manual', message: '请手动复制'}));
        }
    }

    return <section className={styles.examples} aria-label={translate({id: 'cobble.examples', message: 'Java 示例'})}>
        <div className={styles.tabs}>
            {modules.map(item => <button key={item.name} type="button" aria-pressed={selected === item}
                onClick={() => { select(item); setMessage(''); }}>{item.label}</button>)}
        </div>
        <div className={styles.heading}>
            <h2>{selected.title}</h2>
            <button type="button" onClick={copy} aria-label={translate({id: 'cobble.copy', message: '复制代码'})}>
                <span role="status">{message}</span><IconCopy width={21} height={21} aria-hidden="true"/>
            </button>
        </div>
        <Highlight code={selected.code} language="java" theme={themes.vsLight}>
            {({tokens, getTokenProps}) => <pre tabIndex={0}><code>{tokens.map((line, i) =>
                <React.Fragment key={i}>
                    <span className={styles.line}>
                        {line.map((token, k) => <span key={k} {...getTokenProps({token})}/>)}
                    </span>
                    {i < tokens.length - 1 && '\n'}
                </React.Fragment>
            )}</code></pre>}
        </Highlight>
        <div className={styles.result}>
            <span aria-live="polite">{translate({id: 'cobble.output', message: '输出'})} <samp>{selected.output}</samp></span>
            <Link to={selected.example}>{translate({id: 'cobble.full', message: '完整示例'})}<IconArrow viewBox="0 0 20 20"/></Link>
        </div>
    </section>;
}

function GuideLink({guide: {to, label, paired}}) {
    const arrow = <IconArrow viewBox="0 0 20 20"/>;
    if (!paired) return <Link to={to}>{label}{arrow}</Link>;
    return <span className={styles.linkPair}>
        <Link to={to}>{label}</Link> / <Link to={paired.to}>{paired.label}{arrow}</Link>
    </span>;
}

export default function Home() {
    const mascot = useBaseUrl('/img/projects/cobble.svg');
    const title = translate({id: 'cobble.home.title', message: 'Java 基础工具库'});
    const description = translate({id: 'cobble.home.description', message: '处理数据、读取配置、加载资源、创建动态代理，还能定义数据结构并校验输入。'});
    return <Layout title={title} description={description}>
        <main className={styles.home}>
            <header className={styles.hero}>
                <div className={styles.heroLayout}>
                    <div>
                        <Link className={styles.brand} to="/docs/guides/overview">
                            <img src={mascot} alt="" width="112" height="86"/><span>Cobble</span>
                        </Link>
                        <h1>{translate({id: 'cobble.slogan', message: '让代码更清爽'})}</h1>
                        <p><Translate id="cobble.lead" values={{choice: <strong>{translate({id: 'cobble.choice', message: '按需引入'})}</strong>}}>
                            {'轻量、实用、{choice}的 Java 工具库。'}
                        </Translate></p>
                        <p>{description}</p>
                        <div className={styles.actions}>
                            <Link className="button button--primary" to="/docs/category/getting-started">
                                <Translate id="project.home.quickstart">快速开始</Translate><IconArrow viewBox="0 0 20 20"/>
                            </Link>
                            <Link to="/docs/guides/tool-finder">{translate({id: 'cobble.index', message: '查找索引'})}</Link>
                        </div>
                    </div>
                    <Examples/>
                </div>
            </header>
            <section className={styles.topics} aria-labelledby="cobble-modules">
                <h2 id="cobble-modules">{translate({id: 'cobble.modules.title', message: '按需引入'})}</h2>
                <p>{translate({id: 'cobble.modules.intro', message: '选择模块，查看依赖和使用示例。'})}</p>
                {modules.map(item => <article key={item.name}>
                    <div>
                        <h3><Link to={item.section}>{item.label}</Link></h3>
                        <p>{item.summary}</p>
                    </div>
                    <Link className={styles.artifact} to={item.section + '#dependency'}>{item.name}</Link>
                    <div className={styles.links}>
                        {item.guides.map(guide => <GuideLink key={guide.to} guide={guide}/>)}
                    </div>
                </article>)}
            </section>
            <section className={styles.participation} aria-labelledby="participation-title">
                <div className="container">
                    <Community>
                        <div className={styles.participationHeading}>
                            <h2 id="participation-title"><Translate id="project.community.title">加入社区</Translate></h2>
                            <a className={styles.licenseBadge} href="https://www.apache.org/licenses/LICENSE-2.0.html"
                               target="_blank" rel="noopener noreferrer" aria-label="Apache License 2.0">
                                <LicenseBadge aria-hidden="true" focusable="false" />
                            </a>
                        </div>
                        <p><Translate id="project.community.description">交流使用经验、反馈问题，参与 Cobble 的改进。</Translate></p>
                    </Community>
                </div>
            </section>
        </main>
    </Layout>;
}
