# tqdm — BugsInPy entries

Project: tqdm · Upstream: https://github.com/tqdm/tqdm · Bugs in this file: 9
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## tqdm-1
- Bug: tqdm #1
- Buggy → fixed revision: `8cc777fe8401a05d07f2c97e65d15e4460feab88` → `c0dcf39b046d1b4ff6de14ac99ad9a1b10487512`
- Python version (bug.info): 3.6.9
- Test file (bug.info): tqdm/tests/tests_contrib.py
- Triggering test(s) (run_test.sh):
  - `tqdm/tests/tests_contrib.py::test_enumerate`
- Fix touches (file headers of bug_patch.txt): tqdm/contrib/__init__.py
- What broke / the fix, in words: not in the dataset metadata

## tqdm-2
- Bug: tqdm #2
- Buggy → fixed revision: `bef86db56654d271838b145ad77f7040a73a7b4d` → `127af5caf19e7d29c346f5ca8a9c7ef3004b664b`
- Python version (bug.info): 3.6.9
- Test file (bug.info): tqdm/tests/tests_tqdm.py
- Triggering test(s) (run_test.sh):
  - `tqdm/tests/tests_tqdm.py::test_format_meter`
- Fix touches (file headers of bug_patch.txt): tqdm/std.py, tqdm/utils.py
- What broke / the fix, in words: not in the dataset metadata

## tqdm-3
- Bug: tqdm #3
- Buggy → fixed revision: `c2599e3cd6087429f48bae34347ec5d2473c8392` → `73962a47026dd980ac0758820efc9c41cbf938e0`
- Python version (bug.info): 3.6.9
- Test file (bug.info): tqdm/tests/tests_tqdm.py
- Triggering test(s) (run_test.sh):
  - `tqdm/tests/tests_tqdm.py::test_bool`
- Fix touches (file headers of bug_patch.txt): tqdm/_tqdm.py
- What broke / the fix, in words: not in the dataset metadata

## tqdm-4
- Bug: tqdm #4
- Buggy → fixed revision: `03b347646492131d889871939b40457d29147216` → `964dee631d0ed30e2f799b42fc58ba5e73795a08`
- Python version (bug.info): 3.6.9
- Test file (bug.info): tqdm/tests/tests_tqdm.py
- Triggering test(s) (run_test.sh):
  - `tqdm/tests/tests_tqdm.py::test_nototal`
- Fix touches (file headers of bug_patch.txt): tqdm/_tqdm.py
- What broke / the fix, in words: not in the dataset metadata

## tqdm-5
- Bug: tqdm #5
- Buggy → fixed revision: `19b08ab34fdbfa0275bc5cb2430436c724c7e759` → `4f340697af69b71850aad496387c9c5aa1904136`
- Python version (bug.info): 3.6.9
- Test file (bug.info): tqdm/tests/tests_tqdm.py
- Triggering test(s) (run_test.sh):
  - `tqdm/tests/tests_tqdm.py::test_bool`
- Fix touches (file headers of bug_patch.txt): tqdm/_tqdm.py
- What broke / the fix, in words: not in the dataset metadata

## tqdm-6
- Bug: tqdm #6
- Buggy → fixed revision: `a4b9c86db548b2d0dbb5af7a6bbdc26ab47e1eec` → `6dad2e89019317e875c46d5a3a82a811ad6de2f9`
- Python version (bug.info): 3.6.9
- Test file (bug.info): tqdm/tests/tests_synchronisation.py
- Triggering test(s) (run_test.sh):
  - `tqdm/tests/tests_synchronisation.py::test_imap`
- Fix touches (file headers of bug_patch.txt): tqdm/_tqdm.py
- What broke / the fix, in words: not in the dataset metadata

## tqdm-7
- Bug: tqdm #7
- Buggy → fixed revision: `caefe02fd6f3165e5634460ab20caf4c60400120` → `4efd35246c924236f34d8130b1055a3c3ba78605`
- Python version (bug.info): 3.6.9
- Test file (bug.info): tqdm/tests/tests_main.py
- Triggering test(s) (run_test.sh):
  - `tqdm/tests/tests_main.py::test_main`
- Fix touches (file headers of bug_patch.txt): tqdm/_main.py
- What broke / the fix, in words: not in the dataset metadata

## tqdm-8
- Bug: tqdm #8
- Buggy → fixed revision: `08b8ad1ff3bd003ef8309faaa0cc108ffa40317d` → `cae9d139c6df5614be3bf6e25ccbd600ee3286dc`
- Python version (bug.info): 3.6.9
- Test file (bug.info): tqdm/tests/tests_tqdm.py
- Triggering test(s) (run_test.sh):
  - `tqdm/tests/tests_tqdm.py::test_format_meter`
- Fix touches (file headers of bug_patch.txt): tqdm/_tqdm.py
- What broke / the fix, in words: not in the dataset metadata

## tqdm-9
- Bug: tqdm #9
- Buggy → fixed revision: `9da1d5d116aec7a23d8f6dc22d5e23ecb1c40a7c` → `d877c1dfb4739852105f7b967a8fceb869ac5042`
- Python version (bug.info): 3.6.9
- Test file (bug.info): tqdm/tests/tests_tqdm.py
- Triggering test(s) (run_test.sh):
  - `tqdm/tests/tests_tqdm.py::test_si_format`
  - `tqdm/tests/tests_tqdm.py::test_update`
- Fix touches (file headers of bug_patch.txt): tqdm/_tqdm.py
- What broke / the fix, in words: not in the dataset metadata
