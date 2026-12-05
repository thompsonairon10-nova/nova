# CVEfixes — CVEs and their fixes, collected at commit/file/method level

- **Link:** https://github.com/secureit-project/cvefixes/blob/HEAD/README.md (collection code; dataset via Zenodo, DOI 10.5281/zenodo.4476563)
- **What it holds:** The broadest CVE→fix map in this index. Latest release **v1.0.8** (CVEs published up to 23 July 2024): **12,107 vulnerability-fixing commits in 4,249 open-source projects, covering 11,873 CVEs in 272 CWE types**, with source code before and after the change for **51,342 files and 138,974 functions**. All languages — anything in the NVD with a findable fix commit. (The 2021 first release was 5,365 CVEs / 5,495 commits; the growth is the point.)
- **Pass evidence:** None shipped — there are no tests. The "verification" is provenance: every record is anchored to an NVD CVE entry and the commit identified as its fix, so the fix commit itself is the evidence. Weaker than Vul4J/PatchEval/ARVO, stronger than label-only sets.
- **WHY detail:** CWE id per CVE plus the NVD's CVE record (description prose is retrievable from the included CVE JSON). Weakness class coverage is the widest here: 272 CWE types.
- **HOW detail:** The fix commit, with before/after source at commit, file and method level — the diff is computable from what ships.
- **Record shape:** A relational database (SQL dump) interlinking CVE ↔ repository ↔ commit ↔ file ↔ method, plus CVE JSON and CWE XML from collection time. Per-CVE slicing is a query, not a file read — an index must be built by extraction.
- **Size / format:** The v1.0.0 zip was 1.1 GB; later releases are larger. SQL + JSON/XML. Dataset lives on Zenodo because of GitHub size limits; the GitHub repo holds the collection pipeline.
- **Licence / maintenance:** Dataset released under CC-BY-4.0 (per the Zenodo deposit). Maintained through v1.0.8 (2024); the pipeline is published so the collection can be re-run for newer CVEs.
- **Verdict: TAKE THE KNOW** — the broadest CVE→fix-commit map there is (11,873 CVEs, 12,107 fix commits, 272 CWEs, all languages) with before/after code at method level: a mining source because it ships no tests and arrives as a relational dump that must be sliced per CVE.
