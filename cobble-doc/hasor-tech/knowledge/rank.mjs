// Licensed under the Apache License, Version 2.0. See LICENSE.txt.
// No browser or Node dependencies. The site and the local MCP client share this code.
const projectIds = new Set(['hasor', 'dbvisitor', 'dataway', 'meteor', 'neta', 'cobble', 'nhttp']);
const headingWeights = {exact: 10, alias: 9, contains: 7};
const pageWeights = {title: 6, heading: 22, keyword: 22, description: 13, body: 8, symbol: 22, call: 34};
const sectionWeights = {prose: 2, code: 1, symbol: 10, action: 6, phrase: 6};

// Match compound topics before splitting a question into individual words.
// An alias matches in either direction, including in a one-language index.
const concepts = [
    ['分页', '分页查询', 'pagination', 'paging', 'paginate', 'paginated'],
    ['事务管理', '事务', 'transaction', 'transactions', 'transactional'],
    ['连接池', 'connection pool', 'pooling'],
    ['连接', 'connection', 'connect'],
    ['数据源', 'data source', 'datasource'],
    ['数据库', 'database', 'databases'],
    ['主键', 'primary key'], ['批量', 'batch'],
    ['查询', 'query', 'queries'], ['插入', 'insert'], ['删除', 'delete'],
    ['服务发现', 'service discovery'], ['注册中心', 'registry'],
    ['协议栈', 'protocol stack'], ['协议', 'protocol'],
    ['反压', '背压', 'backpressure', 'back pressure'],
    ['客户端', 'client', 'clients'], ['服务端', '服务器', 'server', 'servers'],
    ['超时', '超时时间', 'timeout', 'timeouts', 'time out', 'timed out', 'time-out'],
    ['请求', 'request', 'requests'], ['响应', 'response', 'responses'],
    ['接口', 'api', 'apis', 'endpoint', 'endpoints'],
    ['权限', '访问权限', '权限检查', '权限控制', '操作权限', '访问控制', '授权', '鉴权',
        'permissions', 'permission', 'authorization', 'authorisation', 'authorize', 'access control',
        'access controls', 'control access', 'access permission', 'access permissions'],
    ['认证', '身份认证', '身份验证', 'authentication', 'authenticate'],
    ['配置', 'configuration', 'configure', 'configuring', 'config'],
    ['整合', '集成', '接入', 'integrate', 'integration', 'integrating'],
    ['异步调用', '异步', 'async', 'asynchronous'],
    ['调用', 'invoke', 'invocation', 'call'],
    ['依赖注入', 'dependency injection', 'ioc'],
    ['快速开始', '快速入门', '快速上手', '入门', 'quick start', 'quickstart', 'getting started'],
    ['版本更新', '更新记录', '版本说明', 'release notes', 'changelog', 'release', 'releases'],
    ['spring boot', 'springboot'], ['postgresql', 'postgres', 'pgsql'],
    ['mongodb', 'mongo'], ['sql server', 'mssql'], ['elasticsearch', 'elastic'],
];
const synonyms = new Map(concepts.flatMap(group => group.map(term => [term, group])));
const englishStop = new Set(('how do does can i we you the a an is to in for with on of and from by use using implement what are please ' +
    'why where when which who at or as it its this that there if my some any many few several often usually sometimes').split(' '));
const chineseStop = /(?:请问|如何|怎么|怎样|实现|使用|通过|请教|请|进行|有关|支持|是否|可以|什么|问题|文档|例子|示例|在|和|与|的|了|吗|呢|中)/g;
const chineseFillers = new Set('哪个 哪些 哪里 为何 为什么 怎么样 能不能 一个 一些 每个 好几 很多 有时 经常 通常 总是 可能 只能 需要'.split(' '));
const segmenter = typeof Intl.Segmenter === 'function' && new Intl.Segmenter('zh', {granularity: 'word'});
const han = /\p{Script=Han}/u;
const aliasTerms = [...synonyms.keys()].sort((a, b) => b.length - a.length);
const hanTopics = new RegExp('(' + aliasTerms.filter(term => han.test(term)).join('|') + ')', 'g');
const englishPhrases = new RegExp('\\b(' + aliasTerms.filter(term => term.includes(' ')).join('|') + ')\\b', 'g');

function normalizeQuery(query) {
    return String(query ?? '').slice(0, 512).normalize('NFKC').toLowerCase()
        .replace(/\s+/g, ' ').trim()
        .replace(/\b(db visitor|data ql|data way)\b/g, name => name.replace(' ', ''));
}

export function detectProjects(query) {
    const words = normalizeQuery(query).replace(/\bnet\.hasor\./g, '').match(/[a-z0-9_]+/g) ?? [];
    return [...new Set(words.map(word => word === 'dataql' ? 'dataway' : word).filter(word => projectIds.has(word)))];
}

function termMatcher(term, forms, call = false, symbol = false) {
    const alternatives = call ? [term] : synonyms.get(term) ?? forms ?? [term];
    // Bound Latin words so GET doesn't match getConnection or HSET match HSETNX.
    const version = /^\d+\.\d+/.test(term);
    const tokens = alternatives.map(value => han.test(value) ? value :
        '(?<![a-z0-9_])' + (version ? 'v?' : '') +
        value.replaceAll('.', '\\.').replaceAll('$', '\\$') + '(?![a-z0-9_])');
    const parts = term.split('.');
    return {term, alternatives, call, symbol: call || symbol, match: new RegExp(tokens.join('|')), version,
        member: !version && parts.length > 1 && parts.slice(-2).map(part => termMatcher(part))};
}

// Keep known compounds intact. Split the remaining prose independently of
// the vocabulary of a particular product or the presence of a translation.
function chineseWords(piece, recoverPairs) {
    if (piece.length < 4) return [piece];
    if (!segmenter) return Array.from(piece.matchAll(/(?=(..))/gu), match => match[1]);
    // After a page is selected, recover pairs of unknown characters that
    // would otherwise be lost. Keep them out of Pagefind's AND query.
    const words = [];
    let pending = '';
    for (const {segment} of segmenter.segment(piece)) {
        if (segment.length > 1) {
            words.push(segment);
            pending = '';
        } else if (recoverPairs && pending) {
            words.push(pending + segment);
            pending = '';
        } else {
            pending = segment;
        }
    }
    return words;
}

// Only expand ordinary words in prose. Standalone symbols, qualified members,
// acronyms and mixed-case identifiers keep their exact word boundaries.
function wordForms(term) {
    if (!/^[a-z]{4,}$/.test(term) || /(?:us|is)$/.test(term)) return;
    const verb = /^([a-z]{4,}?)(?:ing|ed)$/.exec(term);
    if (verb) {
        const stem = verb[1].replace(/([bdgmnprt])\1$/, '$1');
        return [stem, stem + 'e', term];
    }
    let base = term;
    if (term.endsWith('ies')) base = term.slice(0, -3) + 'y';
    else if (/(ss|ch|sh|x|z)es$/.test(term)) base = term.slice(0, -2);
    else if (!term.endsWith('ss')) base = term.replace(/s$/, '');
    if (base.length < 4) return;
    if (term !== base) return [base, term];
    if (/[^aeiou]y$/.test(base)) return [base, base.slice(0, -1) + 'ies'];
    return [base, base + (/(ss|ch|sh|x|z)$/.test(base) ? 'es' : 's')];
}

function parseQuestion(query, recoverPairs = false) {
    const text = normalizeQuery(query)
        .replace(/^how (?:to|can i|do i) (?:add|set up|grant|compare) (?=\S+\s+\S+)/, '');
    const projects = detectProjects(text);
    const literal = String(query).slice(0, 512);
    const identifiers = new Map();
    for (const word of literal.match(/[a-zA-Z0-9_$]+/g) ?? []) {
        if (/[A-Z]/.test(word.slice(1))) identifiers.set(word.toLowerCase(), word);
    }
    const calls = new Set(Array.from(literal.matchAll(/([a-zA-Z_$][\w$]*(?:[.#][a-zA-Z_$][\w$]*)*)\(/g),
        ([, name]) => name.toLowerCase().replace('#', '.')));
    const terms = new Set();
    const unsegmented = [];
    for (const part of text.split(englishPhrases)) {
        if (synonyms.has(part)) {
            terms.add(part);
            continue;
        }
        for (const word of part.match(/[a-z0-9_$]+(?:[.#/-][a-z0-9_$]+)*|\p{Script=Han}+/gu) ?? []) {
            if (projectIds.has(word) || (englishStop.has(word) && !identifiers.has(word) && !calls.has(word))) continue;
            if (han.test(word)) {
                for (const piece of word.split(hanTopics)) {
                    if (synonyms.has(piece)) terms.add(piece);
                    else for (const fragment of piece.split(chineseStop)) {
                        const tokens = chineseWords(fragment, recoverPairs);
                        if (!tokens.length && fragment.length > 1) unsegmented.push(fragment);
                        for (const token of tokens) {
                            if (token.length > 1 && !chineseFillers.has(token)) terms.add(token);
                        }
                    }
                }
            } else {
                terms.add(word.replace('#', '.').replace(/^v(?=\d+\.)/, ''));
            }
        }
    }
    // If the entire question was split into single characters, try the
    // original phrases instead of dropping an exact title from the results.
    if (!terms.size) {
        for (const fragment of unsegmented) terms.add(fragment);
    }
    // Count a topic once even if the question uses both names, e.g. "API 接口".
    const topics = new Map();
    for (const term of terms) {
        const call = calls.has(term);
        const symbol = !synonyms.has(term) && (/[_$.]/.test(term) || /[a-z][A-Z]/.test(identifiers.get(term) ?? ''));
        const forms = terms.size > 1 && !identifiers.has(term) && !call ? wordForms(term) : undefined;
        const topic = call ? term : synonyms.get(term) ?? forms?.[0] ?? term;
        if (!topics.has(topic)) topics.set(topic, termMatcher(term, forms, call, symbol));
        if (topics.size === 16) break;
    }
    const matchers = [...topics.values()];
    const phrases = new Set();
    // Overlapping trigrams recover terms split by the dictionary. Do not
    // give a second bonus to words that were already recognized intact.
    if (matchers.length >= 3) {
        for (const [, span] of text.matchAll(/(?=(\p{Script=Han}{3}))/gu)) {
            if (!matchers.some(({term}) => term.includes(span))) phrases.add(span);
        }
    }
    return {
        projects, matchers, phrases, text, language: han.test(text) ? 'zh' : 'en',
        release: matchers.some(({version, alternatives}) => alternatives.includes('changelog') || version),
    };
}

// Pagefind uses AND matching. Generate a targeted candidate query without
// filler words, and leave the original search available for literal matches.
export function searchTerms(query, language, {topicsOnly = false} = {}) {
    const {matchers} = parseQuestion(query);
    const selected = topicsOnly ? matchers.filter(m => synonyms.has(m.term)) : matchers;
    return selected.map(({term}) => {
        // A guessed verb stem (e.g. "archiv") is useful for ranking
        // alternatives, but must not become a required Pagefind token.
        const alias = language && synonyms.get(term)?.find(word => han.test(word) === (language === 'zh'));
        return alias || term;
    }).join(' ');
}

function headingText(value) {
    return (value ?? '').toLowerCase().replace(/^\d+(?:\.\d+)*\.?\s+/, '').trim();
}

function headingScore(heading, matcher) {
    if (heading === matcher.term) return headingWeights.exact;
    if (matcher.alternatives.includes(heading)) return headingWeights.alias;
    return matcher.match.test(heading) ? headingWeights.contains : 0;
}

// Preserve contiguous terms even when a tokenizer splits them across
// different words. Count a phrase only once, regardless of repetitions.
function sharesPhrase(label, phrases) {
    for (let i = 0; i + 3 <= label.length; i++) {
        if (phrases.has(label.slice(i, i + 3))) return true;
    }
    return false;
}

function scoreRecord(record, question) {
    const {projects, matchers, language, release} = question;
    const sameProject = projects.includes(record.project);
    if (!matchers.length && !sameProject) return 0;
    const title = headingText(record.title);
    const headings = (record.sections ?? []).map(section => headingText(section.title));
    const keywords = (record.keywords ?? []).map(keyword => keyword.toLowerCase());
    const description = (record.description ?? '').toLowerCase();
    let body;
    let score = 0;
    let hits = 0;
    let titleHits = 0;
    for (const matcher of matchers) {
        const inTitle = headingScore(title, matcher);
        const inSections = headings.some(label => matcher.match.test(label));
        const inKeywords = keywords.some(keyword => matcher.match.test(keyword));
        const inDescription = matcher.match.test(description);
        let weight = inTitle * pageWeights.title + (inSections ? pageWeights.heading : 0)
            + (inKeywords ? pageWeights.keyword : 0) + (inDescription ? pageWeights.description : 0);
        if (matcher.version && inTitle) weight += 45;
        if (record.category === 'release' && matcher.alternatives.includes('changelog')) weight += 15;
        if (inKeywords && matcher.alternatives.some(alias => keywords.includes(alias))) weight += 12;
        if (inTitle) titleHits++;
        const metadata = weight > 0;
        if (!weight) {
            body ??= (record.text ?? '').toLowerCase();
            // A literal function call often only appears in a code block.
            if (matcher.match.test(body)) {
                weight = matcher.call ? pageWeights.call : matcher.symbol ? pageWeights.symbol : pageWeights.body;
            }
            // Java examples often call a method on a variable declared earlier.
            if (matcher.member) {
                const [owner, method] = matcher.member;
                if ((owner.match.test(body) || owner.match.test(description)) && keywords.includes(method.term)) {
                    weight += 22;
                }
            }
        }
        if (weight) {
            // In longer questions, scattered body mentions are weaker
            // evidence of topic coverage than a heading or description.
            hits += metadata || matcher.call || matchers.length <= 2 ? 1 : 0.7;
            // "API" is shared by many pages. Prefer the subject of an API question.
            score += matchers.length > 1 && matcher.alternatives.includes('api') ? weight * 0.5 : weight;
        }
    }
    if (matchers.length) {
        if (!hits) return 0;
        score *= (hits / matchers.length) ** 2;
        // A contiguous title phrase is worth two partial title matches.
        if (question.phrases.size) {
            if (sharesPhrase(title, question.phrases)) score += 84;
            else if (keywords.some(word => sharesPhrase(word, question.phrases))) score += 42;
        }
        // A short title is often shared across platforms or modules. Reward a
        // qualified title only if the same phrase occurs in the description.
        if (titleHits && matchers.length > 1 && description.includes(title)) {
            const qualified = matchers.some(({term}) => {
                if (!keywords.includes(term) || title.includes(term)) return false;
                const gap = han.test(term + title) ? ['', ' '] : [' '];
                return gap.some(space => [term + space + title, title + space + term].some(phrase =>
                    description.includes(phrase) && question.text.includes(phrase)));
            });
            if (qualified) score += pageWeights.heading;
        }
        // In comparisons, a product-specific qualifier can precede a short
        // topic in the question, even if the page title adds a suffix.
        if (sameProject && projects.length > 1 && titleHits && matchers.some(({term}) =>
            keywords.includes(term) && matchers.some(m => m.term !== term && title.startsWith(m.term) &&
                question.text.includes(term + ' ' + m.term) && description.includes(term + ' ' + m.term)))) {
            score += pageWeights.heading;
        }
        if (titleHits > 1) score += 24 * titleHits;
        // A verb such as "query" can be incidental to a command lookup.
        // Prefer a command reference when its exact title and context both match.
        if (hits >= 2 && /^[A-Z][A-Z0-9_]{2,}$/.test(record.title) &&
            matchers.some(m => m.term === title)) score *= 2.2;
    } else {
        score = record.category === 'page' || /overview|介绍|概述/.test(title) ||
            /\/overview\/?$/.test(record.url ?? record.canonical) ? 100 : 10;
    }
    if (record.category === 'release') score *= release ? 1.8 : 0.35;
    if (record.category === 'docs') score *= 1.15;
    if (/\/docs\/guides\//.test(record.url ?? record.canonical)) score *= 1.08;
    if (record.language === language) score *= 1.15;
    return score;
}

/** Return matches without changing the input records or their order. */
export function rank(records, query, limit = 10, preferredLanguage) {
    const question = parseQuestion(query);
    if (preferredLanguage) question.language = preferredLanguage;
    if (!question.matchers.length && !question.projects.length) return [];
    const hits = [];
    for (const record of records) {
        const score = scoreRecord(record, question);
        if (score) hits.push({record, score});
    }
    hits.sort((a, b) => b.score - a.score);
    if (!question.projects.length) return hits.slice(0, Math.max(0, limit));
    // Keep the best matching page for each named project in comparisons.
    // Other projects still provide results when a named project has no hits.
    const pending = new Set(question.projects);
    const first = [], related = [], other = [];
    for (const hit of hits) {
        if (pending.delete(hit.record.project)) first.push(hit);
        else if (question.projects.includes(hit.record.project)) related.push(hit);
        else other.push(hit);
    }
    return [...first, ...related, ...other].slice(0, Math.max(0, limit));
}

// Keep technical names in code searchable, but don't count a package path,
// a Markdown link destination or a generated anchor as explanatory prose.
function sectionFields(record, section) {
    const heading = headingText(section.title);
    if (!Number.isInteger(section.start) || !Number.isInteger(section.end) || !record.text) {
        return {heading, prose: '', code: ''};
    }
    const blocks = [];
    const prose = record.text.slice(section.start, section.end).toLowerCase()
        .replace(/^(`{3,}|~{3,})[^\n]*\n([\s\S]*?)^\1[ \t]*\r?$/gm, (_, fence, body) => {
            blocks.push(body);
            return '\n';
        })
        .replace(/^#{1,6} .+$/gm, '')
        .replace(/\]\([^\n)]*\)/g, ']');
    const code = blocks.join('\n').replace(/^[ \t]*(?:package|import)\s+.*$/gm, '');
    return {heading, prose, code};
}

function sectionMatch({heading, prose, code}, matcher) {
    const label = headingScore(heading, matcher);
    const described = matcher.match.test(prose);
    if (label) {
        // A word-form expansion is weaker than the requested term in a title.
        const direct = heading.includes(matcher.term) || synonyms.has(matcher.term);
        return direct ? label + (described ? sectionWeights.prose : 0) : label / 2;
    }
    if (!described && !matcher.match.test(code)) return 0;
    if (matcher.symbol) return sectionWeights.symbol;
    return described ? sectionWeights.prose : sectionWeights.code;
}

// Evidence for an ordered pair of words is stronger than two mentions in
// unrelated sentences. Allow articles and prepositions between the words.
function hasPhrase(text, matchers) {
    let end = -1;
    for (const matcher of matchers) {
        const hit = matcher.match.exec(text);
        if (!hit) {
            end = -1;
            continue;
        }
        if (end >= 0 && hit.index >= end && hit.index - end < 12 &&
            /^(?:\s+(?:the|an?|of|to|for|by))?\s*$/.test(text.slice(end, hit.index))) return true;
        end = hit.index + hit[0].length;
    }
    return false;
}

// Procedural questions favor instructions over an introduction. Never
// suggest a section on intent alone, without any match for the subject.
const procedural = /如何|怎么|怎样|哪里设置|\bhow (?:to|do|can|should|would)\b/i;
const instructions = /操作步骤|配置|用法示例|安装|实现|解决方法|使用方法|\b(?:steps|instructions|configuration|setup|installation|implementation|solution)\b/;
const background = /^(?:介绍|概述|简介|背景|原理|作用|overview|introduction|background|purpose)$/;

/** Prefer distinctive evidence within this page. Preserve ambiguity between siblings. */
export function bestSection(record, query) {
    if (!record.sections?.length) return null;
    const {matchers} = parseQuestion(query, true);
    if (!matchers.length) return null;
    const candidates = [];
    const frequency = matchers.map(() => 0);
    for (const section of record.sections) {
        if (!section.id) continue;
        const fields = sectionFields(record, section);
        const matches = matchers.map((matcher, i) => {
            const weight = sectionMatch(fields, matcher);
            if (weight) frequency[i]++;
            return weight;
        });
        candidates.push({section, matches, heading: fields.heading, prose: fields.prose});
    }

    // Local inverse document frequency keeps repeated page-wide terminology
    // from drowning out a parameter or operation unique to one section.
    const title = headingText(record.title);
    const rarity = frequency.map((count, i) => {
        const idf = 1 + 0.5 * Math.log((1 + candidates.length) / (1 + count));
        return !matchers[i].symbol && matchers[i].match.test(title) ? idf / 2 : idf;
    });
    const how = procedural.test(query);
    let best = null, high = 0, tied = false;
    for (const {section, matches, heading, prose} of candidates) {
        let score = matches.reduce((total, weight, i) => total + weight * rarity[i], 0);
        if (!score) continue;
        if (hasPhrase(heading, matchers) || hasPhrase(prose, matchers)) score += sectionWeights.phrase;
        if (how && instructions.test(heading)) score += sectionWeights.action;
        if (how && background.test(heading)) score *= 0.5;
        if (score > high) {
            high = score;
            best = section;
            tied = false;
        } else if (score === high) {
            if (section.start > best.start && section.end <= best.end) best = section;
            else if (!(best.start > section.start && best.end <= section.end)) tied = true;
        }
    }
    return tied ? null : best;
}
