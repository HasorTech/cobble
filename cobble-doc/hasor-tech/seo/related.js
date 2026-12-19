// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
const projects = require('../projects.json');
const {projectUrl, ecosystemUrl} = require('../routes');

// Both the rendered footer and the AI preview use the authored order and localized titles.
function relatedGuides(items, site, english, source, origins = {}) {
    if (items === undefined) return [];
    if (!Array.isArray(items)) throw new Error(source + ': related must be a list');
    const seen = new Set();
    return items.map((item, index) => {
        const fail = reason => { throw new Error(source + ': related[' + index + '] ' + reason); };
        const {project, path, title} = item ?? {};
        const target = projects.find(p => p.id === project);
        if (!target || project === site) fail('expected another project, got ' + project);
        if (typeof title !== 'string' || !title.trim()) fail('missing localized title');
        if (typeof path !== 'string' || !/^\/docs\/(?:[\w.-]+\/)*[\w.-]+\/?(?:#[\w.:-]+)?$/.test(path)
            || path.split('#')[0].split('/').some(part => part === '.' || part === '..')) {
            fail('invalid documentation path ' + path);
        }
        const url = ecosystemUrl(projectUrl(target, english, path), origins);
        const key = url.replace(/\/(?=#|$)/, '');
        if (seen.has(key)) fail('duplicate link ' + url);
        seen.add(key);
        return {project, title: target.name + ' · ' + title.trim(), url};
    });
}

module.exports = {relatedGuides};
