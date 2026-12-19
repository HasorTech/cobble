"""HTTP metadata for the UTF-8 text published by the documentation sites."""

import mimetypes


JSON_CONTENT_TYPE = "application/json; charset=utf-8"

# The platform MIME database may omit Markdown, modules and schema files.
_TEXT_TYPES = {
    ".txt": "text/plain",
    ".md": "text/markdown",
    ".markdown": "text/markdown",
    ".mdx": "text/markdown",
    ".html": "text/html",
    ".css": "text/css",
    ".js": "text/javascript",
    ".mjs": "text/javascript",
    ".cjs": "text/javascript",
    ".json": "application/json",
    ".map": "application/json",
    ".webmanifest": "application/manifest+json",
    ".svg": "image/svg+xml",
    ".xml": "application/xml",
    ".rss": "application/rss+xml",
    ".atom": "application/atom+xml",
    ".xsd": "application/xml",
    ".xsl": "application/xslt+xml",
    ".dtd": "application/xml-dtd",
    ".yaml": "application/yaml",
    ".yml": "application/yaml",
}


def content_headers(file):
    media = _TEXT_TYPES.get(file.suffix.lower())
    if not media and file.name.upper() in {"LICENSE", "NOTICE", "CNAME"}:
        media = "text/plain"
    if not media:
        media, encoding = mimetypes.guess_type(file.name)
        if not media:
            return {}
        # For compound names such as *.js.gz, guess_type reports the inner type.
        if encoding or not (media.startswith("text/") or media.endswith(("+json", "+xml"))
                            or media in {"application/javascript", "application/xml", "application/json"}):
            return {"Content-Type": media}
    return {"Content-Type": media + "; charset=utf-8"}
