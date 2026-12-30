// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import assert from 'node:assert/strict';

const sections = {
    'highlights': ['主要看点', 'Highlights'],
    'changes': ['更新内容', 'Changes'],
};
const groups = {
    cn: ['新增', '优化', '修复'],
    en: ['New Features', 'Improvements', 'Bug Fixes'],
};

// Check only the selected release. Archived pages use several older formats.
function outline({file, text, meta}, locale, apiChange) {
    const lang = locale === 'cn' ? 0 : 1;
    const lines = text.replaceAll('\r\n', '\n').split('\n');
    const h1 = lines.indexOf('# ' + meta.title);
    assert(h1 >= 0, file + ' missing release title');
    const body = lines.slice(h1 + 1).join('\n').trim();
    const blocks = body.split(/(?=^## )/m);
    const version = meta.id.slice(1);
    const result = [];
    const summary = lang ? ' release notes.' : ' 更新记录。';
    const [product, id, topic] = meta.keywords ?? [];
    assert(product && id === meta.id && topic === (lang ? 'release notes' : '版本更新'), file + ' invalid release keywords');
    assert(meta.description?.startsWith(product + ' ' + meta.title + summary), file + ' invalid release summary');
    result.push(product);
    if (!blocks[0].startsWith('## ')) {
        const xml = blocks.shift().trim().match(/^```xml\n([\s\S]+)\n```$/);
        assert(xml, file + ' expected a single Maven block below H1');
        const dependencies = xml[1];
        const pattern = /<dependency>\s*<groupId>([^<]+)<\/groupId>\s*<artifactId>([^<]+)<\/artifactId>\s*<version>([^<]+)<\/version>\s*<\/dependency>/g;
        const matches = [...dependencies.matchAll(pattern)];
        assert(matches.length && !dependencies.replace(pattern, '').trim(), file + ' invalid Maven coordinates');
        for (const [, group, artifact, value] of matches) {
            assert.equal(value, version, file + ' version of ' + artifact);
            result.push(group + ':' + artifact);
        }
    }

    const headings = blocks.map(b => b.split('\n')[0]);
    const expected = ['changes'];
    const hasHighlights = headings.some(line => line.endsWith('{#highlights}'));
    if (apiChange || /^\d+\.0\.0$/.test(version) || hasHighlights) expected.unshift('highlights');
    assert.deepEqual(headings, expected.map(id => '## ' + sections[id][lang] + ' {#' + id + '}'),
        file + ' expected section order: ' + expected.join(', '));

    for (const [index, id] of expected.entries()) {
        const items = blocks[index].split('\n').slice(1).filter(line => line.trim());
        assert(items.length, file + ' empty section ' + id);
        result.push(id);
        let group = -1;
        let entries = 0;
        for (const [n, line] of items.entries()) {
            if (id === 'changes' && line.startsWith('- ')) {
                const next = groups[locale].indexOf(line.slice(2));
                assert(next > group, file + ' expected groups in order: ' + groups[locale].join(', '));
                assert(group < 0 || entries, file + ' empty group ' + groups[locale][group]);
                group = next;
                entries = 0;
                result.push(group);
                continue;
            }
            const prefix = id === 'changes' ? '  - ' : (n + 1) + '. ';
            assert((id !== 'changes' || group >= 0) && line.startsWith(prefix) && /^\S/.test(line.slice(prefix.length)),
                file + ' invalid list item in ' + id + ': ' + line);
            entries++;
            // A row in each language must refer to the same guides, with the same anchors.
            result.push([...line.matchAll(/\]\(([^)]+)\)/g)].map(m => m[1]));
        }
        assert(entries, file + ' empty final group');
    }
    return result;
}

export function checkReleaseFormat({cn, en}, apiChange) {
    assert(cn && en, 'Missing a bilingual release page');
    const first = outline(cn, 'cn', apiChange);
    const second = outline(en, 'en', apiChange);
    assert.deepEqual(second, first, en.file + ' and ' + cn.file + ' differ in dependencies, sections, groups, items or links');
}
