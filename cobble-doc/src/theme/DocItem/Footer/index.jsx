// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import React from 'react';
import {useDoc} from '@docusaurus/plugin-content-docs/client';
import ArticleResources from '@site/hasor-tech/seo/ArticleResources';
import Footer from '@theme-original/DocItem/Footer';

export default function DocFooter(props) {
    const {metadata} = useDoc();
    return <>
        {!metadata.unlisted && <ArticleResources page={metadata} />}
        <Footer {...props} />
    </>;
}
