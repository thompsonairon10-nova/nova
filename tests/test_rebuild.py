"""Exercise the host-to-phone archive contract without a keystore or Android SDK."""
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch
import zipfile

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT))
from gates import rebuild as kit


class RebuildTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        env = patch.dict(os.environ, {'HOME':str(self.root), 'NOVA_R8_JAR':''})
        env.start()
        self.addCleanup(env.stop)
        self.tools = self.root/'toolchain'
        self.out = self.root/'build-out/build'
        self.assets = self.out/'assetstage/assets'
        self.assets.mkdir(parents=True)
        self.target = self.root/'clone'
        for name in ['workspace/nova-fw-phone1/work/bridge-methods.txt',
                     'workspace/nova-native/work/bridge-delta.txt',
                     'gen-r-classes.py','tests/test_phone_terminal_history_contract.py',
                     'tools/promotion-gate/VERSION','project/AndroidManifest.xml',
                     'project/src/Main.kt','project/res/drawable/icon.png',
                     'project/libs/core.aar','project/libs/lib.jar',
                     'project/jniLibs/arm64-v8a/libconscrypt_jni.so',
                     'toolchain/'+kit.ANDROID, 'toolchain/'+kit.R8,
                     'toolchain/'+kit.KOTLIN+'/kotlin-compiler.jar',
                     'unrelated.jks','project/libs/private.jks','.env']:
            path = self.root/name
            path.parent.mkdir(parents=True,exist_ok=True)
            path.write_bytes(name.encode())
        (self.root/'build.sh').write_bytes((ROOT/'build.sh').read_bytes())
        (self.root/'gates').mkdir()
        for name in kit.GATES:
            (self.root/'gates'/name).write_bytes((ROOT/'gates'/name).read_bytes())
        for name in kit.BUNDLES + ('nova-gradle.zip',):
            (self.assets/name).write_bytes(name.encode())
        self.assemble()

    def assemble(self, corrupt=False):
        with zipfile.ZipFile(self.out/'with-dex.apk','w') as apk:
            for file in self.assets.iterdir():
                if file.name not in ('nova-rebuild.zip','rebuild.py'):
                    apk.write(file,'assets/'+file.name)
            apk.writestr('assets/apk-build.sh',b'build')
            apk.writestr('assets/runtime.bin',b'runtime')
            apk.writestr('lib/arm64-v8a/libconscrypt_jni.so',
                         b'bad' if corrupt else b'project/jniLibs/arm64-v8a/libconscrypt_jni.so')

    def build(self, root=None, corrupt=False):
        kit.pack(root or self.root, (root or self.root)/'toolchain', self.out, bool(root))
        if corrupt:
            self.assemble(True)
        apk_path = self.out/'with-dex.apk'
        with zipfile.ZipFile(apk_path,'a') as apk:
            apk.write(self.assets/'nova-rebuild.zip',kit.ENTRY)
            apk.write(self.assets/'rebuild.py','assets/rebuild.py')
        return apk_path

    def test_round_trip(self):
        apk = self.build()
        kit.restore(apk,self.target)
        for name in ('project/src/Main.kt','project/res/drawable/icon.png','project/libs/core.aar',
                     'toolchain/'+kit.ANDROID,'toolchain/'+kit.R8):
            self.assertEqual((self.target/name).read_bytes(),name.encode())
        self.assertEqual((self.target/'project/assets/runtime.bin').read_bytes(),b'runtime')
        self.assertFalse(list(self.target.rglob('*.jks')))
        self.assertFalse((self.target/'.env').exists())
        script = self.target/'build.sh'
        subprocess.run(['bash','-n',script],check=True)
        for forbidden in ('KEYSTORE','KS_PASS','apksigner','NOVA_BAKED_KEY_'):
            self.assertNotIn(forbidden,script.read_text())
        self.assertIn('Nova-vc$VC-unsigned.apk',script.read_text())
        self.assertIn('APK_TOOLS_HOME',(self.target/'gates/bridge_census.py').read_text())
        self.assertIn('rebuild.py" repack',script.read_text())
        self.assertIn('frozen/nova-gradle.zip',script.read_text())

    def test_second_generation(self):
        kit.restore(self.build(),self.target)
        (self.target/'project/src/Main.kt').write_text('changed')
        self.out = self.target/'build-out/build'
        self.assets = self.out/'assetstage/assets'
        self.assets.mkdir(parents=True)
        for file in (self.target/'frozen').iterdir():
            (self.assets/file.name).write_bytes(file.read_bytes())
        self.assemble()
        next_dir = self.root/'second'
        kit.restore(self.build(self.target),next_dir)
        self.assertEqual((next_dir/'project/src/Main.kt').read_text(),'changed')
        self.assertFalse(list(next_dir.rglob('nova-rebuild.zip')))

    def test_damaged_native_input(self):
        with self.assertRaises(ValueError):
            kit.restore(self.build(corrupt=True),self.target)
        self.assertFalse(self.target.exists())

    def test_preserve_existing(self):
        self.target.mkdir()
        (self.target/'work').write_text('mine')
        with self.assertRaises(FileExistsError):
            kit.restore(self.build(),self.target)
        self.assertEqual((self.target/'work').read_text(),'mine')

    def test_refuse_path_escape(self):
        for name in ['../x','/x','a/../../x','a/.env','signer.p12','file.pem']:
            with self.assertRaises(ValueError):
                kit.checked(name)

    def test_clone_command_and_failed_build_preserve_output(self):
        apk = self.build()
        source = (ROOT/'project/src/com/nova/agent/NovaLinux.kt').read_text()
        block = source.split('fun selfCloneScript(',1)[1].split("            RC=",1)[0]
        cmd = block[block.index("            python3 -I -c"):]
        cmd = '\n'.join(line[12:] for line in cmd.splitlines())
        cmd = cmd.replace('${shellQuote(paths.apk)}','"$1"').replace('${shellQuote(targetDir)}','"$2"')
        cmd = cmd.replace('${shellQuote(sourceDir)}','"$3"')
        subprocess.run(['bash','-ec',cmd,'nova',apk,self.target,self.root],check=True)
        legacy = self.root/'legacy.apk'
        with zipfile.ZipFile(legacy,'w') as z:
            z.writestr('assets/nova-source.zip',b'old')
        old_target = self.root/'legacy-source'
        subprocess.run(['bash','-ec',cmd,'nova',legacy,old_target,self.root/'project/src'],check=True)
        self.assertTrue((old_target/'Main.kt').is_file())
        self.assertFalse((old_target/'build.sh').exists())
        previous = self.target/'build/Nova-vc366-unsigned.apk'
        previous.parent.mkdir()
        previous.write_bytes(b'prior candidate')
        # Missing runtime dependency must fail before touching the previous artifact.
        env = dict(os.environ)
        env.pop('JAVA_HOME',None)
        failed = subprocess.run(['bash',self.target/'build.sh'],env=env,capture_output=True)
        self.assertNotEqual(failed.returncode,0)
        self.assertIn(b'JDK 17',failed.stderr)
        self.assertEqual(previous.read_bytes(),b'prior candidate')

    def test_missing_compiler(self):
        (self.tools/kit.R8).unlink()
        with self.assertRaises(ValueError):
            self.build()

    def test_missing_stage(self):
        with self.assertRaises(ValueError):
            kit.portable((ROOT/'build.sh').read_text().replace('# Signing preflight','changed'))

    def test_refuse_symlink(self):
        (self.root/'project/libs/leaked.jar').symlink_to(self.root/'unrelated.jks')
        with self.assertRaises(ValueError):
            self.build()


if __name__ == '__main__':
    unittest.main()
