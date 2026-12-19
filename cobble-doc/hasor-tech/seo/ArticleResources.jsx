// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import React from 'react';
import useDocusaurusContext from '@docusaurus/useDocusaurusContext';
import projects from '@site/hasor-tech/projects.json';
import {ecosystemUrl, projectUrl} from '@site/hasor-tech/routes';

// Editorial connections between documented capabilities. These links do
// not participate in search scoring or add text to the indexed article.
const topics = [
    [/依赖注入|dependency injection|\bioc\b/i, 'hasor', '/docs/guides/core/ioc/', '依赖注入', 'Dependency injection'],
    [/\b(?:sql|jdbc)\b|数据库|数据源|data source/i, 'dataql', '/docs/sql/execute', '执行 SQL', 'SQL execution'],
    [/\b(?:sql|jdbc)\b|数据库|数据源|data source/i, 'dbvisitor', '/docs/guides/overview', '数据库访问', 'Database access'],
    [/\bdataql\b|发布接口|publish an api/i, 'dataway', '/docs/quickstart', '发布 API', 'Publish an API'],
    [/\b(?:http|nhttp|websocket)\b/i, 'neta', '/docs/guides/protocol/http/', 'HTTP 协议', 'HTTP protocol'],
    [/\b(?:http|websocket)\b/i, 'nhttp', '/docs/guides/quickstart/', 'HTTP 服务', 'HTTP services'],
    [/\b(?:rpc|meteor)\b|远程调用|remote calls/i, 'meteor', '/docs/guides/quick-start/', 'RPC 入门', 'RPC quick start'],
    [/配置文件|configuration file|\byaml\b/i, 'cobble', '/docs/guides/configuration/', '读取配置', 'Read configuration'],
];

export default function ArticleResources({page, subject}) {
    const {siteConfig, i18n} = useDocusaurusContext();
    const {ecosystemSite, ecosystemOrigins} = siteConfig.customFields;
    const en = i18n.currentLocale === 'en';
    const route = page.permalink.slice(siteConfig.baseUrl.length).replace(/\/$/, '');
    const text = page.title + ' ' + page.description;
    const links = new Map();
    function add(id, path, label) {
        if (id === ecosystemSite || links.has(id)) return;
        const project = projects.find(p => p.id === id);
        if (!project) return;
        const href = ecosystemUrl(projectUrl(project, en, path), ecosystemOrigins);
        links.set(id, <li key={id}><a href={href}>{project.name} · {label}</a></li>);
    }
    if (subject) add(subject, undefined, en ? 'Documentation' : '项目文档');
    if (!route.includes('/releases/')) {
        for (const [pattern, id, path, cn, english] of topics) {
            if (pattern.test(text)) add(id, path, en ? english : cn);
        }
    }
    const markdown = siteConfig.baseUrl + 'knowledge/markdown/' + route + '.md';
    return <nav className="margin-top--lg" aria-label={en ? 'Article resources' : '文章资源'} data-article-resources="">
        <a href={markdown}>{en ? 'Read as Markdown' : '阅读 Markdown 原文'}</a>
        {links.size > 0 && <><strong className="margin-left--md">{en ? 'Related guides' : '相关指南'}</strong>
            <ul>{[...links.values()].slice(0, 2)}</ul></>}
    </nav>;
}
