# httpie — BugsInPy entries

Project: httpie · Upstream: https://github.com/jakubroztocil/httpie/ · Bugs in this file: 5
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## httpie-1
- Bug: httpie #1
- Buggy → fixed revision: `001bda19450ad85c91345eea3cfa3991e1d492ba` → `5300b0b490b8db48fac30b5e32164be93dc574b7`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/test_downloads.py
- Triggering test(s) (run_test.sh):
  - `tests/test_downloads.py::TestDownloadUtils::test_unique_filename`
- Fix touches (file headers of bug_patch.txt): httpie/downloads.py
- What broke / the fix, in words: not in the dataset metadata

## httpie-2
- Bug: httpie #2
- Buggy → fixed revision: `356e0436510fee70b4071fac58be81c0a0a7db59` → `e18b609ef7d867d6efa0efe42c832be5e0d09338`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/test_redirects.py
- Triggering test(s) (run_test.sh):
  - `tests/test_redirects.py::TestRedirects::test_max_redirects`
- Fix touches (file headers of bug_patch.txt): httpie/client.py, httpie/core.py
- What broke / the fix, in words: not in the dataset metadata

## httpie-3
- Bug: httpie #3
- Buggy → fixed revision: `8c33e5e3d31d3cd6476c4d9bc963a4c529f883d2` → `589887939507ff26d36ec74bd2c045819cfa3d56`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/test_sessions.py
- Triggering test(s) (run_test.sh):
  - `tests/test_sessions.py::TestSession::test_download_in_session`
- Fix touches (file headers of bug_patch.txt): httpie/sessions.py
- What broke / the fix, in words: not in the dataset metadata

## httpie-4
- Bug: httpie #4
- Buggy → fixed revision: `8c892edd4fe700a7ca5cc733dcb4817831d253e2` → `040d981f00c3f6830b2d0db3daf3c64c080e96e3`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/test_regressions.py
- Triggering test(s) (run_test.sh):
  - `tests/test_regressions.py::test_Host_header_overwrite`
- Fix touches (file headers of bug_patch.txt): httpie/models.py
- What broke / the fix, in words: not in the dataset metadata

## httpie-5
- Bug: httpie #5
- Buggy → fixed revision: `16df8848e81eefac830f407e4b985f42b52970da` → `90af1f742230831792d74d303d1e7ce56c96d4bd`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/tests.py
- Triggering test(s) (run_test.sh):
  - `tests/tests.py::TestItemParsing::test_escape_longsep`
- Fix touches (file headers of bug_patch.txt): httpie/cli.py
- What broke / the fix, in words: not in the dataset metadata
