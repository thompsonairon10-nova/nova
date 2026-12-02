# JunoBench

- **Link:** https://huggingface.co/datasets/PELAB-LiU/JunoBench (records home; construction code on GitHub as PELAB-LiU/JunoBench_construct, as stated on the dataset page)
- **What it holds:** 111 curated, reproducible crashes from public Kaggle notebooks, each isolated into a single-crash notebook and paired with a verified fix. Coverage spans TensorFlow/Keras, PyTorch, Scikit-learn, Pandas, NumPy, Matplotlib, Seaborn and others, plus notebook-specific out-of-order execution failures. Drawn from a prior study pool of 64,031 crashing notebooks, of which 746 crashes were manually labelled; the benchmark's records carry labels along four dimensions — library cause, crash type, root cause, and ML pipeline stage — plus natural-language diagnostic annotations and a benchmark description spreadsheet with ground-truth crash labels.
- **Pass evidence:** each crash reliably reproduces in the benchmark's unified Docker execution environment, and each fix is verified — the fixed notebook is the passing side of the pair.
- **Why:** root cause is a labelled field per record (e.g. invalid argument 21, tensor shape mismatch 16, unsupported broadcast 5), with diagnostic annotations in words.
- **How:** the fixed notebook ships beside the crashing one; the fix is the diff between the two notebooks, so the changed cells must be sliced out during mining rather than read off as an isolated patch.
- **Record shape:** one independent notebook pair per crash, categorised by the ML library in use at the failure; attributes in a spreadsheet. Clean per-record pointing.
- **Size / format:** 111 notebook pairs plus two spreadsheets; a shared Docker image is published for the unified environment.
- **Licence / maintenance:** the dataset page states the project is for academic research purposes only. Published 2025; no licence file terms beyond that statement were found in the sources read.
- **Verdict:** **TAKE THE KNOW** — 111 ML notebook crashes, each with a verified fix and root-cause labels in a unified environment — the cleanest per-record shape here, but fixes ship as whole fixed notebooks, so each entry's change must be sliced out of the notebook diff.
