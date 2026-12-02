# syzbot networking slice (syzkaller)

- **Link:** Tool repo: https://github.com/google/syzkaller (opened firsthand
  2026-11-21; Apache-2.0). **Hosting caveat: the bug records do not live in the
  GitHub repo** — they live on the syzbot dashboard at
  https://syzkaller.appspot.com (the kernel's public syzbot instance).
- **Verified counts:** No verified networking-only count exists, and none is
  claimed here. The dashboard holds the whole-kernel corpus (thousands of bugs
  across all subsystems); the networking slice — net/, drivers/net, SCTP,
  sockets, netfilter — has to be filtered out of it. Any exact net-only number
  would be invented, so the honest count is "unfiltered corpus, slice not
  pre-counted".
- **Pass evidence:** STRONG per record. syzbot's lifecycle is the evidence: a bug
  is reported with a reproducer, bisected, and closed when the fixing commit
  lands and the reproducer stops triggering — a machine-checked fail→pass
  transition per bug.
- **WHY:** Per-bug crash traces (KASAN/KMSAN reports, stack dumps) localize the
  defect precisely; root-cause narrative is thinner than the study datasets —
  the WHY is in the trace and the fix, not in prose.
- **HOW:** STRONG. Each closed bug links its fixing commit — the actual upstream
  patch is one click from the record.
- **Record shape:** Per-bug dashboard page: title, subsystem, crash report,
  syz-prog and C reproducers, bisection result, fixing commit, affected trees.
  (Reproducers were not opened for this index, per the task rule.)
- **Size/format:** Live web dashboard over a large, continuously growing corpus;
  the GitHub repo is the fuzzer (Go/C), not the data.
- **Licence/maintenance:** syzkaller is Apache-2.0 (Google); the dashboard is
  actively maintained and updated daily — the only living source in this index.
- **Verdict: TAKE THE KNOW** — the richest live per-bug record stream for kernel
  networking, with genuine fail→pass closure per bug; mined by subsystem
  filtering on the dashboard, not by cloning the repo.
