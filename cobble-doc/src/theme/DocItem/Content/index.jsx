// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import React from 'react';
import useDocusaurusContext from '@docusaurus/useDocusaurusContext';
import {useDoc} from '@docusaurus/plugin-content-docs/client';
import {MDXProvider} from '@mdx-js/react';
import components from '@theme/MDXComponents';
import Content from '@theme-original/DocItem/Content';

export default function DocContent({children, ...props}) {
    const {i18n: {currentLocale}} = useDocusaurusContext();
    const {metadata, contentTitle, frontMatter} = useDoc();
    const fallback = currentLocale === 'en' && metadata.source.startsWith('@site/docs/cn/');
    const summary = !frontMatter.hide_title && !frontMatter.omitLead && frontMatter.description;
    const lead = summary && <p data-article-lead="">{summary}</p>;
    // A Markdown H1 belongs to the MDX subtree. Synthetic titles are
    // rendered by the theme immediately before the document children.
    const withLead = props => <><components.h1 {...props} />{lead}</>;
    const body = <Content {...props}>
        {contentTitle && lead
            ? <MDXProvider components={{h1: withLead}}>{children}</MDXProvider>
            : <>{lead}{children}</>}
    </Content>;
    return fallback ? <>
        <p className="alert alert--info">This page is available in Simplified Chinese.</p>
        <div lang="zh-CN">{body}</div>
    </> : body;
}
