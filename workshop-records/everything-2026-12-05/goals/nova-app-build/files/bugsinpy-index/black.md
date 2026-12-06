# black — BugsInPy entries

Project: black · Upstream: https://github.com/psf/black · Bugs in this file: 23
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## black-1
- Bug: black #1
- Buggy → fixed revision: `26c9465a22c732ab1e17b0dec578fa3432e9b558` → `c0a7582e3d4cc8bec3b7f5a6c52b36880dcb57d7`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_works_in_mono_process_only_environment`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-2
- Bug: black #2
- Buggy → fixed revision: `c8ca6b2b9ff3510bee12129824cebfc2fc51e5b2` → `892eddacd215d685e136686b7f629ade70adca83`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_fmtonoff4`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-3
- Bug: black #3
- Buggy → fixed revision: `8126b4f6a9342290de4655e6a8a78cd288ce7daa` → `7a14a37981862ef418f3cdb4a7e2375856f97529`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_invalid_config_return_code`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-4
- Bug: black #4
- Buggy → fixed revision: `65ea568e3301951f26e0e3b98f6d5dc80132e917` → `c7495b9aa098ef7a358fc74556359d21c6a4ba11`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_black.py;tests/data/beginning_backslash.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_beginning_backslash`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-5
- Bug: black #5
- Buggy → fixed revision: `1bbb01b854d168d76ebe4bf78961c2152ae075d9` → `9394de150ebf0adc426523f46dc08e8b2b2b0b63`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_function_trailing_comma`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-6
- Bug: black #6
- Buggy → fixed revision: `8c8adedc2a74a494c24f93e405b6418ac32f54cd` → `f8617f975d56e81cfb4070ce65584f7b29a77e7a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_black.py;tests/data/comment_after_escaped_newline.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_async_as_identifier`
  - `tests.test_black.BlackTestCase.test_python37`
- Fix touches (file headers of bug_patch.txt): black.py, blib2to3/pgen2/driver.py, blib2to3/pgen2/tokenize.py, tests/data/python37.py
- What broke / the fix, in words: not in the dataset metadata

## black-7
- Bug: black #7
- Buggy → fixed revision: `18119d38466652ae818436cb497f601294ed4558` → `de806405d2934b629d67e2a6317ad7e826765a20`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/data/tupleassign.py;tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_tuple_assign`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-8
- Bug: black #8
- Buggy → fixed revision: `e6ddb68c786256e1cb0c76b42d10c212ef34cb2a` → `6b994fdb8ab70ce4c2eafb8f2f0ff2648f3ff1ef`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/data/comments7.py;tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_comments7`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-9
- Bug: black #9
- Buggy → fixed revision: `026c81b83454f176a9f9253cbfb70be2c159d822` → `d6db1c12a8e14833fe22da377cddc2bd1f43dc14`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/data/python2_print_function.py;tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_python2_print_function`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-10
- Bug: black #10
- Buggy → fixed revision: `f6643c4f0cfbae1f2493fdfce46cfbae3d26f46b` → `66aa676278948368dff251dffd58c850cb8b889e`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_comment_indentation`
- Fix touches (file headers of bug_patch.txt): blib2to3/pgen2/driver.py
- What broke / the fix, in words: not in the dataset metadata

## black-11
- Bug: black #11
- Buggy → fixed revision: `283a5d53a8d57e8e186a08c9fbf249e1fbe7bc94` → `024c9cab55da7bd3236fd88759c9735d6149b464`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/data/comments6.py;tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_comments6`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-12
- Bug: black #12
- Buggy → fixed revision: `8b340e210271a8108995fd479c55dbc0a34466bd` → `b53cb9474348e13533ccba3735191a55ef3da6c4`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/data/bracketmatch.py;tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_bracket_match`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-13
- Bug: black #13
- Buggy → fixed revision: `b719d85ccc330170e40b2617307a7e3b2a0bab14` → `883689366ce0f0e0ddd66d81360c61abfd19b01a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/data/python37.py;tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_python37`
- Fix touches (file headers of bug_patch.txt): blib2to3/pgen2/tokenize.py
- What broke / the fix, in words: not in the dataset metadata

## black-14
- Bug: black #14
- Buggy → fixed revision: `3bdd42389128bbbe8b64a8e050563f09bff99979` → `dd8bde6d2fbfe8a7a11093e761a0cb5837efa96a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_get_future_imports`
- Fix touches (file headers of bug_patch.txt): black.py, tests/data/python2_unicode_literals.py
- What broke / the fix, in words: not in the dataset metadata

## black-15
- Bug: black #15
- Buggy → fixed revision: `8a8c58252cc023ae250d6febd24f50a8166450d4` → `df2ae3bbe6c45298aabb6c04e85cb353205626f1`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/data/fmtonoff2.py;tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_fmtonoff2`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-16
- Bug: black #16
- Buggy → fixed revision: `fb34c9e19589d05f92084a28940837151251ebd6` → `42a3fe53319a8c02858c2a96989ed1339f84515a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_symlink_out_of_root_directory`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-17
- Bug: black #17
- Buggy → fixed revision: `bbc09a4f013f2a584f143f3f5e3f76f6082367d4` → `7fc6ce990669464f5172b63fafa3724f5f308be3`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_empty`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-18
- Bug: black #18
- Buggy → fixed revision: `dbe26161fa68632d608a440666a0960a32630902` → `00a302560b92951c22f0f4c8d618cf63de39bd57`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_preserves_line_endings`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-19
- Bug: black #19
- Buggy → fixed revision: `337a4199f90ca48a19cf26511e0cec330b13bd4e` → `29e97d1d4a7717f1bd0ca35cacf2f2ce6d815b0c`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/comments6.py;tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_comment_in_decorator`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-20
- Bug: black #20
- Buggy → fixed revision: `2e52a2b3ecc0fe025439c3db05a4457ab14f167b` → `06e95b1e9bcd43c4574840f8174ba4b2c5d281bd`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_expression_diff`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-21
- Bug: black #21
- Buggy → fixed revision: `c071af761e1550c6e4ebab8e5af747d2d8fdd48e` → `8e7848c63efe36f09e4651bece8c0efc34a1c3e1`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_expression_ff`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-22
- Bug: black #22
- Buggy → fixed revision: `728c56c986bc5aea4d9897d3fce3159f89991b8e` → `c55d08d0b96c8de8bd867ca315e380d9e9d2d7ec`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/comments3.py;tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_comments3`
- Fix touches (file headers of bug_patch.txt): black.py
- What broke / the fix, in words: not in the dataset metadata

## black-23
- Bug: black #23
- Buggy → fixed revision: `8de552eb4f0fbf1ad84812cde71489cc00d3ed1f` → `6316e293ac30a2837ec20eba289fd28a2a18cf89`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/python2.py;tests/test_black.py
- Triggering test(s) (run_test.sh):
  - `tests.test_black.BlackTestCase.test_python2`
- Fix touches (file headers of bug_patch.txt): black.py, blib2to3/pygram.py, tests/function.py
- What broke / the fix, in words: not in the dataset metadata
