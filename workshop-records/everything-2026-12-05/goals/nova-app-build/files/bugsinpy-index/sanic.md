# sanic — BugsInPy entries

Project: sanic · Upstream: https://github.com/huge-success/sanic · Bugs in this file: 5
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## sanic-1
- Bug: sanic #1
- Buggy → fixed revision: `e7001b00747b659f7042b0534802b936ee8a53e0` → `44973125c15304b4262c51c78b5a86bd1daafa86`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_blueprints.py
- Triggering test(s) (run_test.sh):
  - `tests/test_blueprints.py::test_bp_middleware_order`
- Fix touches (file headers of bug_patch.txt): sanic/app.py
- What broke / the fix, in words: not in the dataset metadata

## sanic-2
- Bug: sanic #2
- Buggy → fixed revision: `ba9b432993019b0af0c4827a5ed42aaa091bd17d` → `801595e24acdf8050b8d3ffa512d424147848d32`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_app.py
- Triggering test(s) (run_test.sh):
  - `tests/test_app.py::test_asyncio_server_start_serving`
- Fix touches (file headers of bug_patch.txt): sanic/server.py
- What broke / the fix, in words: not in the dataset metadata

## sanic-3
- Bug: sanic #3
- Buggy → fixed revision: `91f6abaa81248189fbcbdf685e8bdcbb7846609f` → `861e87347a2d373d6ffa387965a6887c83af632c`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_url_for.py
- Triggering test(s) (run_test.sh):
  - `tests/test_url_for.py::test_routes_with_host`
- Fix touches (file headers of bug_patch.txt): sanic/app.py
- What broke / the fix, in words: not in the dataset metadata

## sanic-4
- Bug: sanic #4
- Buggy → fixed revision: `e506c89304948bba593e8603ecace1c495b06fd5` → `e81a8ce07329e95d3d0899b1d774f21759c28e0e`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_requests.py
- Triggering test(s) (run_test.sh):
  - `tests/test_requests.py::test_url_for_without_server_name`
- Fix touches (file headers of bug_patch.txt): sanic/request.py
- What broke / the fix, in words: not in the dataset metadata

## sanic-5
- Bug: sanic #5
- Buggy → fixed revision: `e3a27c2cc485d57aa1ff87d9f69098e4ab12727e` → `b63c06c75a54752d7f3115d3c635580db44b8399`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_logging.py
- Triggering test(s) (run_test.sh):
  - `tests/test_logging.py::test_logging_modified_root_logger_config`
- Fix touches (file headers of bug_patch.txt): sanic/log.py
- What broke / the fix, in words: not in the dataset metadata
