"""Check language catalogs and source files for damaged text encoding."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET


BROKEN_ENCODING = re.compile(
    r"\ufffd|[^\W\d_]\?[^\W\d_]|(?<!\S)\?[^\W\d_]|"
    r"\u00c3[\u0080-\u00bf]|\u00c2[\u0080-\u00bf]|\u00e2\u20ac|\u00f0\u0178"
)


def catalog(path):
    elements = [node for node in ET.parse(path).getroot() if node.tag == "string"]
    values = {node.attrib["name"]: "".join(node.itertext()) for node in elements}
    assert len(values) == len(elements), f"Duplicate string keys in {path}"
    return values


def main():
    root = Path(__file__).resolve().parents[1]
    total = 0
    for module in ("core-platform", "app"):
        resources = root / module / "src/main/res"
        original = catalog(resources / "values/strings.xml")
        translated = catalog(resources / "values-en/strings.xml")
        assert original.keys() == translated.keys(), (
            module, "Missing English keys", original.keys() - translated.keys(),
            "Unexpected English keys", translated.keys() - original.keys(),
        )
        for key in original:
            for value in (original[key], translated[key]):
                text = re.sub(r"(?:https?|market)://\S+", "", value)
                assert not BROKEN_ENCODING.search(text), (
                    module, key, "Possible damaged text encoding",
                )
            arguments = lambda value: sorted(re.findall(r"%\d+\$[a-z]", value))
            assert arguments(original[key]) == arguments(translated[key]), (module, key)
        total += len(original)
    checked_files = 0
    for module in ("app", "core-data", "core-domain", "core-platform", "feature"):
        for path in (root / module).rglob("*"):
            if not path.is_file() or path.suffix not in (".kt", ".xml", ".json"):
                continue
            if "build" in path.parts or "src" not in path.parts:
                continue
            for number, line in enumerate(path.read_text(encoding="utf-8-sig").splitlines(), 1):
                # URLs can legitimately contain question marks in query parameters.
                text = re.sub(r"(?:https?|market)://[^\s\"]+", "", line)
                assert not BROKEN_ENCODING.search(text), (
                    path.relative_to(root), number, "Possible damaged text encoding",
                )
            checked_files += 1
    print(f"Validated {total} Spanish/English strings and their format arguments; "
          f"checked text encoding in {checked_files} source files.")


if __name__ == "__main__":
    main()
