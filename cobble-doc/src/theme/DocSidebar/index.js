import React, {useMemo} from 'react';
import DocSidebar from '@theme-original/DocSidebar';
import {useDocsSidebar} from '@docusaurus/plugin-content-docs/client';

// Number only the rendered guide sidebar. Breadcrumbs and page titles keep their original labels.
function numberGuides(groups) {
    return groups.map((group, i) => ({
        ...group,
        label: `${i + 1}. ${group.label}`,
        items: group.items.map((item, j) => ({
            ...item,
            label: `${i + 1}.${j + 1} ${item.label}`,
        })),
    }));
}

export default function GuideSidebar({sidebar, ...props}) {
    const name = useDocsSidebar()?.name;
    const items = useMemo(() => name === 'guides' ? numberGuides(sidebar) : sidebar, [name, sidebar]);
    return <DocSidebar {...props} sidebar={items} />;
}
