// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import {SearchSourceFactory as original} from '@easyops-cn/docusaurus-search-local/dist/client/client/utils/SearchSourceFactory.js';
import {searchInput} from './input';

// 0.40 uses a synchronous callback and enumerates every combination of Chinese terms.
export function SearchSourceFactory(indexes, dictionary, limit) {
    const source = original(indexes, dictionary, limit);
    let revision = 0;
    return (input, callback) => {
        const current = ++revision;
        const local = value => new Promise(resolve => source(value, resolve));
        searchInput(input, limit, local).then(results => {
            if (current === revision) callback(results);
        });
    };
}
