# Denchmark

- **Link:** no official public dataset repository could be verified (Kim, Kim & Lee, MSR 2021; the one GitHub repo named "DENchMark" is an unrelated C++ project and is not this dataset)
- **What it holds:** 4,577 bug reports extracted from the issue trackers of 193 deep learning-related GitHub projects, written in ten programming languages (Python the largest slice; a later bug-localisation study used its 2,365 Python reports from 136 projects). Reports are classified by the kind of component they concern (engine, compiler, tool, library, DL-based application, and others). It is the largest DL bug collection of its era — and it is a collection of reports, not of reproduced failures.
- **Pass evidence:** none. The JunoBench comparison table records Denchmark as not reproduced and without environment specification, and the defect4ML authors state directly that Denchmark does not provide enough information to reproduce and trigger bugs. No failing check exists per record.
- **Why:** report text and component classification only; root-cause analysis is not part of the record set.
- **How:** no fixes ship. A report's upstream issue may eventually link a fix, but the dataset itself carries no patch, commit or fixed version per record.
- **Record shape:** report-level rows — an index could point at a report, but the record behind the pointer contains neither a reproduction nor a fix, so pointing is all it would do.
- **Size / format:** 4,577 reports / 193 projects — the biggest headline count in this index and the emptiest records.
- **Licence / maintenance:** not verifiable — no official repo or archive was confirmed from the sources read. 2021 vintage.
- **Verdict:** **REJECT** — 4,577 DL bug reports from 193 projects with no reproduction artifacts and no fixes — it fails the bar's pass-evidence and HOW clauses entirely; it is a report census, not a failure record set.
