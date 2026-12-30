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
        summary: translate({id: 'cobble.lang', message: '字符串、集合、类型转换和国际化。'}),
        title: translate({id: 'cobble.lang.title', message: '判断空白字符串'}),
        code: `String s = "   ";
boolean empty = StringUtils.isEmpty(s);
boolean blank = StringUtils.isBlank(s);
System.out.println(empty + ", " + blank);`,
        output: 'false, true',
        guides: [
            {to: '/docs/guides/strings', label: translate({id: 'cobble.guide.strings', message: '判断空白字符串'})},
            {to: '/docs/category/conversion', label: translate({id: 'cobble.guide.conversion', message: '类型转换'})},
            {to: '/docs/category/i18n', label: translate({id: 'cobble.guide.i18n', message: '国际化'})},
        ],
    },
    {
        name: 'cobble-settings',
        section: '/docs/category/settings',
        label: translate({id: 'cobble.settings.label', message: '配置文件'}),
        summary: translate({id: 'cobble.settings', message: '统一读取 Properties、XML 和 YAML 配置。'}),
        title: translate({id: 'cobble.settings.title', message: '读取 YAML 配置'}),
        code: `var cfg = new DefaultSettings("app.yaml");
String name = cfg.getString("app.name", "demo");
int port = cfg.getInteger("app.port", 8080);
System.out.println(name + ":" + port);`,
        output: 'orders:8080',
        guides: [
            {to: '/docs/guides/quickstart', label: translate({id: 'cobble.guide.quickstart', message: '读取 YAML 配置'})},
            {to: '/docs/guides/configuration', label: translate({id: 'cobble.guide.configuration', message: '配置合并'})},
            {to: '/docs/guides/setting-refresh', label: translate({id: 'cobble.guide.setting-refresh', message: '运行时刷新'})},
        ],
    },
    {
        name: 'cobble-loader',
        section: '/docs/category/loaders',
        label: translate({id: 'cobble.loader.label', message: '加载器'}),
        summary: translate({id: 'cobble.loader', message: '资源扫描与加载、加载器编排和类隔离。'}),
        title: translate({id: 'cobble.loader.title', message: '扫描 JAR 中的配置文件'}),
        code: `var paths = loader.scanResources(
    MatchType.Suffix, ScanEvent::getName,
    new String[] { ".properties" });
System.out.println(paths);`,
        output: '[db/app.properties]',
        guides: [
            {to: '/docs/guides/resource-loading#scan-jar', label: translate({id: 'cobble.guide.resource-loading', message: '扫描 JAR'})},
            {to: '/docs/guides/class-isolation', label: translate({id: 'cobble.guide.class-isolation', message: '类隔离'})},
        ],
    },
    {
        name: 'cobble-dynamic',
        section: '/docs/category/proxies',
        label: translate({id: 'cobble.dynamic.label', message: '动态代理'}),
        summary: translate({id: 'cobble.dynamic', message: '基于 ASM 的动态代理与方法拦截。'}),
        title: translate({id: 'cobble.dynamic.title', message: '拦截订单查询'}),
        code: `Orders proxy = Proxy.newProxyInstance(target,
    m -> m.getName().equals("find"),
    call -> "[found] " + call.proceed());
System.out.println(proxy.find(12));`,
        output: '[found] east order 12',
        guides: [
            {to: '/docs/guides/dynamic-proxy', label: translate({id: 'cobble.guide.dynamic-proxy', message: '对象代理'})},
            {to: '/docs/guides/method-interception', label: translate({id: 'cobble.guide.method-interception', message: '方法拦截'})},
        ],
    },
    {
        name: 'cobble-schema',
        section: '/docs/category/schema',
        label: translate({id: 'cobble.schema.label', message: '数据结构'}),
        summary: translate({id: 'cobble.schema', message: '构建结构模型，遍历数据，填充默认值、裁剪字段和校验数据。'}),
        title: translate({id: 'cobble.schema.title', message: '定位不合格的订单数量'}),
        code: `var schema = JsonSchemaProvider.read("""
    {"type":"array",
     "items":{"minimum":1}}
    """);
var check = ValidateProcessor.validate();
var result = JsonTraverser.of(schema)
    .visit("[3,0,2]", check);
var error = result.firstError();
if (error != null) {
    System.out.println(error.path());
}`,
        output: '/1',
        guides: [
            {to: '/docs/guides/schema-quickstart', label: translate({id: 'cobble.guide.schema-quickstart', message: '校验 JSON'})},
            {to: '/docs/category/schema-construction', label: translate({id: 'cobble.guide.schema-construction', message: '构建结构'})},
            {to: '/docs/guides/schema-clean', label: translate({id: 'cobble.guide.schema-clean', message: '组合处理器'})},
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
            <Link to={selected.guides[0].to}>{translate({id: 'cobble.full', message: '完整示例'})}<IconArrow viewBox="0 0 20 20"/></Link>
        </div>
    </section>;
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
                        {item.guides.map(guide => <Link key={guide.to} to={guide.to}>{guide.label}<IconArrow viewBox="0 0 20 20"/></Link>)}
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
