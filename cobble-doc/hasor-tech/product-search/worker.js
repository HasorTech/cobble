// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import {searchByWorker as original} from '@easyops-cn/docusaurus-search-local/dist/client/client/theme/searchByWorker.js';
import {searchInput} from './input';
export {fetchIndexesByWorker} from '@easyops-cn/docusaurus-search-local/dist/client/client/theme/searchByWorker.js';

// 0.55 uses promises. Keep the navbar and the full page independent when a
// slow document download finishes after the user has shortened the query.
const latest = new Map();
export async function searchByWorker(baseUrl, context, input, limit) {
    const task = searchInput(input, limit, value => original(baseUrl, context, value, limit));
    latest.set(limit, task);
    await task;
    return latest.get(limit);
}
