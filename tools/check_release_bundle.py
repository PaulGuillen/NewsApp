"""Audit the actual Play bundle for R8 metadata and native 16 KB alignment."""

import argparse
import json
from pathlib import Path
import re
import struct
from zipfile import ZipFile


def read_uleb(data, offset):
    value = shift = 0
    while True:
        byte = data[offset]
        offset += 1
        value |= (byte & 0x7F) << shift
        if not byte & 0x80:
            return value, offset
        shift += 7


def deprecated_bar_references(data):
    assert data[:4] == b"dex\n", "Invalid DEX header"
    string_count, string_offset = struct.unpack_from("<II", data, 56)
    strings = []
    for index in range(string_count):
        offset = struct.unpack_from("<I", data, string_offset + index * 4)[0]
        _, offset = read_uleb(data, offset)
        strings.append(data[offset:data.index(b"\0", offset)].decode("utf-8", errors="replace"))
    type_count, type_offset = struct.unpack_from("<II", data, 64)
    types = [strings[struct.unpack_from("<I", data, type_offset + index * 4)[0]]
             for index in range(type_count)]
    method_count, method_offset = struct.unpack_from("<II", data, 88)
    references = []
    for index in range(method_count):
        owner, _, name = struct.unpack_from("<HHI", data, method_offset + index * 8)
        if types[owner] == "Landroid/view/Window;" and strings[name] in (
            "setStatusBarColor", "setNavigationBarColor",
        ):
            references.append(strings[name])
    return references


def load_alignments(data):
    assert data[:4] == b"\x7fELF", "Invalid native library"
    is_64_bit = data[4] == 2
    endian = "<" if data[5] == 1 else ">"
    word = "Q" if is_64_bit else "I"
    offset = struct.unpack_from(endian + word, data, 32 if is_64_bit else 28)[0]
    size, count = struct.unpack_from(endian + "HH", data, 54 if is_64_bit else 42)
    alignments = []
    for index in range(count):
        header = offset + index * size
        if struct.unpack_from(endian + "I", data, header)[0] == 1:
            alignments.append(struct.unpack_from(
                endian + word, data, header + (48 if is_64_bit else 28),
            )[0])
    assert alignments, "Native library has no loadable segments"
    return alignments


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("bundle", type=Path)
    args = parser.parse_args()
    report = {"bundle": str(args.bundle), "bytes": args.bundle.stat().st_size}
    configuration = args.bundle.parents[2] / "mapping" / args.bundle.parent.name / "configuration.txt"
    rules = configuration.read_text(encoding="utf-8")
    assert not re.search(r"^-(?:dontoptimize|dontshrink|dontobfuscate)(?:\s|$)", rules, re.MULTILINE), (
        "The merged R8 configuration disables release optimization",
    )
    report["optimization_disabled_by_keep_rules"] = False
    with ZipFile(args.bundle) as bundle:
        names = bundle.namelist()
        report["google_oauth_web_client_resource_retained"] = (
            b"default_web_client_id" in bundle.read("base/resources.pb")
        )
        assert report["google_oauth_web_client_resource_retained"], (
            "Release resources are missing the Google sign-in web client ID",
        )
        mapping_path = "BUNDLE-METADATA/com.android.tools.build.obfuscation/proguard.map"
        assert mapping_path in names, "Bundle is missing its obfuscation mapping"
        mapping = bundle.read(mapping_path).decode("utf-8")
        assert "# compiler: R8" in mapping, "Bundle was not processed by R8"
        report["r8"] = next(line for line in mapping.splitlines() if line.startswith("# compiler_version:"))
        report["signed"] = any(name.startswith("META-INF/") and name.endswith((".RSA", ".EC", ".DSA"))
                               for name in names)
        assert report["signed"], "Bundle is missing its signature"
        native = {}
        legacy = {}
        for name in names:
            if name.endswith(".so"):
                native[name] = load_alignments(bundle.read(name))
                assert all(alignment >= 16384 for alignment in native[name]), (
                    name, "Native LOAD segments do not support 16 KB pages",
                )
            if name.endswith(".dex"):
                references = deprecated_bar_references(bundle.read(name))
                if references:
                    legacy[name] = references
        report["native_load_alignments"] = native
        # These references can belong to compatibility branches for older Android versions.
        # Report them for inspection rather than treating every reference as a runtime defect.
        report["legacy_window_api_references_to_review"] = legacy
    print(json.dumps(report, indent=2))


if __name__ == "__main__":
    main()
