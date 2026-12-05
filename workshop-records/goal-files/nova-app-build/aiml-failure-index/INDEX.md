# AI/ML Failure Index

## How an agent uses this

Scan this file only. Each line is one source: what it holds, its verified
headline count, its verdict, and the file to open. Open exactly one entry
file, read the one source, stop. Never load the whole folder.

The bar every source was held to: real failures with (1) pass evidence — a
test or check that fails before the fix and passes after, or an equivalently
verified fix; (2) WHY — the cause, in words or labelled records; (3) HOW —
the actual fix (patch, commit, fixed version); (4) per-record entries an
index can point at. Verdicts: USE IT (drops in nearly as-is) / TAKE THE
KNOW (a mining source — extraction and rewriting first) / REJECT (fails
the bar).

Hosting note, stated plainly: this field does not live neatly on GitHub.
Two of the ten (AIFaultBench, JunoBench) keep their records on Zenodo /
Hugging Face with GitHub as the construction-code home; one (defect4ML)
is site-hosted. Each entry names its real home rather than pretending
otherwise.

## The 10

- AIFaultBench — 770 real AI-system faults (652 verified reproducible) from 105 repos, per-bug packages with index files — **TAKE THE KNOW** → [aifaultbench.md](aifaultbench.md)
- JunoBench — 111 reproducible ML notebook crashes, each paired with a verified fix — **TAKE THE KNOW** → [junobench.md](junobench.md)
- gDefects4DL — 64 general DL program bugs with buggy/fixed versions and the isolated fix — **TAKE THE KNOW** → [gdefects4dl.md](gdefects4dl.md)
- BugsInDLLs — 112 reproducible bugs inside TensorFlow, PyTorch and JAX, per-bug reproduction tests — **TAKE THE KNOW** → [bugsindlls.md](bugsindlls.md)
- defect4ML — 100 reproducible TensorFlow/Keras bugs (62 GitHub, 38 Stack Overflow) as faulty/fixed pairs — **TAKE THE KNOW** → [defect4ml.md](defect4ml.md)
- DeepFD — 58 real DL faults (52 in the realism audit) with patches tabulated per case — **TAKE THE KNOW** → [deepfd.md](deepfd.md)
- DeepLocalize — 40 buggy DL models with patches, from GitHub and Stack Overflow — **TAKE THE KNOW** → [deeplocalize.md](deeplocalize.md)
- SFData — 146 crashing tensor-shape programs in four fault types, twelve repair patterns — **TAKE THE KNOW** → [sfdata.md](sfdata.md)
- Denchmark — 4,577 DL bug reports from 193 projects, reports only — **REJECT** → [denchmark.md](denchmark.md)
- CleanML — 13 real-world datasets with real data errors, five error types — **REJECT** → [cleanml.md](cleanml.md)

## Mine first (ranked shortlist)

1. **AIFaultBench** — the only large, modern, per-record shelf: 770 faults
   across ML, DL, LLM, agentic and tooling systems, 652 of them verified
   reproducible, each with its issue, reproduction script and index row.
2. **JunoBench** — the cleanest per-record shape: crash + verified fix +
   root-cause labels, one isolated notebook per record.
3. **gDefects4DL** — smallest, but its records already carry the why
   (grouped root causes) and the how (isolated fix) side by side.
4. **BugsInDLLs** — the framework-internal slice nobody else covers:
   bugs in TensorFlow/PyTorch/JAX themselves, actively maintained.
5. **defect4ML** — 100 faulty/fixed pairs built to a stated benchmark
   standard (relevance, reproducibility, fairness, verifiability).
6. **DeepFD** — fault-type labels per case; mine after re-verifying each
   record (see the audit warning in the gaps).
7. **DeepLocalize** — 40 patch-carrying models; a supplement, not a shelf.
8. **SFData** — one fault family (tensor shapes) done deeply; mine last.

## Honest gaps

- **No USE IT in this field.** Every source needs extraction and
  rewriting before an entry belongs in her database. The nearest misses
  are JunoBench (fixes ship as whole fixed notebooks) and gDefects4DL
  (records match the shape; delivery does not).
- **The classic sets shrink under re-checking.** An independent realism
  audit of the five classic DL fault benchmarks (490 faults) found 176
  invalid — missing source links, missing code or fixes, misread
  reports — and of the survivors only a fraction reproduced stably.
  Any mining pass over DeepFD, DeepLocalize, defect4ML, SFData or
  TFBugs2018 must re-verify record by record; the headline counts in
  this index are the sources' own, not a promise.
- **TFBugs2018 (Zhang et al., 2018)** — 151 reproduced TensorFlow
  program bugs (75 GitHub, 76 Stack Overflow) across seven root causes;
  historically the first set of its kind. Examined and left out of the
  ten: no public per-record set could be verified from the sources
  read — the taxonomy survives, the records effectively do not.
- **TensorGuard checker bugs** — 527 manually confirmed checker bugs
  in TensorFlow/PyTorch (missing or wrong validation checks), analysed
  by root cause, symptom and fixing pattern. Left out: the dataset is
  described in its paper; no public record set could be verified.
- **LLM / agent failure corpora carry no verified fixes.** Agent and
  LLM benchmarks score behaviour; they do not ship a failing check, a
  cause and a fix per record. The one exception found is inside
  AIFaultBench, whose 151 LLM and 130 agentic faults carry reproduction
  packages — that is why it ranks first.
- **ML flakiness / nondeterminism sets** — no per-bug corpus with
  fixes was found; nondeterministic-training failures live in issue
  trackers and papers, not in indexable record sets.
- **Framework-internal studies are not benchmarks.** Large labelled
  collections exist inside empirical papers (e.g. 970 labelled bugs
  across five DL libraries in Islam et al.), but they ship as study
  data, not as per-record packages with fixes — knowledge to read,
  not a shelf to mine.
- **The shelf skews old.** Apart from AIFaultBench (2026) and
  BugsInDLLs (2024– ), the sets are 2018–2023 and TensorFlow/Keras-era;
  modern PyTorch-first and LLM-era coverage rests almost entirely on
  AIFaultBench.
