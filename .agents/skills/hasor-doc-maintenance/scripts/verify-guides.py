"""Run standalone programs and multi-block Schema guides and compare stdout.

Use the documented local Maven artifacts as a set. If incomplete, check the
same version's Gradle build or installed snapshot, reporting the actual version.
MAVEN_REPO_LOCAL restricts Cobble artifacts to the specified repository.
"""
import argparse
import concurrent.futures
import csv
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile
import xml.etree.ElementTree as ET
from guide_runner import build_agent, EXPORT
from schema_examples import fragment_example

SCRIPTS = Path(__file__).resolve().parent
ROOT = SCRIPTS.parents[3] / "cobble-doc"
M2 = Path(os.getenv("MAVEN_REPO_LOCAL", Path.home() / ".m2/repository")).resolve()
VERSIONS = json.loads(subprocess.check_output([
    "node", "-p", "JSON.stringify(require('./plugins/projectVars').projectVars)"
], cwd=ROOT))


def blocks(doc, language):
    return re.findall(r"^```" + language + r"\n(.*?)\n```$", doc, re.M | re.S)


def guide_pages(locale):
    return json.loads(subprocess.check_output(["node", SCRIPTS / "guide-tree.mjs", locale], cwd=ROOT))


PAGES = guide_pages("cn")
if guide_pages("en") != PAGES:
    raise ValueError("Guide paths, order or artifacts differ by locale")
MODULES = {page["id"]: page["artifact"] for page in PAGES if "artifact" in page}
ARTIFACTS = set(MODULES.values())
PROGRAM = re.compile(r"^public class (\w+)", re.M)


def examples(locale):
    guides = ROOT / "docs" / locale / "docusaurus-plugin-content-docs/current/guides"
    for entry in PAGES:
        page = guides / entry["path"]
        slug = entry["id"].removeprefix("guides/")
        doc = page.read_text(encoding="utf8")
        sources = blocks(doc, "java")
        if not sources:
            if slug not in {"overview", "modules", "tool-finder"}:
                raise ValueError(f"No Java example in {page}")
            continue
        module = MODULES[entry["id"]]
        development = "(" + Path(os.path.relpath(guides / entry["intro"], page.parent)).as_posix() + "#development)"
        page_preview = development in doc.split("```java\n", 1)[0]
        if module == "cobble-schema" and not any(PROGRAM.search(src) for src in sources):
            version = "developmentVer" if page_preview else "lastReleaseVer"
            yield (module, VERSIONS[version]), (*fragment_example(slug, doc, guides), slug, doc)
            continue
        outputs = blocks(doc, "text")
        if len(outputs) > len(sources):
            # Model guides also have text diagrams in sections without a program.
            outputs = [text for part in re.split(r"^## ", doc, flags=re.M) if "```java\n" in part
                       for text in blocks(part, "text")]
        if len(outputs) != len(sources):
            raise ValueError(f"Expected one stdout block per program in {page}")
        for src, expected in zip(sources, outputs, strict=True):
            # A guide can mix released and development-only examples.
            before = doc[:doc.index("```java\n" + src)]
            section = before.rsplit("\n## ", 1)[-1]
            preview = page_preview or development in section
            version = "developmentVer" if preview else "lastReleaseVer"
            match = PROGRAM.search(src)
            if not match:
                raise ValueError(f"Expected a standalone Java program in {page}")
            name = match[1]
            if f"-Dexec.mainClass={name}" not in doc:
                raise ValueError(f"Missing run command for {name}")
            yield (module, VERSIONS[version]), (name, src, expected, slug, doc)


PACKAGE = "-Dguide.package=net.hasor.cobble"


def dependency_jar(group, artifact, version):
    gradle = Path(os.getenv("GRADLE_USER_HOME", Path.home() / ".gradle")) / "caches/modules-2/files-2.1"
    filename = f"{artifact}-{version}.jar"
    jar = M2 / group.replace(".", "/") / artifact / version / filename
    if not jar.exists():
        jar = next((gradle / group / artifact / version).glob("*/" + filename), jar)
    if not jar.exists():
        raise FileNotFoundError(f"Missing optional dependency: {jar}")
    return str(jar)


def optional_jars(locale, feature):
    if not feature:
        return
    module = "lang" if feature == "logging" else "schema"
    intro = ROOT / "docs" / locale / "docusaurus-plugin-content-docs/current/guides" / module / "index.md"
    anchor = "jsr380" if feature == "validation-api" else feature
    section = intro.read_text(encoding="utf8").split("{#" + anchor + "}", 1)[1]
    deps = ET.fromstring("<dependencies>" + blocks(section, "xml")[0] + "</dependencies>")
    for dep in deps:
        group, artifact, version = (dep.findtext(tag) for tag in ("groupId", "artifactId", "version"))
        if feature == "validation-api" and artifact != feature:
            continue
        yield dependency_jar(group, artifact, version)
    if feature == "jsr380":
        # Runtime dependencies of Hibernate Validator 6.2.5.Final.
        yield dependency_jar("org.jboss.logging", "jboss-logging", "3.4.1.Final")
        yield dependency_jar("com.fasterxml", "classmate", "1.5.1")


def cobble_jars(version, artifacts):
    # Resolve a complete set. Local development builds must not fill holes in a release.
    def installed(v):
        return {a: M2 / "net/hasor" / a / v / f"{a}-{v}.jar" for a in artifacts}

    jars = installed(version)
    if all(jar.is_file() for jar in jars.values()):
        return jars
    snapshot = version.removesuffix("-SNAPSHOT") + "-SNAPSHOT"
    built = {}
    for artifact in artifacts:
        libs = ROOT.parent / artifact / "build/libs"
        # Modules with shaded dependencies publish their shadowJar.
        suffix = "" if artifact == "cobble-schema" else "-all"
        built[artifact] = libs / f"{artifact}-{snapshot}{suffix}.jar"
    if "MAVEN_REPO_LOCAL" not in os.environ and all(jar.is_file() for jar in built.values()):
        print(f"Local Maven artifacts for {version} incomplete. Checking Gradle build {snapshot}.")
        return built
    local = installed(snapshot)
    if all(jar.is_file() for jar in local.values()):
        print(f"Local Maven artifacts for {version} incomplete. Checking local Maven {snapshot}.")
        return local
    raise FileNotFoundError(next(jar for jar in jars.values() if not jar.is_file()))


def method_keys(knowledge):
    manifest = json.loads((knowledge / "manifest.json").read_text())
    keys = {module: set() for module in ARTIFACTS}
    for api in [manifest["api"], *manifest.get("versions", [])]:
        path = knowledge / api.get("directory", "") / "api.json"
        rows = json.loads(path.read_text(encoding="utf8"))
        if len(rows) != api["count"]:
            raise ValueError(f"Java API count mismatch in {path}")
        for row in rows:
            if row["module"] in keys and row["kind"] == "method":
                keys[row["module"]].add(row["type"] + "." + row["member"])
    for module, methods in keys.items():
        if not methods:
            raise ValueError(f"No {module} methods in {knowledge}")
    return keys


def report_hits(locale, jobs, module, keys, writer):
    # Keep the symbolic owner at each call site separate from runtime dispatch.
    hits = {key: {"source": set(), "callsite": set(), "internal": set(), "entry": set()} for key in keys}
    for home, _, (name, _, _, page, _), agent in jobs:
        if agent and MODULES["guides/" + page] == module:
            source = (home / (name + ".java.calls")).read_text().splitlines()
            runtime = (home / name / "hits").read_text().splitlines()
            for line in source + runtime:
                kind, key = line.split(" ", 1)
                if key in hits:
                    hits[key][kind].add(page + "/" + name)
    missing = []
    direct = 0
    for key, evidence in sorted(hits.items()):
        reached = evidence["entry"] | evidence["internal"] | evidence["callsite"]
        if evidence["source"] & reached:
            direct += 1
        elif not reached:
            missing.append(key)
        writer.writerow([locale, module, key, *["; ".join(sorted(items)) for items in evidence.values()]])
    print(f"{locale} {module}: {len(keys)} methods, {direct} direct, "
          f"{len(keys) - direct - len(missing)} indirect only, {len(missing)} missing")
    return missing


def run(job):
    home, cp, item, agent = job
    name, _, expected, page, doc = item
    work = home / name
    work.mkdir()
    if page in {"i18n", "settings-sources"} or page.startswith("i18n-"):
        files = re.findall(r"`(?:src/main/resources/)?([\w-]+\.properties)`[^\n]*\n\n```properties", doc)
        for filename, text in zip(files, blocks(doc, "properties"), strict=True):
            (work / filename).write_text(text, encoding="utf8")
    if page == "resource-loading":
        folder = work / "config/db"
        folder.mkdir(parents=True)
        (folder / "app.properties").write_text(blocks(doc, "properties")[0])
        (work / "config/readme.txt").write_text("skip")
        subprocess.run(["jar", "--create", "--file", "app.jar", "-C", "config", "."], cwd=work, check=True)
    if page in {"tls", "hostname"}:
        subprocess.run(["keytool", "-genkeypair", "-alias", "demo", "-keyalg", "EC",
                        "-keystore", "demo.p12", "-storetype", "PKCS12", "-storepass", "changeit",
                        "-dname", "CN=docs.test", "-ext", "SAN=dns:docs.test", "-validity", "1"],
                       cwd=work, stderr=subprocess.DEVNULL, check=True)
    inputs = [(None, expected)]
    if page == "quickstart":
        first, second = blocks(doc, "yaml")
        inputs = [(first, expected), (second, "demo:9090")]
    for yaml, output in inputs:
        if yaml:
            (work / "app.yaml").write_text(yaml)
        options = [EXPORT, PACKAGE, f"-javaagent:{agent}=hits"] if agent else []
        result = subprocess.run(["java", *options, "-Dfile.encoding=UTF-8", "-cp", os.pathsep.join([str(work), cp]), name],
                                cwd=work, text=True, stdout=subprocess.PIPE, timeout=20, check=True)
        if result.stdout.rstrip("\n") != output:
            raise ValueError(f"{page}/{name}: expected {output!r}, got {result.stdout!r}")
    return len(inputs)


def verify(locale, root, agent=None):
    batches = {}
    dependencies = {}
    features = {"schema-bean": "validation-api", "schema-jsr380": "jsr380", "schema-yaml": "yaml"}
    for (module, version), example in examples(locale):
        feature = "logging" if example[0] == "LogAdapters" else features.get(example[3])
        batches.setdefault((module, version, feature), []).append(example)
        dependencies.setdefault(version, {"cobble-lang"}).add(module)
    libraries = {v: cobble_jars(v, modules) for v, modules in dependencies.items()}
    jobs = []
    for (module, version, feature), batch in batches.items():
        target = root / locale / module / version / (feature or "main")
        target.mkdir(parents=True)
        jars = list(optional_jars(locale, feature))
        for artifact in sorted({"cobble-lang", module}):
            jars.append(str(libraries[version][artifact]))
        cp = os.pathsep.join(jars)
        files = []
        for name, src, *_ in batch:
            path = target / (name + ".java")
            if path.exists():
                raise ValueError(f"Duplicate example class {name}")
            path.write_text(src, encoding="utf8")
            files.append(str(path))
        if agent:
            subprocess.run(["java", EXPORT, PACKAGE, "-cp", agent, "GuideCoverage", cp, *files], check=True)
        else:
            subprocess.run(["javac", "--release", "17", "-encoding", "UTF-8", "-proc:none", "-cp", cp, *files],
                           check=True)
        jobs.extend((target, os.pathsep.join([cp, str(target)]), item, agent) for item in batch)
    with concurrent.futures.ThreadPoolExecutor(4) as pool:
        count = sum(pool.map(run, jobs))
    combined = sum(1 for _, _, (name, _, _, _, doc), _ in jobs if f"-Dexec.mainClass={name}" not in doc)
    print(f"{locale} verified {len(jobs)} Java examples "
          f"({len(jobs) - combined} standalone, {combined} from fragments), {count} executions")
    return jobs


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--coverage", type=Path, metavar="KNOWLEDGE",
                        help="Check runtime coverage against a built knowledge directory (JDK 17)")
    parser.add_argument("--report", type=Path, default=Path("guide-coverage.csv"))
    args = parser.parse_args()
    with tempfile.TemporaryDirectory() as tmp:
        root = Path(tmp).resolve()
        if args.coverage:
            keys = method_keys(args.coverage)
            agent = build_agent(root)
            missing = set()
            with args.report.open("w", encoding="utf-8-sig", newline="") as out:
                writer = csv.writer(out)
                writer.writerow(["locale", "module", "method", "source", "callsite", "internal", "entry"])
                for language in ("cn", "en"):
                    jobs = verify(language, root, agent)
                    for module in sorted(keys):
                        missing.update(report_hits(language, jobs, module, keys[module], writer))
            if missing:
                raise ValueError("Unreached methods: " + ", ".join(sorted(missing)))
        else:
            for language in ("cn", "en"):
                verify(language, root)
