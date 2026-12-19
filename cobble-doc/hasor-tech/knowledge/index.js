// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
const {existsSync} = require('node:fs');
const {mkdir, readFile, writeFile} = require('node:fs/promises');
const path = require('node:path');
const {load} = require('cheerio');
const {publicationDates} = require('./dates');
const {extractDocument, releaseTag} = require('./markdown');
const {buildJavaIndex, javaVersions} = require('./java');
const projects = require('../projects.json');
const {portalUrl, projectHomeUrl, siteBaseUrl, ecosystemUrl} = require('../routes');
const seo = require('../seo.json');
const {relatedGuides} = require('../seo/related');

async function writeJson(directory, file, data) {
    await writeFile(path.join(directory, file), JSON.stringify(data) + '\n');
}

// Paths are relative to the site's origin, so production artifacts also work on a local mirror.
function sources({site, mount, mode}) {
    const all = [{id: 'www', name: 'Hasor Tech'}, ...projects];
    return all.filter(p => (site === 'www' && mode === 'portal') || p.id === site).map(({id, name, source}) => {
        const prefix = mode === 'portal' && id !== 'www' ? id + '/' : '';
        return {id, name, source, zh: mount + 'cn/' + prefix, en: mount + 'en/' + prefix};
    });
}

async function renderedDocument(outDir, route, page) {
    const file = path.join(outDir, route, 'index.html');
    const html = (await readFile(file, 'utf8')).replaceAll('\0', '');
    if (!html.trimEnd().endsWith('</html>')) throw new Error('Incomplete HTML ' + file);
    const $ = load(html);
    if (/\bnoindex\b/i.test($('meta[name=robots]').attr('content') || '')) return;
    const url = $('link[rel=canonical]').attr('href');
    const {title} = page;
    const description = $('meta[name=description]').attr('content');
    const keywords = page.frontMatter?.keywords ?? [];
    const {markdown: body, sections, examples} = extractDocument($, url);
    if (!url || !description || !title || !Array.isArray(keywords) || !keywords.length || !body.trim()) {
        throw new Error('Incomplete public article ' + page.permalink);
    }
    // Only quote prose from the section itself. Child sections, navigation
    // and fenced code are not descriptions of their parent.
    const byId = new Map(sections.map(section => [section.id, section]));
    let current;
    $('.theme-doc-markdown, article .markdown').first().find('h2,h3,h4,h5,h6,p,li').each((_, node) => {
        const item = $(node);
        if (/^h[2-6]$/.test(node.name)) {
            current = byId.get(item.attr('id'));
        } else if (current && !item.closest('nav,pre,table,[role=tablist],.table-of-contents').length) {
            const plain = item.clone().find('pre,ul,ol,button,script,style').remove().end()
                .text().replace(/[\u200b\u200d]/g, '').replace(/\s+/g, ' ').trim();
            if (plain.length >= 12) {
                const sentence = plain.match(/^.*?(?:[。！？]|[.!?](?=\s|$))/u)?.[0] ?? plain;
                current.summary = sentence.length <= 180 ? sentence
                    : Array.from(sentence).slice(0, 175).join('').replace(/\s+[a-z]+$/i, '') + '…';
                current = undefined;
            }
        }
    });
    const ids = new Set();
    for (const {id} of sections) {
        if (ids.has(id) || !/^[A-Za-z0-9_.:-]+$/.test(id)) throw new Error('Invalid section ' + url + '#' + id);
        ids.add(id);
    }
    const related = $('[data-article-resources] li a').map((_, node) => ({
        title: $(node).text().trim(), url: new URL($(node).attr('href'), url).href,
    })).get();
    return {url, description, related, product: $('meta[name=ecosystem-project]').attr('content'), markdown: body, sections, examples};
}

async function buildRecord(outDir, page, context, project, language, dates, preview) {
    const base = context.siteConfig.baseUrl;
    const route = decodeURIComponent(page.permalink.slice(base.length)).replace(/\/$/, '');
    if (!/^(docs|blog)\//.test(route) || route.split('/').includes('..')) {
        throw new Error('Unexpected article path ' + page.permalink);
    }
    const data = preview ? await preview(page) : await renderedDocument(outDir, route, page);
    if (!data) return;
    const {url, product = project, markdown: body, sections, examples} = data;
    const {title, frontMatter} = page;
    const description = data.description || page.description || title;
    const keywords = frontMatter?.keywords ?? [];
    const related = relatedGuides(preview ? data.related : frontMatter.related, project, language === 'en',
        page.source, context.siteConfig.customFields.ecosystemOrigins);
    if (!preview && (related.length !== data.related.length || related.some(({title, url}, i) =>
        data.related[i].url !== url || data.related[i].title !== title))) {
        throw new Error('Rendered recommendations differ from front matter in ' + page.source);
    }
    const tag = releaseTag(route);
    const category = project === 'www' ? 'blog' : tag ? 'release' : 'docs';
    const release = tag !== 'latest' && tag?.replace(/^v/, '');
    const markdown = 'markdown/' + route + '.md';
    const relative = 'knowledge/' + markdown;
    const source = new URL(relative, context.siteConfig.url + base).href;
    const prefix = (body.startsWith('# ') ? '' : '# ' + title + '\n\n') +
        '> [' + (language === 'en' ? 'Source' : '原文') + '](' + url + ') · ' + product +
        (release ? ' ' + release : '') + '\n\n';
    const text = prefix + body;
    for (const item of [...sections, ...examples]) {
        item.start += prefix.length;
        item.end += prefix.length;
    }
    await mkdir(path.dirname(path.join(outDir, relative)), {recursive: true});
    await writeFile(path.join(outDir, relative), text);
    const modified = new Date(dates[page.permalink]);
    return {id: new URL(url).pathname, project: product, category, language, title, description, keywords, modified,
        url, markdown: source, sections, examples, text,
        ...(related.length && {related})};
}

// Both the development preview and the static site publish the same index and topic links.
async function writeArticleIndex({context, settings: {site, mode}, outDir, records, version}) {
    const output = path.join(outDir, 'knowledge');
    await mkdir(path.join(output, 'topics'), {recursive: true});
    const base = new URL(context.siteConfig.baseUrl, context.siteConfig.url);
    const en = context.i18n.currentLocale === 'en';
    const groups = new Map();
    for (const record of records) {
        const group = record.category === 'blog' ? record.project : record.id.split('/docs/')[1].split('/')[0];
        if (!groups.has(group)) groups.set(group, []);
        groups.get(group).push(record);
    }
    const overview = path.join(context.siteDir, 'plugins/llms.js');
    const intro = existsSync(overview) ? await require(overview)(context, base) : '> ' + seo[context.i18n.currentLocale][1];
    const lines = ['# ' + seo.name, '', intro, ''];
    if (version) lines.push((en ? 'Default Java API: ' : '默认 Java API：') + version, '');
    const origins = context.siteConfig.customFields?.ecosystemOrigins ?? {};
    const guide = site === 'www' ? new URL('ai/', base) : ecosystemUrl(portalUrl + siteBaseUrl('www', en) + 'ai/', origins);
    lines.push('- [' + (en ? 'AI guide' : 'AI 使用指南') + '](' + guide + ')',
        '- [' + (en ? 'Unified MCP (Node.js, stdio)' : '统一 MCP（Node.js，stdio）') + '](' +
            (site === 'www' ? new URL('../knowledge/hasor-mcp.mjs', base) : portalUrl + '/knowledge/hasor-mcp.mjs') + ')',
        '- [Markdown](' + new URL('llms-full.txt', base) + ')',
        '- [JSON](' + new URL('knowledge/manifest.json', base) + ')', '');
    if (site === 'www') {
        lines.push('- [Hasor SKILL](' + new URL('skills/hasor/SKILL.md', base) + ')',
            '- [' + (en ? 'Guides' : '使用指南') + '](' + new URL('knowledge/topics/guides.md', base) + ')',
            '- [JSON](' + new URL('knowledge/all.json', base) + ')', '');
        lines.push(en ? '## Project documentation' : '## 项目文档', '');
        for (const p of projects) {
            const home = mode === 'portal' ? new URL(p.id + '/', base) : projectHomeUrl(p, en);
            lines.push('- [' + p.name + '](' + ecosystemUrl(new URL('llms.txt', home).href, origins) + ')');
        }
        lines.push('');
    }
    const bundles = [];
    for (const [group, items] of groups) {
        if (!/^[\w-]+$/.test(group)) throw new Error('Unexpected document group ' + group);
        const file = 'topics/' + group + '.md';
        lines.push('## ' + group, '', '- [Markdown](' + new URL('knowledge/' + file, base) + ')');
        for (const {title, url, description} of items) {
            lines.push('- [' + title.replace(/([\[\]])/g, '\\$1') + '](' + url + ') ' + description);
        }
        lines.push('');
        await writeFile(path.join(output, file), items.map(r => r.text).join('\n---\n\n'));
        bundles.push({group, file, count: items.length});
    }
    await writeFile(path.join(outDir, 'llms.txt'), lines.join('\n'));
    return bundles;
}

async function writeLibrary({context, settings, outDir, records, language, version, additional, preview}) {
    const {site, mode} = settings;
    const output = path.join(outDir, 'knowledge');
    const catalog = sources(settings);
    const bundles = await writeArticleIndex({context, settings, outDir, records, version});
    const api = site === 'www' || preview ? undefined : await buildJavaIndex({siteDir: context.siteDir, project: site, version, output});
    const versions = [];
    for (const v of additional) {
        const directory = 'versions/' + v + '/';
        const summary = await buildJavaIndex({siteDir: context.siteDir, project: site, version: v,
            output: path.join(output, directory)});
        if (summary.count) versions.push({...summary, directory});
    }
    const manifest = {schema: 1, site, language, version, description: seo[context.i18n.currentLocale][1],
        sources: catalog, documents: records.length,
        sections: records.reduce((n, r) => n + r.sections.length, 0),
        examples: records.reduce((n, r) => n + r.examples.length, 0), bundles, api, versions};
    await writeJson(output, 'documents.json', records);
    await writeJson(output, 'manifest.json', manifest);
    if (site !== 'www') {
        await writeFile(path.join(outDir, 'llms-full.txt'), records.map(r => r.text).join('\n---\n\n'));
    }
    console.log('[knowledge]', site, language, records.length, 'documents,', manifest.sections, 'sections,',
        manifest.examples, 'code blocks, Java APIs:', api
            ? [api, ...versions].map(v => v.version + ' (' + v.count + ')').join(', ') : preview ? 'preview' : 'portal');
    if (preview) return;
    // Only the portal and standalone publications own the root of a deployment.
    if (language === 'zh' && (site === 'www' || mode === 'alone')) {
        const root = path.resolve(outDir, '..', 'knowledge');
        await mkdir(root, {recursive: true});
        await writeJson(root, 'manifest.json', {schema: 1, site, sources: catalog});
        if (site !== 'www') return;
        const parts = await Promise.all(['rank.mjs', 'runtime.mjs', 'stdio.mjs'].map(file =>
            readFile(path.join(__dirname, file), 'utf8')));
        // Keep the downloadable CLI dependency-free. The client never evaluates downloaded modules.
        parts[1] = parts[1].replace(/^import .* from '.\/rank\.mjs';$/m, '');
        await writeFile(path.join(root, 'hasor-mcp.mjs'), parts.join('\n'));
    }
}

module.exports = function knowledge(context, settings) {
    const {siteDir, i18n, siteConfig} = context;
    const {site} = settings;
    const language = i18n.currentLocale === 'en' ? 'en' : 'zh';
    const preview = site !== 'www' && process.env.NODE_ENV === 'development'
        ? require('./preview').createPreview(context, language) : null;
    let publication;

    async function publish(outDir, {documents, dates, version, additional}, readPreview) {
        const records = [];
        for (const page of documents) {
            if (page.unlisted) continue;
            const record = await buildRecord(outDir, page, context, site, language, dates, readPreview);
            if (record) records.push(record);
        }
        records.sort((a, b) => a.id.localeCompare(b.id, 'en'));
        await writeLibrary({context, settings, outDir, records, language, version, additional: preview ? [] : additional, preview});
    }

    return {
        name: 'hasor-knowledge',
        getClientModules() {
            return [require.resolve('./client.js')];
        },
        getPathsToWatch() {
            if (!preview) return [];
            const files = [path.join(siteDir, 'package.json'), path.join(siteDir, 'plugins/projectVars.js')];
            if (site === 'meteor') files.push(path.resolve(siteDir, '../gradle.properties'));
            return files;
        },
        async allContentLoaded({allContent, actions}) {
            const articles = site === 'www' ? allContent['docusaurus-plugin-content-blog'].default.blogPosts.map(post => post.metadata)
                : allContent['docusaurus-plugin-content-docs'].default.loadedVersions.flatMap(v => v.docs);
            const collect = async (outDir, readPreview) => {
                const versions = site === 'www' ? {additional: []} : javaVersions({
                    siteDir, project: site, version: require(path.join(siteDir, 'package.json')).version,
                });
                const otherPages = allContent['docusaurus-plugin-content-pages']?.default ?? [];
                const dates = await publicationDates(siteDir, articles, otherPages);
                const data = {documents: articles, dates: dates.modified, ...versions};
                actions.setGlobalData({mount: settings.mount, mode: settings.mode, version: data.version, modified: data.dates});
                if (preview) return publish(outDir, data, readPreview);
                publication = data;
                settings.registerDates?.(context, dates);
            };
            // Claim the reload before reading files so an older build cannot replace a newer one.
            return preview ? preview.refresh(collect) : collect();
        },
        configureWebpack() {
            if (preview) return {devServer: {static: [{directory: preview.directory, publicPath: siteConfig.baseUrl, watch: false}]}};
        },
        injectHtmlTags() {
            return {headTags: [{tagName: 'link', attributes: {
                rel: 'describedby', type: 'text/plain', href: siteConfig.baseUrl + 'llms.txt',
            }}]};
        },
        postBuild({outDir}) {
            return publish(outDir, publication);
        },
    };
};

module.exports.writeArticleIndex = writeArticleIndex;
