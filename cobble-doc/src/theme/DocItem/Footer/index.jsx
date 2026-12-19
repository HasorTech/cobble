// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import React from 'react';
import {useDoc} from '@docusaurus/plugin-content-docs/client';
import {usePluginData} from '@docusaurus/useGlobalData';
import useDocusaurusContext from '@docusaurus/useDocusaurusContext';
import ArticleResources from '@site/hasor-tech/seo/ArticleResources';
import Footer from '@theme-original/DocItem/Footer';

export default function DocFooter(props) {
    const {metadata} = useDoc();
    const {i18n} = useDocusaurusContext();
    const time = usePluginData('hasor-knowledge').modified?.[metadata.permalink];
    const modified = time ? new Date(time).toISOString() : undefined;
    return <>
        {modified && !metadata.lastUpdatedAt && <p className="margin-top--lg margin-bottom--none">
            <small>{i18n.currentLocale === 'en' ? 'Last updated' : '最后更新'}{' '}
                <time dateTime={modified}>{modified.slice(0, 10)}</time>
            </small>
        </p>}
        {!metadata.unlisted && <ArticleResources page={metadata} />}
        <Footer {...props} />
    </>;
}
