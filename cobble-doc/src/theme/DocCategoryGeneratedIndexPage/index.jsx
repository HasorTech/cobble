// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import React from 'react';
import useDocusaurusContext from '@docusaurus/useDocusaurusContext';
import {useCurrentSidebarCategory} from '@docusaurus/plugin-content-docs/client';
import Category from '@theme-original/DocCategoryGeneratedIndexPage';
import {DocumentHead} from '@theme/DocItem/Metadata';
import seo from '@site/hasor-tech/seo.json';

export default function CategoryPage(props) {
    const {i18n: {currentLocale}} = useDocusaurusContext();
    const {categoryGeneratedIndex: page} = props;
    const topics = useCurrentSidebarCategory().items.map(item => item.label?.replace(/^\d+(?:\.\d+)*\.?\s+/, ''))
        .filter(Boolean).slice(0, 5);
    const keywords = [...new Set([seo.name, page.title, ...topics])];
    const description = page.description || (topics.length ? currentLocale === 'en'
        ? `${seo.name} guides for ${page.title} — ${topics.join(', ')}.`
        : `${seo.name}「${page.title}」指南，按主题查阅${topics.join('、')}。`
        : undefined);
    return <>
        <Category {...props} />
        <DocumentHead page={{...page, description}} keywords={keywords} collection />
    </>;
}
