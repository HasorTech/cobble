// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
// Appended to runtime.mjs at build time. Only public data is loaded from the site.
import {createInterface as createMcpInput} from 'node:readline';
import {parseArgs as parseMcpArgs} from 'node:util';

function mcpOptions() {
    const {values} = parseMcpArgs({options: {
        'base-url': {type: 'string', default: 'https://www.hasor.net/knowledge/'},
        project: {type: 'string', default: 'www'},
        language: {type: 'string', default: 'zh'},
    }});
    const url = new URL(values['base-url']);
    const local = ['localhost', '127.0.0.1', '[::1]'].includes(url.hostname);
    const secure = url.protocol === 'https:' || (local && url.protocol === 'http:');
    if (!secure || url.username || url.password || url.search || url.hash) {
        throw new Error('Use an HTTPS knowledge directory or HTTP on localhost, without credentials, query or fragment.');
    }
    if (!url.pathname.endsWith('/')) url.pathname += '/';
    if (!/^[a-z][a-z0-9-]*$/.test(values.project)) throw new Error('Invalid project ID.');
    if (!['zh', 'en'].includes(values.language)) throw new Error('Use --language zh or --language en.');
    return {baseUrl: url.href, project: values.project, language: values.language};
}

async function runHasorStdio() {
    const tools = createTools(mcpOptions());
    const descriptions = tools.map(({name, title, description, inputSchema, annotations}) =>
        ({name, title, description, inputSchema, annotations}));
    const info = {name: 'hasor-docs', version: '1.0.0'};
    const capabilities = {tools: {}};
    // The 2026-07-28 discovery and list schemas require explicit cache hints.
    const cacheHints = {ttlMs: 0, cacheScope: 'private'};
    const current = '2026-07-28';
    const handshake = ['2025-11-25', '2025-06-18', '2025-03-26', '2024-11-05'];
    const supported = [current, ...handshake];
    const pending = new Map();
    let negotiated;
    const object = value => value !== null && typeof value === 'object' && !Array.isArray(value);
    const send = (id, reply) => process.stdout.write(JSON.stringify({jsonrpc: '2.0', id, ...reply}) + '\n');
    const fail = (id, code, message, data) => send(id, {error: {code, message, data}});

    function handle(line) {
        let request;
        try {
            request = JSON.parse(line);
        } catch {
            return fail(null, -32700, 'Parse error');
        }
        const {id, method, params = {}} = request ?? {};
        if (!object(request) || request.jsonrpc !== '2.0' || typeof method !== 'string' ||
            (id !== undefined && typeof id !== 'string' && !Number.isSafeInteger(id))) {
            return fail(null, -32600, 'Invalid request');
        }
        if (id === undefined) {
            if (method === 'notifications/cancelled') pending.get(params?.requestId)?.abort();
            return;
        }
        if (pending.has(id)) return fail(null, -32600, 'Duplicate pending request ID');
        if (!object(params) || (params._meta !== undefined && !object(params._meta))) {
            return fail(id, -32602, 'Expected named parameters and object metadata');
        }

        // 2026-07-28 requests are stateless. Earlier clients negotiate once on this pipe.
        if (method === 'initialize') {
            if (typeof params.protocolVersion !== 'string') return fail(id, -32602, 'Expected protocolVersion');
            negotiated = handshake.includes(params.protocolVersion) ? params.protocolVersion : handshake[0];
            return send(id, {result: {protocolVersion: negotiated, capabilities, serverInfo: info}});
        }
        const version = params._meta?.['io.modelcontextprotocol/protocolVersion'];
        const modern = version !== undefined || method === 'server/discover' || !negotiated;
        if (modern) {
            if (typeof version !== 'string') return fail(id, -32602, 'Missing protocol version in _meta');
            if (version !== current) {
                return fail(id, -32022, 'Unsupported protocol version', {supported, requested: version});
            }
            if (!object(params._meta['io.modelcontextprotocol/clientCapabilities'])) {
                return fail(id, -32602, 'Missing client capabilities in _meta');
            }
        }
        const complete = result => send(id, {result: modern
            ? {...result, resultType: 'complete', _meta: {'io.modelcontextprotocol/serverInfo': info}}
            : result});
        switch (method) {
            case 'server/discover':
                return complete({supportedVersions: supported, capabilities, ...cacheHints});
            case 'ping':
                return complete({});
            case 'tools/list':
                if (params.cursor !== undefined) return fail(id, -32602, 'Invalid cursor');
                return complete(modern ? {tools: descriptions, ...cacheHints} : {tools: descriptions});
            case 'tools/call': {
                const tool = tools.find(item => item.name === params.name);
                if (!tool) return fail(id, -32602, 'Unknown tool');
                const args = params.arguments === undefined ? {} : params.arguments;
                if (!object(args)) return fail(id, -32602, 'Expected a tool arguments object');
                if (pending.size >= 8) return fail(id, -32603, 'Too many pending calls, retry later');
                const controller = new AbortController();
                pending.set(id, controller);
                return invoke(tool, args, controller.signal, complete).finally(() => pending.delete(id));
            }
            default:
                return fail(id, -32601, 'Method not found');
        }
    }

    async function invoke(tool, args, signal, complete) {
        try {
            const value = await tool.execute(args, {signal});
            if (signal.aborted) return;
            const result = {content: [{type: 'text', text: JSON.stringify(value)}]};
            if (object(value)) result.structuredContent = value;
            complete(result);
        } catch (error) {
            if (signal.aborted) return;
            const text = String(error?.message || 'Tool execution failed').slice(0, 500);
            complete({isError: true, content: [{type: 'text', text}]});
        }
    }

    const lines = createMcpInput({input: process.stdin, crlfDelay: Infinity});
    // Keep reading while a lookup runs so ping and cancellation stay responsive.
    for await (const line of lines) {
        if (line.trim()) handle(line);
    }
}

runHasorStdio().catch(error => {
    console.error(error.message);
    process.exitCode = 1;
});
