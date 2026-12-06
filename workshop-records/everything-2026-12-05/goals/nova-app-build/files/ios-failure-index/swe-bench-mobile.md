# SWE-Bench Mobile — REJECT

**Link:** https://swebenchmobile.com (hosted leaderboard + development
toolkit) · paper arXiv:2602.09540 (KDD 2026, DOI
10.1145/3770855.3818488). No dataset repository exists.

**What it holds (verified from the paper):** 50 authentic tasks derived
from a production iOS codebase at XiaoHongShu — a large-scale mixed
Swift/Objective-C codebase (~500K lines, ~5 GB) — evaluated against 449
human-verified test cases. Tasks are industrial feature development: the
agent receives a product requirements document, Figma designs and the
codebase, and must produce a patch. 22 agent–model configurations were
evaluated; the best reached 12% task success.

**Why it fails the bar — three independent reasons:**

1. **Nothing to mine.** The benchmark is deliberately hosted-only "to
   prevent data contamination", and the paper states the full dataset
   "cannot be publicly released" because the codebase and requirements
   are confidential. A sanitised development kit and leaderboard are
   public; the task records are not. An index cannot point at records it
   cannot read.
2. **Wrong record type.** The 50 tasks are feature implementations from
   PRDs, not failure→fix pairs. There is no buggy revision, no reported
   defect, no root cause — the WHY and the failure itself are absent by
   design.
3. **Weak pass evidence.** Independent cataloguing of the artifact notes
   its tests are diff-based rather than compiled-and-run against the app;
   even as evaluation, the evidence is thinner than the fail-to-pass
   execution standard used elsewhere in this index. The paper also
   publishes a failure taxonomy of agents (54% missing feature flags,
   22% missing data models) — interesting, but it is a study of agent
   failures, not a dataset of code failures.

**Record shape / size / licence:** none public. Codebase proprietary to
XiaoHongShu; no licence under which records could be reused, because no
records are distributed.

**Maintenance:** the hosted challenge and leaderboard are live; that
changes nothing about data availability.

**Verdict: REJECT** — the only industrial-scale native iOS benchmark in
existence proves the platform's tasks are real and hard, then withholds
every record: proprietary, hosted-only, and built from feature requests
rather than failures.
