import React from 'react';
import Link from '@docusaurus/Link';
import {useCurrentSidebarCategory} from '@docusaurus/plugin-content-docs/client';

export default function GuideTopics() {
    const {items} = useCurrentSidebarCategory();
    return <ul className="guide-topics">
        {items.map(item => <li key={item.href}><Link to={item.href}>{item.label}</Link></li>)}
    </ul>;
}
