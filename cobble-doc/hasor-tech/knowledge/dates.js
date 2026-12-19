// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
const {execFileSync} = require('node:child_process');
const {readFile, stat} = require('node:fs/promises');
const path = require('node:path');
const {load} = require('cheerio');

// A fresh checkout resets mtimes. Use the last commit for published files and
// the actual file time for local edits or builds without repository history.
function sourceTimes(siteDir) {
    const times = new Map();
    const git = (...args) => execFileSync('git', ['-c', 'core.quotePath=false', ...args], {
        cwd: siteDir, maxBuffer: 32 * 1024 * 1024, encoding: 'utf8', stdio: ['ignore', 'pipe', 'ignore'],
    });
    try {
        const paths = ['docs', 'package.json', 'src/pages'];
        const log = git('log', '--relative', '--format=@%ct', '--name-only', '--', ...paths);
        let date;
        for (const line of log.split('\n')) {
            if (/^@\d+$/.test(line)) date = new Date(Number(line.slice(1)) * 1000);
            else if (line && !times.has(line)) times.set(line, date);
        }
        for (const file of git('diff', '--relative', '--name-only', '-z', 'HEAD', '--', ...paths).split('\0')) {
            times.delete(file);
        }
    } catch {
        times.clear();
    }
    const dateOf = async file => times.get(file) ?? (await stat(path.join(siteDir, file))).mtime;
    return async file => {
        const modified = await dateOf(file);
        if (!(await readFile(path.join(siteDir, file), 'utf8')).includes('@project.')) return modified;
        const packageDate = await dateOf('package.json');
        return packageDate > modified ? packageDate : modified;
    };
}

// Blog dates are editorial. A translation or a formatting commit does not
// change the update date displayed by BlogPostItem/Header/ArticleInfo.
async function publicationDates(siteDir, articles, pages) {
    const fromFile = sourceTimes(siteDir);
    const modified = {};
    const extra = {};
    for (const page of [...articles, ...pages]) {
        if (page.unlisted || page.draft || page.frontMatter?.draft) continue;
        const date = page.date
            ? new Date(page.frontMatter?.updated ?? page.date)
            : await fromFile(page.source.replace(/^@site\//, ''));
        if (!Number.isFinite(date.getTime()) || (page.date && date < new Date(page.date))) {
            throw new Error('Invalid modification date for ' + page.permalink);
        }
        const target = pages.includes(page) ? extra : modified;
        target[page.permalink] = date.getTime();
    }
    return {modified, extra};
}

const key = pathname => decodeURIComponent(pathname).replace(/\/$/, '');

// Category pages and blog lists have no source file of their own. Use only
// links in the rendered list, excluding navigation and off-site destinations.
async function listMembers(outDir, baseUrl, url) {
    const relative = decodeURIComponent(url.pathname.slice(baseUrl.length));
    if (!url.pathname.startsWith(baseUrl) || relative.split('/').includes('..')) return [];
    const html = await readFile(path.join(outDir, relative, 'index.html'), 'utf8');
    const $ = load(html.replaceAll('\0', ''));
    return $('main a[href]').not('nav a, .breadcrumbs a, .pagination-nav a').toArray().flatMap(node => {
        const href = node.attribs.href;
        if (!URL.canParse(href, url)) return [];
        const dest = new URL(href, url);
        return dest.origin === url.origin ? [key(dest.pathname)] : [];
    });
}

// Keep dates local to this configuration. Docusaurus runs its postBuild hooks
// concurrently, so enrich the default sitemap entries before the sole XML write.
function sitemapDates(presets) {
    const locales = new Map();
    function registerDates({baseUrl, outDir}, {modified, extra}) {
        locales.set(baseUrl, {outDir, dates: new Map(Object.entries({...extra, ...modified})
            .map(([pathname, time]) => [key(pathname), time]))});
    }
    async function createSitemapItems({routes, siteConfig, defaultCreateSitemapItems}) {
        const items = await defaultCreateSitemapItems({routes, siteConfig});
        const {baseUrl} = siteConfig;
        const {dates, outDir} = locales.get(baseUrl);
        const lists = new Map();
        for (const {url} of items) {
            const location = new URL(url);
            const id = key(location.pathname);
            if (!dates.has(id)) lists.set(id, await listMembers(outDir, baseUrl, location));
        }
        // Author/tag directories can link to another collection, not directly
        // to articles. Stop if all remaining links are circular or undated.
        while (lists.size) {
            const resolved = new Map();
            for (const [id, links] of lists) {
                const latest = Math.max(...links.map(link => dates.get(link) ?? 0));
                if (latest > 0) resolved.set(id, latest);
            }
            if (!resolved.size) break;
            for (const [id, date] of resolved) {
                lists.delete(id);
                dates.set(id, date);
            }
        }
        return items.map(item => {
            const date = dates.get(key(new URL(item.url).pathname));
            return date ? {...item, lastmod: new Date(date).toISOString()} : item;
        });
    }
    return {
        registerDates,
        presets: presets.map(preset => preset[0] === 'classic'
            ? ['classic', {...preset[1], sitemap: {...preset[1].sitemap, createSitemapItems}}] : preset),
    };
}

module.exports = {publicationDates, sitemapDates};
