"""Opt-in publication notifications shared by independently built Hasor sites."""

from concurrent.futures import ThreadPoolExecutor
from hashlib import sha256
from html.parser import HTMLParser
import json
import os
import re
import sys
from urllib.error import HTTPError
from urllib.parse import quote, unquote, urlsplit
from urllib.request import HTTPRedirectHandler, Request, build_opener
from xml.etree import ElementTree

from deploy_content import JSON_CONTENT_TYPE
from deploy_site import SITE_NAME
from deploy_to_oss import owns_portal_path

KEY_FILE = "indexnow-key.txt"
ENDPOINT = "https://api.indexnow.org/indexnow"
BATCH_SIZE = 1000


class Page(HTMLParser):
    """Hash editorial content, ignoring build timestamps, bundle names and generated CSS."""

    def __init__(self, content):
        super().__init__()
        self.canonical = None
        self.noindex = False
        self.capture = None
        self.digest = sha256()
        self.feed(content.decode("utf-8"))
        self.close()

    def add(self, *values):
        self.digest.update(json.dumps(values, ensure_ascii=False).encode("utf-8"))

    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if tag == "link" and attrs.get("rel") == "canonical":
            self.canonical = attrs.get("href")
        if tag == "meta":
            name = attrs.get("name")
            if name == "robots":
                self.noindex |= "noindex" in attrs.get("content", "").lower()
            if name in ("description", "keywords"):
                self.add(name, attrs.get("content"))
        if not self.capture and tag in ("title", "main"):
            self.capture = tag
        if self.capture:
            self.add(tag, *(attrs.get(k) for k in ("id", "alt", "src", "href")))

    def handle_endtag(self, tag):
        if tag == self.capture:
            self.capture = None

    def handle_data(self, data):
        if self.capture:
            self.add(data)


class NoRedirect(HTTPRedirectHandler):
    def redirect_request(self, *args, **kwargs):
        return None


def fetch(url):
    with build_opener(NoRedirect).open(url, timeout=12) as reply:
        if reply.status != 200:
            raise ValueError(f"Unexpected HTTP {reply.status}")
        return reply.read()


class Publication:
    def __init__(self, config, mode, output, files, dry_run):
        self.mode = mode
        self.config = config
        self.key = os.environ.get("HASOR_INDEXNOW_KEY", "")
        if not re.fullmatch(r"[a-zA-Z0-9-]{8,128}", self.key):
            raise ValueError("Set HASOR_INDEXNOW_KEY to an 8–128 character IndexNow key.")
        cdn = urlsplit(config["cdnUrl"])
        self.origin = config.get("publicUrl", f"{cdn.scheme}://{cdn.netloc}")
        self.base = config.get("baseUrl", "/") if mode == "alone" else "/"
        self.key_url = self.origin + self.base + KEY_FILE
        self.state_key = config["prefix"] + f"_deploy-state/{SITE_NAME}/indexnow-{mode}.json"
        self.target = dict(site=SITE_NAME, mode=mode, public=self.origin + self.base,
                           bucket=config["bucketName"], prefix=config["prefix"])
        self.current = self.snapshot(output, files)
        print(f"IndexNow: validated {len(self.current)} canonical pages.")
        if mode == "alone" or SITE_NAME == "www":
            if not dry_run:
                (output / KEY_FILE).write_text(self.key, encoding="utf-8")
                if output / KEY_FILE not in files:
                    files.append(output / KEY_FILE)
            print(f"IndexNow: publish {self.key_url}")
        else:
            print(f"IndexNow: portal-managed verification file at {self.key_url}")

    def page_path(self, url):
        parsed = urlsplit(url)
        path = unquote(parsed.path, errors="strict")
        if (f"{parsed.scheme}://{parsed.netloc}" != self.origin
                or "?" in url or "#" in url or any(ord(c) < 32 for c in url)
                or not path.startswith(self.base) or any(c in path for c in ("\\", "%", "?", "#"))
                or any(ord(c) < 32 for c in path)):
            raise ValueError(f"Invalid IndexNow URL: {url!r}")
        name = path[len(self.base):].rstrip("/")
        if ("//" in path or name.split("/")[0] not in ("cn", "en")
                or any(part in ("", ".", "..") for part in name.split("/"))):
            raise ValueError(f"Invalid IndexNow page path: {url!r}")
        artifact = name + "/index.html"
        if self.mode == "portal" and not owns_portal_path(artifact):
            raise ValueError(f"Outside this site's published paths: {url!r}")
        return artifact

    def snapshot(self, output, files):
        # A truncated sitemap cannot cause false retirements, even on a shared portal.
        artifacts = {file.relative_to(output).as_posix(): file for file in files}
        pages = {}
        mount = f"{SITE_NAME}/" if self.mode == "portal" and SITE_NAME != "www" else ""
        for locale in ("cn", "en"):
            prefix = f"{locale}/{mount}"
            xml = ElementTree.parse(artifacts[prefix + "sitemap.xml"])
            urls = xml.findall("{*}url/{*}loc")
            if not urls:
                raise ValueError(f"Empty IndexNow sitemap: {locale}")
            for loc in urls:
                url = loc.text.strip()
                path = self.page_path(url)
                if not path.startswith(prefix) or path not in artifacts or path in pages:
                    raise ValueError(f"Unexpected, duplicate or unbuilt IndexNow URL: {url}")
                pages[path] = url
        result = {}
        for path, file in artifacts.items():
            if not path.endswith("/index.html") or not path.startswith(("cn/", "en/")):
                continue
            page = Page(file.read_bytes())
            if page.noindex and path not in pages:
                continue
            url = pages.get(path)
            if not url or page.noindex or not page.canonical or unquote(page.canonical) != unquote(url):
                raise ValueError(f"IndexNow sitemap/canonical disagreement: {path}")
            escaped = self.origin + quote(unquote(urlsplit(url).path))
            result[escaped] = page.digest.hexdigest()
        return result

    def previous(self, bucket):
        from oss2.exceptions import NoSuchKey

        try:
            saved = json.loads(bucket.get_object(self.state_key).read())
        except NoSuchKey:
            return {}
        if saved.get("version") != 1 or saved.get("target") != self.target:
            raise ValueError("IndexNow state has a different publication target.")
        pages = saved["pages"]
        for url, digest in pages.items():
            self.page_path(url)
            if not re.fullmatch(r"[a-f0-9]{64}", digest):
                raise ValueError("Invalid saved IndexNow fingerprint.")
        return pages

    def visible(self, url):
        try:
            page = Page(fetch(url))
            return (url in self.current and not page.noindex and page.canonical
                    and unquote(page.canonical) == unquote(url)
                    and page.digest.hexdigest() == self.current[url])
        except HTTPError as error:
            return url not in self.current and error.code in (404, 410)
        except (OSError, ValueError):
            return False

    def submit(self, urls):
        body = {"host": urlsplit(self.origin).hostname, "key": self.key,
                "keyLocation": self.key_url, "urlList": urls}
        request = Request(ENDPOINT, json.dumps(body).encode("utf-8"),
                          headers={"Content-Type": JSON_CONTENT_TYPE})
        with build_opener(NoRedirect).open(request, timeout=30) as response:
            if response.status not in (200, 202):
                raise ValueError(f"IndexNow returned HTTP {response.status}")
            status = "key verification pending" if response.status == 202 else "received"
            print(f"IndexNow: {len(urls)} URLs submitted ({status}).")

    def notify(self):
        """Run only after upload and CDN refresh. Advance only acknowledged fingerprints."""
        import oss2

        bucket = oss2.Bucket(oss2.Auth(self.config["accessKeyId"], self.config["accessKeySecret"]),
                             self.config["endpoint"], self.config["bucketName"])
        baseline = self.previous(bucket)
        changed = sorted(url for url in self.current.keys() | baseline.keys()
                         if baseline.get(url) != self.current.get(url))
        print(f"IndexNow: {len(changed)} URLs changed.")
        if not changed:
            return
        if fetch(self.key_url).decode("utf-8").strip() != self.key:
            raise ValueError("Published IndexNow verification file does not match.")
        deferred = []
        for offset in range(0, len(changed), BATCH_SIZE):
            batch = changed[offset:offset + BATCH_SIZE]
            with ThreadPoolExecutor(max_workers=6) as pool:
                ready = []
                for url, ok in zip(batch, pool.map(self.visible, batch)):
                    (ready if ok else deferred).append(url)
            if not ready:
                continue
            self.submit(ready)
            for url in ready:
                if url in self.current:
                    baseline[url] = self.current[url]
                else:
                    baseline.pop(url)
            state = {"version": 1, "target": self.target, "pages": baseline}
            bucket.put_object(self.state_key, json.dumps(state).encode("utf-8"),
                              headers={"Content-Type": JSON_CONTENT_TYPE, "x-oss-object-acl": "private"})
        if deferred:
            print(f"IndexNow: {len(deferred)} URLs not yet visible or retired. "
                  f"Retry on next --indexnow publication. First: {deferred[0]}", file=sys.stderr)


def notify_after_publish(publication):
    if publication:
        try:
            publication.notify()
        except Exception as error:
            print(f"Publication succeeded. IndexNow will retry on the next --indexnow publication: {error}",
                  file=sys.stderr)
