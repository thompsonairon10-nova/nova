package com.nova.agent

import org.json.JSONObject
import java.io.File
import java.util.zip.ZipFile

/**
 * Vc117RepoFixture — host proof for vc117 (owner order
 * 2026-11-20: send her a repo, she clones and reviews it):
 * the pure repo-link matcher and its closed grammar, the
 * verdict reader, the clone-job script's read-only shape,
 * the pivot's two repo rows, the repos intake index, the
 * intake class inside retrieval stage 2 (ARCHIVE), the
 * review prompt's skill match, the payload's git HTTPS leg,
 * and the shipped documents' repo-link truth.
 *
 * It drives the REAL production classes compiled from the
 * tree (NovaRepoLink, NovaLinuxCore, NovaPivot, NovaArchive,
 * NovaRetrieval, NovaSkillCore) — no mirror of any of them.
 *
 * Usage: Vc117RepoFixture <scratchdir> <treeroot>
 * (<treeroot> = the vc117 tree; the coordinator adapts the
 * runner's tree path per build.)
 *
 * Signature notes (read from the production sources on this
 * base, where the Phase 1 sketch differed):
 *  - NovaLinuxCore.cloneScript takes (url, targetDir,
 *    parentDir, jobId, paths) — the parent dir and job id
 *    ride as their own parameters.
 *  - NovaRepoLink.reviewPrompt's size parameter is a Long.
 *  - NovaRetrieval.resolve(query, stages, probe) and
 *    NovaSkillCore.matchSkills(jobText, skills, limit) match
 *    the Vc97 / skill idioms exactly — no adaptation.
 *  - The payload's dedupe index entry is named exactly
 *    "dedupe.idx" (verified by listing the shipped zip).
 */
object Vc117RepoFixture {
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

    @JvmStatic
    fun main(args: Array<String>) {
        val scratch = File(args[0])
        scratch.mkdirs()
        val tree = File(args[1])

        matcherSection()
        identitySection()
        verdictSection()
        cloneScriptSection()
        pivotSection()
        indexSection(scratch)
        retrievalSection(scratch)
        skillSection(tree)
        payloadSection(tree)
        docsSection(tree)

        println("VC117-REPO: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    // ------------------------------------------------------------
    // The matcher: the closed grammar, both directions
    // ------------------------------------------------------------

    private fun matcherSection() {
        // Positives.
        val gh = NovaRepoLink.match("https://github.com/owner/repo")
        check("matcher: https github two-segment matches", gh != null)
        check(
            "matcher: https github identity is host + path",
            gh?.identity == "github.com/owner/repo" && gh?.host == "github.com" &&
                gh?.name == "owner/repo" && gh?.sshOnly == false
        )
        check(
            "matcher: repo: prefix form matches the same repo",
            NovaRepoLink.match("repo: https://github.com/owner/repo")?.identity ==
                "github.com/owner/repo"
        )
        val gl = NovaRepoLink.match("http://gitlab.com/group/sub/repo")
        check(
            "matcher: gitlab nested groups match, identity is the full path",
            gl != null && gl.identity == "gitlab.com/group/sub/repo" &&
                gl.name == "group/sub/repo"
        )
        val bb = NovaRepoLink.match("https://bitbucket.org/team/proj.git")
        check(
            "matcher: bitbucket .git matches, clone URL keeps the .git it carried",
            bb != null && bb.identity == "bitbucket.org/team/proj" &&
                bb.cloneUrl == "https://bitbucket.org/team/proj.git"
        )
        check(
            "matcher: codeberg trailing slash folds away",
            NovaRepoLink.match("https://codeberg.org/a/b/")?.identity == "codeberg.org/a/b"
        )
        val gs = NovaRepoLink.match("https://git.example.com/team/proj.git")
        check(
            "matcher: unknown host with .git path is the GIT_SUFFIX form",
            gs != null && gs.form == NovaRepoLink.Form.GIT_SUFFIX &&
                gs.identity == "git.example.com/team/proj"
        )
        val ssh = NovaRepoLink.match("git@github.com:owner/repo.git")
        check(
            "matcher: ssh form is sshOnly, with the canonical https clone URL",
            ssh != null && ssh.sshOnly && ssh.cloneUrl == "https://github.com/owner/repo.git" &&
                ssh.identity == "github.com/owner/repo"
        )

        // Negatives — every one falls through untouched.
        check(
            "matcher: a sub-page address is not claimed",
            NovaRepoLink.match("https://github.com/owner/repo/issues") == null
        )
        check(
            "matcher: a gist is not a repo",
            NovaRepoLink.match("https://gist.github.com/u/abc") == null
        )
        check(
            "matcher: a link buried in other text is not claimed",
            NovaRepoLink.match("look at https://github.com/owner/repo") == null
        )
        check(
            "matcher: two links are not claimed",
            NovaRepoLink.match("https://github.com/owner/repo https://github.com/other/repo2") == null
        )
        check(
            "matcher: no scheme is not claimed",
            NovaRepoLink.match("github.com/owner/repo") == null
        )
        check(
            "matcher: one path segment is not a repo",
            NovaRepoLink.match("https://github.com/owner") == null
        )
        check(
            "matcher: a lookalike host is not the closed host",
            NovaRepoLink.match("https://github.com.evil.com/owner/repo") == null
        )
        check(
            "matcher: unknown host without .git is not claimed",
            NovaRepoLink.match("https://example.com/a/b") == null
        )
        check(
            "matcher: userinfo in the URL is never claimed",
            NovaRepoLink.match("https://user@github.com/owner/repo") == null
        )
        check(
            "matcher: a redacted token-in-URL shape is never claimed",
            NovaRepoLink.match("https://\u2026@github.com/owner/repo") == null
        )
    }

    // ------------------------------------------------------------
    // Identity normalisation: one repo, one identity
    // ------------------------------------------------------------

    private fun identitySection() {
        val base = NovaRepoLink.match("https://github.com/owner/repo")?.identity
        check("identity: the plain https form has an identity", base != null)
        check(
            "identity: the .git variant shares the identity",
            NovaRepoLink.match("https://github.com/owner/repo.git")?.identity == base
        )
        check(
            "identity: the trailing-slash variant shares the identity",
            NovaRepoLink.match("https://github.com/owner/repo/")?.identity == base
        )
        check(
            "identity: the http variant shares the identity",
            NovaRepoLink.match("http://github.com/owner/repo")?.identity == base
        )
        check(
            "identity: case folds — Owner/Repo is owner/repo",
            NovaRepoLink.match("https://github.com/Owner/Repo")?.identity == base &&
                NovaRepoLink.match("https://github.com/Owner/Repo")?.identity ==
                NovaRepoLink.match("https://github.com/owner/repo")?.identity
        )
    }

    // ------------------------------------------------------------
    // The verdict reader
    // ------------------------------------------------------------

    private fun verdictSection() {
        check(
            "verdictOf: USE IT parses",
            NovaRepoLink.verdictOf("What it is\nVerdict: USE IT — it earns its place.") == "use-it"
        )
        check(
            "verdictOf: TAKE THE KNOW parses",
            NovaRepoLink.verdictOf("Verdict: TAKE THE KNOW") == "take-the-know"
        )
        check(
            "verdictOf: REJECT parses",
            NovaRepoLink.verdictOf("some read\n  Verdict: REJECT, because it phones home.") == "reject"
        )
        check(
            "verdictOf: a reply with no verdict line reads null",
            NovaRepoLink.verdictOf("I read the repo and here is what I found.") == null
        )
        check(
            "verdictOf: the unfinished form carries no verdict",
            NovaRepoLink.verdictOf("Review unfinished — stopped at manifests. No verdict yet.") == null
        )
    }

    // ------------------------------------------------------------
    // The clone script: read-only by construction
    // ------------------------------------------------------------

    private fun cloneScriptSection() {
        val paths = NovaLinuxCore.LinuxPaths(
            prefix = "/data/linux/usr",
            home = "/data/linux/home",
            jobs = "/data/linux/jobs",
            tmp = "/data/linux/tmp",
            exports = "/data/exports"
        )
        val target = "/data/intake/github.com/owner/repo"
        val script = NovaLinuxCore.cloneScript(
            "https://github.com/owner/repo",
            target,
            "/data/intake/github.com/owner",
            "job-1",
            paths
        )
        check("cloneScript: credential prompts are disabled", script.contains("GIT_TERMINAL_PROMPT=0"))
        check(
            "cloneScript: ls-remote pre-flight runs before the clone",
            script.indexOf("ls-remote") >= 0 &&
                script.indexOf("ls-remote") < script.indexOf("git clone")
        )
        check(
            "cloneScript: the clone is depth-1, single-branch, no submodules",
            script.contains("--depth 1 --single-branch --no-recurse-submodules")
        )
        check(
            "cloneScript: the credential helper is emptied",
            script.contains("-c credential.helper=")
        )
        check(
            "cloneScript: a failed clone's partial tree is removed on the failure leg",
            script.contains("rm -rf") && script.indexOf("rm -rf") > script.indexOf("git clone")
        )
        check("cloneScript: the DONE line lands", script.contains("DONE exit="))
        check(
            "cloneScript: submodules are never fetched — every recurse-submodules mention is the no- form",
            !script.replace("--no-recurse-submodules", "").contains("recurse-submodules")
        )
        check(
            "cloneScript: nothing inside the target is ever executed",
            !script.contains("bash '$target") && !script.contains("sh '$target")
        )
    }

    // ------------------------------------------------------------
    // The pivot's repo rows
    // ------------------------------------------------------------

    private fun pivotSection() {
        val net = NovaPivot.alternativesFor(NovaPivot.Wall.REPO_NETWORK)
        check(
            "pivot: REPO_NETWORK offers the retry, in the row's own words",
            net.isNotEmpty() && net.first().startsWith("I retry")
        )
        check(
            "pivot: REPO_UNREACHABLE offers no alternative (backing NONE)",
            NovaPivot.alternativesFor(NovaPivot.Wall.REPO_UNREACHABLE).isEmpty()
        )
        val nearest = NovaPivot.nearestTrueThingFor(NovaPivot.Wall.REPO_UNREACHABLE)
        check(
            "pivot: REPO_UNREACHABLE names the nearest true thing",
            !nearest.isNullOrBlank()
        )
    }

    // ------------------------------------------------------------
    // The intake index (NovaArchive on a scratch store)
    // ------------------------------------------------------------

    private fun repoEntryJson(bytes: Long): JSONObject = JSONObject()
        .put("identity", "github.com/owner/repo")
        .put("name", "owner/repo")
        .put("host", "github.com")
        .put("url", "https://github.com/owner/repo")
        .put("slug", NovaArchive.slug("owner/repo"))
        .put("bytes", bytes)
        .put("clonedTs", 1000L)
        .put("headSha", "abc1234")
        .put("verdict", "pending")
        .put("verdictLine", "")
        .put("verdictTs", 0L)
        .put("lastSentAt", 1000L)
        .put("holds", "abc1234 · 42 files")

    private fun indexSection(scratch: File) {
        val storeDir = File(scratch, "store")
        val identity = "github.com/owner/repo"
        NovaArchive.writeRepoEntry(storeDir, repoEntryJson(12345L))
        check(
            "index: a written entry is found by its identity",
            NovaArchive.repoEntry(storeDir, identity) != null
        )
        check(
            "index: identity lookup folds case",
            NovaArchive.repoEntry(storeDir, "GitHub.com/Owner/Repo") != null
        )
        NovaArchive.writeRepoEntry(storeDir, repoEntryJson(22222L))
        check(
            "index: a second write under the same identity replaces, never duplicates",
            NovaArchive.repoEntries(storeDir).size == 1 &&
                NovaArchive.repoEntry(storeDir, identity)?.optLong("bytes", 0L) == 22222L
        )
        val flipped = NovaArchive.updateRepoVerdict(
            storeDir, identity, "use-it", "Verdict: USE IT — it earns its place.", 9999L
        )
        val after = NovaArchive.repoEntry(storeDir, identity)
        check(
            "index: updateRepoVerdict flips the verdict and its timestamp in place",
            flipped && after?.optString("verdict", "") == "use-it" &&
                after?.optLong("verdictTs", 0L) == 9999L
        )
        NovaArchive.touchRepoLastSent(storeDir, identity, 7777L)
        check(
            "index: touchRepoLastSent updates lastSentAt alone",
            NovaArchive.repoEntry(storeDir, identity)?.optLong("lastSentAt", 0L) == 7777L
        )
        check(
            "index: repoIntakeBytes sums the held repos",
            NovaArchive.repoIntakeBytes(storeDir) == 22222L
        )
    }

    // ------------------------------------------------------------
    // Retrieval: the intake class answers inside stage 2
    // ------------------------------------------------------------

    private fun retrievalSection(scratch: File) {
        val storeDir = File(scratch, "store")
        val slug = NovaArchive.slug("owner/repo")
        val hit = NovaRetrieval.reposStage(storeDir)("owner/repo")
        check(
            "retrieval: the repos stage answers a held repo as an ARCHIVE hit",
            hit != null && hit.stage == NovaRetrieval.Stage.ARCHIVE
        )
        check("retrieval: the hit's ref is the entry's slug", hit?.ref == slug)

        var storageCalls = 0
        val storage: (String) -> NovaRetrieval.Hit? = { _ ->
            storageCalls++
            NovaRetrieval.Hit(NovaRetrieval.Stage.STORAGE, "storage", "storage")
        }
        val stages = mapOf(
            NovaRetrieval.Stage.ARCHIVE to NovaRetrieval.reposStage(storeDir),
            NovaRetrieval.Stage.STORAGE to storage
        )
        val resolved = NovaRetrieval.resolve("owner/repo", stages)
        check(
            "retrieval: resolve answers from ARCHIVE for a held repo",
            resolved != null && resolved.stage == NovaRetrieval.Stage.ARCHIVE &&
                resolved.ref == slug
        )
        check(
            "retrieval: storage is never invoked when the archive answers",
            storageCalls == 0
        )
    }

    // ------------------------------------------------------------
    // The review prompt fires the intake skill match
    // ------------------------------------------------------------

    private fun skillSection(tree: File) {
        val skillFile = File(tree, "project/assets/skills/nova/intake/SKILL.md")
        check("skill: the shipped intake SKILL.md is present", skillFile.isFile)
        if (!skillFile.isFile) return
        val meta = NovaSkillCore.parseSkillMd(skillFile.readText(Charsets.UTF_8))
        check("skill: the intake SKILL.md parses", meta != null && meta.name == "intake")
        if (meta == null) return
        val installed = NovaSkillCore.InstalledSkill("intake", meta, "bundled")
        val sample = NovaRepoLink.match("https://github.com/owner/repo")
        check("skill: the sample repo link matches", sample != null)
        if (sample == null) return
        val prompt = NovaRepoLink.reviewPrompt(sample, "/data/intake", "abc1234", 12345L, 42)
        val matched = NovaSkillCore.matchSkills(prompt, listOf(installed), 2)
        check(
            "skill: the review prompt matches the intake skill",
            matched.any { it.meta.name == "intake" }
        )
    }

    // ------------------------------------------------------------
    // The payload pin: git's HTTPS leg is in the shipped payload
    // ------------------------------------------------------------

    private fun payloadSection(tree: File) {
        val zipFile = File(tree, "project/assets/linux-payload.zip")
        check("payload: the shipped linux payload is present", zipFile.isFile)
        if (!zipFile.isFile) return
        ZipFile(zipFile).use { zip ->
            val entry = zip.getEntry("dedupe.idx")
                ?: zip.entries().asSequence().firstOrNull { it.name.contains("dedupe") }
            check("payload: the dedupe index entry is present", entry != null)
            if (entry == null) return
            val text = zip.getInputStream(entry).bufferedReader(Charsets.UTF_8).readText()
            check(
                "payload: the dedupe index maps git's HTTPS helper",
                text.lines().any { it.contains("usr/libexec/git-core/git-remote-https") }
            )
        }
    }

    // ------------------------------------------------------------
    // Documents: census, the exception's needles, the old verdict gone
    // ------------------------------------------------------------

    private fun docsSection(tree: File) {
        val docsDir = File(tree, "project/assets/docs")
        val census = docsDir.listFiles()?.count { it.isFile } ?: -1
        // FREEZE CORRECTION (vc117 freeze, 2026-11-21): census 37 -> 40.
        // Reason: chat.md (vc128), book.md (vc129) and soul.md (vc133)
        // landed on the chain after this fixture's vc118-A base; vc117
        // itself adds no document. Count re-derived on this base
        // (40 files in project/assets/docs). Same form as vc133's B14
        // and vc116's labels-fixture census corrections.
        // FREEZE CORRECTION (vc202 freeze, RP-CE-1): census 40 -> 0.
        // Reason: the lane packeted this re-pin against its vc188 base
        // (40 -> 12 there); on THIS tree the owner's strip order
        // (2026-11-29) took the documents library out entirely — docs/
        // holds no top-level files, only prompts/soul.md beneath it.
        // Count re-derived on this base (0 files directly in
        // project/assets/docs). The cloning lane adds no document.
        check("docs: the shipped docs census is 0 (vc117 folds, no new file)", census == 0)

        val phoneCore = File(tree, "project/assets/phone-core.txt")
            .takeIf { it.isFile }?.readText(Charsets.UTF_8) ?: ""
        check(
            "docs: phone-core carries the repository-link exception",
            phoneCore.contains("repository link", ignoreCase = true)
        )
        val contract = File(tree, "project/assets/nova-contract.txt")
            .takeIf { it.isFile }?.readText(Charsets.UTF_8) ?: ""
        check(
            "docs: the contract names the clone",
            contract.contains("cloned", ignoreCase = true)
        )
        val doors = File(tree, "project/src/com/nova/agent/NovaChatDoors.kt")
            .takeIf { it.isFile }?.readText(Charsets.UTF_8) ?: ""
        check(
            "docs: the old metadata-only repo verdict sentence stands nowhere in NovaChatDoors",
            !doors.contains("I have not cloned or run anything")
        )
    }
}
