// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import {portalUrl} from '@site/hasor-tech/routes';

// Both locales describe the same organization and codebase. Dataway and
// DataQL share a repository, so the project id disambiguates their entities.
export const publisher = {
    '@type': 'Organization', '@id': portalUrl + '/#organization',
    name: 'Hasor Tech', url: portalUrl + '/',
    sameAs: ['https://gitee.com/hasortech', 'https://github.com/HasorTech'],
};

export function projectEntity({id, name, source}) {
    return {
        '@type': 'SoftwareSourceCode', '@id': portalUrl + '/#project-' + id,
        name, codeRepository: source, programmingLanguage: 'Java', publisher: {'@id': publisher['@id']},
        targetProduct: {
            '@type': 'SoftwareApplication', '@id': portalUrl + '/#software-' + id,
            name, applicationCategory: 'DeveloperApplication', publisher: {'@id': publisher['@id']},
        },
    };
}
