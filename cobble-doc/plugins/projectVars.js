const path = require('node:path');
const {javaVersions} = require('../hasor-tech/knowledge/java');
const {version: lastReleaseVer, lastReleaseTime} = require('../package.json');

const {additional} = javaVersions({
    siteDir: path.resolve(__dirname, '..'), project: 'cobble', version: lastReleaseVer,
});

const projectVars = {
    developmentVer: additional.find(v => v.endsWith('-SNAPSHOT')) ?? lastReleaseVer,
    lastReleaseVer,
    lastReleaseTime,
    lastReleaseNotesPath: `./${lastReleaseVer.split('.')[0]}.x/v${lastReleaseVer}.md`,
};

function replaceVariables(value) {
    return value.replace(/@project\.([A-Za-z][A-Za-z0-9_]*)@/g, (token, name) => {
        if (!Object.hasOwn(projectVars, name) || typeof projectVars[name] !== 'string') {
            throw new Error(`Unknown or invalid project variable: ${token}`);
        }
        return projectVars[name];
    });
}

module.exports = {projectVars, replaceVariables};
