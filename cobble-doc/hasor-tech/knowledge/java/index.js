// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
const {execFileSync} = require('node:child_process');
const {createHash} = require('node:crypto');
const {existsSync, readFileSync, readdirSync} = require('node:fs');
const {mkdir, writeFile} = require('node:fs/promises');
const path = require('node:path');

class Unavailable extends Error {}

const sharedRepository = new Set(['dataql', 'dataway']);
const tagPrefixes = {hasor: 'Release.Hasor-', cobble: 'Release.Cobble-'};
const maxBuffer = 64 * 1024 * 1024;

function repository(siteDir, project) {
    return path.resolve(siteDir, sharedRepository.has(project) ? '../..' : '..');
}

function gradleVersion(properties) {
    const value = properties.match(/^[ \t]*version[ \t]*[=:][ \t]*([^\r\n]*)$/m)?.[1].trim();
    if (!value || !/^\d+\.\d+\.\d+(?:-[\w.-]+)?$/.test(value)) {
        throw new Error('Missing or invalid version in gradle.properties');
    }
    return value;
}

// A release guide keeps its tagged API. A snapshot guide follows the checkout
// even after Gradle advances to the next development cycle.
function javaVersions({siteDir, project, version}) {
    const file = path.join(repository(siteDir, project), 'gradle.properties');
    let current;
    if (existsSync(file)) {
        current = gradleVersion(readFileSync(file, 'utf8'));
    } else if (process.env.HASOR_JAVA_API === 'required') {
        throw new Error('Missing ' + file + ' for ' + project);
    }
    if (current && version.endsWith('-SNAPSHOT')) version = current;
    const additional = new Set();
    if (current?.endsWith('-SNAPSHOT')) additional.add(current);
    const releases = JSON.parse(process.env.HASOR_API_VERSIONS || '{}')[project] ?? [];
    if (!Array.isArray(releases)) throw new Error('Expected an array of API versions for ' + project);
    for (const release of releases) {
        if (typeof release !== 'string' || !/^\d+\.\d+\.\d+(?:-[\w.-]+)?$/.test(release)) {
            throw new Error('Invalid API version for ' + project);
        }
        if (!release.endsWith('-SNAPSHOT')) additional.add(release);
    }
    additional.delete(version);
    return {version, additional: [...additional]};
}

function git(cwd, ...args) {
    return execFileSync('git', args, {cwd, maxBuffer, stdio: ['pipe', 'pipe', 'pipe']}).toString('utf8').trim();
}

// Map Gradle directory overrides to artifact IDs without evaluating the build.
// The Neta 1.x release was published from Maven, with matching directory names.
function modulesFor(project, settings) {
    const modules = new Map();
    if (settings.includes('<project ')) {
        for (const [, name] of settings.replace(/<!--[\s\S]*?-->/g, '').matchAll(/<module>(neta-(?:all|core|codec-\w+))<\/module>/g)) {
            modules.set(name, name);
        }
    } else {
        const directories = new Map([...settings.matchAll(/project\(['"]:(.+?)['"]\)\.projectDir\s*=\s*file\(['"](.+?)['"]\)/g)]
            .map(([, name, dir]) => [name, dir]));
        for (const [, name] of settings.matchAll(/^\s*include\s+['"]([\w-]+)['"]/gm)) {
            if (/(?:^|-)(?:test|example|performance|gateway|console|native|lab)(?:-|$)/.test(name)) continue;
            if (sharedRepository.has(project) && !name.startsWith(project + '-')) continue;
            if (project === 'neta' && !name.startsWith('neta-')) continue;
            const dir = directories.get(name) ?? name;
            if (!/^[\w-]+(?:\/[\w-]+)*$/.test(dir)) throw new Error('Invalid module directory: ' + dir);
            modules.set(dir, name);
        }
    }
    if (!modules.size) throw new Error('No Java library modules for ' + project);
    return modules;
}

function release(root, project, version) {
    const tag = (tagPrefixes[project] || 'v') + version;
    let revision;
    try {
        revision = git(root, 'rev-parse', '--verify', '--quiet', 'refs/tags/' + tag + '^{commit}');
    } catch (error) {
        if (error.status !== 1) throw error;
        throw new Unavailable('Missing Git release tag ' + tag + '. Fetch the release tags before building.');
    }
    const show = file => git(root, 'show', revision + ':' + file);
    const maven = project === 'neta' && version.startsWith('1.');
    const settings = show(maven ? 'pom.xml' : 'settings.gradle');
    const declared = maven ? settings.match(/<version>([^<]+)<\/version>/)?.[1]
        : gradleVersion(show('gradle.properties'));
    if (declared !== version) throw new Error('Version mismatch for ' + tag + ': ' + declared);

    const modules = modulesFor(project, settings);
    const files = [];
    const tree = git(root, 'ls-tree', '-rz', revision, '--', ...modules.keys());
    for (const entry of tree.split('\0')) {
        const match = entry.match(/^100\d+ blob (\w+)\t((.+)\/src\/main\/java\/.+\.java)$/);
        if (!match || !modules.has(match[3])) continue;
        files.push({path: match[2], module: modules.get(match[3]), oid: match[1]});
    }
    // Read raw blobs in a single Git process. Never check out or run tagged code.
    const blobs = execFileSync('git', ['cat-file', '--batch'], {
        cwd: root, input: files.map(f => f.oid + '\n').join(''), maxBuffer,
    });
    let offset = 0;
    for (const file of files) {
        const header = blobs.indexOf(10, offset);
        const [oid, type, length] = blobs.toString('ascii', offset, header).split(' ');
        if (type !== 'blob' || oid !== file.oid) throw new Error('Missing source blob for ' + file.path);
        offset = header + 1 + Number(length);
        file.source = blobs.subarray(header + 1, offset);
        offset++;
    }
    return {files, tag, revision};
}

function snapshot(root, project, version) {
    const properties = readFileSync(path.join(root, 'gradle.properties'), 'utf8');
    if (gradleVersion(properties) !== version) throw new Error('Snapshot version differs from ' + version);
    const settings = readFileSync(path.join(root, 'settings.gradle'), 'utf8');
    const files = [];
    for (const [dir, module] of modulesFor(project, settings)) {
        const folder = dir + '/src/main/java';
        const full = path.join(root, folder);
        if (!existsSync(full)) continue;
        for (const entry of readdirSync(full, {recursive: true, withFileTypes: true})) {
            if (!entry.isFile() || !entry.name.endsWith('.java')) continue;
            const file = path.join(entry.parentPath, entry.name);
            files.push({path: path.relative(root, file).split(path.sep).join('/'), module, source: readFileSync(file)});
        }
    }
    files.sort((a, b) => a.path < b.path ? -1 : a.path > b.path ? 1 : 0);
    return {files, tag: null};
}

function extract({siteDir, project, version}) {
    const root = repository(siteDir, project);
    if (!existsSync(path.join(root, 'gradle.properties')) && !existsSync(path.join(root, 'pom.xml'))) {
        throw new Unavailable('Code repository unavailable');
    }
    if (typeof version !== 'string' || !/^[\w.+-]+$/.test(version)) throw new Error('Invalid API version');
    const dev = version.endsWith('-SNAPSHOT');
    const {files, tag, revision} = dev ? snapshot(root, project, version) : release(root, project, version);
    if (!files.length) throw new Error('No library sources for ' + project);
    // The scanner consumes length-prefixed UTF-8 records on stdin, with no temporary checkout.
    const frames = [];
    for (const file of files) {
        for (const data of [Buffer.from(file.module), Buffer.from(file.path), file.source]) {
            const length = Buffer.alloc(4);
            length.writeUInt32BE(data.length);
            frames.push(length, data);
        }
    }
    const input = Buffer.concat(frames);
    const sourceHash = createHash('sha256').update(input).digest('hex');
    const java = process.env.JAVA_HOME ? path.join(process.env.JAVA_HOME, 'bin', 'java') : 'java';
    const result = execFileSync(java, [
        '-Dfile.encoding=UTF-8', '-Xmx512m', '--source', '17', path.join(__dirname, 'JavaIndex.java'),
    ], {input, maxBuffer, encoding: 'utf8', stdio: ['pipe', 'pipe', 'pipe']});
    if (!result.trim()) throw new Error('No public Java declarations for ' + project);
    const metadata = {version, tag, revision: revision || 'sha256:' + sourceHash};
    const group = project === 'nhttp' ? 'net.hasor.nhttp' : 'net.hasor';
    const rows = result.trim().split('\n').map(line => ({...JSON.parse(line), group, ...metadata}));
    const modules = [...new Set(rows.map(row => row.module))].sort();
    return {rows, summary: {...metadata, modules, sourceHash, count: rows.length}};
}

async function buildJavaIndex({siteDir, project, version, output}) {
    const mode = process.env.HASOR_JAVA_API || 'auto';
    if (!['auto', 'required', 'off'].includes(mode)) throw new Error('Invalid HASOR_JAVA_API mode: ' + mode);
    let result;
    try {
        if (mode === 'off') throw new Unavailable('disabled by HASOR_JAVA_API');
        result = extract({siteDir, project, version});
    } catch (error) {
        const unavailable = error instanceof Unavailable || (error.code === 'ENOENT' && error.syscall?.startsWith('spawnSync'))
            || /invalid source release|invalid value for --source|invalid flag: --source|Unrecognized option: --source|not a git repository/.test(error.stderr);
        if (!unavailable || mode === 'required') throw error;
        const reason = error instanceof Unavailable ? error.message : 'Git and JDK 17+ are required for Java API indexing';
        if (mode !== 'off') console.warn('[knowledge] ' + project + ': ' + reason);
        result = {rows: [], summary: {version, count: 0, modules: [], reason}};
    }
    await mkdir(output, {recursive: true});
    await writeFile(path.join(output, 'api.json'), JSON.stringify(result.rows) + '\n');
    return result.summary;
}

module.exports = {buildJavaIndex, javaVersions};
