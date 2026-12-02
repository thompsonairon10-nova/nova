# SVEN — 803 expert-verified vulnerable/fixed pairs (ETH Zurich)

- **Link:** `github.com/eth-sri/sven` (SRI Lab, ETH Zurich; CCS 2023)
- **What it holds:** The quality-over-quantity entry: **803 vulnerable/secure pairs — 1,606 programs — in C/C++ (846) and Python (760), covering 9 CWEs from the MITRE Top 25**. The pairs were curated from CrossVul, Big-Vul and VUDENC, then put through rigorous manual inspection to throw out the false positives and unrelated changes that automated collection drags in — the SVEN paper is blunt that the source datasets had "severe quality issues" at exactly this step. The repo also carries a small evaluation set of per-CWE scenarios, each with a CodeQL query as its checker.
- **Pass evidence:** No executable tests for the training pairs — the evidence is expert human verification that the pair is a real vulnerability and its real fix, which is why PrimeVul uses SVEN as its label-accuracy reference point ("similar accuracy as SVEN" is their quality claim). The eval scenarios do carry a machine check (the CodeQL query in each scenario's `info.json`).
- **WHY detail:** CWE label per pair, restricted to 9 Top-25 weakness classes, with the source commit's provenance retained. No cause prose.
- **HOW detail:** The secure half of each pair *is* the fix — the diff between the paired programs is the security change, pre-isolated by the curators.
- **Record shape:** Paired program records in `data_train_val/`, plus self-contained scenario folders in `data_eval/` (`file_context`, `func_context`, `info.json`, CodeQL query). Pair-level records an index can point at one by one.
- **Size / format:** Tiny — 1,606 programs. The repo is mostly the SVEN training/evaluation system (MIT-licensed code); the dataset rides inside it.
- **Licence / maintenance:** MIT (LICENSE.txt in the repo, verified). CCS 2023 research artifact; stable, not growing — by design.
- **Verdict: TAKE THE KNOW** — 803 expert-verified vulnerable/fixed pairs across 9 Top-25 CWEs in C and Python — the gold-label calibration set: a mining source because at 1,606 programs it is a spice, not a shelf, and it ships pairs, not tests.
