// Validate published signatures against the same Java declarations that MCP serves.
import assert from 'node:assert/strict';

export function guideMethods(manifest, read, artifacts) {
    const methods = new Map();
    // Current builds publish one local index. Older builds also listed versioned indexes.
    const {api: primary, versions = []} = manifest;
    assert(primary && Array.isArray(versions), 'Expected a Java API manifest');
    const compareChannels = versions.length > 0;
    for (const api of [primary, ...versions]) {
        const file = (api.directory ?? '') + 'api.json';
        const index = JSON.parse(read(file));
        assert(Array.isArray(index) && index.length > 0, 'Empty Java API index: ' + file);
        assert.equal(index.length, api.count, 'Java API count mismatch: ' + file);
        assert.deepEqual([...new Set(index.map(row => row.module))].sort(), api.modules, 'Java API modules: ' + file);
        const rows = index.filter(entry => artifacts.has(entry.module) && entry.kind === 'method');
        for (const artifact of artifacts) {
            assert(rows.some(row => row.module === artifact), 'Missing ' + artifact + ' methods in ' + file);
        }
        const signatures = new Set();
        for (const row of rows) {
            const key = row.type + '.' + row.signature;
            assert(!signatures.has(key), 'Duplicate declaration in ' + file + ': ' + key);
            signatures.add(key);
            const parameters = row.parameters.map(param => param.name).join(', ') || '—';
            const item = methods.get(key) ?? {module: row.module, returns: row.returns, parameters, channels: new Set(), compareChannels};
            assert.equal(item.module, row.module, key);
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
        const section = $(table).prevAll('h2,h3').first().attr('id') ??
            $(table).closest('details').prevAll('h2,h3').first().attr('id');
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
            } else {
                assert.equal(cells.first().text(), signature, key + ' unexpected version qualifier');
            }
            assert(markdown.includes('`' + signature + '`'), 'Missing in MCP section ' + doc.id + '#' + section + ' ' + key);
            assert(!coverage.has(key), 'Duplicate reference ' + key);
            coverage.set(key, doc.id.split('/docs/')[1] + '#' + section);
        }
    }
}
