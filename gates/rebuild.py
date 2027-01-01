"""Pack the unsigned rebuild workspace, or restore it from Nova's installed APK."""
import hashlib
import json
import os
from pathlib import Path, PurePosixPath
import shutil
import sys
import tempfile
import zipfile

BUNDLES = ('nova-indexes.zip', 'nova-clihub.zip', 'nova-snaga.zip',
           'promotion-gate.zip', 'nova-kb.zip')
GATES = ('gen_source_bundle.py', 'source_scan.py', 'source_scan_exemptions.txt',
         'gen_vendored_r.py', 'needed_census.py', 'bridge_census.py', 'rebuild.py')
KOTLIN = 'kotlin-2.4.21/lib'
ANDROID = 'platform-extract/android-35/android.jar'
R8 = 'r8-9.1.57.jar'
ENTRY = 'assets/nova-rebuild.zip'


def portable(script):
    """Produce a standalone build.sh. Require unique fences on the host pipeline."""
    def replace(start, end, value):
        nonlocal script
        if script.count(start) != 1 or script.count(end) != 1:
            raise ValueError('Review changed build stage: ' + start)
        a = script.index(start)
        b = script.index(end, a)
        script = script[:a] + value + '\n' + script[b:]

    script = '#!/usr/bin/env bash\nset -eu\n' + script[script.index('TREE=$(cd '):]
    replace('# Refresh generated knowledge', 'PROJ=$TREE/project', '''cd "$TREE"
case "$TREE" in *[[:space:]]*) echo "Use a workspace without spaces"; exit 1;; esac
: "${JAVA_HOME:?Open Nova Linux with its JDK 17 runtime}"
BT="${APK_TOOLS_HOME:?Missing Nova Android tools}/bin"
ZA="$BT/zipalign"
export PATH="$JAVA_HOME/bin:$BT:$PATH"
for tool in java javac jar aapt2 zipalign dexdump zip unzip zipinfo sha256sum python3; do
  command -v "$tool" >/dev/null || { echo "Missing phone runtime: $tool"; exit 1; }
done
TOOLCHAIN=$TREE/toolchain
ANDROID_JAR=$TOOLCHAIN/platform-extract/android-35/android.jar
KOTLIN_JAR=$TOOLCHAIN/kotlin-2.4.21/lib/kotlin-compiler.jar
python3 "$TREE/tests/test_phone_terminal_history_contract.py"''')
    replace('FINAL=$TREE/build/Nova-parity-dev.apk', 'chmod -R u+w', '''FINAL=$OUT/Nova-unsigned.apk
mkdir -p "$TREE/build"''')
    replace('# Signing preflight', 'cat > "$OUT/gen/NovaBakedKeyData.kt"', '')
    for generator, name in zip(('indexes','clihub','snaga','gate','kb'), BUNDLES):
        start = 'python3 "$TREE/gates/gen_' + generator + '_bundle.py"'
        if script.count(start) != 1:
            raise ValueError('Review generator: ' + generator)
        line = next(x for x in script.splitlines() if x.startswith(start))
        script = script.replace(line, 'cp "$TREE/frozen/{0}" "$OUT/{0}"\n'
            'sha256sum "$OUT/{0}" | cut -d" " -f1 > "$OUT/{0}.sha256"'.format(name))
    replace('# Assemble only curated tool directories', '\ncd -\n# vc125', '''if [ -f "$TREE/frozen/nova-gradle.zip" ]; then
  cp "$TREE/frozen/nova-gradle.zip" "$OUT/assetstage/assets/"
  zip -0 -X "$OUT/with-dex.apk" assets/nova-gradle.zip
fi''')
    replace('echo "=== zipalign + sign (AS35 only) ==="', '"$ZA" -c -P',
            '"$ZA" -f -P 16 4 "$OUT/with-dex.apk" "$FINAL"')
    replace('echo "BUILD OK: $FINAL', 'sha256sum "$FINAL"', '''DEST="$TREE/build/Nova-vc$VC-unsigned.apk"
if [ -f "$DEST" ]; then cp "$DEST" "$DEST.previous.tmp"; mv "$DEST.previous.tmp" "$DEST.previous"; fi
rm -f "$OUT/unsigned.apk" "$OUT/with-dex.apk" "$OUT/aligned.apk"
mv "$FINAL" "$DEST"
FINAL="$DEST"
echo "UNSIGNED BUILD OK: $FINAL (requires Mac workshop signing)"''')
    # Keep the full D8 input list off Android's limited process argument stack.
    inputs = """$(find "$OUT/classes" -name '*.class') $(find "$OUT/classes-kotlin" -name '*.class')"""
    line = next(x for x in script.splitlines() if inputs in x)
    script = script.replace(line, """find "$OUT/classes" "$OUT/classes-kotlin" -name '*.class' > "$OUT/d8-inputs.txt"\n""" +
                            line.replace(inputs, '"@$OUT/d8-inputs.txt"'))
    script = script.replace('shasum -a 256 "$D8JAR"', 'sha256sum "$D8JAR"')
    script = script.replace('D8JAR=${NOVA_R8_JAR:-$TOOLCHAIN/r8-9.1.57.jar}', 'D8JAR=$TOOLCHAIN/r8-9.1.57.jar')
    script = script.replace('python3 "$TREE/gates/bridge_census.py"', 'HOME="$TREE/census" python3 "$TREE/gates/bridge_census.py"')
    script = script.replace('"$ZA" -f -P 16 4 "$OUT/with-dex.apk" "$FINAL"', '''python3 "$TREE/gates/rebuild.py" repack "$TREE" "$TOOLCHAIN" "$OUT"
(cd "$OUT/assetstage" && zip -0 -X "$OUT/with-dex.apk" assets/rebuild.py assets/nova-rebuild.zip)
"$ZA" -f -P 16 4 "$OUT/with-dex.apk" "$FINAL"''')
    if any(word in script for word in ('KEYSTORE=', 'KS_PASS', 'AS35', 'keytool ', 'NOVA_BAKED_KEY_')):
        raise ValueError('Signing or provider inputs in unsigned script')
    return script


def phone_census(script):
    original = 'dexdump = f"{home}/workspace/nova-apk/toolchain/build-tools-extract/android-14/dexdump"'
    if script.count(original) != 1:
        raise ValueError('Review dexdump location')
    return script.replace(original, 'dexdump = os.path.join(os.environ["APK_TOOLS_HOME"], "bin", "dexdump")')


def checked(name):
    path = PurePosixPath(name)
    if (not name or str(path) != name or path.is_absolute() or '..' in path.parts
            or '\\' in name or name == '.' or any(part.startswith('.') for part in path.parts)
            or path.suffix.lower() in ('.jks','.keystore','.pem','.key','.p12','.pfx','.apk','.env')):
        raise ValueError('Unsafe rebuild entry: ' + name)
    return name


def transfer(src, dst=None):
    h = hashlib.sha256()
    for part in iter(lambda: src.read(1024 * 1024), b''):
        h.update(part)
        if dst is not None:
            dst.write(part)
    return h.hexdigest()


def pack(tree, tools, out, phone=False):
    assets = out/'assetstage/assets'
    inventory = {}
    with zipfile.ZipFile(assets/'nova-rebuild.zip', 'w', zipfile.ZIP_DEFLATED, compresslevel=3) as bundle:
        def add(name, file, transform=None, reuse=None):
            checked(name)
            if name in inventory or not file.is_file() or file.is_symlink():
                raise ValueError('Missing or invalid build input: ' + name)
            if (not any(file.resolve().is_relative_to(root.resolve()) for root in
                       (tree, tools, tools.parent/'gen-r-classes.py', census if name.startswith('census/') else tree))
                    and not (name == 'toolchain/'+R8 and file == Path(os.getenv('NOVA_R8_JAR','')))):
                raise ValueError('External input: ' + name)
            if transform:
                data = transform(file.read_text()).encode()
                bundle.writestr(name, data)
                digest = hashlib.sha256(data).hexdigest()
            else:
                with file.open('rb') as src:
                    if reuse:
                        digest = transfer(src)
                    else:
                        with bundle.open(name,'w') as dst:
                            digest = transfer(src,dst)
            inventory[name] = [digest, reuse, file.stat().st_size if not transform else len(data)]

        census = tree/'census' if phone else Path.home()
        for name in ('workspace/nova-fw-phone1/work/bridge-methods.txt',
                     'workspace/nova-native/work/bridge-delta.txt'):
            add('census/'+name, census/name)
        add('build.sh',tree/'build.sh',None if phone else portable)
        for name in ('project/AndroidManifest.xml','tests/test_phone_terminal_history_contract.py',
                     'tools/promotion-gate/VERSION'):
            add(name, tree/name)
        for name in GATES:
            add('gates/'+name, tree/'gates'/name,
                phone_census if name == 'bridge_census.py' and not phone else None)
        for folder, extensions in [('src',{'.kt','.java'}),('res',None),('libs',{'.aar','.jar'})]:
            for file in sorted((tree/'project'/folder).rglob('*')):
                if file.is_symlink():
                    raise ValueError('Symbolic link in project: ' + file.name)
                if file.is_file() and not file.name.startswith('.') and (not extensions or file.suffix in extensions):
                    add(file.relative_to(tree).as_posix(),file)
        add('gen-r-classes.py',tools.parent/'gen-r-classes.py')
        add('toolchain/'+ANDROID,tools/ANDROID)
        add('toolchain/'+R8,tools/R8 if phone else Path(os.getenv('NOVA_R8_JAR') or tools/R8))
        compiler = tools/KOTLIN
        if not (compiler/'kotlin-compiler.jar').is_file():
            raise ValueError('Kotlin compiler missing')
        for jar in sorted(compiler.glob('*.jar')):
            add('toolchain/'+KOTLIN+'/'+jar.name,jar)
        # Reuse bytes already in the installed APK. Never nest a previous kit.
        for name in BUNDLES + ('nova-gradle.zip',):
            if name in BUNDLES or (assets/name).exists():
                add('frozen/'+name, assets/name, reuse='assets/'+name)
        native = 'arm64-v8a/libconscrypt_jni.so'
        add('project/jniLibs/'+native, tree/'project/jniLibs'/native, reuse='lib/'+native)
        with zipfile.ZipFile(out/'with-dex.apk') as apk:
            for info in apk.infolist():
                name = info.filename
                if not name.startswith('assets/') or info.is_dir():
                    continue
                if name[7:] in BUNDLES + ('nova-gradle.zip','nova-source.zip','nova-rebuild.zip','rebuild.py'):
                    continue
                with apk.open(info) as src:
                    inventory['project/'+checked(name)] = [transfer(src),name,info.file_size]
        bundle.writestr('inventory.json', json.dumps(inventory,sort_keys=True))
    shutil.copyfile(tree/'gates/rebuild.py',assets/'rebuild.py')


def restore(apk_path, target):
    if target.exists() or target.is_symlink():
        raise FileExistsError(target)
    with tempfile.TemporaryDirectory(dir=target.parent) as d, zipfile.ZipFile(apk_path) as apk:
        staged = Path(d)/'source'
        staged.mkdir()
        archive_path = Path(d)/'inputs.zip'
        with apk.open(ENTRY) as src, archive_path.open('xb') as dst:
            shutil.copyfileobj(src,dst,1024*1024)
        with zipfile.ZipFile(archive_path) as bundle:
            index = json.loads(bundle.read('inventory.json'))
            if not {'build.sh','project/AndroidManifest.xml','project/assets/apk-build.sh',
                    'toolchain/'+ANDROID,'toolchain/'+R8,'toolchain/'+KOTLIN+'/kotlin-compiler.jar'} <= index.keys():
                raise ValueError('Incomplete rebuild inventory')
            if sum(item[2] for item in index.values()) > shutil.disk_usage(d).free:
                raise OSError('Not enough free storage for rebuild workspace')
            for name,(digest,reuse,size) in index.items():
                dest = staged/checked(name)
                dest.parent.mkdir(parents=True, exist_ok=True)
                archive, member = (apk,checked(reuse)) if reuse else (bundle,name)
                if archive.getinfo(member).file_size != size:
                    raise ValueError('Size mismatch: '+name)
                with archive.open(member) as src, dest.open('xb') as dst:
                    if transfer(src,dst) != digest:
                        raise ValueError('Digest mismatch: '+name)
        (staged/'build.sh').chmod(0o700)
        staged.rename(target)
    print('Verified rebuild inputs:',len(index))


if __name__ == '__main__':
    action,*args = sys.argv[1:]
    if action == 'restore':
        restore(*map(Path,args))
    elif action in ('pack','repack'):
        pack(*map(Path,args),phone=action=='repack')
    else:
        raise SystemExit('Expected pack, repack or restore')
