import React from 'react';
import Head from '@docusaurus/Head';
import useDocusaurusContext from '@docusaurus/useDocusaurusContext';
import {useBreadcrumbsStructuredData} from '@docusaurus/plugin-content-docs/client';

export default function BreadcrumbsStructuredData({breadcrumbs}) {
    const {siteConfig} = useDocusaurusContext();
    // Include the localized home link shown by DocBreadcrumbs in the JSON-LD too.
    const data = useBreadcrumbsStructuredData({
        breadcrumbs: [{label: siteConfig.title, href: siteConfig.baseUrl}, ...breadcrumbs],
    });
    for (const entry of data.itemListElement) {
        if (siteConfig.trailingSlash && !entry.item.endsWith('/')) entry.item += '/';
    }
    return <Head>
        <script type="application/ld+json">{JSON.stringify(data).replace(/</g, '\\u003c')}</script>
    </Head>;
}
