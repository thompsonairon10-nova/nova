# SWE-Bench 5G

- **Link:** https://huggingface.co/datasets/tenderzada/SWEBench5G (dataset, opened
  firsthand 2026-11-21); paper: "SWE-Bench 5G" (arXiv 2604.26278, as returned by
  search). Mined from GitHub issue/PR data of the projects below. **Hosting caveat:
  the dataset lives on Hugging Face, not GitHub.**
- **Verified counts:** 210 validated instances, selected from 555 candidates across
  33 repositories and 7 network functions. By project: free5GC 128 (Go), Open5GS
  58 (C), Magma 24 (Go/Python). Per the paper: 68/210 instances use direct-call
  runtime tests; 142/210 use diff-based intent checks.
- **Pass evidence:** PARTIAL — the strongest in this index. Every instance carries
  FAIL_TO_PASS and PASS_TO_PASS test lists plus an `f2p_patch` and `f2p_script`.
  Firsthand check of the dataset viewer: e.g. `free5gc_pcf_issue879` ships a real
  Go test file that is copied in and run (`go test -v -run …`) — a genuine
  fail-before/pass-after leg. But several other visible instances (e.g.
  `amf_pr161`, `nssf_pr39`, `udm_pr45`) verify the fix by checking that the source
  contains the necessary guard pattern ("diff-based intent testing"), which proves
  a fix-shaped change, not runtime behaviour. Both kinds are labelled in the data.
- **WHY:** Strong. Each `problem_statement` is a full bug narrative (triggering
  input, crashing function, root cause — e.g. nil `AfRoutReq` dereference in the
  PCF, empty-payload bypass in AMF NAS decoding), plus a `spec_reference` to the
  governing 3GPP spec section and an `affected_function` field.
- **HOW:** Strong. Each instance carries the gold `patch` (the real upstream fix
  diff), `commit_id` / `parent_commit`, `lines_changed` / `files_changed`.
- **Record shape:** One row per bug: instance_id, repo, language, problem_statement,
  patch, f2p_patch, f2p_script, FAIL_TO_PASS, PASS_TO_PASS, spec_reference,
  affected_function, difficulty, test_suite_num, split. Verified against the live
  dataset schema.
- **Size/format:** Hugging Face dataset (auto-converted to Parquet); README on the
  dataset card is empty; 46 downloads in the month before the check.
- **Licence/maintenance:** No licence stated on the dataset card as checked; the
  underlying projects (free5GC, Open5GS, Magma) are Apache-2.0. Recent work
  (2026 paper) — young, actively published, not yet a settled community shelf.
- **Verdict: TAKE THE KNOW** — mine first: the only true fail-to-pass networking
  benchmark found, but HF-hosted rather than GitHub, and 142 of its 210 pass
  checks are pattern-based, not runtime.
