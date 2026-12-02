#!/usr/bin/env python3
# Vault completeness (owner, 2026-11-23): generate
# assets/vault-library-facts.json — the build-time facts the
# vault's library ingest (NovaVaultLibrary) files as notes:
# her Linux tools with their REAL dependencies read from the
# shipped payload (ELF DT_NEEDED via readelf, script shebangs,
# the dedupe map, payload support dirs), her programming
# languages with their evidence mined from her carried
# indexes + source tree + payload interpreters, and her
# documented screens from the product docs.
#
# Facts only from what ships — never generic documentation.
# Re-run when the payload, indexes, docs or source change.
#
# Usage: gen_vault_library.py <project-dir>
# Writes <project-dir>/assets/vault-library-facts.json.
import json
import os
import re
import subprocess
import sys
import tempfile
import zipfile

def base_of(name):
    b = re.sub(r"-\d+(\.\d+)*$", "", name)
    b = re.sub(r"\d+(\.\d+)+$", "", b)
    return b

def first_prose_line(path):
    try:
        with open(path, encoding="utf-8", errors="replace") as f:
            for line in f:
                s = line.strip()
                if not s or s.startswith("#") or s.startswith("```"):
                    continue
                return s[:220]
    except OSError:
        pass
    return ""

def scope_line(path):
    """The **Scope:** paragraph's first sentence, or the first prose line."""
    try:
        text = open(path, encoding="utf-8", errors="replace").read()
    except OSError:
        return ""
    m = re.search(r"\*\*Scope:\*\*\s*(.+?)(?:\n\n|\.\s|\.$)", text, re.S)
    if m:
        return re.sub(r"\s+", " ", m.group(1)).strip()[:220]
    return first_prose_line(path)

def main():
    proj = sys.argv[1]
    assets = os.path.join(proj, "assets")
    tree = os.path.dirname(proj)
    facts = {}

    # ---- payload identity (from her own pin constants) ----
    linux_kt = open(os.path.join(proj, "src/com/nova/agent/NovaLinux.kt"),
                    encoding="utf-8", errors="replace").read()
    facts["payloadVersion"] = (re.search(r'PAYLOAD_VERSION: String = "([^"]+)"', linux_kt) or [None, ""])[1]
    facts["payloadSha"] = (re.search(r'PAYLOAD_SHA256: String =\s*"([^"]+)"', linux_kt) or [None, ""])[1]

    z = zipfile.ZipFile(os.path.join(assets, "linux-payload.zip"))
    names = z.namelist()

    # ---- dedupe map: entry-name -> canonical path ----
    canonical = {}
    try:
        for line in z.read("dedupe.idx").decode("utf-8", "replace").splitlines():
            if line.startswith("#"):
                continue
            parts = line.split("\t")
            if len(parts) >= 2:
                # alias -> canonical (the file's own order)
                canonical[parts[0].strip()] = parts[1].strip()
    except KeyError:
        pass

    # ---- support dirs present in the payload ----
    def top_dirs(prefix):
        out = set()
        for n in names:
            if n.startswith(prefix):
                rest = n[len(prefix):]
                if "/" in rest:
                    out.add(rest.split("/", 1)[0])
        return out
    lib_dirs = top_dirs("usr/lib/")
    libexec_dirs = top_dirs("usr/libexec/")
    share_dirs = top_dirs("usr/share/")

    def support_for(tool):
        b = base_of(tool)
        found = []
        for prefix, dirs in (("usr/lib/", lib_dirs), ("usr/libexec/", libexec_dirs), ("usr/share/", share_dirs)):
            for d in sorted(dirs):
                if d == tool or d == b or d.startswith(tool + "-") or (b and d.startswith(b + "-")):
                    found.append(prefix + d)
        return found

    # ---- tools ----
    tools = []
    scratch = tempfile.mkdtemp(prefix="vaultlib-", dir=os.path.join(tree, "..", "scratch"))
    try:
        for info in z.infolist():
            n = info.filename
            if not n.startswith("usr/bin/") or n.endswith("/"):
                continue
            name = n[len("usr/bin/"):]
            if "/" in name:
                continue
            with z.open(n) as fh:
                head = fh.read(64)
            entry = {"name": name, "size": info.file_size,
                     "canonical": canonical.get(n, ""), "support": support_for(name)}
            if head[:4] == b"\x7fELF":
                entry["kind"] = "elf"
                tmp = os.path.join(scratch, "tool.bin")
                with z.open(n) as fh, open(tmp, "wb") as out:
                    while True:
                        chunk = fh.read(1 << 20)
                        if not chunk:
                            break
                        out.write(chunk)
                needed = []
                try:
                    r = subprocess.run(["readelf", "-d", tmp], capture_output=True, text=True, timeout=30)
                    needed = re.findall(r"\(NEEDED\).*\[([^\]]+)\]", r.stdout)
                except Exception:
                    pass
                entry["needed"] = needed
                os.unlink(tmp)
            elif head[:2] == b"#!":
                entry["kind"] = "script"
                entry["interp"] = head.decode("utf-8", "replace").split("\n", 1)[0][2:].strip()
                entry["needed"] = []
            else:
                entry["kind"] = "other"
                entry["needed"] = []
            tools.append(entry)
    finally:
        try:
            os.rmdir(scratch)
        except OSError:
            pass
    # Alias names (dedupe.idx): invocable names with no file of
    # their own — each still gets its own note, carrying the
    # canonical tool's facts (290 aliases over the 420 files).
    by_path = {"usr/bin/" + t["name"]: t for t in tools}
    for alias_path, canon_path in sorted(canonical.items()):
        alias = alias_path[len("usr/bin/"):]
        canon = by_path.get(canon_path)
        if canon is None or alias in {t["name"] for t in tools}:
            continue
        tools.append({"name": alias, "kind": "alias", "size": canon["size"],
                      "canonical": canon_path, "support": canon["support"],
                      "needed": canon["needed"],
                      "interp": canon.get("interp", "")})
    tools.sort(key=lambda t: t["name"])
    facts["tools"] = tools
    facts["toolCount"] = len(tools)

    # ---- languages (evidence mined, one entry per language) ----
    src_root = os.path.join(proj, "src")
    kt = java = 0
    for root, _dirs, files in os.walk(src_root):
        for f in files:
            if f.endswith(".kt"):
                kt += 1
            elif f.endswith(".java"):
                java += 1
    idx = os.path.join(tree, "indexes")
    def shelf(s):
        return scope_line(os.path.join(idx, s + "-failure-index", "INDEX.md"))
    script_count = sum(1 for t in tools if t["kind"] == "script")
    interp = {t["name"] for t in tools}
    facts["languages"] = [
        {"name": "Kotlin", "slug": "kotlin",
         "evidence": [f"Her own source is Kotlin-first: {kt} .kt files in the carried source library.",
                      "Android shelf: " + shelf("android")],
         "pointers": ["files/linux/source/com/nova/agent/", "files/linux/indexes/android-failure-index/"]},
        {"name": "Java", "slug": "java",
         "evidence": [f"{java} .java files ride in her carried source (her direct server + platform seams).",
                      "The CS shelf carries Defects4J among its mined Java failure sources."],
         "pointers": ["files/linux/source/com/nova/agent/", "files/linux/indexes/cs-failure-index/"]},
        {"name": "Python", "slug": "python",
         "evidence": ["Her Linux carries python3.14 as a shipped tool (see the python3.14 tool note).",
                      "The CS shelf carries BugsInPy; the AI/ML shelf is Python-ecosystem failure knowledge."],
         "pointers": ["files/linux/indexes/cs-failure-index/", "files/linux/indexes/aiml-failure-index/"]},
        {"name": "C", "slug": "c",
         "evidence": ["Her Linux carries the clang-21 / gcc toolchains (cc, gcc, clang in usr/bin).",
                      "CS shelf: " + shelf("cs")],
         "pointers": ["files/linux/indexes/cs-failure-index/"]},
        {"name": "C++", "slug": "cpp",
         "evidence": ["Her Linux carries clang++ / g++ and libc++_shared in the payload.",
                      "CS shelf: " + shelf("cs")],
         "pointers": ["files/linux/indexes/cs-failure-index/"]},
        {"name": "JavaScript", "slug": "javascript",
         "evidence": ["Her Linux carries node as a shipped tool (see the node tool note).",
                      "Web shelf: " + shelf("web")],
         "pointers": ["files/linux/indexes/web-failure-index/"]},
        {"name": "TypeScript", "slug": "typescript",
         "evidence": ["Web shelf: " + shelf("web")],
         "pointers": ["files/linux/indexes/web-failure-index/"]},
        {"name": "Swift", "slug": "swift",
         "evidence": ["iOS shelf: " + shelf("ios")],
         "pointers": ["files/linux/indexes/ios-failure-index/"]},
        {"name": "Objective-C", "slug": "objective-c",
         "evidence": ["iOS shelf: " + shelf("ios")],
         "pointers": ["files/linux/indexes/ios-failure-index/"]},
        {"name": "SQL", "slug": "sql",
         "evidence": ["Databases shelf: " + scope_line(os.path.join(idx, "databases-failure-index", "INDEX.md")),
                      "Her own store layer is SQLite-shaped (her source: the store + cabinet machinery)."],
         "pointers": ["files/linux/indexes/databases-failure-index/"]},
        {"name": "Shell", "slug": "shell",
         "evidence": [f"{script_count} of her shipped usr/bin tools are shell/interpreter scripts; bash and sh ride in the payload.",
                      "Her build + gate machinery is shell-driven (build.sh, tests/run-*.sh in her carried source tree)."],
         "pointers": ["files/linux/source/"]},
    ]

    # ---- knowledge: pointed-material nodes (the point-and-learn
    # filing). Curated distillations, one node per piece, each
    # filed under its family (tools / skills) with its source
    # named. First resident: Appium (owner rider, 2026-11-23 —
    # "put it with the rest of the built on 59"), distilled
    # read-only from appium/appium at levels 1-2 of his law:
    # learned and usable as know; nothing from the source runs
    # in her, and the nodes say so.
    facts["knowledge"] = [
        {"title": "Appium — what it is", "slug": "appium-what-it-is",
         "family": "tools", "source": "appium/appium",
         "l0": "Appium is an open-source, cross-platform UI-automation framework that drives native, hybrid, mobile-web and desktop apps through the standard WebDriver API — without the app being rebuilt or modified for it.",
         "body": "Appium's stated job is to make the automation capabilities of many different platforms (mobile, desktop, TV, IoT) available under one cross-platform, standard API, reachable from any programming language.\n\nIt is an OpenJS Foundation Impact Project, Apache-2.0 licensed, and written in Node.js/JavaScript — at its core it is a specialised web server. Its founding bet is on a standard instead of a proprietary stack: it adopted Selenium/WebDriver's API, which became the W3C WebDriver specification, and extends it only through the spec's own extensibility mechanisms.\n\nA core principle is driving apps as shipped: because it relies on standard, vendor-provided automation APIs on each platform, the app under automation normally does not need to be recompiled or modified, and no test-only SDK has to be built into it — so the thing driven is the production app, not a special test build.\n\nThe core alone automates nothing. Appium is split into four parts: Core (the shared APIs), Drivers (per-platform connectivity), Clients (the API in each programming language), and Plugins (extensions to core behaviour)."},
        {"title": "Appium — the server + W3C WebDriver protocol", "slug": "appium-webdriver-protocol",
         "family": "tools", "source": "appium/appium",
         "l0": "Appium is an HTTP server: language-specific client libraries send W3C WebDriver commands over HTTP, the server routes each command to the installed driver for that platform, and the driver translates it into that platform's own automation technology.",
         "body": "The chain is: test/automation code -> client library (official clients for Java, Python, Ruby and .NET C#, plus third-party clients) -> HTTP requests encoding WebDriver commands -> Appium server -> the driver for the target platform -> the platform's native automation machinery. Responses travel back the same way.\n\nBecause the protocol is HTTP, client and server do not have to be on the same computer; the server just has to be reachable on the network (default host 0.0.0.0, port 4723). The server can run parallel processes and parallel driver sessions within one process.\n\nThe server core is deliberately thin: the appium package, built on @appium/base-driver (the class every driver extends, which encapsulates the whole WebDriver protocol), @appium/http-server, @appium/schema, @appium/types and @appium/support. Drivers are pluggable Node.js modules installed and managed separately through the Extension CLI (driver install / list / update / uninstall); installing one registers the platform names it serves and the automationName that selects it. Plugins are the second extension kind — they change server behaviour without changing server code, are managed through the same CLI, but must be explicitly switched on at server start (--use-plugins=...).\n\nPlatform differences live entirely inside the driver: the same WebDriver command (find element, click, get source, screenshot) is implemented by each driver against its platform's own technology. Some commands are simply unsupported on some platforms, and drivers may add spec-compliant extension commands (including mobile: execute methods). Gestures are standardised the same way, through the W3C Actions API (virtual input sources; pointerMove / pointerDown / pointerUp / pause sequences)."},
        {"title": "Appium — the UiAutomator2 driver stack (Android)", "slug": "appium-uiautomator2-driver",
         "family": "tools", "source": "appium/appium",
         "l0": "For Android, the UiAutomator2 driver is the per-platform half of Appium: a computer-side driver that reaches the device over ADB and leans on Google's UiAutomator2 framework plus an on-device helper app to read the UI tree and perform actions.",
         "body": "UiAutomator2 is one of the official, Appium-team-maintained drivers. It is not vendored in the Appium repo — it lives in its own repository (appium-uiautomator2-driver) and is installed into a server with the Extension CLI under the official name uiautomator2, registering platformNames [\"Android\"] and the selecting automation name UiAutomator2. It targets Android applications (mobile, TV, Wear, XR, Automotive) in native, hybrid and mobile-web modes.\n\nThe driver is built from three technologies tied together: (a) Google's UiAutomator2 framework (Android's own UI-automation technology), (b) functions only available through ADB, and (c) functions only available via the Android SDK inside a helper app that runs on the device. Mapping the single WebDriver interface onto that mix is the driver's whole job. It follows the general two-halves driver shape: a Node.js half inside the Appium server that receives WebDriver commands, and an instrumentation-based on-device half exposing the accessibility/UI tree and actions, reached and managed over ADB.\n\nIts computer-side prerequisites underline where it lives: a running Appium server, the Android SDK with ANDROID_HOME set, a Java JDK with JAVA_HOME set, and a device or emulator prepared for development with USB debugging enabled, verified via adb devices.\n\nPrivileged Android operations surface as named, gated features rather than ambient power: the adb_shell feature must be opted into at server start with an insecure-feature flag, and from Appium 3 that flag must be scoped to the driver (uiautomator2:adb_shell, or *: for all drivers)."},
        {"title": "Appium — the session / capabilities model", "slug": "appium-session-capabilities",
         "family": "skills", "source": "appium/appium",
         "l0": "All Appium work happens inside a session: the client opens one by sending a set of capabilities — platformName, appium:automationName (e.g. UiAutomator2), device and app identifiers — and every later command is addressed to that session's ID until the session is deleted.",
         "body": "A session is created with a Create Session request (HTTP POST /session) carrying capabilities: key-value pairs (any JSON type) that describe the session wanted. The server answers with a unique session ID; commands are then session-scoped URLs, e.g. POST /session/:sessionId/element for Find Element, and Delete Session ends it. Disconnecting mid-work does not by itself end a session — it must be explicitly deleted.\n\nCapabilities follow the W3C WebDriver capabilities model. The small standard set (browserName, browserVersion, platformName) is not enough for app automation, so Appium adds vendor-prefixed extension capabilities under the appium: namespace — chiefly appium:automationName (which driver to use), appium:udid (which specific device), and appium:app (path to the installable app); the many appium: values can also be grouped under a single appium:options object. A worked example from the repo's quickstart (Python): platformName 'Android', automationName 'uiautomator2', deviceName 'Android', appPackage 'com.android.settings', appActivity '.Settings' — platform, driver, device, and the app (by package + activity rather than a file path) are all named up front, before any command is sent.\n\nCapabilities are fixed for the life of the session: once the session has started they cannot be changed; behaviour a driver allows to change mid-session goes through a separate Settings API instead. Session creation is idempotency-aware, listing existing sessions to attach to one is a deliberate gated feature (in Appium 3: GET /appium/sessions behind the session_discovery flag), and WebDriver BiDi is an opt-in extra switched on per session with the standard webSocketUrl capability.\n\nThe transferable discipline (why this node files under skills): declare the target declaratively up front in a small fixed key set, fix that declaration for the life of one bounded unit of work, scope every action to that unit, and close it explicitly."},
        {"title": "Appium — the mapping to Nova's own roads", "slug": "appium-mapping-to-nova",
         "family": "skills", "source": "appium/appium",
         "l0": "Appium splits phone-driving into a UI-tree-and-gesture half and a privileged shell-command half reached over ADB from a computer — Nova has the same two halves, but both live on the phone itself, so what she takes from Appium is the vocabulary and discipline, not the architecture.",
         "body": "The UI half maps to Nova's accessibility hands. Appium's driver reads the device's UI/accessibility tree, finds elements by locator (XPath over the tree, accessibility id, text), and acts on element references — click, get text, get source — plus coordinate gestures expressed as standardised action sequences. That is the same shape as her hands road: perceive the tree first, address a named element, then gesture — never blind coordinates first.\n\nThe privileged half maps to Nova's helper. The UiAutomator2 driver gets its beyond-the-UI power from ADB and from an on-device helper app, and exposes shell-level ability only as a named, explicitly enabled feature (adb_shell, scoped per driver from Appium 3). That mirrors her split: ordinary driving through the UI road, shell-identity work through the privileged helper road, with the powerful road named and gated rather than ambient — and never silently swapped for the other road when one fails.\n\nThe boundary, stated plainly: Appium's server is a computer-side program. The server and the driver's Node.js half run on a computer; the phone is reached from outside, over ADB, and the on-device component exists only as the driver's far end. Nova's roads invert that: her perception, decision and both driving roads all live on the phone itself, with no computer, no ADB session and no external server in the loop. She must not model herself as an Appium server on the phone — the topology does not transfer.\n\nWhat she does take is the know, in three parts: (1) the UI-tree command vocabulary — find element / click element / get element text / get page source / screenshot, element references instead of raw coordinates, gestures as explicit timed action sequences; (2) session discipline — one bounded unit of work, opened deliberately, every command scoped to it, state fixed at open, an explicit close; (3) capability naming — describing a target declaratively before acting (platform, automation/driver name, device identity, app by package + activity) in a small fixed key set before the first command.\n\nOne more transferable caution: in a stacked system (client -> server -> driver -> on-device half -> OS framework), a failure can sit in any layer, and proxying can mean the code you are reading is not the code that ran. Her own fault reports should likewise name which layer — perception, hands, helper, or the target app — actually failed."},
    ]

    # ---- layouts: one per product document (her documented screens/areas) ----
    layouts = []
    pdir = os.path.join(assets, "docs", "product")
    for f in sorted(os.listdir(pdir)):
        if not f.endswith(".md"):
            continue
        slug = f[:-3]
        title = slug.replace("-", " ").title()
        try:
            for line in open(os.path.join(pdir, f), encoding="utf-8", errors="replace"):
                if line.startswith("# "):
                    title = line[2:].strip()
                    break
        except OSError:
            pass
        layouts.append({"name": title, "slug": slug, "doc": "docs/product/" + f,
                        "lead": first_prose_line(os.path.join(pdir, f))})
    facts["layouts"] = layouts

    out = os.path.join(assets, "vault-library-facts.json")
    with open(out, "w", encoding="utf-8") as f:
        json.dump(facts, f, indent=1, sort_keys=True)
    print(f"tools={len(tools)} languages={len(facts['languages'])} layouts={len(layouts)} knowledge={len(facts['knowledge'])} -> {out}")

if __name__ == "__main__":
    main()
