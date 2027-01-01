import hashlib
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest
import zipfile

ROOT = Path(__file__).resolve().parents[1]


class BundleTest(unittest.TestCase):
    def test_native_inputs(self):
        with tempfile.TemporaryDirectory() as folder:
            tree = Path(folder)
            proj = tree / "project"
            src = proj / "src/com/nova/agent"
            src.mkdir(parents=True)
            (src / "NovaBakedKeys.kt").write_text("package com.nova.agent")
            (proj / "AndroidManifest.xml").write_text("<manifest/>")
            native = tree / "native"
            native.mkdir()
            files = ["recovery.rs", "build.sh"]
            for name in files:
                shutil.copy(ROOT / "native" / name, native)
            (native / "unrelated.sh").write_text("exit 1")
            archive = tree / "lib.zip"
            def gate(name, *args):
                return subprocess.run([sys.executable, ROOT / "gates" / name, *args],
                                      capture_output=True, text=True)
            def generate():
                result = gate("gen_source_bundle.py", proj, "1", archive)
                self.assertEqual(result.returncode, 0, result.stderr)
                return archive.read_bytes()
            self.assertEqual(generate(), generate())
            with zipfile.ZipFile(archive) as z:
                index = z.read("source/INDEX.md").decode()
                self.assertNotIn("source/native/unrelated.sh", z.namelist())
                for name in files:
                    data = (native / name).read_bytes()
                    self.assertEqual(z.read("source/native/" + name), data)
                    self.assertIn(hashlib.sha256(data).hexdigest(), index)
            result = gate("source_scan.py", archive, proj)
            self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
            with zipfile.ZipFile(archive, "a") as z:
                z.writestr("source/native/unrelated.sh", "exit 1")
            self.assertNotEqual(gate("source_scan.py", archive, proj).returncode, 0)
            (native / "build.sh").unlink()
            self.assertNotEqual(gate("gen_source_bundle.py", proj, "1", archive).returncode, 0)


if __name__ == "__main__":
    unittest.main()
