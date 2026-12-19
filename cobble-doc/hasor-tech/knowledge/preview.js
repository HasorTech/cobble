// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
const {existsSync, renameSync} = require('node:fs');
const {mkdir, mkdtemp, readFile, rm} = require('node:fs/promises');
const path = require('node:path');
const {DEFAULT_PARSE_FRONT_MATTER} = require('@docusaurus/utils');
const {isChineseOnly} = require('../seo/index.js');

// The dev server has no rendered HTML. Use the docs plugin's routes and metadata
// so translated slugs, exclusions and the selected deployment mode stay intact.
function previewReader({siteDir, siteConfig, i18n}) {
    const vars = path.join(siteDir, 'plugins/projectVars.js');
    // The plugin reads the release variables once, when its module loads.
    delete require.cache[vars];
    delete require.cache[path.join(siteDir, 'package.json')];
    const replace = existsSync(vars) ? require(vars).replaceVariables : text => text;
    return async page => {
        if (page.unlisted || page.draft || page.frontMatter?.draft ||
            (i18n.currentLocale === 'en' && isChineseOnly(siteDir, page.source))) return;
        const file = path.join(siteDir, page.source.replace(/^@site\//, ''));
        // The docs plugin may still have the route after the editor deleted the file.
        const source = await readFile(file, 'utf8').catch(error => {
            if (error.code !== 'ENOENT') throw error;
        });
        if (source === undefined) return;
        const fileContent = replace(source);
        const {content, frontMatter} = await DEFAULT_PARSE_FRONT_MATTER({fileContent});
        const url = new URL(page.permalink, siteConfig.url);
        if (siteConfig.trailingSlash) url.pathname = url.pathname.replace(/\/?$/, '/');
        return {url: url.href, related: frontMatter.related, ...sourceDocument(content)};
    };
}

// Index explicit heading IDs and fenced examples with offsets into the source
// Markdown. Leave MDX unevaluated until the static renderer runs.
function sourceDocument(markdown) {
    const sections = [], examples = [], open = [];
    function finish(level, end) {
        while (open.length && open.at(-1).level >= level) open.pop().end = end;
    }
    const blocks = /^(?:(`{3,}|~{3,})([\w+#.-]*)[^\n]*\n([\s\S]*?)^\1[ \t]*\r?$|(#{1,6})[ \t]+(.+?)[ \t]+\{#([\w.:-]+)\}[ \t]*\r?$)/gm;
    for (const match of markdown.matchAll(blocks)) {
        const [block, , language, code, heading, title, id] = match;
        if (heading) {
            finish(heading.length, match.index);
            const section = {id, title, level: heading.length, start: match.index};
            sections.push(section);
            open.push(section);
        } else {
            const start = match.index + block.indexOf('\n') + 1;
            examples.push({language: language || 'text', section: open.at(-1)?.id ?? '',
                start, end: start + code.replace(/\r?\n$/, '').length});
        }
    }
    finish(1, markdown.length);
    return {markdown, sections, examples};
}

// Docusaurus may reload the site and the docs plugin in parallel. They
// create separate plugin instances, so never write to a shared staging path.
const latest = new Map();

function createPreview(context, language) {
    const directory = path.join(context.generatedFilesDir, 'knowledge-preview', language);
    return {
        directory,
        async refresh(publish) {
            const revision = Symbol();
            latest.set(directory, revision);
            await mkdir(path.dirname(directory), {recursive: true});
            const staging = await mkdtemp(directory + '-');
            const previous = staging + '.old';
            try {
                await publish(staging, previewReader(context));
                if (latest.get(directory) !== revision) {
                    await rm(staging, {recursive: true, force: true});
                    return;
                }
                // Keep the two renames in one turn, even during a full site reload.
                if (existsSync(directory)) renameSync(directory, previous);
                renameSync(staging, directory);
            } catch (error) {
                if (existsSync(previous)) renameSync(previous, directory);
                await rm(staging, {recursive: true, force: true});
                // A removal can also race the earlier metadata scan. Keep the last good
                // snapshot until the watcher supplies the new routes. Never hide write errors.
                if (error.code === 'ENOENT' && ['stat', 'open'].includes(error.syscall) &&
                    /[/\\]docs[/\\].+\.mdx?$/i.test(error.path) && !error.path.startsWith(staging) &&
                    existsSync(directory)) return;
                throw error;
            } finally {
                if (latest.get(directory) === revision) latest.delete(directory);
            }
            await rm(previous, {recursive: true, force: true});
        },
    };
}

module.exports = {createPreview, sourceDocument};
