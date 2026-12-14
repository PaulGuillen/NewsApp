"""Check that supported language catalogs have matching keys and format arguments."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET


def catalog(path):
    elements = [node for node in ET.parse(path).getroot() if node.tag == "string"]
    values = {node.attrib["name"]: node.text or "" for node in elements}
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
            arguments = lambda value: sorted(re.findall(r"%\d+\$[a-z]", value))
            assert arguments(original[key]) == arguments(translated[key]), (module, key)
        total += len(original)
    print(f"Validated {total} Spanish/English strings and their format arguments.")


if __name__ == "__main__":
    main()
