// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
import siteConfig from '@generated/docusaurus.config';
import i18n from '@generated/i18n';

const language = i18n.currentLocale === 'en' ? 'en' : 'zh';
const project = siteConfig.customFields.ecosystemSite;
const base = siteConfig.baseUrl;
let documents;

async function loadDocuments() {
    const response = await fetch(base + 'knowledge/documents.json');
    if (!response.ok) throw new Error('Document index unavailable');
    const records = await response.json();
    return records.filter(row => row.project === project && row.language === language &&
        row.id.startsWith(base + 'docs/'));
}

async function searchQuestion(input, limit) {
    documents ??= loadDocuments().catch(error => {
        documents = undefined;
        throw error;
    });
    const [records, {rank, bestSection, searchTerms}] = await Promise.all([documents, import('../knowledge/rank.mjs')]);
    const terms = searchTerms(input, language).split(/\s+/).filter(term => term.length > 1)
        .sort((a, b) => b.length - a.length);
    return rank(records, input, limit, language).map(({record, score}) => {
        const section = bestSection(record, input);
        const title = section && section.title !== record.title ? record.title + ' · ' + section.title : record.title;
        const tokens = terms.filter(term => title.toLowerCase().includes(term));
        // Both versions require a non-empty Lunr position list, even on a
        // semantic match with no literal tokens. Their renderer escapes the text.
        const metadata = {title: {t: {position: [[0, title.length]]}}};
        return {
            type: 0, score, tokens, metadata,
            document: {i: record.id, t: title, u: record.id, h: section ? '#' + section.id : '', b: []},
        };
    });
}

export async function searchInput(input, limit, local) {
    const value = input.trim();
    const han = value.match(/\p{Script=Han}/gu)?.length ?? 0;
    if (han < 7 && value.split(/\s+/).length < 5) return local(input);
    try {
        const hits = await searchQuestion(value, limit);
        if (hits.length) return hits;
    } catch {
        // A development server may still be preparing its document preview.
    }
    // Never feed an unbounded Chinese sentence back to the legacy tokenizer.
    const keyword = value.match(/[A-Za-z0-9_$]{2,64}|\p{Script=Han}{1,4}/u)?.[0];
    return keyword ? local(keyword) : [];
}
