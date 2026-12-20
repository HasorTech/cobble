// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import React from 'react';
import {useLocation} from '@docusaurus/router';
import Breadcrumbs from '@theme-original/DocBreadcrumbs';
import {ArticleMeta} from '@site/hasor-tech/seo/ArticleResources';
import styles from '@site/hasor-tech/seo/article.module.css';

export default function DocBreadcrumbs(props) {
    // Generated category pages also render breadcrumbs, outside the DocProvider.
    const {pathname} = useLocation();
    return <div className={styles.row}>
        <Breadcrumbs {...props} />
        <ArticleMeta permalink={pathname} />
    </div>;
}
