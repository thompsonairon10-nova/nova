# DataLoss Benchmark (learnERC)

**Link:** https://gitlab.com/learnERC/DataLossRepository · Paper: Riganelli, Mobilio, Micucci & Mariani, "A Benchmark of Data Loss Bugs for Android Apps", MSR 2019 (hosted on GitLab, not GitHub — noted honestly)

## What it holds

**110 reproducible data loss faults in 54 releases of 48 Android apps**, mined from
F-Droid apps (428 candidate apps screened; 168 candidate bugs in 82 apps manually
confirmed as real data-loss faults before the reproducibility cut). A data loss fault
is the most Android-specific failure family there is: the app is stopped (rotation,
switching apps, process death) and, on restart, program variables have silently lost
their values because state was never saved/restored.

## Pass evidence

Yes — the benchmark's design centre: for each fault the authors implemented an
automatic GUI test case that **fails on the faulty app and passes on the fixed app**,
so any third party can reproduce the problem automatically. Caveat in the paper's own
words: fixed apps are included "when available" — not every one of the 110 faults
carries its fixed version.

## Why / how detail

Why: the fault family itself is the cause class (state not saved/restored across a
stop/start event), and the repository's `Data_Loss_Apps.html` reports information
about every reproduced fault; emulator and Android API versions used for reproduction
are recorded per fault. How: the fixed app version, where available — a version pair
rather than a packaged patch file.

## Record shape / indexability

Per-fault records with precompiled APKs of the faulty (and fixed, when available)
apps, the reproducing test cases, and the HTML fault index — an index can point at
fault IDs directly.

## Size / format / licence / maintenance

110 faults. APKs + test cases + HTML index, on GitLab. 2019 — static.

## Verdict

**TAKE THE KNOW** — real Android faults with genuine fail-on-faulty/pass-on-fixed
tests in a failure family no other source covers; it is a mining source because the
fix ships as a fixed app version (when available) rather than a per-bug patch, and the
cause text must be written from the fault records during extraction.
