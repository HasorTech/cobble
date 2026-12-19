// Reconstruct the expected navigation from the same source metadata in both locales.
import assert from 'node:assert/strict';
import {readFileSync, readdirSync} from 'node:fs';
import {createRequire} from 'node:module';
import {join, relative} from 'node:path';
import {fileURLToPath} from 'node:url';

export const site = fileURLToPath(new URL('../../../../cobble-doc/', import.meta.url));
const require = createRequire(join(site, 'package.json'));
const yaml = require('js-yaml');

export function guideTree(locale) {
    const root = join(site, 'docs', locale, 'docusaurus-plugin-content-docs/current/guides');
    const files = new Map();
    function children(directory, depth) {
        const items = [];
        const positions = new Set();
        for (const entry of readdirSync(directory, {withFileTypes: true})) {
            const category = entry.isDirectory();
            if (!category && (entry.name === 'index.md' || !/\.mdx?$/.test(entry.name))) continue;
            const path = join(directory, entry.name);
            const file = category ? join(path, 'index.md') : path;
            assert(depth < 3 || !category, 'Fourth level under ' + path);
            const data = readFileSync(file, 'utf8').match(/^---\r?\n([\s\S]*?)\r?\n---/);
            assert(data, file);
            const {slug, sidebar_label: label, sidebar_position: position, sidebar_custom_props: props} = yaml.load(data[1]);
            assert(label && Number.isInteger(position) && position > 0 && !positions.has(position), file);
            positions.add(position);
            assert(slug?.startsWith(category ? '/category/' : '/guides/'), file);
            const id = slug.slice(1);
            assert(!files.has(id), slug);
            files.set(id, {path: relative(root, file), label});
            const item = category ? {
                type: 'category', link: {id}, customProps: props ?? {}, items: children(path, depth + 1),
            } : id;
            items.push({position, item});
        }
        assert(items.length, directory);
        return items.sort((a, b) => a.position - b.position).map(entry => entry.item);
    }
    return {guides: children(root, 1), files, root};
}

// Give the Java runner the same module and file mapping as the HTML checks.
if (process.argv[1] === fileURLToPath(import.meta.url)) {
    const {guides, files} = guideTree(process.argv[2]);
    const examples = [];
    for (const chapter of guides) {
        for (const item of chapter.items) {
            for (const id of typeof item === 'string' ? [item] : item.items) {
                examples.push({
                    id, path: files.get(id).path, artifact: chapter.customProps.artifact,
                    intro: files.get(chapter.link.id).path,
                });
            }
        }
    }
    console.log(JSON.stringify(examples));
}
