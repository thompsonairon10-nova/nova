# DeepLocalize

- **Link:** https://github.com/Wardat-ISU/DeepLocalize
- **What it holds:** a benchmark of buggy DL models and their patches, collected from Stack Overflow and GitHub, shipped in the `Benchmark` directory of the DeepLocalize fault-localisation tool's repo. The paper's number is 40 buggy models (the realism audit's table counts 41, split 11 GitHub / 30 Stack Overflow — both numbers are stated here unsmoothed). The faults are real errors in Keras/TensorFlow applications: wrong hyperparameters, layer and loss mistakes that make a model train badly rather than crash.
- **Pass evidence:** each buggy model pairs with its patch; the passing side is the patched model training correctly. The paper's own evaluation is about detection (34/40 faults detected) and localisation (21/40), not about a shipped test per bug — pass evidence is the patch pair itself.
- **Why:** the benchmark serves as ground truth for root causes — the faulty layer or hyperparameter is the labelled cause per case, which is what the tool (and an index) points at.
- **How:** the patch per model ships with the benchmark — the fix is in the record, as a model-level change.
- **Record shape:** subject folders inside a tool repository; pointable by case, but the records are a folder in a tool's tree, not a dataset with its own index file.
- **Size / format:** 40 (41) cases; the working stack is pinned to TensorFlow 1.14 / Keras 2.2 / Python 3.6.5 — reproduction today means resurrecting that stack.
- **Licence / maintenance:** no licence shown on the repo page read. Created 2021-02-08, 80 commits, frozen at ICSE 2021 vintage.
- **Verdict:** **TAKE THE KNOW** — 40 buggy models with patches from GitHub and Stack Overflow — a mining source because it is tiny, Keras/TensorFlow-1.14-era, and the benchmark sits inside a tool repo rather than as records.
