"""Run the successive Java fragments of a schema guide as one example."""
import json
import re
from textwrap import indent

IMPORTS = """import java.util.*;
import net.hasor.cobble.schema.processor.defaults.*;
import net.hasor.cobble.schema.provider.*;
import net.hasor.cobble.schema.provider.bean.*;
import net.hasor.cobble.schema.provider.jsonschema.*;
import net.hasor.cobble.schema.provider.openapi.*;
import net.hasor.cobble.schema.provider.xsd.*;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.search.*;
import net.hasor.cobble.schema.struct.types.*;
import net.hasor.cobble.schema.traverse.*;
import net.hasor.cobble.schema.traverse.bean.*;
import net.hasor.cobble.schema.traverse.json.*;
import net.hasor.cobble.schema.traverse.xml.*;
import net.hasor.cobble.schema.traverse.yml.*;
"""

INPUTS = {
    "schema-jsonschema": ("json", "document"),
    "schema-openapi": ("json", "api"),
    "schema-xsd": ("xml", "definition"),
    "schema-json": ("json", "json"),
    "schema-xml": ("xml", "xml"),
    "schema-yaml": ("yaml", "yaml"),
}
# Only an adjacent text fence is output. Other text fences draw model or event diagrams.
FRAGMENTS = re.compile(r"^```java\n(.*?)\n```$(?:\s*^```text\n(.*?)\n```$)?", re.M | re.S)


def fragment_example(slug, doc, guides):
    fragments = FRAGMENTS.findall(doc)
    imports = IMPORTS
    members = ""
    body = []
    outputs = []
    if slug in INPUTS:
        language, variable = INPUTS[slug]
        data, = re.findall(r"^```" + language + r"\n(.*?)\n```$", doc, re.M | re.S)
        body.append(f"String {variable} = {json.dumps(data, ensure_ascii=False)};")
    elif slug in {"schema-bean", "schema-bean-input"}:
        # The first fragment declares nested classes, followed by an optional type diagram.
        members, _ = fragments.pop(0)
        if slug == "schema-bean":
            imports += """import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import javax.validation.constraints.Size;
"""
    elif slug == "schema-lookup":
        # Reuse the same locale's model up to the first path query.
        build = (guides / "schema/construction/build.md").read_text(encoding="utf8")
        setup = "\n".join(src for src, _ in FRAGMENTS.findall(build.partition("{#paths}")[0]))
        members = "static Schema shop() {\n" + indent(setup, "    ") + "\n    return schema;\n}"
        body.append("Schema schema = shop();")
    elif slug not in {"schema-build", "schema-events", "schema-inputs"}:
        raise ValueError(f"Unsupported Java fragments in {slug}")

    for src, output in fragments:
        if slug == "schema-lookup":
            # Each query has its own locals. Later examples show results in line comments.
            output = output or "\n".join(re.findall(r"// (.+)$", src, re.M))
            src = "{\n" + indent(src, "    ") + "\n}"
        body.append(src)
        if output:
            outputs.append(output)
    if not outputs:
        raise ValueError(f"No expected Java output in {slug}")
    name = "".join(word.capitalize() for word in slug.split("-"))
    statements = "\n".join(body)
    source = f"""{imports}
public class {name} {{
{indent(members, "    ")}
    public static void main(String[] args) throws Exception {{
{indent(statements, "        ")}
    }}
}}
"""
    return name, source, "\n".join(outputs)
