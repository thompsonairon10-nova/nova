# SecBench.js

**Link:** https://github.com/cristianstaicu/SecBench.js · Paper: "SecBench.js:
An Executable Security Benchmark for JavaScript" (Staicu et al.)

## What it holds

**600 publicly reported vulnerabilities in npm packages**, each packaged as an
**executable** benchmark case. Class counts from the repo's root README:
prototype pollution 192, path traversal 169, command injection 101, ReDoS 98,
arbitrary code injection 40 (sums to 600). Each case ships both sides of the
failure: the vulnerable package version and the fixed version, with a jest test
that runs the exploit against whichever version is installed.

**Discrepancy, stated rather than smoothed over:** the root README's table says
98 ReDoS cases; the `redos/README.md` inside the repo says 93 ReDoS
vulnerabilities come with a proof-of-concept. The likeliest reading is 98
catalogued, 93 with a working PoC — but the repo does not say that in so many
words, so both numbers stand here.

## Pass evidence

Executable-oracle evidence, the security form of fail-to-pass: the jest exploit
**succeeds against the vulnerable version and fails against the fixed version**
(the oracle checks the exploit's effect, e.g. the polluted prototype or the
traversed file). A fix is verified when the exploit stops working — equivalently
verified in the bar's terms.

## Why / how detail

Why: each case is a publicly reported vulnerability (advisory/CVE-backed),
labelled by its weakness class — the cause family is the record's label, and the
exploit code itself shows the mechanism concretely. How: the fixed package
version is included, so the fix is the real diff between the two versions; the
repo notes a vetted fix is included **"if available"** — not all 600 cases carry
one, which is the honest limit on the HOW clause here.

## Record shape / indexability

One folder per vulnerability, organised by class (`prototype-pollution/`,
`path-traversal/`, `command-injection/`, `redos/`, `code-injection/`), each with
its exploit test and oracle. Uniform and directly indexable by class + package.

## Size / format

GitHub repo of small jest cases plus package references; cases install the
vulnerable/fixed package versions from npm at run time.

## Licence / maintenance

Research benchmark from the SecBench.js authors (repo on GitHub, publicly
reported-vulnerability sources). Static corpus; npm availability of old package
versions is its main decay risk.

## Verdict

**TAKE THE KNOW** — the only web-security source with executable pass evidence:
600 real npm vulnerabilities whose exploits demonstrably fire on the vulnerable
version and die on the fixed one; a mining source because the why must be written
from the advisory + exploit, and a minority of cases ship no vetted fix.
