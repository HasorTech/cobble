// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
const {existsSync, readFileSync} = require('node:fs');
const path = require('node:path');

function isChineseOnly(siteDir, source) {
    const local = source.replace(/^@site\/docs\/(cn|en)\//, '');
    if (local === source) return false;
    const translated = path.join(siteDir, 'docs/en', local);
    if (!existsSync(translated)) return true;
    // Some historical files have an English heading but identical Chinese text.
    const body = text => text.replace(/^---\r?\n[^]*?\n---\s*/, '').replace(/^# .*/gm, '').trim();
    const english = readFileSync(translated, 'utf8');
    if (/^language: zh-cn$/m.test(english.split('---', 2)[1] ?? '')) return true;
    const original = path.join(siteDir, 'docs/cn', local);
    return /\p{Script=Han}/u.test(english) && existsSync(original) && body(english) === body(readFileSync(original, 'utf8'));
}

// A locale may reuse the Chinese source. Keep the route usable for navigation
// without advertising a second translation to crawlers.
module.exports = function seo({siteDir, siteConfig}) {
    return {
        name: 'hasor-seo',
        configureWebpack(config, isServer) {
            // Docusaurus serves UTF-8 HTML and scripts. Keep localized labels in
            // UTF-8 instead of doubling their size with ASCII escape sequences.
            if (!isServer) {
                for (const plugin of config.optimization?.minimizer ?? []) {
                    const output = plugin.options?.minimizer?.options?.output;
                    if (output?.ascii_only === true) output.ascii_only = false;
                }
            }
            return {};
        },
        allContentLoaded({allContent, actions}) {
            const versions = allContent['docusaurus-plugin-content-docs']?.default.loadedVersions ?? [];
            const posts = allContent['docusaurus-plugin-content-blog']?.default.blogPosts ?? [];
            const pages = [...versions.flatMap(version => version.docs), ...posts.map(post => post.metadata)];
            const chineseOnly = pages.filter(({source}) => isChineseOnly(siteDir, source));
            const counts = new Map();
            for (const {description} of pages) counts.set(description, (counts.get(description) ?? 0) + 1);
            actions.setGlobalData({
                repeated: pages.filter(page => counts.get(page.description) > 1).map(page => page.permalink),
                chineseOnly: chineseOnly.map(page => page.permalink.slice(siteConfig.baseUrl.length).replace(/\/$/, '')),
            });
        },
    };
};

module.exports.isChineseOnly = isChineseOnly;

// The first heading in the release notes is often just "Changes". Use the
// first substantive change instead, leaving author descriptions untouched.
module.exports.withSummary = parse => async params => {
    const parsed = await (parse ?? params.defaultParseFrontMatter)(params);
    const {frontMatter, content} = parsed;
    if (!params.filePath.includes('docusaurus-plugin-content-docs')) return parsed;
    if (frontMatter.description) {
        // Keep authored introductions and release histories free of duplicate summaries.
        const plain = value => value.replace(/[^\p{L}\p{N}]/gu, '').toLowerCase();
        const intro = plain(content.slice(0, 800));
        const lead = plain(frontMatter.description);
        if (lead.length < 12 || intro.includes(lead.slice(0, 32)) || /[\\/]releases[\\/]/.test(params.filePath)) {
            frontMatter.omitLead = true;
        }
        return parsed;
    }
    const summary = content.replace(/^```[^]*?^```[^\n]*/gm, '').split('\n')
        .map(line => line.trim().replace(/^[-*+]\s+/, '').replace(/\[([^\]]+)\]\([^)]+\)/g, '$1')
            .replace(/<br\s*\/?>/gi, ' ').replace(/[`*]/g, '').trim())
        .find(line => !/^(?:[#|<!{>]|:::|import |export )/.test(line) && line.length >= 12);
    if (summary) {
        frontMatter.omitLead = true;
        frontMatter.description = summary.length <= 175 ? summary
            : summary.slice(0, 172).replace(/\s+[A-Za-z]{1,20}$/, '') + '…';
    }
    return parsed;
};
