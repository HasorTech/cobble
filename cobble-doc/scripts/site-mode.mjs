// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import {spawn, spawnSync} from 'node:child_process';

const [mode, command, ...args] = process.argv.slice(2);
if (mode === 'build') {
    // Keep production codegen away from the running dev server's config and routes.
    process.env.DOCUSAURUS_GENERATED_FILES_DIR_NAME ??= '.docusaurus/production';
    await import('@docusaurus/core/bin/docusaurus.mjs');
    process.exit(process.exitCode ?? 0);
}
if (mode === 'java-api') {
    if (process.env.HASOR_JAVA_API === 'off') process.exit(0);
    const command = process.platform === 'win32' ? 'gradlew.bat' : './gradlew';
    const result = spawnSync(command, [':generateJavaApi'], {
        cwd: '..', stdio: 'inherit', shell: process.platform === 'win32',
    });
    if (result.error) throw result.error;
    process.exit(result.status ?? 1);
}
if (!['alone', 'portal'].includes(mode) || command !== 'build') {
    console.error('Usage: site-mode.mjs <alone|portal> build [options]');
    process.exit(2);
}

const env = {...process.env, ECOSYSTEM_BUILD_MODE: mode};
if (mode === 'portal') {
    delete env.DOCS_URL;
    delete env.DOCS_BASE_URL;
}
const forwarded = args.length ? ['--', ...args] : [];
const child = spawn('npm', ['run', command, ...forwarded], {env, stdio: 'inherit'});
for (const signal of ['SIGINT', 'SIGTERM']) {
    process.once(signal, () => child.kill(signal));
}
child.on('error', error => {
    console.error(error.message);
    process.exitCode = 1;
});
child.on('exit', code => {
    process.exitCode = code ?? 1;
});
