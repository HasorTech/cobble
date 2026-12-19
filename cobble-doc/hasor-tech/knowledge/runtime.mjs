// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import {rank, bestSection} from './rank.mjs';

const stringField = (description, maxLength = 180) => ({type: 'string', description, minLength: 1, maxLength});
const projectField = stringField('Project ID from list_projects. Use all for a cross-project query.', 48);
const languageField = {type: 'string', enum: ['zh', 'en'], description: 'Language of the documentation.'};
const queryField = stringField('Search terms, a technical question, a class or a method name.');
const limitField = {type: 'integer', minimum: 1, maximum: 20, default: 5};
const searchFields = {query: queryField, project: projectField, language: languageField, limit: limitField};
const readFields = {
    id: stringField('Document ID returned by search_docs. Do not supply an external URL.', 512),
    offset: {type: 'integer', minimum: 0, maximum: 10000000, default: 0},
    length: {type: 'integer', minimum: 1, maximum: 20000, default: 8000},
};

function defineTool(name, title, description, properties, required, run) {
    const inputSchema = {type: 'object', properties, required, additionalProperties: false};
    return {name, title, description, inputSchema, annotations: {readOnlyHint: true},
        async execute(input = {}, {signal} = {}) {
            if (!input || Array.isArray(input) || typeof input !== 'object') throw new Error('Expected an object');
            for (const key of required) if (!Object.hasOwn(input, key)) throw new Error('Missing ' + key);
            for (const [key, value] of Object.entries(input)) {
                const field = properties[key];
                if (!Object.hasOwn(properties, key) || (field.enum && !field.enum.includes(value)) ||
                    (field.type === 'string' && (typeof value !== 'string' || !value.trim() || value.length > field.maxLength)) ||
                    (field.type === 'integer' && (!Number.isInteger(value) || value < field.minimum || value > field.maximum))) {
                    throw new Error('Invalid argument: ' + key);
                }
            }
            return run(input, signal);
        }};
}

// Use only the configured origin and resources in its static catalog. Document
// IDs and search terms are lookup keys, never request URLs or executable code.
function resources(baseUrl) {
    const origin = new URL(baseUrl).origin;
    const cache = new Map();
    return async (file, signal) => {
        const url = new URL(file, baseUrl);
        if (url.origin !== origin || url.username || url.password || url.search || url.hash ||
            !/\/knowledge\/(?:manifest|documents|(?:versions\/[\w.-]+\/)?api)\.json$/.test(url.pathname)) throw new Error('Invalid knowledge path');
        signal?.throwIfAborted();
        const hit = cache.get(url.href);
        if (hit && hit.until > Date.now()) return hit.value;
        const timeout = AbortSignal.timeout(20000);
        const reply = await fetch(url, {credentials: 'omit', redirect: 'error',
            signal: signal ? AbortSignal.any([signal, timeout]) : timeout});
        if (!reply.ok) throw new Error('HTTP ' + reply.status + ' reading ' + url.pathname);
        const value = await reply.json();
        if (file.endsWith('manifest.json') ? value.schema !== 1 || !Array.isArray(value.sources) : !Array.isArray(value)) {
            throw new Error('Invalid static index: ' + url.pathname);
        }
        cache.set(url.href, {value, until: Date.now() + 300000});
        return value;
    };
}

function describeRecord(r, query) {
    const {id, project, language, category, title, description, url, markdown} = r;
    const section = query && bestSection(r, query);
    return {id, project, language, category, title, description, markdown,
        ...(r.related?.length && {related: r.related}),
        ...(section && {section: section.id, sectionTitle: section.title, summary: section.summary}),
        url: section ? url + '#' + section.id : url,
        sections: r.sections.map(({id, title}) => ({id, title}))};
}

// Only attach an output that the author explicitly placed after this
// snippet. A neighboring example or an unrelated section is not evidence.
function documentedOutput(doc, example) {
    const next = doc.examples[doc.examples.indexOf(example) + 1];
    if (!next || next.language !== 'text' || next.section !== example.section ||
        next.start - example.end > 160 || next.end - next.start > 1200) return;
    const gap = doc.text.slice(example.end, next.start);
    if (/^\s*`{3,}\s*(?:\*\*)?(?:输出(?:为|如下)?|(?:expected |sample )?output)[:：。.]?(?:\*\*)?\s*`{3,}text\s*$/i.test(gap)) {
        return doc.text.slice(next.start, next.end);
    }
}

function pageOf(text, {offset = 0, length = 8000}) {
    if (offset > text.length) throw new Error('Offset exceeds document size');
    const end = Math.min(offset + length, text.length);
    return {text: text.slice(offset, end), nextOffset: end < text.length ? end : null};
}

export function createTools({baseUrl, project = 'www', language = 'zh'}) {
    const load = resources(baseUrl);
    const catalog = signal => load('manifest.json', signal).then(data => data.sources);
    // A standalone portal mirrors the JSON, while citations and IDs stay with the publisher.
    const dir = (source, lang) => (source.indexes?.[lang] ?? source[lang]) + 'knowledge/';
    const defaultProject = project === 'www' ? 'all' : project;

    async function documents(args, signal) {
        const lang = args.language ?? language;
        const all = await catalog(signal);
        const scope = args.project ?? defaultProject;
        if (scope !== 'all' && !all.some(s => s.id === scope)) throw new Error('Unknown project: ' + scope);
        const selected = all.filter(s => scope === 'all' || s.id === scope ||
            (s.id === 'www' && args.category === 'blog'));
        const records = [];
        const unavailable = [];
        await Promise.all(selected.map(async s => {
            try {
                const rows = await load(dir(s, lang) + 'documents.json', signal);
                for (const row of rows) {
                    if ((!args.category || args.category === row.category) &&
                        (scope === 'all' || scope === 'www' || scope === row.project)) records.push(row);
                }
            } catch (error) {
                if (selected.length === 1 || signal?.aborted) throw error;
                unavailable.push(s.id);
            }
        }));
        if (unavailable.length === selected.length) throw new Error('Document indexes unavailable');
        records.sort((a, b) => a.id.localeCompare(b.id, 'en'));
        return {records, unavailable};
    }

    async function read(args, signal) {
        const all = await catalog(signal);
        for (const source of all) {
            for (const lang of ['zh', 'en']) {
                const root = source[lang];
                if (!args.id.startsWith(root + (source.id === 'www' ? 'blog/' : 'docs/'))) continue;
                const rows = await load(dir(source, lang) + 'documents.json', signal);
                const doc = rows.find(r => r.id === args.id);
                if (!doc) break;
                if (!args.section) return {...describeRecord(doc), ...pageOf(doc.text, args)};
                const part = doc.sections.find(s => s.id === args.section);
                if (!part) throw new Error('Unknown section: ' + args.section);
                return {id: doc.id, project: doc.project, language: doc.language,
                    documentTitle: doc.title, section: part.id, title: part.title, summary: part.summary, url: doc.url + '#' + part.id,
                    ...pageOf(doc.text.slice(part.start, part.end), args)};
            }
        }
        throw new Error('Unknown document ID');
    }

    return [
        defineTool('list_projects', 'Hasor projects', 'List documentation paths, source repositories and available Java versions.',
            {language: languageField}, [], async (args, signal) => {
                const sources = await catalog(signal);
                const projects = await Promise.all(sources.map(async source => {
                    try {
                        const path = dir(source, args.language ?? language);
                        const info = await load(path + 'manifest.json', signal);
                        const apiVersions = [info.api, ...(info.versions ?? [])].filter(v => v?.count).map(v => v.version);
                        return {...source, description: info.description, version: info.version,
                            apiVersions, documents: info.documents};
                    } catch (error) {
                        if (signal?.aborted) throw error;
                        return {...source, unavailable: true};
                    }
                }));
                return {projects};
            }),
        defineTool('search_docs', 'Search documentation',
            'Search product documentation, blog posts and releases. Use project "all" across projects. Read the returned section before citing its URL.',
            {...searchFields, category: {type: 'string', enum: ['docs', 'blog', 'release']}}, ['query'],
            async (args, signal) => {
                const {records, unavailable} = await documents(args, signal);
                const results = rank(records, args.query, args.limit ?? 5).map(({record}) => describeRecord(record, args.query));
                return {results, unavailable};
            }),
        defineTool('get_document', 'Read documentation', 'Read a published document as Markdown. Use nextOffset for long pages.',
            readFields, ['id'], read),
        defineTool('get_document_section', 'Read a section', 'Read a section and its code. Cite the returned URL with the project and title.',
            {...readFields, section: stringField('Exact English anchor without #')}, ['id', 'section'], read),
        defineTool('search_examples', 'Find examples',
            'Find documented snippets by API, command or keyword. Examples may be partial; consult the source for dependencies.',
            {...searchFields, codeLanguage: stringField('Code fence language, e.g. java or sql', 32)}, ['query'],
            async (args, signal) => {
                const {records, unavailable} = await documents(args, signal);
                const candidates = [];
                for (const r of records) {
                    if (r.category === 'release') continue;
                    for (const example of r.examples) {
                        if (args.codeLanguage && example.language !== args.codeLanguage.toLowerCase()) continue;
                        const text = r.text.slice(example.start, example.end);
                        const title = r.sections.find(s => s.id === example.section)?.title || r.title;
                        candidates.push({doc: r, example, project: r.project, language: r.language, category: r.category,
                            title, description: r.title, text});
                    }
                }
                // A qualified Java name also has an instance-call form in samples.
                // Keep the owning type as context when resolving a bare method.
                const symbol = args.query.trim().match(/^(?:[\w$]+\.)*([a-zA-Z_$][\w$]*)[.#]([a-zA-Z_$][\w$]*)(?:\(\))?$/);
                if (symbol) {
                    const [, owner, method] = symbol;
                    const identifier = name => '(?:^|[^\\w$])' + name.replaceAll('$', '\\$') + '(?![\\w$])';
                    const type = new RegExp(identifier(owner));
                    const call = new RegExp(identifier(method) + '\\s*\\(');
                    for (const item of candidates) {
                        if (item.example.language !== 'java' || !call.test(item.text)) continue;
                        const context = item.doc.sections.find(s => s.id === item.example.section);
                        if (type.test(item.text) || type.test(item.doc.title) ||
                            (context && type.test(item.doc.text.slice(context.start, item.example.start)))) {
                            item.keywords = [owner + '.' + method];
                        }
                    }
                }
                const matches = rank(candidates, args.query, candidates.length);
                const literal = args.query.toLowerCase();
                const exact = matches.filter(({record}) => record.text.toLowerCase().includes(literal));
                const results = (exact.length ? exact : matches).slice(0, args.limit ?? 5).map(({record}) => {
                    const {doc, example, text} = record;
                    const section = doc.sections.find(s => s.id === example.section);
                    const output = documentedOutput(doc, example);
                    return {id: doc.id, project: doc.project, language: doc.language,
                        title: doc.title, codeLanguage: example.language,
                        ...(section && {sectionTitle: section.title, summary: section.summary}),
                        section: example.section, url: doc.url + (example.section ? '#' + example.section : ''),
                        ...(output && {output}), code: text.slice(0, 4000), truncated: text.length > 4000};
                });
                return {results, unavailable};
            }),
        defineTool('get_release_notes', 'Read release notes', 'Find release notes by project and optional exact version.',
            {project: projectField, language: languageField, version: stringField('Release number without v', 60), limit: limitField},
            ['project'], async (args, signal) => {
                const {records, unavailable} = await documents({project: args.project, language: args.language, category: 'release'}, signal);
                const requested = args.version?.replace(/^v/, '');
                const releases = [];
                for (const record of records) {
                    // Only numbered release URLs identify a version. The overview ends in /latest.
                    const version = record.id.match(/\/v?(\d+\.\d+\.\d+(?:-[\w.-]+)?)\/?$/)?.[1];
                    if (version && (!requested || version === requested)) releases.push({record, version});
                }
                releases.sort((a, b) => b.version.localeCompare(a.version, 'en', {numeric: true}));
                const results = releases.slice(0, args.limit ?? 5).map(({record, version}) => ({
                    ...describeRecord(record), version, ...pageOf(record.text, {length: 2500})}));
                return {results, unavailable};
            }),
        defineTool('lookup_java_api', 'Look up Java declarations',
            'Resolve declared Java APIs. Omitting version selects the project default. Use an exact apiVersions entry from list_projects for a release or snapshot. Compare by querying each version separately. Inherited methods are not expanded.',
            {project: projectField, type: stringField('Simple or fully qualified Java type'),
                module: stringField('Exact Maven artifact ID'), version: stringField('Exact release or snapshot version', 60),
                member: stringField('Declared method name'), signature: stringField('Exact signature including parameter types', 512),
                limit: limitField}, ['project', 'type'], async (args, signal) => {
                const source = (await catalog(signal)).find(s => s.id === args.project && s.id !== 'www');
                if (!source) throw new Error('Specify one Java project');
                const path = dir(source, language);
                const {api, versions} = await load(path + 'manifest.json', signal);
                const selected = args.version && args.version !== api?.version
                    ? versions?.find(v => v.version === args.version) : api;
                if (!selected?.count) return {results: [], available: [api, ...(versions ?? [])].filter(v => v?.count).map(v => v.version),
                    reason: selected?.reason ?? 'Version not indexed'};
                const rows = await load(path + (selected.directory ?? '') + 'api.json', signal);
                const matches = rows.filter(r => (r.type === args.type || r.type.endsWith('.' + args.type)) &&
                    (!args.member || r.member === args.member) && (!args.module || r.module === args.module) &&
                    (!args.signature || r.signature === args.signature));
                // A name match in documentation is a candidate, not proof of an exact overload.
                const exampleSearch = matches.length ? {project: source.id,
                    language, codeLanguage: 'java', query: matches[0].member || args.type.split('.').at(-1)} : undefined;
                return {total: matches.length, version: selected.version, source: source.source, exampleSearch,
                    results: matches.slice(0, args.limit ?? 10)};
            }),
    ];
}
