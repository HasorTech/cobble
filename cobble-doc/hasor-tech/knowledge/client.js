// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import siteConfig from '@generated/docusaurus.config';
import globalData from '@generated/globalData';
import i18n from '@generated/i18n';

// Tools live for one Document, including all client-side route transitions.
// React can remount page metadata during hydration, so register outside React.
if (typeof document !== 'undefined' && document.modelContext?.registerTool) {
    const context = document.modelContext;
    const controller = new AbortController();
    const registration = import('./runtime.mjs').then(async ({createTools}) => {
        // A dev server hosts one language. Published sites share the deployment's root catalog.
        const {mount} = globalData['hasor-knowledge'].default;
        const base = process.env.NODE_ENV === 'development' ? siteConfig.baseUrl : mount;
        const tools = createTools({
            baseUrl: new URL(base + 'knowledge/', location.origin).href,
            project: siteConfig.customFields.ecosystemSite,
            language: i18n.currentLocale === 'en' ? 'en' : 'zh',
        });
        await Promise.all(tools.map(tool => context.registerTool(tool, {signal: controller.signal})));
    }).catch(error => {
        controller.abort();
        console.warn('Unable to register documentation tools', error);
    });
    context.waitForToolsUntil?.(registration);
}
