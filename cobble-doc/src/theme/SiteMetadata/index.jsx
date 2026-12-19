// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import React from 'react';
import Head from '@docusaurus/Head';
import {useLocation} from '@docusaurus/router';
import {usePluginData} from '@docusaurus/useGlobalData';
import useDocusaurusContext from '@docusaurus/useDocusaurusContext';
import {PageMetadata, useThemeConfig} from '@docusaurus/theme-common';
import {DEFAULT_SEARCH_TAG, useAlternatePageUtils} from '@docusaurus/theme-common/internal';
import SearchMetadata from '@theme/SearchMetadata';
import seo from '@site/hasor-tech/seo.json';

export default function SiteMetadata() {
    const {siteConfig, i18n: {currentLocale, defaultLocale, localeConfigs}} = useDocusaurusContext();
    const {pathname} = useLocation();
    const {createUrl} = useAlternatePageUtils();
    const {metadata, image} = useThemeConfig();
    const {chineseOnly} = usePluginData('hasor-seo');
    const route = pathname.slice(siteConfig.baseUrl.length).replace(/\/$/, '');
    const translated = !chineseOnly.includes(route);
    const locale = translated ? currentLocale : defaultLocale;
    const url = locale => createUrl({locale, fullyQualified: true});
    const alias = seo.homeAliases?.includes(route);
    const canonical = alias ? siteConfig.url + siteConfig.baseUrl : route === '404.html' ? siteConfig.url + siteConfig.baseUrl + route : url(locale);
    const utility = alias || ['search', '404.html', 'markdown-page'].includes(route);
    const localized = Object.keys(localeConfigs).filter(key => translated || key === defaultLocale);
    const ogLocale = key => key === 'en' ? 'en_US' : 'zh_CN';

    return <>
        <Head>
            <body />
            <meta name="twitter:card" content="summary_large_image" />
            <meta property="og:site_name" content={seo.name} />
            <meta property="og:type" content="website" />
            <meta property="og:url" content={canonical} />
            <meta property="og:locale" content={ogLocale(locale)} />
            <link rel="canonical" href={canonical} />
            {!utility && localized.map(key =>
                <link key={key} rel="alternate" hrefLang={localeConfigs[key].htmlLang} href={url(key)} />)}
            {!utility && <link rel="alternate" hrefLang="x-default" href={url(defaultLocale)} />}
            {translated && !utility && <meta property="og:locale:alternate" content={ogLocale(currentLocale === 'en' ? defaultLocale : 'en')} />}
            {(utility || currentLocale !== locale) && <meta name="robots" content="noindex, follow" />}
            {currentLocale !== locale && <html lang={localeConfigs[locale].htmlLang} />}
        </Head>
        {image && <PageMetadata image={image} />}
        <SearchMetadata tag={DEFAULT_SEARCH_TAG} locale={currentLocale} />
        <Head>
            {metadata.filter(item => item.name !== 'keywords').map((item, index) => <meta key={index} {...item} />)}
            <meta name="keywords" content={[seo.name, ...seo[locale][0].split(/、|, | 与 | and /)].join(', ')} />
        </Head>
    </>;
}
