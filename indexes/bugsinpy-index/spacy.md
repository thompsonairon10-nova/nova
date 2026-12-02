# spacy — BugsInPy entries

Project: spacy · Upstream: https://github.com/explosion/spaCy · Bugs in this file: 10
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## spacy-1
- Bug: spacy #1
- Buggy → fixed revision: `9ce059dd067ecc3f097d04023e3cfa0d70d35bb8` → `a987e9e45d4084f30964a4cec9914ae6ed25a73c`
- Python version (bug.info): 3.7.7
- Test file (bug.info): spacy/tests/test_errors.py
- Triggering test(s) (run_test.sh):
  - `spacy/tests/test_errors.py::test_add_codes`
- Fix touches (file headers of bug_patch.txt): spacy/errors.py
- What broke / the fix, in words: not in the dataset metadata

## spacy-2
- Bug: spacy #2
- Buggy → fixed revision: `efec28ce70a0ff69471cc379867deebe7eb881e0` → `cfdaf99b8029d6762730c5d5bd2b6f6c173c1241`
- Python version (bug.info): 3.7.7
- Test file (bug.info): spacy/tests/regression/test_issue5137.py
- Triggering test(s) (run_test.sh):
  - `spacy/tests/regression/test_issue5137.py::test_issue5137`
- Fix touches (file headers of bug_patch.txt): spacy/util.py
- What broke / the fix, in words: not in the dataset metadata

## spacy-3
- Bug: spacy #3
- Buggy → fixed revision: `dac70f29eb3b1f21ae9e2c6346666bf6a46307b6` → `663333c3b2bad90915d1a48a626ca1275b7ef077`
- Python version (bug.info): 3.7.7
- Test file (bug.info): spacy/tests/regression/test_issue5314.py
- Triggering test(s) (run_test.sh):
  - `spacy/tests/regression/test_issue5314.py::test_issue5314`
- Fix touches (file headers of bug_patch.txt): bin/wiki_entity_linking/wikipedia_processor.py
- What broke / the fix, in words: not in the dataset metadata

## spacy-4
- Bug: spacy #4
- Buggy → fixed revision: `abd5c06374eab5db0cf897b73543b1f3eb007e12` → `9fa9d7f2cb52ce6a70c264d4e57c7f190d7686bf`
- Python version (bug.info): 3.8.3
- Test file (bug.info): spacy/tests/regression/test_issue4665.py
- Triggering test(s) (run_test.sh):
  - `spacy/tests/regression/test_issue4665.py::test_issue4665`
- Fix touches (file headers of bug_patch.txt): spacy/cli/converters/conllu2json.py
- What broke / the fix, in words: not in the dataset metadata

## spacy-5
- Bug: spacy #5
- Buggy → fixed revision: `bdfb696677a7591ced018e7597c00929e97c6837` → `3bd15055ce74b04dcaf3b9abe2adeb01fb595776`
- Python version (bug.info): 3.7.7
- Test file (bug.info): spacy/tests/test_language.py
- Triggering test(s) (run_test.sh):
  - `spacy/tests/test_language.py::test_evaluate_no_pipe`
- Fix touches (file headers of bug_patch.txt): spacy/language.py
- What broke / the fix, in words: not in the dataset metadata

## spacy-6
- Bug: spacy #6
- Buggy → fixed revision: `6b874ef09611ac32ad038203423d44087cbeb3ae` → `afe4a428f78abe45d6104d74ef42a066570fa43d`
- Python version (bug.info): 3.7.7
- Test file (bug.info): spacy/tests/pipeline/test_analysis.py
- Triggering test(s) (run_test.sh):
  - `spacy/tests/pipeline/test_analysis.py::test_analysis_validate_attrs_remove_pipe`
- Fix touches (file headers of bug_patch.txt): spacy/language.py
- What broke / the fix, in words: not in the dataset metadata

## spacy-7
- Bug: spacy #7
- Buggy → fixed revision: `da6e0de34f4947fdebc839df3969c641014cfa97` → `6f54e59fe7ccb3bacce896ed33d36b39f11cbfaf`
- Python version (bug.info): 3.7.7
- Test file (bug.info): spacy/tests/doc/test_span.py
- Triggering test(s) (run_test.sh):
  - `spacy/tests/doc/test_span.py::test_filter_spans`
- Fix touches (file headers of bug_patch.txt): examples/information_extraction/entity_relations.py, spacy/util.py
- What broke / the fix, in words: not in the dataset metadata

## spacy-8
- Bug: spacy #8
- Buggy → fixed revision: `fa95c030a511337935d1a2e930cb954c7a4cd376` → `5efae495f18f37316bd641a05ca26e62cb78e242`
- Python version (bug.info): 3.7.7
- Test file (bug.info): spacy/tests/matcher/test_matcher_logic.py
- Triggering test(s) (run_test.sh):
  - `spacy/tests/matcher/test_matcher_logic.py::test_matcher_remove`
- Fix touches (file headers of bug_patch.txt): spacy/errors.py
- What broke / the fix, in words: not in the dataset metadata

## spacy-9
- Bug: spacy #9
- Buggy → fixed revision: `bc7e7db208d351fae2982afbcdff7633f9636779` → `3297a19545027c8d8550b1ae793ce290567eff32`
- Python version (bug.info): 3.7.7
- Test file (bug.info): spacy/tests/pipeline/test_tagger.py
- Triggering test(s) (run_test.sh):
  - `spacy/tests/pipeline/test_tagger.py::test_tagger_warns_no_lemma_lookups`
- Fix touches (file headers of bug_patch.txt): spacy/errors.py
- What broke / the fix, in words: not in the dataset metadata

## spacy-10
- Bug: spacy #10
- Buggy → fixed revision: `38de08c7a99d5d8c490223126071afe7dd4f4b67` → `52904b72700a3f301a26563d3f94493bad96a446`
- Python version (bug.info): 3.7.7
- Test file (bug.info): spacy/tests/matcher/test_matcher_api.py
- Triggering test(s) (run_test.sh):
  - `spacy/tests/matcher/test_matcher_api.py::test_matcher_valid_callback`
- Fix touches (file headers of bug_patch.txt): spacy/errors.py
- What broke / the fix, in words: not in the dataset metadata
