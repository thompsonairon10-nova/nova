#!/usr/bin/env python3
"""vc69 REA-F3 gate: every native library shipped in the APK must have
its full DT_NEEDED set resolve — either to another library shipped in
the same APK or to the Android system library set. A shipped .so whose
NEEDED libraries are absent is unloadable on device no matter what the
source says (v15.3.1's libproot.so needed libtalloc.so.2 and
libandroid-shmem.so, neither shipped — found by the Ghidra/REA pass,
invisible to source audit). This gate makes that defect class a build
failure. Usage: needed_census.py <apk>

vc70: the shipped set now includes versioned sonames (libtalloc.so.2 —
libproot.so's DT_NEEDED names it exactly). The original collection
only matched names ending in .so, which made a shipped versioned
library invisible to its own gate; collection now matches *.so and
*.so.<version> alike, and versioned libraries' own DT_NEEDED sets are
parsed too. The gate is strictly stronger than vc69's.

vc72 (vc69 Goldfish panel item 6): the gate's STATED scope is now
exactly its PROVEN scope, in two separately named censuses:
  - the LIB census (default): entries under lib/ — the install-time
    native libraries. This is the scope every run through vc71
    proved, and the only scope the vc69/vc70/vc71 reports may claim
    for it.
  - the ASSET-PAYLOAD census (--assets): every ELF file carried
    under assets/ (found by magic bytes, not by name — the payload
    includes extensionless executables such as aapt2), resolving
    against the union of the asset payload's own basenames, the
    lib/ shipped set, and the same Android system set.
The panel's persona divergence is resolved on the shipped vc69
file itself (evidence in FENCE-RECORD-VC72): 53 .so-named asset
files carry 253 DT_NEEDED edges, all resolving (codebase_details'
count, reproduced); all 55 asset ELFs carry 268 edges, all
resolving; the files structural named (aapt2, libc++_shared.so,
libprotobuf.so) are Bionic builds whose NEEDs are libc.so/libm.so/
libdl.so and the shipped absl family — no glibc soname
(libc.so.6, libdl.so.2, ...) exists anywhere in the payload.
This census is the LOAD-CLOSURE census. It is distinct from the
W^X EXEC census (Vc72EbFixture section 4), which models which
files the warm build executes and why that is lawful; neither
stands in for the other."""
import struct, sys, zipfile, io

SYSTEM = {
    "libc.so", "libm.so", "libdl.so", "liblog.so", "libandroid.so",
    "libz.so", "libstdc++.so", "libEGL.so", "libGLESv1_CM.so",
    "libGLESv2.so", "libGLESv3.so", "libvulkan.so", "libjnigraphics.so",
    "libmediandk.so", "libcamera2ndk.so", "libOpenSLES.so",
    "libneuralnetworks.so", "libaaudio.so", "libamidi.so",
    "libbinder_ndk.so", "libnativewindow.so", "libnativehelper.so",
    "libutil.so", "libgcc.so", "libclang_rt.builtins-aarch64-android.so",
    "libclang_rt.asan-aarch64-android.so", "ld-android.so",
}

def needed_of(data):
    """Parse an ELF64-LE shared object; return (soname, [needed])."""
    if data[:4] != b"\x7fELF" or data[4] != 2 or data[5] != 1:
        raise ValueError("not an ELF64-LE file")
    (e_phoff,) = struct.unpack_from("<Q", data, 0x20)
    (e_phentsize,) = struct.unpack_from("<H", data, 0x36)
    (e_phnum,) = struct.unpack_from("<H", data, 0x38)
    dyn = None
    loads = []
    for i in range(e_phnum):
        off = e_phoff + i * e_phentsize
        p_type, _flags, p_offset, p_vaddr, _pa, p_filesz = struct.unpack_from("<IIQQQQ", data, off)
        if p_type == 1:  # PT_LOAD
            loads.append((p_vaddr, p_offset, p_filesz))
        elif p_type == 2:  # PT_DYNAMIC
            dyn = (p_offset, p_filesz)
    if dyn is None:
        return None, []
    def v2o(vaddr):
        for va, off, fsz in loads:
            if va <= vaddr < va + fsz:
                return off + (vaddr - va)
        raise ValueError("vaddr not mapped")
    strtab_addr = None
    tags = []
    off, fsz = dyn
    for j in range(0, fsz, 16):
        tag, val = struct.unpack_from("<qQ", data, off + j)
        if tag == 0:
            break
        tags.append((tag, val))
        if tag == 5:  # DT_STRTAB
            strtab_addr = val
    strtab = v2o(strtab_addr)
    def s(n):
        end = data.index(b"\x00", strtab + n)
        return data[strtab + n:end].decode()
    soname, needed = None, []
    for tag, val in tags:
        if tag == 14:  # DT_SONAME
            soname = s(val)
        elif tag == 1:  # DT_NEEDED
            needed.append(s(val))
    return soname, needed

def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    assets_mode = "--assets" in sys.argv
    apk = args[0]
    z = zipfile.ZipFile(apk)
    lib_libs = {}
    for name in z.namelist():
        base = name.rsplit("/", 1)[-1]
        if name.startswith("lib/") and (base.endswith(".so") or ".so." in base):
            lib_libs[base] = z.read(name)
    if not assets_mode:
        libs = lib_libs
        if not libs:
            print("NEEDED CENSUS: FAIL — no native libraries in APK")
            return 1
        shipped = set(libs)
        fail = 0
        for base in sorted(libs):
            soname, needed = needed_of(libs[base])
            for n in needed:
                where = "shipped" if n in shipped else ("system" if n in SYSTEM else None)
                if where is None:
                    print(f"NEEDED CENSUS: FAIL — {base} NEEDS {n}: not shipped, not a system library")
                    fail = 1
                else:
                    print(f"  {base} NEEDS {n} -> {where}")
        if fail:
            return 1
        print(f"NEEDED CENSUS (lib/ scope): PASS — {len(libs)} shipped libraries, every DT_NEEDED resolves (shipped set or Android system set)")
        return 0
    # vc72: the ASSET-PAYLOAD census — every ELF under assets/, by
    # magic bytes (the payload carries extensionless executables),
    # resolving against asset basenames + the lib/ shipped set +
    # the Android system set: the closure the device loader sees
    # when the payload is seeded into the builder's storage and
    # run with the native dirs on its library path.
    payload = {}
    for name in z.namelist():
        if not name.startswith("assets/"):
            continue
        data = z.read(name)
        if data[:4] == b"\x7fELF":
            payload[name] = data
    if not payload:
        print("ASSET-PAYLOAD NEEDED CENSUS: FAIL — no ELF payload under assets/")
        return 1
    shipped = {n.rsplit("/", 1)[-1] for n in payload} | set(lib_libs)
    fail = 0
    edges = 0
    for name in sorted(payload):
        soname, needed = needed_of(payload[name])
        base = name.rsplit("/", 1)[-1]
        for n in needed:
            edges += 1
            where = "shipped" if n in shipped else ("system" if n in SYSTEM else None)
            if where is None:
                print(f"ASSET-PAYLOAD NEEDED CENSUS: FAIL — {name} NEEDS {n}: not shipped, not a system library")
                fail = 1
            else:
                print(f"  {base} NEEDS {n} -> {where}")
    if fail:
        return 1
    print(f"ASSET-PAYLOAD NEEDED CENSUS (assets/ scope): PASS — {len(payload)} ELF files, {edges} DT_NEEDED edges, every edge resolves (APK shipped set or Android system set)")
    return 0

if __name__ == "__main__":
    sys.exit(main())
