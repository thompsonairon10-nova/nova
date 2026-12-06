# Swift Concurrency Repairs — TAKE THE KNOW

**Link:** https://github.com/EhsanAzish80/swift-concurrency-repairs ·
report https://www.3nsofts.com/insights/swift-concurrency-repair-guarantees ·
archive DOI 10.5281/zenodo.24005436

**What it holds (verified from the repo):** a practitioner technical report
(v1.0, 6 Nov 2026) plus its full artifact set: a source-case ledger
(`data/`), completed reproduction fixtures with faulty/repair commit pairs
and run records (`reproduction/`, incl. `results.json`), and the report
itself. The corpus: **29 deduplicated production defect families across 13
public Swift repositories**, drawn from 44 reviewed PR records — all
Swift-concurrency lifecycle failures (cancellation lost before attachment,
terminal events missed by late subscribers, continuation/waiter mishandling)
in real iOS-ecosystem libraries: Kingfisher, Nuke, Vapor, GRDB,
Hummingbird, SwiftNIO and kin.

**Pass evidence:** split, and stated honestly in the source itself. Two
families carry **executed paired reproductions** with research fixtures run
against unmodified production source: Kingfisher's cancellation bridge
failed 100/100 selected trials on the faulty revision and 0/100 on the
repair (also under Swift 5 complete concurrency checking); Nuke's pipeline
lost the terminal event in 20/20 faulty trials and 0/20 repaired under
Swift 6. The remaining families are **source-reviewed**: an accepted
upstream patch is the fix evidence, with no local reproduction — the report
says so itself.

**Why detail:** the richest on this shelf, by a distance. Each family gets
a written root-cause analysis (which obligation the code failed — retaining
an outcome, remembering cancellation, keeping waiter identity), the exact
faulty and repair commit hashes, and the checking context (Swift 5/6 mode,
complete-checking or not) recorded per family.

**How detail:** the upstream fix commits/PRs are identified per family;
the two reproduced cases carry the exact parent/repair commit pair in
`reproduction/results.json`.

**Record shape / indexability:** a ledger of 29 family records (data/ +
report sections), each pointing at repo, PRs, commits and evidence class.
Small enough to rewrite into index entries by hand, one family per entry.

**Size / format:** one small repository (report PDF/HTML, JSON ledger,
fixture code, sanitised logs) plus a Zenodo archive.

**Licence / maintenance:** report, data and logs CC BY 4.0; original
scripts and fixtures MIT; third-party material under its own licences.
Single-author, created 2026-11-06, v1.0.0 release. **Not peer reviewed;
classifications are provisional AI-assisted coding with no independent
human agreement score** — the repo states this on its front page, and any
mined entry must carry that label.

**Verdict: TAKE THE KNOW** — the only per-record written root causes for
real Swift failures anywhere in this index, with two fixture-verified
fail→pass pairs; it is a mining source because it is 29 hand-picked
families in one failure family (concurrency), most without executed
reproduction, under provisional single-author labels.
