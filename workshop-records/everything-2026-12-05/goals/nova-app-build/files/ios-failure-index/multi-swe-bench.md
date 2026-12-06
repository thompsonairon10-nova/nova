# Multi-SWE-bench — REJECT

**Link:** https://github.com/multi-swe-bench/multi-swe-bench ·
package https://pypi.org/project/multi-swe-bench/ · paper arXiv:2504.02605

**What it holds (verified):** a multilingual issue-resolution benchmark of
**1,632 high-quality instances** curated from 2,456 candidates by 68 expert
annotators, across **7 languages: Java, TypeScript, JavaScript, Go, Rust,
C and C++** — plus Multi-SWE-RL, 4,723 RL training instances in the same
seven languages, and a "mini" release of 400 instances across 8 languages.
Every instance is a real GitHub issue with a gold fix and fail-to-pass
verification — for its seven languages, it clears this index's bar easily.

**The trap this entry exists to flag:** the framework's language-plugin
documentation lists **Swift** (Swift Package Manager) among its supported
languages, and secondary write-ups repeat "supports 15 languages including
Swift". That is scaffolding, not data. The released benchmark, the mini
set and the RL corpus contain **zero Swift instances** — confirmed against
the project's own abstract, package page and per-language results. The
same holds for its sibling SWE-bench Multilingual (300 tasks, 9 languages:
C, C++, Go, Java, JS/TS, PHP, Ruby, Rust) — also zero Swift, confirmed
from its release notes.

**Pass evidence / why / how for Swift:** none exists; there is nothing to
evaluate. The Swift count is not small — it is 0.

**Record shape / indexability:** per-instance SWE-bench-schema records
exist for the seven shipped languages. A `language = swift` filter over
every released split returns the empty set.

**Size / format:** 1,632 benchmark instances + 4,723 RL instances + 400
mini; JSON/dataset downloads public.

**Licence / maintenance:** open-source and actively maintained (2025
releases) — for other languages.

**Verdict: REJECT** — a first-class mining source for seven languages
that ships exactly zero Swift records; its framework's Swift plugin makes
it the most likely false lead an agent will chase, so the zero is recorded
here in full.
