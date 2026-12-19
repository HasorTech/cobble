// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import React from 'react';
import useRouteContext from '@docusaurus/useRouteContext';
import Head from '@docusaurus/Head';
import {useLocation} from '@docusaurus/router';
import useDocusaurusContext from '@docusaurus/useDocusaurusContext';
import Layout from '@theme-original/Layout';
import seo from '@site/hasor-tech/seo.json';
import projects from '@site/hasor-tech/projects.json';
import {publisher, projectEntity} from '@site/hasor-tech/seo/entities';

export default function SiteLayout(props) {
    const {siteConfig, i18n: {currentLocale}} = useDocusaurusContext();
    const english = currentLocale === 'en';
    const {pathname} = useLocation();
    const route = pathname.slice(siteConfig.baseUrl.length).replace(/\/$/, '');
    const home = !route || seo.homeAliases?.includes(route);
    const search = route === 'search';
    const missing = useRouteContext().plugin.name === 'native';
    if (!home && !search && !missing) return <Layout {...props} />;

    const [title, description] = home ? seo[currentLocale]
        : search ? [english ? 'Search documentation and articles' : '搜索技术文档与文章',
            english ? `Search ${seo.name} by topic or API name.` : `按技术主题或 API 名称搜索 ${seo.name} 的内容。`]
        : [english ? 'Page not found' : '页面未找到，请检查访问地址',
            english ? `Return to the ${seo.name} home page to find a working link.` : `请返回 ${seo.name} 首页查找有效链接。`];
    const name = `${title} | ${seo.name}`;
    const url = siteConfig.url + siteConfig.baseUrl;
    const data = {
        '@context': 'https://schema.org', '@type': 'WebSite', name: seo.name, url,
        '@id': url + '#website', description, inLanguage: currentLocale, publisher,
        about: seo.source ? projectEntity({...seo, id: siteConfig.customFields.ecosystemSite})
            : projects.map(projectEntity),
    };
    return <>
        <Layout {...props} title={undefined} description={description} />
        <Head>
            <title>{name}</title>
            <meta property="og:title" content={name} />
            {home && <script type="application/ld+json">{JSON.stringify(data).replace(/</g, '\\u003c')}</script>}
        </Head>
    </>;
}
