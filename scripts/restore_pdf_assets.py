"""Recover checksum-pinned PDF assets from a previously validated APK.

The APK is a data archive only: never execute it, extract arbitrary entries,
or accept different bytes on the basis of the previous build's status.
"""
import argparse
import hashlib
import json
import re
import shutil
import tempfile
import zipfile
from pathlib import Path


def catalog_entries(catalog):
    entries = json.loads(Path(catalog).read_text(encoding="utf-8"))
    if not isinstance(entries, list) or not entries:
        raise ValueError("Empty or invalid PDF catalog")
    result = {}
    for doc in entries:
        name, digest = doc["file"], doc["sha256"]
        if not re.fullmatch(r"[A-Za-z0-9]+\.pdf", name):
            raise ValueError("Unsafe catalog filename: " + name)
        if not re.fullmatch(r"[a-fA-F0-9]{64}", digest):
            raise ValueError("Invalid catalog digest: " + name)
        if name in result:
            raise ValueError("Duplicate catalog filename: " + name)
        result[name] = digest.lower()
    return result


def valid_pdf(path, expected):
    try:
        with path.open("rb") as stream:
            if stream.read(5) != b"%PDF-":
                return False
            stream.seek(0)
            return hashlib.file_digest(stream, "sha256").hexdigest() == expected
    except OSError:
        return False


def missing_assets(catalog, destination):
    return [
        name for name, digest in catalog_entries(catalog).items()
        if not valid_pdf(Path(destination) / name, digest)
    ]


def restore_assets(catalog, destination, apk_path):
    entries = catalog_entries(catalog)
    directory = Path(destination)
    directory.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(apk_path) as apk:
        names = apk.namelist()
        restored = []
        for name, digest in entries.items():
            target = directory / name
            if valid_pdf(target, digest):
                continue
            member = "assets/norms/" + name
            if names.count(member) != 1:
                raise ValueError("Missing or ambiguous PDF in prior APK: " + name)
            temporary = None
            try:
                with tempfile.NamedTemporaryFile(dir=directory, delete=False) as output:
                    temporary = Path(output.name)
                    with apk.open(member) as source:
                        shutil.copyfileobj(source, output)
                if not valid_pdf(temporary, digest):
                    raise ValueError("Prior APK PDF does not match pinned bytes: " + name)
                temporary.replace(target)
                restored.append(name)
            finally:
                if temporary is not None:
                    temporary.unlink(missing_ok=True)
    return restored


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("catalog", type=Path)
    parser.add_argument("destination", type=Path)
    mode = parser.add_mutually_exclusive_group(required=True)
    mode.add_argument("--check-only", action="store_true")
    mode.add_argument("--apk", type=Path)
    args = parser.parse_args()
    if args.check_only:
        missing = missing_assets(args.catalog, args.destination)
        print("PDF cache incomplete: " + ", ".join(missing) if missing else "PDF cache verified")
        return 1 if missing else 0
    restored = restore_assets(args.catalog, args.destination, args.apk)
    if missing_assets(args.catalog, args.destination):
        raise ValueError("PDF cache is still incomplete")
    print(f"Restored {len(restored)} pinned PDFs; all catalog files verified")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except (OSError, ValueError, KeyError, TypeError, zipfile.BadZipFile) as exc:
        raise SystemExit("PDF asset recovery FAILED: " + str(exc))
