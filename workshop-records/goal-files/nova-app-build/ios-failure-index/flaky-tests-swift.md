# Flaky Tests in Swift — REJECT

**Link:** paper arXiv:2609.25516 (Medeiros, Silva & Miranda, SAST 2026) ·
author page https://denini08.github.io — no dataset download is linked
from the paper or the author page; no public repository for the dataset
could be located.

**What it holds (verified from the paper):** the first dataset of flaky
tests in Swift: **91 flaky and 22,349 stable test cases** collected from
**15 open-source Swift projects** — networking/server frameworks
(Alamofire, swift-nio, Vapor), libraries (GRDB.swift, Kingfisher, Nuke),
full iOS/macOS apps with UI test suites (firefox-ios, DuckDuckGo iOS,
Signal iOS, Maccy) and developer tooling (swift-package-manager,
swift-composable-architecture, swift-snapshot-testing, sentry-cocoa).
Labels came from two sources: 66 flaky tests mined from commit/PR
histories where developers documented and fixed instability, and 25
confirmed by re-executing each test 50 times.

**Why it fails the bar:**

1. **No HOW.** Records are test-case source files with a flaky/stable
   label and token features for a classifier. No fix, patch or fixed
   version is attached to any record — even for the 66 history-mined
   tests, the fixing change is not part of the record.
2. **No pass evidence in the bar's sense.** A flaky test is by definition
   non-deterministic: it passes and fails on the *same* code. There is no
   buggy-version/fixed-version pair to point at; the "failure" is
   intermittent behaviour of the test itself, not a defect with a repair.
3. **WHY only as vocabulary.** The study's cause signal is lexical —
   flakiness-associated tokens (async, await, expectation, fulfill,
   timeout, wait) — a statistical pattern across the corpus, not a
   per-record cause.

**Record shape / indexability:** per-test-case rows (source text + label)
in the study's internal dataset; as noted, no public release was located,
so even the labels cannot be fetched.

**Size / format:** 22,440 test cases as described; format and size of any
artifact unpublished.

**Licence / maintenance:** none stated; a 2026 conference paper with no
maintained artifact found.

**Verdict: REJECT** — a carefully built corpus of Swift test instability
that documents failures it cannot pair with fixes; it grades flakiness
predictors and fails this index's HOW clause entirely.
