// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
const path = require('node:path');
const {cp, mkdir, readFile, readdir, rename, writeFile} = require('node:fs/promises');
const {languagePreferenceKey, siteBaseUrl, portalUrl} = require('./routes');

function entryHtml(chinese, english) {
    const {name} = require('./seo.json');
    return `<!doctype html>
<html lang="zh-CN">
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<meta name="robots" content="noindex, follow">
<meta name="description" content="选择 ${name} 的简体中文或英文站点。Choose the Chinese or English version of ${name}.">
<title>${name} · 选择语言 / Choose a language</title>
<main>
  <h1>选择语言 / Choose a language</h1>
  <ul>
    <li><a data-hasor-locale="zh-cn" href="${chinese}" hreflang="zh-CN" lang="zh-CN">简体中文</a></li>
    <li><a data-hasor-locale="en" href="${english}" hreflang="en" lang="en">English</a></li>
  </ul>
</main>
<script>
  const links = document.querySelectorAll('[data-hasor-locale]');
  const key = ${JSON.stringify(languagePreferenceKey)};
  let choice;
  try { choice = localStorage.getItem(key); } catch {}
  for (const link of links) {
    link.addEventListener('click', () => {
      try { localStorage.setItem(key, link.dataset.hasorLocale); } catch {}
    });
  }
  if (choice !== 'zh-cn' && choice !== 'en') {
    const preferred = (navigator.languages?.length ? navigator.languages : [navigator.language])
      .map(language => language?.toLowerCase().split('-')[0])
      .find(language => language === 'zh' || language === 'en');
    choice = preferred === 'zh' ? 'zh-cn' : 'en';
  }
  const target = [...links].find(link => link.dataset.hasorLocale === choice);
  window.location.replace(target.href + window.location.search + window.location.hash);
</script>
</html>
`;
}

async function cleanStaticHtml(outDir) {
    // The static renderer can emit NUL bytes inside text and URL attributes.
    const files = await readdir(outDir, {recursive: true, withFileTypes: true});
    for (const file of files) {
        if (!file.isFile() || !file.name.endsWith('.html')) continue;
        const filename = path.join(file.parentPath ?? file.path, file.name);
        const html = await readFile(filename, 'utf8');
        if (html.includes('\0')) {
            // Other postBuild hooks read these files concurrently. Never expose partial HTML.
            const temporary = filename + '.clean';
            await writeFile(temporary, html.replaceAll('\0', ''));
            await rename(temporary, filename);
        }
    }
}

module.exports = function languageEntry(context, {site, mount, mode}) {
    const {i18n} = context;
    const directory = mode === 'portal' && site !== 'www' ? site : '';
    const developmentDirectory = path.join(context.generatedFilesDir, 'language-entry');
    const rootSitemaps = site === 'www' && mode === 'portal'
        ? ['www', ...require('./projects.json').map(p => p.id)].flatMap(id =>
            [false, true].map(english => siteBaseUrl(id, english) + 'sitemap.xml'))
        : ['zh-cn', 'en'].map(locale => i18n.localeConfigs[locale].baseUrl + 'sitemap.xml');
    return {
        name: 'hasor-language-entry',
        async loadContent() {
            if (process.env.NODE_ENV !== 'development') return;
            // Each development port serves a single site and locale.
            const locale = i18n.localeConfigs[i18n.currentLocale];
            const index = new URL(context.baseUrl + 'llms.txt', context.siteConfig.url);
            await mkdir(developmentDirectory, {recursive: true});
            await writeFile(path.join(developmentDirectory, 'llms.txt'),
                '# ' + require('./seo.json').name + '\n\n- [' + locale.label + '](' + index.href + ')\n');
            if (directory) {
                const target = context.baseUrl;
                const output = path.join(developmentDirectory, directory);
                await mkdir(output, {recursive: true});
                await writeFile(path.join(output, 'index.html'), `<!doctype html>
<meta charset="utf-8">
<meta http-equiv="refresh" content="0; url=${target}">
<title>Hasor Tech</title>
<a href="${target}">Hasor Tech</a>
`);
            }
        },
        configureWebpack() {
            if (process.env.NODE_ENV !== 'development') return undefined;
            return {devServer: {static: [{directory: developmentDirectory, publicPath: mount, watch: false}]}};
        },
        async postBuild({outDir, siteConfig}) {
            await cleanStaticHtml(outDir);
            if (i18n.currentLocale !== 'zh-cn') return;
            const localeOutput = siteConfig.baseUrl.slice(mount.length).split('/').filter(Boolean);
            const output = path.resolve(outDir, ...localeOutput.map(() => '..'));
            const destination = path.join(output, directory);
            await mkdir(destination, {recursive: true});
            await writeFile(path.join(destination, 'index.html'), entryHtml(
                i18n.localeConfigs['zh-cn'].baseUrl, i18n.localeConfigs.en.baseUrl));
            if (site === 'www' || mode === 'alone') {
                const guides = ['# ' + require('./seo.json').name, '', ...Object.values(i18n.localeConfigs).map(locale =>
                    `- [${locale.label}](${new URL(locale.baseUrl + 'llms.txt', siteConfig.url).href})`), ''];
                const tools = new URL(mount + 'knowledge/', siteConfig.url);
                guides.push('## Tools', '', `- [Project catalog](${new URL('manifest.json', tools)})`);
                const adapter = site === 'www' ? new URL('hasor-mcp.mjs', tools) : portalUrl + '/knowledge/hasor-mcp.mjs';
                guides.push(`- [Unified MCP adapter for Node.js (stdio)](${adapter})`, '');
                await writeFile(path.join(output, 'llms.txt'), guides.join('\n'));
            }
            if (site === 'www') {
                for (const directory of ['schema', 'rsf']) {
                    await cp(path.join(outDir, directory), path.join(output, directory), {recursive: true});
                }
            }
            if (site === 'www' || mode === 'alone') {
                const sitemapUrls = rootSitemaps.map(file => new URL(file, siteConfig.url).href);
                const sitemaps = sitemapUrls.map(file => 'Sitemap: ' + file);
                await writeFile(path.join(output, 'robots.txt'), ['User-agent: *', 'Disallow:', ...sitemaps, ''].join('\n'));
                // A standard sitemap index so clients do not have to parse robots.txt.
                const index = [
                    '<?xml version="1.0" encoding="UTF-8"?>',
                    '<sitemapindex xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">',
                    ...sitemapUrls.map(file =>
                        `  <sitemap><loc>${file}</loc></sitemap>`),
                    '</sitemapindex>',
                    '',
                ].join('\n');
                await writeFile(path.join(output, 'sitemap-index.xml'), index);
            }
        },
    };
};
