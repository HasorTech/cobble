// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import React from 'react';
import useDocusaurusContext from '@docusaurus/useDocusaurusContext';
import {relatedGuides} from './related';

export default function ArticleResources({page}) {
    const {siteConfig, i18n} = useDocusaurusContext();
    const {ecosystemSite, ecosystemOrigins} = siteConfig.customFields;
    const en = i18n.currentLocale === 'en';
    const route = page.permalink.slice(siteConfig.baseUrl.length).replace(/\/$/, '');
    const links = relatedGuides(page.frontMatter.related, ecosystemSite, en, page.source, ecosystemOrigins);
    const markdown = siteConfig.baseUrl + 'knowledge/markdown/' + route + '.md';
    return <nav className="margin-top--lg" aria-label={en ? 'Article resources' : '文章资源'} data-article-resources="">
        <a href={markdown}>{en ? 'Read as Markdown' : '阅读 Markdown 原文'}</a>
        {links.length > 0 && <>
            <strong className="margin-left--md">{en ? 'Related guides' : '相关指南'}</strong>
            <ul>{links.map(({url, title}) => <li key={url}><a href={url}>{title}</a></li>)}</ul>
        </>}
    </nav>;
}
