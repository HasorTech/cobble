"""Compile and run a reviewed standalone Java example and report observed calls."""
import argparse
import os
from pathlib import Path
import re
import subprocess
import tempfile

SCRIPTS = Path(__file__).resolve().parent
EXPORT = "--add-exports=java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED"


def build_agent(root):
    target = root / "agent"
    target.mkdir()
    jar = root / "coverage.jar"
    manifest = root / "manifest"
    manifest.write_text("Premain-Class: GuideCoverage\n")
    subprocess.run(["javac", EXPORT, "-d", target, SCRIPTS / "GuideCoverage.java"], check=True)
    subprocess.run(["jar", "cfm", jar, manifest, "-C", target, "."], check=True)
    return jar


def run(args):
    options = [EXPORT, "-Dguide.package=" + args.prefix, "-Dguide.main=" + args.main]
    with tempfile.TemporaryDirectory() as tmp:
        root = Path(tmp)
        agent = build_agent(root)
        source = root.joinpath(*args.main.split(".")).with_suffix(".java")
        source.parent.mkdir(parents=True, exist_ok=True)
        source.write_bytes(args.source.read_bytes())
        subprocess.run(["java", *options, "-cp", agent, "GuideCoverage", args.classpath, source], check=True)
        cp = os.pathsep.join([str(root), args.classpath])
        result = subprocess.run(["java", *options, f"-javaagent:{agent}=hits", "-cp", cp, args.main],
                                cwd=root, text=True, stdout=subprocess.PIPE, timeout=30, check=True)
        if result.stdout.rstrip("\n") != args.expected.read_text().rstrip("\n"):
            raise ValueError(f"Unexpected stdout: {result.stdout!r}")
        print("Verified stdout", args.main)
        for path in (source.with_suffix(".java.calls"), root / "hits"):
            print(path.read_text(), end="")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path)
    parser.add_argument("expected", type=Path)
    parser.add_argument("--main", required=True, help="Fully qualified example class")
    parser.add_argument("--prefix", required=True, help="Library package to instrument")
    parser.add_argument("--classpath", required=True, help="Absolute classpath entries")
    args = parser.parse_args()
    for name in [args.main, args.prefix]:
        if not re.fullmatch(r"[A-Za-z_]\w*(\.[A-Za-z_]\w*)*", name):
            parser.error(f"Invalid Java name: {name}")
    if not all(Path(entry).is_absolute() for entry in args.classpath.split(os.pathsep)):
        parser.error("Use absolute classpath entries")
    run(args)
