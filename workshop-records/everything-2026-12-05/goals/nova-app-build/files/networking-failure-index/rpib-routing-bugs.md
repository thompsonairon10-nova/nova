# RPIB — Routing Protocol Implementation Bugs (ToDiff lab)

- **Link:** Gallery: https://todiff.github.io/rpib.html (opened firsthand
  2026-11-21); paper: "Navigating the Labyrinth: Demystifying Vulnerabilities in
  Routing Protocol Implementations" (todiff.github.io/static/papers/paper-rpib.pdf),
  labelled NDSS 2027 on the project site. Site and gallery are served from the
  lab's GitHub Pages.
- **Verified counts:** 1,255 real-world routing protocol implementation bugs,
  collected from three open-source implementations: FRRouting, BIRD and Holo.
  Count is stated identically in the paper abstract and the gallery header.
- **Pass evidence:** WEAK as packaged. The study's records point at the real
  upstream bug reports; the dataset itself ships no fail-to-pass test pairs and
  no patches. A bug's "verified fix" exists only by following the record upstream
  into FRRouting/BIRD/Holo history.
- **WHY:** Strongest in this index. The study builds a systematic taxonomy over
  all 1,255 bugs — bug types, protocol-specific code-level root causes,
  triggering conditions (network environments and actions), and security impacts
  (RQ1–RQ4). The gallery presents per-bug reports under that taxonomy.
- **HOW:** Upstream only. Fixes are the projects' own commits/PRs, reachable from
  the bug reports, not bundled.
- **Record shape:** Per-bug gallery entries (loaded dynamically on the gallery
  page) characterized by implementation, protocol, bug type, root cause, trigger
  and security impact; aggregate tables in the paper.
- **Size/format:** Web gallery + paper; no downloadable per-bug fix archive was
  found on the site as checked.
- **Licence/maintenance:** Research artifact from Nanjing University's ToDiff lab;
  no licence stated on the site as checked. Current (NDSS 2027 cycle).
- **Verdict: TAKE THE KNOW** — 1,255 characterized routing bugs make it the best
  WHY shelf for routing protocols; it fails the packaged pass-evidence and HOW
  clauses, so every mined entry needs its upstream fix chased individually.
