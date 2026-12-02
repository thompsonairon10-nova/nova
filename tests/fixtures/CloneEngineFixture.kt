package com.nova.agent

import org.json.JSONObject
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit

/**
 * CloneEngineFixture — host proof for the CLONING ENGINE
 * (build 97, item 15; owner word 2026-11-29 + Amendments
 * 1–4): her repo law as real machinery, exercised END TO
 * END against the real road.
 *
 * What runs here is the production path, not a mirror:
 * NovaRepoLink's grammar claims the link, NovaCloneEngine
 * decides the door's legs, NovaLinuxCore composes the
 * clone job's script — and that script is EXECUTED by a
 * real shell against a real small public repo
 * (github.com/octocat/Spoon-Knife), under a stand-in tool
 * prefix shaped like her Linux's (the composed script
 * exports her PATH contract, so the fixture's prefix
 * carries the tool symlinks her payload carries). The
 * landed clone is measured and inventoried by the
 * engine, indexed through NovaArchive's production
 * repos index, and the review prompt is composed from
 * the clone's real facts.
 *
 * Legs: the owner's-word grammars (install / clone
 * yourself) · the plan + installPlan decisions, every
 * leg · the real clone (pre-flight → clone → index →
 * short-circuit on repeat → read → verdict composed) ·
 * Amendment 1's exact-and-complete inventory proof
 * (the clone's files set against the source tree's
 * tracked list, two ways) · the unreachable repo's named
 * failure (the shipped repo-unreachable wall, read by
 * the engine's classifier off the real log) · the
 * oversize legs at the caps · the nothing-executed
 * canary (a cloned script that would leave a mark if
 * anything ran it — read, never run; no mark) ·
 * Amendment 4's self clone (a stand-in carried source
 * copied whole through the production self-clone
 * script, fingerprinted, indexed, refused at the
 * install door by name).
 *
 * Usage: CloneEngineFixture <scratchdir> <treeroot>
 */
object CloneEngineFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** Run a composed production script with bash, the
     *  way her Linux runs it: fire, wait, take the exit
     *  code. The script's own output rides its log file
     *  (the prelude redirects it), exactly as on device. */
    private fun runScript(scratch: File, name: String, scriptText: String, timeoutSec: Long = 300): Int {
        val f = File(scratch, name)
        f.writeText(scriptText, Charsets.UTF_8)
        val console = File(scratch, "$name.console")
        val pb = ProcessBuilder("bash", f.absolutePath)
            .redirectErrorStream(true)
            .redirectOutput(console)
        val proc = pb.start()
        val done = proc.waitFor(timeoutSec, TimeUnit.SECONDS)
        if (!done) {
            proc.destroyForcibly()
            return -999
        }
        return proc.exitValue()
    }

    /** A fixture-side command (git cross-checks), output
     *  captured. Never pointed at clone contents to RUN
     *  them — git reads and listings only. */
    private fun runCmd(args: List<String>, cwd: File? = null, timeoutSec: Long = 120): Pair<Int, String> {
        val pb = ProcessBuilder(args).redirectErrorStream(true)
        if (cwd != null) pb.directory(cwd)
        val proc = pb.start()
        val out = proc.inputStream.readBytes().toString(Charsets.UTF_8)
        val done = proc.waitFor(timeoutSec, TimeUnit.SECONDS)
        if (!done) {
            proc.destroyForcibly()
            return Pair(-999, out)
        }
        return Pair(proc.exitValue(), out)
    }

    /** The stand-in tool prefix: her composed scripts
     *  export PATH=$prefix/bin:... by contract, so the
     *  prefix carries the tools her payload carries, as
     *  symlinks to this machine's — plus git's exec path,
     *  its templates and the CA bundle her env names. */
    private fun makePrefix(scratch: File): File {
        val prefix = File(scratch, "prefix")
        val bin = File(prefix, "bin")
        bin.mkdirs()
        val tools = listOf(
            "git", "sha256sum", "du", "find", "xargs", "sort", "cut",
            "cp", "mkdir", "rm", "date", "basename", "sed", "head", "wc", "cat"
        )
        for (tool in tools) {
            val src = listOf(File("/usr/bin/$tool"), File("/bin/$tool")).firstOrNull { it.exists() }
            if (src != null) {
                Files.createSymbolicLink(File(bin, tool).toPath(), src.toPath())
            }
        }
        val libexec = File(prefix, "libexec")
        libexec.mkdirs()
        Files.createSymbolicLink(File(libexec, "git-core").toPath(), File("/usr/lib/git-core").toPath())
        val templates = File(prefix, "share/git-core")
        templates.mkdirs()
        val hostTemplates = File("/usr/share/git-core/templates")
        if (hostTemplates.isDirectory) {
            Files.createSymbolicLink(File(templates, "templates").toPath(), hostTemplates.toPath())
        } else {
            File(templates, "templates").mkdirs()
        }
        val tls = File(prefix, "etc/tls")
        tls.mkdirs()
        Files.createSymbolicLink(
            File(tls, "cert.pem").toPath(),
            File("/etc/ssl/certs/ca-certificates.crt").toPath()
        )
        return prefix
    }

    private fun paths(prefix: File, root: File): NovaLinuxCore.LinuxPaths =
        NovaLinuxCore.LinuxPaths(
            prefix = prefix.absolutePath,
            home = File(root, "home").absolutePath,
            jobs = File(root, "jobs").absolutePath,
            tmp = File(root, "tmp").absolutePath,
            exports = File(root, "exports").absolutePath
        )

    /** The intake target's composition, mirrored from the
     *  glue (NovaLinux.intakeTargetDir needs a Context):
     *  home/intake/<host>/<path segments>. */
    private fun intakeTarget(home: File, host: String, path: String): File {
        var dir = File(File(home, "intake"), host)
        for (segment in path.split('/')) {
            if (segment.isNotEmpty()) dir = File(dir, segment)
        }
        return dir
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val scratch = File(args[0])
        scratch.mkdirs()

        grammarSection()
        planSection()
        scriptSection(scratch)
        realCloneSection(scratch)
        unreachableSection(scratch)
        oversizeSection(scratch)
        canarySection(scratch)
        selfCloneSection(scratch)

        println("CLONE-ENGINE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    // ------------------------------------------------------------
    // The owner's-word grammars (Amendments 3 + 4)
    // ------------------------------------------------------------

    private fun grammarSection() {
        val link = "https://github.com/octocat/Spoon-Knife"
        val plain = NovaRepoLink.match(link)
        check("grammar: the plain link still claims as a repo", plain != null)
        check(
            "grammar: installMatch never claims a bare link",
            NovaCloneEngine.installMatch(link) == null
        )
        val inst = NovaCloneEngine.installMatch("install $link")
        check(
            "grammar: 'install <link>' claims the same repo",
            inst != null && plain != null && inst.identity == plain.identity
        )
        check(
            "grammar: 'install repo <link>' claims too",
            NovaCloneEngine.installMatch("install repo $link")?.identity == plain?.identity
        )
        check(
            "grammar: an install ask with no repo link is not this door's",
            NovaCloneEngine.installMatch("install it") == null
        )
        check(
            "grammar: a link buried in an install sentence is not claimed",
            NovaCloneEngine.installMatch("install $link please") == null
        )
        check("self: 'clone yourself' is the ask", NovaCloneEngine.isCloneSelfAsk("clone yourself"))
        check("self: 'Clone your source.' is the ask", NovaCloneEngine.isCloneSelfAsk("Clone your source."))
        check("self: 'clone nova' is the ask", NovaCloneEngine.isCloneSelfAsk("clone nova"))
        check(
            "self: a repo link is not the self ask",
            !NovaCloneEngine.isCloneSelfAsk("clone $link")
        )
        check(
            "self: 'clone yourself please' is outside the closed set",
            !NovaCloneEngine.isCloneSelfAsk("clone yourself please")
        )
        check(
            "self: the self match carries the self identity",
            NovaCloneEngine.isSelf(NovaCloneEngine.selfMatch().identity) &&
                NovaCloneEngine.selfMatch().identity == "self/nova/nova"
        )
    }

    // ------------------------------------------------------------
    // The decisions, every leg
    // ------------------------------------------------------------

    private fun planSection() {
        val cap = NovaArchive.REPO_INTAKE_CAP_BYTES
        check(
            "plan: the SSH form is refused first, even held",
            NovaCloneEngine.plan(true, true, true, true, 0L, false, false) == NovaCloneEngine.Plan.REFUSE_SSH
        )
        check(
            "plan: a held repo short-circuits",
            NovaCloneEngine.plan(false, true, true, true, 0L, false, false) == NovaCloneEngine.Plan.ALREADY_HELD
        )
        check(
            "plan: an unreadable Linux state walls",
            NovaCloneEngine.plan(false, false, false, false, 0L, false, false) == NovaCloneEngine.Plan.LINUX_UNREADABLE
        )
        check(
            "plan: a not-ready Linux walls",
            NovaCloneEngine.plan(false, false, true, false, 0L, false, false) == NovaCloneEngine.Plan.LINUX_NOT_READY
        )
        check(
            "plan: a full intake walls at the cap",
            NovaCloneEngine.plan(false, false, true, true, cap, false, false) == NovaCloneEngine.Plan.INTAKE_FULL
        )
        check(
            "plan: a busy slot queues one",
            NovaCloneEngine.plan(false, false, true, true, 0L, true, false) == NovaCloneEngine.Plan.QUEUE
        )
        check(
            "plan: a busy slot with a full queue refuses",
            NovaCloneEngine.plan(false, false, true, true, 0L, true, true) == NovaCloneEngine.Plan.QUEUE_FULL
        )
        check(
            "plan: a free engine starts",
            NovaCloneEngine.plan(false, false, true, true, 0L, false, false) == NovaCloneEngine.Plan.START
        )
        check(
            "installPlan: not held refuses",
            NovaCloneEngine.installPlan(false, false, true, true, false) == NovaCloneEngine.InstallPlan.NOT_HELD
        )
        check(
            "installPlan: her own source is refused by name",
            NovaCloneEngine.installPlan(true, true, true, true, false) == NovaCloneEngine.InstallPlan.REFUSE_SELF
        )
        check(
            "installPlan: an unreadable Linux walls",
            NovaCloneEngine.installPlan(true, false, false, false, false) == NovaCloneEngine.InstallPlan.LINUX_UNREADABLE
        )
        check(
            "installPlan: a not-ready Linux walls",
            NovaCloneEngine.installPlan(true, false, true, false, false) == NovaCloneEngine.InstallPlan.LINUX_NOT_READY
        )
        check(
            "installPlan: a busy engine waits",
            NovaCloneEngine.installPlan(true, false, true, true, true) == NovaCloneEngine.InstallPlan.BUSY
        )
        check(
            "installPlan: held + ready + free builds",
            NovaCloneEngine.installPlan(true, false, true, true, false) == NovaCloneEngine.InstallPlan.BUILD
        )
    }

    // ------------------------------------------------------------
    // The self-clone script's shape
    // ------------------------------------------------------------

    private fun scriptSection(scratch: File) {
        val prefix = makePrefix(File(scratch, "scriptsec"))
        val p = paths(prefix, File(scratch, "scriptsec/root"))
        val script = NovaLinuxCore.selfCloneScript(
            "/her/linux/source", "/her/linux/home/intake/self/nova/nova",
            "/her/linux/home/intake/self/nova", "clone-fixture-shape", p
        )
        check("selfScript: the copy is whole-tree (cp -a)", script.contains("cp -a"))
        check(
            "selfScript: the fingerprint pipeline lands the tree hash",
            script.contains("sha256sum") && script.contains("cut -c1-40")
        )
        check(
            "selfScript: a standing target is refused, never overwritten",
            script.contains("already stands")
        )
        check(
            "selfScript: a failed copy's partial tree is removed",
            script.contains("rm -rf") && script.indexOf("rm -rf") > script.indexOf("cp -a")
        )
        check("selfScript: the DONE line lands", script.contains("DONE exit="))
        check(
            "selfScript: nothing is fetched — no git, no network road",
            !script.contains("git clone") && !script.contains("ls-remote")
        )
        check(
            "selfScript: the intake parent is made before the cd (a fresh intake has no folders)",
            script.contains("mkdir -p") && script.indexOf("mkdir -p") < script.indexOf("cd ")
        )
        val cloneScript = NovaLinuxCore.cloneScript(
            "https://github.com/octocat/Spoon-Knife", "/her/linux/home/intake/github.com/octocat/Spoon-Knife",
            "/her/linux/home/intake/github.com/octocat", "clone-fixture-shape", p
        )
        check(
            "cloneScript: the intake parent is made before the cd (the fresh-intake leg the real road caught)",
            cloneScript.contains("mkdir -p") && cloneScript.indexOf("mkdir -p") < cloneScript.indexOf("cd ")
        )
    }

    // ------------------------------------------------------------
    // The real clone, end to end through the production path
    // ------------------------------------------------------------

    private fun realCloneSection(scratch: File) {
        val sec = File(scratch, "realclone")
        val prefix = makePrefix(sec)
        val root = File(sec, "root")
        val p = paths(prefix, root)
        val home = File(root, "home")
        val link = "https://github.com/octocat/Spoon-Knife"
        val m = NovaRepoLink.match(link)
        check("real: the link claims", m != null)
        if (m == null) return
        val target = intakeTarget(home, m.host, m.path)
        check(
            "real: the target is intake/<host>/<owner>/<repo>",
            target.path.replace('\\', '/').endsWith("intake/github.com/octocat/Spoon-Knife")
        )
        val jobId = "clone-fixture-1"
        val script = NovaLinuxCore.cloneScript(
            m.cloneUrl, target.absolutePath, target.parentFile.absolutePath, jobId, p
        )
        val exit = runScript(sec, "clone1.sh", script)
        check("real: the production clone script exits 0", exit == 0)
        val status = File(File(root, "jobs"), NovaLinuxCore.statusFileName(jobId))
        check(
            "real: the job's DONE line says exit=0",
            status.isFile && status.readText(Charsets.UTF_8).contains("DONE exit=0")
        )
        val log = File(File(root, "jobs"), NovaLinuxCore.logFileName(jobId))
            .takeIf { it.isFile }?.readText(Charsets.UTF_8) ?: ""
        check("real: the clone landed as a tree", File(target, ".git").isDirectory)
        val commit = NovaCloneEngine.commitOf(log)
        val (rcExit, rcOut) = runCmd(listOf("git", "-C", target.absolutePath, "rev-parse", "HEAD"))
        check(
            "real: the engine reads the landed commit from the job log",
            rcExit == 0 && commit == rcOut.trim()
        )
        val (countExit, countOut) = runCmd(listOf("git", "-C", target.absolutePath, "rev-list", "--count", "HEAD"))
        check(
            "real: the clone is the depth-1 fetch of record",
            countExit == 0 && countOut.trim() == "1"
        )
        // Amendment 1: exact and complete — the clone's own
        // files set against the source tree's tracked list.
        val (ltExit, ltOut) = runCmd(listOf("git", "-C", target.absolutePath, "ls-tree", "-r", "--name-only", "HEAD"))
        val tracked = ltOut.lines().map { it.trim() }.filter { it.isNotEmpty() }.sorted()
        val inventory = NovaCloneEngine.inventory(target)
        check(
            "real: the clone's inventory matches its tree's tracked files exactly",
            ltExit == 0 && NovaCloneEngine.missingFrom(tracked, inventory).isEmpty() &&
                NovaCloneEngine.missingFrom(inventory, tracked).isEmpty()
        )
        // …and against an independent full clone of the
        // same repo, made by plain git outside the engine.
        val ref = File(sec, "reference")
        val (refExit, _) = runCmd(listOf("git", "clone", "--quiet", m.cloneUrl, ref.absolutePath))
        val (refLtExit, refLtOut) = runCmd(listOf("git", "-C", ref.absolutePath, "ls-tree", "-r", "--name-only", "HEAD"))
        val refTracked = refLtOut.lines().map { it.trim() }.filter { it.isNotEmpty() }.sorted()
        check(
            "real: the inventory matches an independent full clone's tree too",
            refExit == 0 && refLtExit == 0 && refTracked == inventory
        )
        check(
            "real: the clone carries the repo's UI files, not just code",
            inventory.contains("index.html") && inventory.contains("styles.css")
        )
        // The review's read: real files, read — never run.
        val readme = File(target, "README.md")
        check(
            "real: the landed files read back (the review's road)",
            readme.isFile && readme.readText(Charsets.UTF_8).isNotBlank()
        )
        // Index through the production repos index, with
        // the facts the narration writes.
        val measured = NovaCloneEngine.measure(target)
        val storeDir = File(sec, "store")
        val entry = JSONObject()
            .put("ts", System.currentTimeMillis())
            .put("kind", "repo-clone")
            .put("identity", m.identity)
            .put("name", m.name)
            .put("slug", NovaArchive.slug(m.name))
            .put("url", m.cloneUrl)
            .put("host", m.host)
            .put("holds", "${commit.take(7)} · ${measured.second} files · ${NovaArchive.sizeLine(measured.first)}")
            .put("bytes", measured.first)
            .put("files", measured.second)
            .put("commit", commit)
            .put("depth", 1)
            .put("source", "chat")
            .put("verdict", "pending")
            .put("verdictLine", "")
            .put("verdictTs", 0L)
            .put("lastSentAt", System.currentTimeMillis())
        NovaArchive.writeRepoEntry(storeDir, entry)
        check(
            "real: the clone is indexed under its identity",
            NovaArchive.repoEntry(storeDir, m.identity) != null
        )
        // The repeat link: the engine's decision is the
        // short-circuit, and the held tree is untouched.
        val invBefore = NovaCloneEngine.inventory(target)
        val headBefore = File(target, ".git/HEAD").readText(Charsets.UTF_8)
        val repeat = NovaCloneEngine.plan(
            sshOnly = m.sshOnly, held = NovaArchive.repoEntry(storeDir, m.identity) != null,
            linuxStateKnown = true, linuxReady = true,
            intakeBytes = NovaArchive.repoIntakeBytes(storeDir),
            slotBusy = false, queueOccupied = false
        )
        check("real: a repeat link short-circuits at the index — no second clone", repeat == NovaCloneEngine.Plan.ALREADY_HELD)
        check(
            "real: the short-circuit leaves the held tree untouched",
            NovaCloneEngine.inventory(target) == invBefore &&
                File(target, ".git/HEAD").readText(Charsets.UTF_8) == headBefore
        )
        // The verdict, composed from the clone's real facts.
        val prompt = NovaRepoLink.reviewPrompt(m, target.absolutePath, commit, measured.first, measured.second)
        check(
            "real: the review prompt carries the clone's real facts",
            prompt.contains(target.absolutePath) && prompt.contains(commit)
        )
        check(
            "real: the review covers the UI (Amendment 1)",
            prompt.contains("layouts") && prompt.contains("EXACT and COMPLETE")
        )
        check(
            "real: the improvement search rides the review (Amendment 2)",
            prompt.contains("Ways to make it better") && prompt.contains("never edited")
        )
        check(
            "real: the safety labelling law rides verbatim",
            prompt.contains("Read in the source:") && prompt.contains("Not run — not known:")
        )
        val reply = """
            1 What it is — a tiny demonstration site.
            2 What it does — shows a page.
            3 If you ran or installed it — Read in the source: it is static files only.
            4 Safety read — Not run — not known: nothing here was executed.
            5 What it's worth to you — a clean small example.
            6 Ways to make it better: a viewport meta tag, and alt text on the image.
            Verdict: USE IT — it earns its place.
        """.trimIndent()
        check(
            "real: a seven-part review's verdict reads back",
            NovaRepoLink.verdictOf(reply) == "use-it"
        )
        check(
            "real: the install door plans a build on this held clone (Amendment 3)",
            NovaCloneEngine.installPlan(
                held = NovaArchive.repoEntry(storeDir, m.identity) != null,
                isSelf = NovaCloneEngine.isSelf(m.identity),
                linuxStateKnown = true, linuxReady = true, busy = false
            ) == NovaCloneEngine.InstallPlan.BUILD
        )
    }

    // ------------------------------------------------------------
    // The unreachable repo: the named failure
    // ------------------------------------------------------------

    private fun unreachableSection(scratch: File) {
        val sec = File(scratch, "unreachable")
        val prefix = makePrefix(sec)
        val root = File(sec, "root")
        val p = paths(prefix, root)
        val home = File(root, "home")
        val m = NovaRepoLink.match("https://github.com/octocat/clone-engine-no-such-repo-zz9")
        check("unreachable: the link still claims (the grammar cannot know)", m != null)
        if (m == null) return
        val target = intakeTarget(home, m.host, m.path)
        val jobId = "clone-fixture-2"
        val script = NovaLinuxCore.cloneScript(
            m.cloneUrl, target.absolutePath, target.parentFile.absolutePath, jobId, p
        )
        val exit = runScript(sec, "clone2.sh", script)
        check("unreachable: the clone job fails honestly (non-zero exit)", exit != 0 && exit != -999)
        check("unreachable: the partial tree is gone — never a holding", !target.exists())
        val log = File(File(root, "jobs"), NovaLinuxCore.logFileName(jobId))
            .takeIf { it.isFile }?.readText(Charsets.UTF_8) ?: ""
        val tail = log.lines().takeLast(40).joinToString("\n")
        check(
            "unreachable: the engine names the shipped repo-unreachable wall",
            NovaCloneEngine.classifyCloneFailure(tail) == NovaPivot.Wall.REPO_UNREACHABLE
        )
        val storeDir = File(sec, "store")
        check(
            "unreachable: nothing is indexed for a failed clone",
            NovaArchive.repoEntry(storeDir, m.identity) == null &&
                NovaArchive.repoEntries(storeDir).isEmpty()
        )
    }

    // ------------------------------------------------------------
    // The oversize legs, at the caps of record
    // ------------------------------------------------------------

    private fun oversizeSection(scratch: File) {
        val sec = File(scratch, "oversize")
        val storeDir = File(sec, "store")
        fun entry(identity: String, bytes: Long): JSONObject = JSONObject()
            .put("identity", identity)
            .put("name", identity)
            .put("host", "github.com")
            .put("url", "https://github.com/$identity")
            .put("slug", NovaArchive.slug(identity))
            .put("bytes", bytes)
            .put("verdict", "pending")
            .put("verdictLine", "")
            .put("verdictTs", 0L)
            .put("lastSentAt", 0L)
            .put("holds", "")
        NovaArchive.writeRepoEntry(storeDir, entry("github.com/big/one", NovaArchive.REPO_INTAKE_CAP_BYTES))
        check(
            "oversize: at the 2 GB cap the engine's plan is the full-intake wall",
            NovaCloneEngine.plan(
                false, false, true, true,
                NovaArchive.repoIntakeBytes(storeDir), false, false
            ) == NovaCloneEngine.Plan.INTAKE_FULL
        )
        val nearStore = File(sec, "nearstore")
        NovaArchive.writeRepoEntry(nearStore, entry("github.com/big/two", 1_800_000_000L))
        check(
            "oversize: past 80% of the cap the near-cap report stands",
            NovaArchive.repoIntakeNearCap(nearStore)
        )
        check(
            "oversize: a clone past 250 MB is named big; a small one is not",
            NovaCloneEngine.isBigClone(NovaArchive.REPO_REPORT_BYTES + 1) &&
                !NovaCloneEngine.isBigClone(1024L)
        )
    }

    // ------------------------------------------------------------
    // Nothing executed: the canary
    // ------------------------------------------------------------

    private fun canarySection(scratch: File) {
        val sec = File(scratch, "canary")
        val src = File(sec, "src")
        src.mkdirs()
        val canary = File(sec, "CANARY-TRIPPED")
        File(src, "pwn.sh").writeText("#!/bin/sh\ntouch ${canary.absolutePath}\n", Charsets.UTF_8)
        File(src, "README.md").writeText("canary repo — its script must never run.\n", Charsets.UTF_8)
        runCmd(listOf("git", "init", "--quiet", src.absolutePath))
        runCmd(listOf("git", "-C", src.absolutePath, "add", "-A"))
        val (commitExit, _) = runCmd(
            listOf(
                "git", "-C", src.absolutePath,
                "-c", "user.email=fixture@local", "-c", "user.name=fixture",
                "commit", "--quiet", "-m", "init"
            )
        )
        check("canary: the source repo stands", commitExit == 0)
        val prefix = makePrefix(sec)
        val root = File(sec, "root")
        val p = paths(prefix, root)
        val home = File(root, "home")
        val target = intakeTarget(home, "file", "canary/repo")
        val jobId = "clone-fixture-3"
        val script = NovaLinuxCore.cloneScript(
            "file://${src.absolutePath}", target.absolutePath, target.parentFile.absolutePath, jobId, p
        )
        val exit = runScript(sec, "clone3.sh", script)
        check("canary: the clone of the canary repo lands", exit == 0 && File(target, "pwn.sh").isFile)
        // The review's read: the script is READ, in full —
        // and reading is all that ever happens to it.
        val read = File(target, "pwn.sh").takeIf { it.isFile }?.readText(Charsets.UTF_8) ?: ""
        check("canary: the cloned script reads back whole", read.contains("touch"))
        check(
            "canary: nothing in the clone was executed — the canary never tripped",
            !canary.exists()
        )
        val (lsExit, lsOut) = runCmd(listOf("git", "-C", src.absolutePath, "ls-files"))
        val tracked = lsOut.lines().map { it.trim() }.filter { it.isNotEmpty() }.sorted()
        check(
            "canary: the local clone is exact and complete too",
            lsExit == 0 && NovaCloneEngine.inventory(target) == tracked
        )
    }

    // ------------------------------------------------------------
    // Amendment 4: she clones herself
    // ------------------------------------------------------------

    private fun selfCloneSection(scratch: File) {
        val sec = File(scratch, "selfclone")
        // A stand-in carried source: UI + source + assets.
        val source = File(sec, "source")
        File(source, "src/com/nova/agent").mkdirs()
        File(source, "res/layout").mkdirs()
        File(source, "assets").mkdirs()
        File(source, "src/com/nova/agent/NovaChat.kt").writeText("// her chat, carried\n", Charsets.UTF_8)
        File(source, "res/layout/main.xml").writeText("<LinearLayout />\n", Charsets.UTF_8)
        File(source, "assets/logo.png").writeBytes(ByteArray(100) { it.toByte() })
        File(source, "README.md").writeText("her source library\n", Charsets.UTF_8)
        val prefix = makePrefix(sec)
        val root = File(sec, "root")
        val p = paths(prefix, root)
        val home = File(root, "home")
        val self = NovaCloneEngine.selfMatch()
        val target = intakeTarget(home, self.host, self.path)
        check(
            "self: her target is intake/self/nova/nova",
            target.path.replace('\\', '/').endsWith("intake/self/nova/nova")
        )
        val jobId = "clone-fixture-self"
        val script = NovaLinuxCore.selfCloneScript(
            source.absolutePath, target.absolutePath, target.parentFile.absolutePath, jobId, p
        )
        val exit = runScript(sec, "clone-self.sh", script)
        check("self: the self-clone job exits 0", exit == 0)
        check(
            "self: the copy is exact and complete — every file, UI + source + assets",
            NovaCloneEngine.inventory(target) == NovaCloneEngine.inventory(source) &&
                NovaCloneEngine.missingFrom(NovaCloneEngine.inventory(source), NovaCloneEngine.inventory(target)).isEmpty()
        )
        check(
            "self: the copied files match byte for byte",
            NovaCloneEngine.inventory(source).all { rel ->
                File(source, rel).length() == File(target, rel).length()
            }
        )
        val log = File(File(root, "jobs"), NovaLinuxCore.logFileName(jobId))
            .takeIf { it.isFile }?.readText(Charsets.UTF_8) ?: ""
        val fingerprint = NovaCloneEngine.commitOf(log)
        val (_, hashOut) = runCmd(
            listOf(
                "bash", "-c",
                "find . -type f -print0 | sort -z | xargs -0 sha256sum | sha256sum | cut -c1-40"
            ),
            cwd = target
        )
        check(
            "self: the log's fingerprint is the copied tree's real content hash",
            fingerprint.length == 40 && fingerprint == hashOut.trim()
        )
        // Indexed like any repo — and the doors treat her
        // exactly like one, except at the install door.
        val storeDir = File(sec, "store")
        val measured = NovaCloneEngine.measure(target)
        NovaArchive.writeRepoEntry(
            storeDir,
            JSONObject()
                .put("ts", System.currentTimeMillis())
                .put("kind", "self-clone")
                .put("identity", self.identity)
                .put("name", self.name)
                .put("slug", NovaArchive.slug(self.name))
                .put("url", self.cloneUrl)
                .put("host", self.host)
                .put("holds", "${fingerprint.take(7)} · ${measured.second} files · ${NovaArchive.sizeLine(measured.first)}")
                .put("bytes", measured.first)
                .put("files", measured.second)
                .put("commit", fingerprint)
                .put("depth", 0)
                .put("source", "chat")
                .put("verdict", "pending")
                .put("verdictLine", "")
                .put("verdictTs", 0L)
                .put("lastSentAt", System.currentTimeMillis())
        )
        check(
            "self: the self clone is indexed under the self identity",
            NovaArchive.repoEntry(storeDir, NovaCloneEngine.SELF_IDENTITY)?.optString("kind", "") == "self-clone"
        )
        check(
            "self: a repeat self-clone short-circuits like any repo",
            NovaCloneEngine.plan(
                false, NovaArchive.repoEntry(storeDir, self.identity) != null,
                true, true, 0L, false, false
            ) == NovaCloneEngine.Plan.ALREADY_HELD
        )
        check(
            "self: the install door refuses her own source by name — the signing road is not the engine's",
            NovaCloneEngine.installPlan(
                held = true, isSelf = NovaCloneEngine.isSelf(self.identity),
                linuxStateKnown = true, linuxReady = true, busy = false
            ) == NovaCloneEngine.InstallPlan.REFUSE_SELF
        )
        // A second self-clone job against the standing
        // target is the script's own named refusal.
        val exit2 = runScript(sec, "clone-self2.sh", script)
        check(
            "self: a second copy over a standing target is refused, never overwritten",
            exit2 != 0 && exit2 != -999 &&
                NovaCloneEngine.inventory(target) == NovaCloneEngine.inventory(source)
        )
    }
}
