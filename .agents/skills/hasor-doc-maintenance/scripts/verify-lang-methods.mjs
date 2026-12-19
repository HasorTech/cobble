// Validate published signatures against the same Java declarations that MCP serves.
import assert from 'node:assert/strict';

export function guideMethods(manifest, read, artifacts) {
    const methods = new Map();
    const compareChannels = manifest.versions.length > 0;
    for (const api of [manifest.api, ...manifest.versions]) {
        const rows = JSON.parse(read((api.directory ?? '') + 'api.json'))
            .filter(entry => artifacts.has(entry.module) && entry.kind === 'method');
        for (const artifact of artifacts) {
            assert(rows.some(row => row.module === artifact), 'Missing ' + artifact + ' index for ' + api.version);
        }
        for (const row of rows) {
            const key = row.type + '.' + row.signature;
            const parameters = row.parameters.map(param => param.name).join(', ') || '—';
            const item = methods.get(key) ?? {module: row.module, returns: row.returns, parameters, channels: new Set(), compareChannels};
            assert.equal(item.parameters, parameters, key);
            assert.equal(item.returns, row.returns, key);
            item.channels.add(api === manifest.api ? 'release' : 'development');
            methods.set(key, item);
        }
    }
    return methods;
}

export function inspectMethods($, doc, methods, coverage, artifact) {
    const tables = $('.theme-doc-markdown table').filter((_, node) =>
        ['方法签名', 'Signature'].includes($(node).find('th').first().text()));
    for (const table of tables) {
        const owner = $(table).prev('p').find('code').text();
        assert(owner.startsWith('net.hasor.cobble.'), doc.url + ' missing declaring type');
        const simpleName = owner.replace(/^(?:[a-z]\w*\.)+/, '');
        const section = $(table).prevAll('h3').first().attr('id') ??
            $(table).closest('details').prevAll('h3').first().attr('id');
        assert(section?.startsWith('api-'), doc.url + ' missing reference anchor');
        const part = doc.sections.find(s => s.id === section);
        assert(part, doc.url + '#' + section);
        const markdown = doc.text.slice(part.start, part.end);
        for (const tr of $(table).find('tbody tr')) {
            const cells = $(tr).children('td');
            const signature = cells.first().find('code').text();
            assert(signature.startsWith(simpleName + '.'), doc.url + ' ' + signature);
            const key = owner + signature.slice(simpleName.length);
            const expected = methods.get(key);
            assert(expected, doc.url + ' unknown signature ' + key);
            assert.equal(expected.module, artifact, key);
            assert.equal(cells.eq(1).text(), expected.parameters, key);
            assert.equal(cells.last().text(), expected.returns, key);
            if (expected.compareChannels && expected.channels.size === 1) {
                const release = expected.channels.has('release');
                const badge = doc.language === 'zh' ? (release ? '仅正式版' : '仅开发版')
                    : (release ? 'release only' : 'development only');
                assert(cells.first().text().includes(badge), key + ' missing ' + badge);
            } else if (expected.compareChannels) {
                assert.equal(cells.first().text(), signature, key + ' unexpected version qualifier');
            }
            assert(markdown.includes('`' + signature + '`'), 'Missing in MCP section ' + doc.id + '#' + section + ' ' + key);
            assert(!coverage.has(key), 'Duplicate reference ' + key);
            coverage.set(key, doc.id.split('/docs/')[1] + '#' + section);
        }
    }
}
