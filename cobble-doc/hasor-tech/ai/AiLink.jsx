// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import React from 'react';
import Link from '@docusaurus/Link';
import useDocusaurusContext from '@docusaurus/useDocusaurusContext';
import {ecosystemUrl, portalUrl, siteBaseUrl} from '../routes';
import styles from './link.module.css';

export function Sparkles() {
    return <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor" aria-hidden="true">
        <path d="M10 4Q11.5 12 19 13.5Q11.5 15 10 23Q8.5 15 1 13.5Q8.5 12 10 4ZM18 0Q19 4.5 23 5.5Q19 6.5 18 11Q17 6.5 13 5.5Q17 4.5 18 0Z"/>
    </svg>;
}

export default function AiLink() {
    const {i18n, siteConfig} = useDocusaurusContext();
    const {ecosystemSite, ecosystemOrigins} = siteConfig.customFields;
    const en = i18n.currentLocale === 'en';
    const label = en ? 'AI guide' : 'AI 使用指南';
    const destination = ecosystemSite === 'www' ? {to: '/ai/', isNavLink: true} : {
        href: ecosystemUrl(portalUrl + siteBaseUrl('www', en) + 'ai/', ecosystemOrigins),
        target: '_self',
    };
    return <Link {...destination} className={styles.link} title={label} aria-label={label}>
        <Sparkles />AI
    </Link>;
}
