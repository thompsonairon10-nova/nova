# NovaPhone unsigned self-rebuild

Integration pending. The Mac build does not yet package the rebuild assets.
The self-clone action retains the diagnostic-only path until both are present.
Build 366 has no rebuild kit. Preserve that APK separately and assign an unused
higher version code before any approved in-place update.

## Build contract

The integration requires an APK containing assets/nova-rebuild.zip and
assets/rebuild.py. Run python3 tests/test_rebuild.py to check the archive contract. The original diagnostic source
library remains separate. Use Python 3.9+ and the normal workshop toolchain.
The compiler input set includes the project's AAR/JAR files, Kotlin compiler
libraries, Android 35 platform JAR, R8, both R-class generators, the manifest,
Kotlin and Java sources, XML and binary resources, contract tests and census files.
Keep the compiler distribution and project libraries free of local credentials.
Only the Mac workshop handles release signing.

The installed APK supplies ordinary assets, the ARM64 JNI library, and the
prebuilt index, CLI Hub, Snaga, promotion and knowledge archives. Those archives
are reused as fixed inputs. Their authoring trees are not included. Regenerate
them on the Mac if their contents must change. If the original workshop provided
a Gradle kit it is preserved. This project uses build.sh independently of Gradle.

## Phone acceptance

1. After installation approval, use Nova's existing self-clone action with a fresh
   workspace without whitespace. Extraction checks the size and SHA-256 of each
   restored input before publishing the workspace. Keep enough storage for the
   extracted project, intermediate files, and multiple copies of the APK.
2. From Nova Linux run bash build.sh in that workspace. It uses the runtime's
   Java 17 JDK, Python, zip/unzip, zipinfo, sha256sum, AAPT2, zipalign and dexdump.
   A host build or Android Toybox shell is insufficient evidence.
3. Require a zero exit, the unsigned build marker and the SHA-256 of
   build/Nova-vc<version>-unsigned.apk. A prior result at that path is retained
   with a .previous suffix. Failed builds must leave the last output intact.
4. In a disposable clone test a deliberate compile error, confirm failure and
   verify the prior output hash. Restore the edit and repeat successfully.
5. Have the Mac review the source and artifact before signing. The regular
   Powers rebuild action builds from its Mac checkout. It does not prove that
   the phone's exact unsigned bytes were signed. Do not install an unsigned APK.

The generated phone pipeline runs the source, dependency, manifest, dex,
native-library and bridge checks. It never performs signing or installation.
The archive tests use small fixture inputs and do not certify Android compilation.
