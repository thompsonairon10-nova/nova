# TSBugs

**Link:** https://github.com/seatsfu/tsbugs · Paper: MSR 2026 (mining software
repositories) study of TypeScript bugs across 16 repositories

## What it holds

**633 TypeScript bugs mined from 16 TypeScript repositories**, each classified
into an **11-category fault taxonomy**. The largest categories per the paper:
Tooling/Config 27.8%, API Misuse 14.5%, Type Errors 12.4%, with the remaining
eight categories covering the rest. Records are real bug-fix commits, each
linked to the pull request or issue discussion it came from.

This is the only source in the index that is TypeScript-native: not a JS set
with TS files in it, but a corpus built from TypeScript projects and labelled
with a TypeScript fault taxonomy.

## Pass evidence

**The weak leg, stated plainly:** no fail/pass test evidence ships. A record's
claim to be a bug-fix rests on the commit being a bug-fix commit (identified in
the linked PR/issue), not on an executed test that fails before and passes
after. Nothing in the repo replays the failure. It fails the bar's clause (1)
in its strict form — the verdict below prices that in.

## Why / how detail

Why: the 11-category fault label per bug, plus the linked PR/issue discussion
where the cause was argued out. One honesty note from the paper: the labels are
partly **model-predicted** (a SetFit classifier) over manually labelled training
and verification sets — so a category label is a good-but-not-gospel cause tag.
How: the bug-fix commit itself — the real diff is one link away from every
record.

## Record shape / indexability

One record per bug: repository, fix commit, fault category, links to the PR/issue.
Uniform and indexable; mining an entry means following the commit link for the
diff and the discussion link for the why.

## Size / format

Small GitHub repo (created 2025-10-21, 15 commits at the time of this hunt):
the dataset files plus the labelling pipeline.

## Licence / maintenance

MIT (repo, verified). Brand-new 2025 corpus accompanying an MSR 2026 paper;
static release, not a growing dataset.

## Verdict

**TAKE THE KNOW** — mine it for what only it has: a TypeScript fault taxonomy
(11 categories over 633 real bugs) to seed her TS cause labels, and
discussion-linked cases whose diffs are one click away; it earns no higher
because its pass evidence is a commit's say-so, not an executed fail-to-pass
test.
