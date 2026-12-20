// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
const {mkdir, readFile, writeFile} = require('node:fs/promises');
const path = require('node:path');

async function buildJavaIndex({siteDir, output}) {
    const file = path.join(siteDir, 'build/java-api/api.json');
    const disabled = process.env.HASOR_JAVA_API === 'off';
    const data = disabled ? '[]\n' : await readFile(file, 'utf8');
    const rows = JSON.parse(data);
    if (!Array.isArray(rows) || (!disabled && !rows.length) || rows.some(row =>
        !row.module || !row.type || !row.signature || 'version' in row || 'revision' in row || 'tag' in row)) {
        throw new Error('Invalid local Java API index: ' + file);
    }
    await mkdir(output, {recursive: true});
    await writeFile(path.join(output, 'api.json'), data);
    return {count: rows.length, modules: [...new Set(rows.map(row => row.module))].sort()};
}

// Existing projectVars consumers fall back to the site's release number.
module.exports = {buildJavaIndex, javaVersions: () => ({additional: []})};
