# ManyBugs

**Link:** http://repairbenchmarks.cs.umass.edu/ (Autorepair Benchmark Suite, CMU / UMass Amherst) · Paper: "The ManyBugs and IntroClass Benchmarks for Automated Repair of C Programs", Le Goues et al., IEEE Transactions on Software Engineering 2015

## What it holds

**185 real defects in nine large open-source C programs**, harvested systematically
from the projects' version-control history. Per the paper's own table, the subjects
and defect counts are: PHP 104, libtiff 24, Python (CPython) 15, Valgrind 15,
lighttpd 9, Wireshark 8, gzip 5, FBC (FreeBASIC compiler) 3, GMP 2. Between them the
programs total **5.9 million lines of code and over 10,000 test cases**. This one
set touches several CS areas at once: language implementations (PHP, CPython, FBC),
a web server (lighttpd), a network protocol analyzer (Wireshark), a debugging tool
(Valgrind), and systems libraries (libtiff, GMP, gzip).

Stated plainly: the set is deep, not even — PHP alone carries 104 of the 185
defects, so mining it yields a PHP-interpreter-heavy slice unless the miner
deliberately balances across subjects.

## Pass evidence

Each defect was captured from version control with **at least one corresponding
patch and test case written by an original developer**: the developer's test fails
on the defective version and passes once the developer's fix is applied. The
authors empirically validated reproducibility and shipped virtual-machine images in
which the defects are known to execute as described.

## Why / how detail

Why: each program/defect pair was **manually categorized and classified by defect
feature** by the authors — category labels, not prose root causes; the failing test
and the patch carry the rest of the story. How: **the original developer's patch**
for every defect — real fixes written by the projects' own maintainers.

## Record shape / indexability

Per-defect scenarios: a subject program, a defective version, a fixed version, and
the relevant portion of its test suite. Records are indexable by program + defect,
but extracting a lightweight entry means slicing one defect out of a full program
version — there is no per-bug folder of the Bugs.jar kind.

## Size / format

Very large and old: full program versions of multi-million-line systems, 2015-era
build environments, VM images for reproducibility. Nobody drops this into a phone
database; it is mined on a workstation, entry by entry.

## Licence / maintenance

Academic benchmark distribution from the Autorepair Benchmark Suite site; static
since the 2010s. Not a living GitHub repository — the canonical home is the UMass
benchmark server.

## Verdict

**TAKE THE KNOW** — 185 real defects in nine big C systems, each with a developer
patch and a developer test: gold-standard content trapped in 2015-era VM
infrastructure, so entries must be sliced out one defect at a time, not dropped in.
