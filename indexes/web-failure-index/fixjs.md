# FixJS

**Link:** https://github.com/RGAI-USZ/FixJS · Dataset: Zenodo DOI
10.5281/zenodo.6340207 (RGAI, University of Szeged — the same group behind
BugsJS)

## What it holds

A large-scale mined corpus of JavaScript bug fixes: **2,129,715 bug-fixing
commits** mined from GitHub, distilled into **300k+ function-level samples**,
each sample a before/after pair — the function as it was, and as the fix commit
left it — with commit metadata. The scale is real, and it is the biggest
JS fix corpus in this hunt by two orders of magnitude.

## Pass evidence

**None.** No tests ship at any level: not the projects' suites, not a single
reproducing test per fix, not a validation run. A sample's claim to be a "bug
fix" rests on the mining heuristic (the commit looked like a fix), never on an
executed failure. This is the bar's clause (1) failed outright, at scale.

## Why / how detail

Why: only the commit message — free text of wildly varying quality, frequently
"fix bug" or a merge note; no labels, no categories, no issue links as a
record field. How: the function-level diff itself, which is genuine — but a
diff without a cause or a test is a shape without a story, and her entries
need the story.

## Record shape / indexability

Uniform function-pair records (before-function, after-function, commit info) —
mechanically indexable, which is exactly the trap: it would fill an index with
300k entries that cannot say why anything broke or prove anything failed.

## Size / format

Zenodo dataset release (the GitHub repo is the project page/pipeline); hundreds
of thousands of small text samples.

## Licence / maintenance

Research dataset from the University of Szeged RGAI group, released 2022 via
Zenodo; static.

## Verdict

**REJECT** — scale without evidence: 300k+ function pairs with no tests, no
pass evidence, and the why left to commit messages; it fails clause (1) of the
bar outright, and mining it would dilute her database with unproven fixes.
Kept on record so its headline number never tempts a re-hunt.
