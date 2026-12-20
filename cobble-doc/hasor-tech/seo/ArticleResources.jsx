// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import React from 'react';
import useDocusaurusContext from '@docusaurus/useDocusaurusContext';
import {usePluginData} from '@docusaurus/useGlobalData';
import styles from './article.module.css';
import {relatedGuides} from './related';

export default function ArticleResources({page}) {
    const {siteConfig, i18n} = useDocusaurusContext();
    const {ecosystemSite, ecosystemOrigins} = siteConfig.customFields;
    const en = i18n.currentLocale === 'en';
    const links = relatedGuides(page.frontMatter.related, ecosystemSite, en, page.source, ecosystemOrigins);
    if (!links.length) return null;
    return <nav className="margin-top--lg" aria-label={en ? 'Article resources' : '文章资源'} data-article-resources="">
        <strong>{en ? 'Related guides' : '相关指南'}</strong>
        <ul>{links.map(({url, title}) => <li key={url}><a href={url}>{title}</a></li>)}</ul>
    </nav>;
}

export function ArticleMeta({permalink}) {
    const {siteConfig, i18n} = useDocusaurusContext();
    const {modified} = usePluginData('hasor-knowledge');
    const path = permalink.replace(/\/$/, '');
    const time = modified?.[path] ?? modified?.[path + '/'];
    if (!time) return null;
    const date = new Date(time).toISOString();
    const en = i18n.currentLocale === 'en';
    const route = path.slice(siteConfig.baseUrl.length);
    const markdown = siteConfig.baseUrl + 'knowledge/markdown/' + route + '.md';
    const updated = en ? 'Last updated' : '最后更新';
    const source = en ? 'Read Markdown source' : '阅读 Markdown 原文';
    return <div className={styles.meta} data-article-meta="">
        <time dateTime={date} title={updated} aria-label={updated + " " + date.slice(0, 10)}>
            <svg aria-hidden="true" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round">
                <circle cx="12" cy="12" r="9.5" />
                <path d="M12 6v6l4 2" />
            </svg>
            {date.slice(0, 10)}
        </time>
        <a href={markdown} type="text/markdown" title={source} aria-label={source}>
            <svg aria-hidden="true" width="20" height="15" viewBox="0 0 24 18" fill="currentColor">
                <rect x="1" y="1.5" width="22" height="15" rx="2" fill="none" stroke="currentColor" strokeWidth="1.5" />
                <path d="M4 13V5h2.3L9 8.6 11.7 5H14v8h-2.3V8.6L9 12 6.3 8.6V13zM17 5h2v4h2l-3 4-3-4h2z" />
            </svg>
            {en ? 'Source' : '原文'}
        </a>
    </div>;
}
