# cookiecutter — BugsInPy entries

Project: cookiecutter · Upstream: https://github.com/cookiecutter/cookiecutter · Bugs in this file: 4
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## cookiecutter-1
- Bug: cookiecutter #1
- Buggy → fixed revision: `c15633745df6abdb24e02746b82aadb20b8cdf8c` → `7f6804c4953a18386809f11faf4d86898570debc`
- Python version (bug.info): 3.6.9
- Test file (bug.info): tests/test_generate_context.py
- Triggering test(s) (run_test.sh):
  - `tests/test_generate_context.py::test_generate_context_decodes_non_ascii_chars`
- Fix touches (file headers of bug_patch.txt): cookiecutter/generate.py
- What broke / the fix, in words: not in the dataset metadata

## cookiecutter-2
- Bug: cookiecutter #2
- Buggy → fixed revision: `d7e7b28811e474e14d1bed747115e47dcdd15ba3` → `90434ff4ea4477941444f1e83313beb414838535`
- Python version (bug.info): 3.6.9
- Test file (bug.info): tests/test_hooks.py
- Triggering test(s) (run_test.sh):
  - `tests/test_hooks.py::TestFindHooks::test_find_hook`
  - `tests/test_hooks.py::TestExternalHooks::test_run_hook`
- Fix touches (file headers of bug_patch.txt): cookiecutter/hooks.py
- What broke / the fix, in words: not in the dataset metadata

## cookiecutter-3
- Bug: cookiecutter #3
- Buggy → fixed revision: `5c282f020a8db7e5e7c4e7b51b010556ca31fb7f` → `7129d474206761a6156925db78eee4b62a0e3944`
- Python version (bug.info): 3.6.9
- Test file (bug.info): tests/test_read_user_choice.py
- Triggering test(s) (run_test.sh):
  - `tests/test_read_user_choice.py::test_click_invocation`
- Fix touches (file headers of bug_patch.txt): cookiecutter/prompt.py
- What broke / the fix, in words: not in the dataset metadata

## cookiecutter-4
- Bug: cookiecutter #4
- Buggy → fixed revision: `9568ab6ecd2d6836646006c59473c4a4ac0dee04` → `457a1a4e862aab4102b644ff1d2b2e2b5a766b3c`
- Python version (bug.info): 3.6.9
- Test file (bug.info): tests/test_hooks.py
- Triggering test(s) (run_test.sh):
  - `tests/test_hooks.py::TestExternalHooks::test_run_failing_hook`
- Fix touches (file headers of bug_patch.txt): cookiecutter/exceptions.py, cookiecutter/generate.py, cookiecutter/hooks.py
- What broke / the fix, in words: not in the dataset metadata
