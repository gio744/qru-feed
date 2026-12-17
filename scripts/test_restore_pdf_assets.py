import hashlib
import json
import tempfile
import unittest
import warnings
import zipfile
from pathlib import Path

from restore_pdf_assets import missing_assets, restore_assets


class RestorePdfAssetsTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.catalog = self.root / "catalog.json"
        self.destination = self.root / "norms"
        self.apk = self.root / "previous.apk"
        self.pdf = b"%PDF-1.4\nsynthetic test bytes\n%%EOF"
        self.name = "Manual2022.pdf"
        self.member = "assets/norms/" + self.name
        self.catalog.write_text(json.dumps([{
            "file": self.name,
            "sha256": hashlib.sha256(self.pdf).hexdigest()
        }]), encoding="utf-8")

    def make_apk(self, data):
        with zipfile.ZipFile(self.apk, "w") as apk:
            apk.writestr(self.member, data)
            apk.writestr("../unrelated.txt", b"never extract this")

    def test_restores_only_pinned_pdf(self):
        self.make_apk(self.pdf)
        self.assertEqual(missing_assets(self.catalog, self.destination), [self.name])
        self.assertEqual(restore_assets(self.catalog, self.destination, self.apk), [self.name])
        self.assertEqual((self.destination / self.name).read_bytes(), self.pdf)
        self.assertEqual(missing_assets(self.catalog, self.destination), [])
        self.assertFalse((self.root / "unrelated.txt").exists())

    def test_keeps_already_verified_cache(self):
        self.make_apk(b"bad data must not overwrite the verified cache")
        self.destination.mkdir()
        (self.destination / self.name).write_bytes(self.pdf)
        self.assertEqual(restore_assets(self.catalog, self.destination, self.apk), [])
        self.assertEqual((self.destination / self.name).read_bytes(), self.pdf)

    def test_repairs_corrupt_cache_only_with_matching_bytes(self):
        self.make_apk(self.pdf)
        self.destination.mkdir()
        (self.destination / self.name).write_bytes(b"invalid")
        self.assertEqual(restore_assets(self.catalog, self.destination, self.apk), [self.name])
        self.assertEqual(missing_assets(self.catalog, self.destination), [])

    def test_rejects_mismatched_digest_and_removes_temporary_file(self):
        self.make_apk(b"%PDF-1.4\nwrong bytes")
        with self.assertRaisesRegex(ValueError, "does not match pinned bytes"):
            restore_assets(self.catalog, self.destination, self.apk)
        self.assertEqual(list(self.destination.iterdir()), [])

    def test_rejects_duplicate_zip_member(self):
        self.make_apk(self.pdf)
        with warnings.catch_warnings():
            warnings.simplefilter("ignore", UserWarning)
            with zipfile.ZipFile(self.apk, "a") as apk:
                apk.writestr(self.member, self.pdf)
        with self.assertRaisesRegex(ValueError, "ambiguous"):
            restore_assets(self.catalog, self.destination, self.apk)

    def test_rejects_unsafe_catalog_name(self):
        self.catalog.write_text(json.dumps([{
            "file": "../escape.pdf", "sha256": "a" * 64
        }]), encoding="utf-8")
        with self.assertRaisesRegex(ValueError, "Unsafe catalog filename"):
            missing_assets(self.catalog, self.destination)

    def test_rejects_non_pdf_even_when_digest_matches(self):
        html = b"<html>not a PDF</html>"
        self.make_apk(html)
        self.catalog.write_text(json.dumps([{
            "file": self.name, "sha256": hashlib.sha256(html).hexdigest()
        }]), encoding="utf-8")
        with self.assertRaisesRegex(ValueError, "does not match pinned bytes"):
            restore_assets(self.catalog, self.destination, self.apk)


if __name__ == "__main__":
    unittest.main()
