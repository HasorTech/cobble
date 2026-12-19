// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import React from 'react';
import {PageMetadata} from '@docusaurus/theme-common';
import useDocusaurusContext from '@docusaurus/useDocusaurusContext';
import {useDoc, useSidebarBreadcrumbs} from '@docusaurus/plugin-content-docs/client';
import {usePluginData} from '@docusaurus/useGlobalData';
import {useAlternatePageUtils} from '@docusaurus/theme-common/internal';
import seo from '@site/hasor-tech/seo.json';
import {publisher, projectEntity} from '@site/hasor-tech/seo/entities';

export function DocumentHead({page, image, keywords, collection = false}) {
    const {siteConfig, i18n} = useDocusaurusContext();
    const {chineseOnly, repeated} = usePluginData('hasor-seo');
    const time = usePluginData('hasor-knowledge').modified?.[page.permalink];
    const modified = time ? new Date(time).toISOString() : undefined;
    const route = page.permalink.slice(siteConfig.baseUrl.length).replace(/\/$/, '');
    const locale = chineseOnly.includes(route) ? 'zh-cn' : i18n.currentLocale;
    const {createUrl} = useAlternatePageUtils();
    const english = locale === 'en';
    const crumbs = useSidebarBreadcrumbs() ?? [];
    const clean = label => label.replace(/^\d+(?:\.\d+)*\.?\s+/, '').trim();
    const subject = clean(page.title);
    const parents = crumbs.slice(0, -1).map(item => clean(item.label)).filter(label => !subject.includes(label));
    const release = /^v\d+\./.test(subject);
    const section = release ? (english ? 'Release notes' : '版本更新记录') : parents.at(-1);
    const [group, driver] = (page.id || '').split('/');
    const database = seo.databases?.[driver];
    const context = database && ['features', 'drivers'].includes(group)
        ? database + (group === 'drivers' ? ' JDBC' : '') : section;
    const qualified = context && !subject.includes(context) ? `${context} · ${subject}` : subject;
    const topic = qualified.length + seo.name.length > 64 && !database ? subject : qualified;
    const guide = english ? 'Developer Guide' : '技术开发指南';
    const suffix = topic.length + seo.name.length < 15 ? `${seo.name} ${guide}` : seo.name;
    const title = `${topic} | ${suffix}`;
    const summary = page.description?.trim();
    const needsTopic = repeated.includes(page.permalink) || !keywords && summary?.length < (english ? 42 : 20);
    const text = !summary
        ? (english ? `Browse ${seo.name} documentation for ${topic}, including related guides and reference pages.`
            : `浏览 ${seo.name} 的「${topic}」文档，查看相关主题、使用说明和参考资料。`)
        : needsTopic ? `${seo.name} · ${topic} — ${summary}` : summary;
    const description = text.length > 175 ? text.slice(0, 172).replace(/\s+[A-Za-z]{1,20}$/, '') + '…' : text;
    const url = createUrl({locale, fullyQualified: true});
    const data = {
        '@context': 'https://schema.org', '@type': collection ? 'CollectionPage' : 'TechArticle',
        '@id': url + (collection ? '#collection' : '#article'),
        name: topic, headline: topic, description, url, inLanguage: locale,
        keywords, publisher, dateModified: modified,
        isPartOf: {'@type': 'WebSite', '@id': siteConfig.url + siteConfig.baseUrl + '#website'},
        ...(!collection && {mainEntityOfPage: url, author: publisher}),
        about: projectEntity({...seo, id: siteConfig.customFields.ecosystemSite}),
    };
    const faq = !collection && route.split('/').includes('faq') && /[?？]$/.test(subject) &&
        page.frontMatter?.description && !page.frontMatter.omitLead && !page.frontMatter.hide_title;
    if (faq) data.subjectOf = {
        '@type': 'FAQPage', '@id': url + '#faq', url, inLanguage: locale,
        mainEntity: [{'@type': 'Question', name: subject,
            acceptedAnswer: {'@type': 'Answer', text: page.frontMatter.description}}],
    };
    return <PageMetadata description={description} keywords={keywords} image={image}>
        {!collection && locale === i18n.currentLocale && <link rel="alternate" type="text/markdown"
            href={siteConfig.url + siteConfig.baseUrl + 'knowledge/markdown/' + route + '.md'} />}
        <title>{title}</title>
        <meta property="og:title" content={title} />
        <meta property="og:type" content={collection ? 'website' : 'article'} />
        {!collection && modified && <meta property="article:modified_time" content={modified} />}
        <script type="application/ld+json">{JSON.stringify(data).replace(/</g, '\\u003c')}</script>
    </PageMetadata>;
}

export default function DocMetadata() {
    const {metadata, assets, frontMatter} = useDoc();
    return <DocumentHead page={metadata} keywords={frontMatter.keywords} image={assets.image ?? frontMatter.image} />;
}
