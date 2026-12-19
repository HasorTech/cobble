// Licensed under the Apache License, Version 2.0. See LICENSE.txt.

// A fence longer than the longest embedded run also works for Markdown samples.
function ticks(text, minimum) {
    const runs = text.match(/`+/g) ?? [];
    return '`'.repeat(runs.reduce((size, run) => Math.max(size, run.length + 1), minimum));
}

function escapeText(value) {
    return value.replace(/\s+/g, ' ').replace(/[\\`*\[\]<>]/g, '\\$&');
}

function destination(value, base) {
    if (!value || !URL.canParse(value, base)) return '';
    const url = new URL(value, base);
    // Inline data images can be very large. Retain their alternative text.
    if (!['http:', 'https:', 'mailto:'].includes(url.protocol)) return '';
    return url.href.replaceAll('(', '%28').replaceAll(')', '%29');
}

// Serialize the rendered article, so MDX components, resolved links and release
// variables match the published page. Offsets are JS string indices, end exclusive.
function extractDocument($, canonicalUrl) {
    const root = $('.theme-doc-markdown, article .markdown').first().clone();
    root.find('[data-article-lead], script, style, nav, button, .hash-link, .table-of-contents, [class*="tableOfContentsInline"], .pagination-nav, .admonitionIcon, [class*="admonitionIcon"], .token-line-number').remove();

    // Docusaurus renders inactive tabs with hidden panels. Serialize them in DOM
    // order and put each tab's label next to its own content, including nested tabs.
    root.find('[role=tablist]').each((_, list) => {
        const names = $(list).find('[role=tab]').map((_, tab) => $(tab).text().trim()).get();
        const container = $(list).parent();
        container.find('[role=tabpanel]').filter((_, panel) =>
            !$(panel).parentsUntil(container).is('[role=tabpanel]'))
            .each((i, panel) => {
                if (names[i]) $(panel).prepend($('<p>').append($('<strong>').text(names[i])));
            });
        $(list).remove();
    });

    function inline(node) {
        if (node.type === 'text') return escapeText(node.data);
        if (node.type !== 'tag') return '';
        const el = $(node);
        if (node.name === 'code') {
            const text = el.text();
            const delim = ticks(text, 1);
            const space = /^`|`$/.test(text) ? ' ' : '';
            return delim + space + text + space + delim;
        }
        if (node.name === 'img') {
            const alt = escapeText(el.attr('alt') ?? '');
            const src = destination(el.attr('src'), canonicalUrl);
            return src ? `![${alt}](${src})` : alt;
        }
        if (node.name === 'br') return '<br>';
        const text = node.children.map(inline).join('');
        if (node.name === 'strong' || node.name === 'b') return `**${text}**`;
        if (node.name === 'em' || node.name === 'i') return `*${text}*`;
        if (node.name === 'a' && text) {
            const href = destination(el.attr('href'), canonicalUrl);
            if (href) return `[${text}](${href})`;
        }
        return text;
    }

    let markdown = '';
    const sections = [];
    const examples = [];
    const open = [];

    function finish(level) {
        while (open.length && open.at(-1).level >= level) open.pop().end = markdown.length;
    }

    function codeBlock(el) {
        const code = el.find('code').first();
        const language = /\blanguage-([\w+#.-]+)/.exec(
            [el, code, el.closest('.theme-code-block')].map(e => e.attr('class')).join(' '))?.[1] ?? 'text';
        const lines = el.find('.token-line');
        const text = lines.length ? lines.map((_, line) => $(line).text()).get().join('\n')
            : (code.length ? code : el).text().replace(/\n$/, '');
        const fence = ticks(text, 3);
        markdown += fence + language + '\n';
        const start = markdown.length;
        markdown += text;
        examples.push({language, section: open.at(-1)?.id ?? '', start, end: markdown.length});
        markdown += '\n' + fence + '\n\n';
    }

    function table(el) {
        el.find('tr').each((i, row) => {
            const cells = $(row).children('td,th').map((_, cell) =>
                inline(cell).trim().replaceAll('|', '\\|')).get();
            markdown += '| ' + cells.join(' | ') + ' |\n';
            if (i === 0) markdown += '| ' + cells.map(() => '---').join(' | ') + ' |\n';
        });
        markdown += '\n';
    }

    function blocks(el, indent = '') {
        let pending = '';
        function flush() {
            if (pending.trim()) markdown += pending.trim() + '\n\n';
            pending = '';
        }
        for (const node of el.contents()) {
            const tag = node.name;
            if (!/^(?:div|section|header|figure|details|summary|p|h[1-6]|ol|ul|pre|hr|table|blockquote)$/.test(tag)) {
                pending += inline(node);
                continue;
            }
            flush();
            const child = $(node);
            if (/^h[1-6]$/.test(tag)) {
                const level = Number(tag[1]);
                const id = child.attr('id');
                finish(level);
                if (id) {
                    const section = {id, title: child.text().trim(), level, start: markdown.length};
                    sections.push(section);
                    open.push(section);
                }
                markdown += '#'.repeat(level) + ' ' + inline(node).trim() + (id ? ` {#${id}}` : '') + '\n\n';
            } else if (tag === 'pre') {
                codeBlock(child);
            } else if (tag === 'table') {
                table(child);
            } else if (tag === 'hr') {
                markdown += '---\n\n';
            } else if (tag === 'ul' || tag === 'ol') {
                const start = Number(child.attr('start') ?? 1);
                child.children('li').each((i, li) => {
                    const marker = tag === 'ul' ? '- ' : `${start + i}. `;
                    markdown += indent + marker;
                    blocks($(li), indent + ' '.repeat(marker.length));
                });
            } else if (tag === 'blockquote') {
                child.children('p').each((_, p) => $(p).append('<br>'));
                markdown += '> ' + inline(node).trim().replace(/<br>$/, '').replaceAll('<br>', '\n> ') + '\n\n';
            } else if (tag === 'summary' || /codeBlockTitle|admonitionHeading/.test(child.attr('class') ?? '')) {
                markdown += '**' + inline(node).trim() + '**\n\n';
            } else {
                blocks(child, indent);
            }
        }
        flush();
    }

    blocks(root);
    finish(1);
    return {markdown, sections, examples};
}

// Upgrade and development guides also live under releases/.
function releaseTag(route) {
    return /^\/?docs\/releases\/(?:[^/]+\/)*(latest|v?\d+\.\d+\.\d+(?:-[\w.-]+)?)\/?$/.exec(route)?.[1];
}

module.exports = {extractDocument, releaseTag};
