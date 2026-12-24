"""Unit tests for the APK manifest/version verification helper."""
import importlib.util
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch
import zipfile

ROOT = Path(__file__).resolve().parent.parent
spec = importlib.util.spec_from_file_location("verify_apk", ROOT / "tools/verify_apk.py")
verify = importlib.util.module_from_spec(spec)
sys.modules[spec.name] = verify
spec.loader.exec_module(verify)


class VerifyApkTest(unittest.TestCase):
    def test_source(self):
        expected = verify.expected_version(ROOT)
        self.assertEqual(expected.app_id, "org.transitexplorer.veilocity")
        self.assertGreater(expected.code, 332)
        self.assertRegex(expected.name, r"^0\.\d+\.\d+$")

    def test_manifest(self):
        self.assertEqual(
            verify.manifest_version("package: name='org.transitexplorer.veilocity' versionCode='332' versionName='0.71.60'\n"),
            verify.AppVersion("org.transitexplorer.veilocity", 332, "0.71.60"),
        )

    def test_manifest_code_order(self):
        self.assertEqual(
            verify.manifest_version("package: name='example.test' versionName='1.2' versionCode='42'\n").code, 42
        )

    def test_bad_manifest(self):
        for data in ("", "package: name='example.test'", "package: name='example.test' versionName='1' versionCode='x'"):
            with self.subTest(data=data):
                with self.assertRaises(ValueError):
                    verify.manifest_version(data)

    def test_actual_apk_badging(self):
        # Synthetic archive and mocked SDK program: no actual APK build is claimed.
        with tempfile.TemporaryDirectory() as d:
            apk = Path(d) / "app release.apk"
            with zipfile.ZipFile(apk, "w") as z:
                z.writestr("AndroidManifest.xml", b"test fixture")
            expected = verify.expected_version(ROOT)
            result = type("Result", (), {
                "returncode": 0,
                "stdout": f"package: name='{expected.app_id}' versionCode='{expected.code}' versionName='{expected.name}'",
                "stderr": "",
            })()
            with patch.object(verify.subprocess, "run", return_value=result) as run:
                self.assertEqual(verify.actual_version(apk, "aapt"), expected)
                self.assertEqual(run.call_args.args[0], ["aapt", "dump", "badging", str(apk)])

    def test_mismatch_refused(self):
        expected = verify.expected_version(ROOT)
        for other in (verify.AppVersion(expected.app_id, 332, "0.71.60"),
                      verify.AppVersion(expected.app_id, expected.code - 1, expected.name),
                      verify.AppVersion("different.app", expected.code, expected.name)):
            with self.subTest(other=other), patch.object(verify, "find_aapt", return_value="aapt"), \
                 patch.object(verify, "actual_version", return_value=other), \
                 patch.object(verify, "copy_verified") as copy:
                self.assertEqual(verify.main(["old.apk", "--copy-to", "output"]), 2)
                copy.assert_not_called()

    def test_copy_verified(self):
        with tempfile.TemporaryDirectory() as d:
            apk = Path(d) / "app-release.apk"
            apk.write_bytes(b"synthetic APK data")
            version = verify.expected_version(ROOT)
            digest = verify.sha256(apk)
            output = verify.copy_verified(apk, Path(d) / "verified", version, digest)
            self.assertIn(version.name, output.name)
            self.assertEqual(output.read_bytes(), apk.read_bytes())
            self.assertEqual(verify.copy_verified(apk, output.parent, version, digest), output)
            output.write_bytes(b"another file")
            with self.assertRaises(ValueError):
                verify.copy_verified(apk, output.parent, version, digest)

if __name__ == "__main__":
    unittest.main()
