# QuixBugs

**Link:** https://github.com/jkoppel/QuixBugs · Site/paper: "QuixBugs: A Multi-Lingual Program Repair Benchmark Set Based on the Quixey Challenge", SPLASH Companion 2017 (Lin, Koppel, Chen, Solar-Lezama)

## What it holds

**40 classic algorithm programs, each implemented in both Python and Java** (80
implementations), every one carrying a defect on a single line. The programs are the
canon of an algorithms course: quicksort, mergesort, gcd, sieve, knapsack,
levenshtein, longest common subsequence, breadth/depth-first search, detect_cycle,
minimum spanning tree, shortest paths, topological ordering, hanoi, and 26 more.
Nine are graph-based. Corrected versions are supplied in the repo
(`correct_python_programs/`, `correct_java_programs/`).

Provenance, stated plainly: the defects originate in the Quixey Challenge
(2011–2013), where programmers were handed a classic algorithm with a one-line bug
and one minute to fix it. The benchmark authors curated the 40 problems and manually
translated the buggy programs to Java, preserving the defect. These are curated
challenge defects, not failures harvested from production history — but each one is
a real, reproducible failure of a real algorithm implementation, with a genuine
correct version.

## Pass evidence

Each program ships with passing and failing testcases (JSON testcase files driven by
a uniform test driver; pytest suites for the Python side, JUnit for the Java side).
The buggy version fails its failing cases; the corrected version passes the suite.

## Why / how detail

Why: every defect is classified into one of **14 defect classes** (paper's Table 1:
variable swap ×6, incorrect variable ×5, incorrect comparison operator ×5, missing
function call ×4, missing line ×4, missing/added +1 ×4, incorrect array slice ×2,
variable prepend ×2, incorrect data-structure constant ×2, missing condition ×2,
incorrect assignment operator ×1, incorrect method called ×1, incorrect field
dereference ×1, missing arithmetic expression ×1). How: the corrected program — the
fix is exactly a one-line diff against the buggy version, in both languages.

## Record shape / indexability

The cleanest shape on this shelf: one program = one record, in a fixed layout
(buggy source, correct source, testcases) with a uniform driver. An index entry
needs nothing invented: program name, defect class, the failing testcase, the
corrected line.

## Size / format

Small — 40 short programs per language, plain source files plus JSON testcases,
directly in the GitHub repo. No download portal, no containers, no build archaeology.

## Licence / maintenance

Public research benchmark (2017). The repo is static; the set is complete and does
not grow. (No licence terms were verified from the repo in this hunt.)

## Verdict

**USE IT** — 40 classic algorithms in Python and Java, each with a one-line defect
labelled by defect class, passing and failing tests, and the corrected program in
both languages: the only source whose records already match her entry shape, so it
drops into the index nearly as-is. Its limits are size (40) and provenance (curated
challenge defects), both stated above rather than hidden.
