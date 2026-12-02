# PySnooper — BugsInPy entries

Project: PySnooper · Upstream: https://github.com/cool-RR/PySnooper · Bugs in this file: 3
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## PySnooper-1
- Bug: PySnooper #1
- Buggy → fixed revision: `e21a31162f4c54be693d8ca8260e42393b39abd3` → `56f22f8ffe1c6b2be4d2cf3ad1987fdb66113da2`
- Python version (bug.info): 3.8.1
- Test file (bug.info): tests/test_chinese.py
- Triggering test(s) (run_test.sh):
  - `tests/test_chinese.py::test_chinese`
- Fix touches (file headers of bug_patch.txt): pysnooper/pycompat.py, pysnooper/tracer.py, tests/utils.py
- What broke / the fix, in words: not in the dataset metadata

## PySnooper-2
- Bug: PySnooper #2
- Buggy → fixed revision: `e21a31162f4c54be693d8ca8260e42393b39abd3` → `814abc34a098c1b98cb327105ac396f985d2413e`
- Python version (bug.info): 3.8.1
- Test file (bug.info): tests/test_pysnooper.py
- Triggering test(s) (run_test.sh):
  - `tests/test_pysnooper.py::test_custom_repr_single`
- Fix touches (file headers of bug_patch.txt): pysnooper/tracer.py
- What broke / the fix, in words: not in the dataset metadata

## PySnooper-3
- Bug: PySnooper #3
- Buggy → fixed revision: `6e3d797be3fa0a746fb5b1b7c7fea78eb926c208` → `15555ed760000b049aff8fecc79d29339c1224c3`
- Python version (bug.info): 3.8.1
- Test file (bug.info): tests/test_pysnooper.py
- Triggering test(s) (run_test.sh):
  - `tests/test_pysnooper.py::test_file_output`
- Fix touches (file headers of bug_patch.txt): pysnooper/pysnooper.py
- What broke / the fix, in words: not in the dataset metadata
