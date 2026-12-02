# SFData

- **Link:** no public repository for the dataset could be verified from the sources read (the set accompanies the Tensfa / Tensfa2 work of Wu et al., ISSRE 2021 and Information and Software Technology 2023)
- **What it holds:** 146 buggy programs with crashing tensor shape faults — programs that die because tensor shapes violate an operation's constraints — all collected from Stack Overflow. The faults are categorised into four types, and the extended study derives twelve repair patterns from them. A companion set (IslamData) of tensor shape faults from the Islam et al. study is used alongside it in the repair evaluation.
- **Pass evidence:** the crashes are the failing side — each program crashes on its shape fault. The passing side is demonstrated by repair: the authors' Tensfa2 repaired 82 of the 146 programs, which verifies a fix exists for those, but per-program fixed versions are not a shipped part of the set as described.
- **Why:** the four-type categorisation is the cause layer, at family level rather than per-record prose.
- **How:** the twelve repair patterns are the how — documented fix patterns for the family, not a patch per record.
- **Record shape:** a set of buggy programs evaluated as a whole; no index file, per-record metadata, or version information is provided (the realism audit notes explicitly that for SFData no versions are provided).
- **Size / format:** 146 programs, one fault family (tensor shapes), Stack Overflow provenance only.
- **Licence / maintenance:** not applicable — no verified public record set to licence. 2021–2023 vintage.
- **Verdict:** **TAKE THE KNOW** — 146 crashing tensor-shape programs in four fault types with twelve documented repair patterns — a mining source because it covers one fault family only, ships no versions, and no public record set could be verified.
