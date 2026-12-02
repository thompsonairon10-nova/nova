# fastapi — BugsInPy entries

Project: fastapi · Upstream: https://github.com/tiangolo/fastapi · Bugs in this file: 16
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## fastapi-1
- Bug: fastapi #1
- Buggy → fixed revision: `766157bfb4e7dfccba09ab398e8ec444d14e947c` → `3397d4d69a9c2d64c1219fcbf291ea5697a4abb8`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_jsonable_encoder.py
- Triggering test(s) (run_test.sh):
  - `tests/test_jsonable_encoder.py::test_encode_model_with_default`
- Fix touches (file headers of bug_patch.txt): fastapi/applications.py, fastapi/encoders.py, fastapi/openapi/utils.py, fastapi/routing.py, tests/test_skip_defaults.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-2
- Bug: fastapi #2
- Buggy → fixed revision: `210af1fd3dc0f612a08fa02a0cb3f5adb81e5bfb` → `02441ff0313d5b471b662293244c53e712f1243f`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_ws_router.py
- Triggering test(s) (run_test.sh):
  - `tests/test_ws_router.py::test_router_ws_depends_with_override`
- Fix touches (file headers of bug_patch.txt): fastapi/routing.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-3
- Bug: fastapi #3
- Buggy → fixed revision: `869c7389e22dc9ad659940fa271da76c4f3ba3b1` → `aea04ee32ee1942e6e1a904527bb8da6ba76abd9`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_serialize_response_model.py
- Triggering test(s) (run_test.sh):
  - `tests/test_serialize_response_model.py::test_valid`
  - `tests/test_serialize_response_model.py::test_coerce`
  - `tests/test_serialize_response_model.py::test_validlist`
  - `tests/test_serialize_response_model.py::test_validdict`
  - `tests/test_serialize_response_model.py::test_valid_exclude_unset`
  - `tests/test_serialize_response_model.py::test_coerce_exclude_unset`
  - `tests/test_serialize_response_model.py::test_validlist_exclude_unset`
  - `tests/test_serialize_response_model.py::test_validdict_exclude_unset`
- Fix touches (file headers of bug_patch.txt): fastapi/routing.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-4
- Bug: fastapi #4
- Buggy → fixed revision: `7ccd81f70653857bd8f3a15ee946aa3fb0edc2cb` → `74c4d1c1dbe6bfdb05d6e4fc767ffe062398f0a3`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_param_in_path_and_dependency.py
- Triggering test(s) (run_test.sh):
  - `tests/test_param_in_path_and_dependency.py::test_reused_param`
- Fix touches (file headers of bug_patch.txt): fastapi/openapi/utils.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-5
- Bug: fastapi #5
- Buggy → fixed revision: `7cea84b74ca3106a7f861b774e9d215e5228728f` → `75a07f24bf01a31225ee687f3e2b3fc1981b67ab`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_filter_pydantic_sub_model.py
- Triggering test(s) (run_test.sh):
  - `tests/test_filter_pydantic_sub_model.py::test_filter_sub_model`
- Fix touches (file headers of bug_patch.txt): fastapi/utils.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-6
- Bug: fastapi #6
- Buggy → fixed revision: `5db99a27cf640864b4793807811848698c5ff4a2` → `874d24181e779ebc6e1c52afb7d6598f863fd6a8`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_forms_from_non_typing_sequences.py
- Triggering test(s) (run_test.sh):
  - `tests/test_forms_from_non_typing_sequences.py::test_python_list_param_as_form`
  - `tests/test_forms_from_non_typing_sequences.py::test_python_set_param_as_form`
  - `tests/test_forms_from_non_typing_sequences.py::test_python_tuple_param_as_form`
- Fix touches (file headers of bug_patch.txt): fastapi/dependencies/utils.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-7
- Bug: fastapi #7
- Buggy → fixed revision: `cc4c13e4ae3f65fc76c23962b316df4a60e0c7e0` → `19c77e35bdde33aeec1eb2cfa680f95016492b69`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_multi_body_errors.py
- Triggering test(s) (run_test.sh):
  - `tests/test_multi_body_errors.py::test_jsonable_encoder_requiring_error`
- Fix touches (file headers of bug_patch.txt): fastapi/exception_handlers.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-8
- Bug: fastapi #8
- Buggy → fixed revision: `fdb6d43e103bcf7a7325d796e37c9435c9460e4c` → `dd963511d699b463b416408a0ad705b3dda0d067`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_custom_route_class.py
- Triggering test(s) (run_test.sh):
  - `tests/test_custom_route_class.py::test_route_classes`
- Fix touches (file headers of bug_patch.txt): fastapi/routing.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-9
- Bug: fastapi #9
- Buggy → fixed revision: `a7a92bc63768ccee3f3afc2b73b2c581928dfe75` → `c5817912d2be25bb310bf9da517882f57bbe7bb5`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_request_body_parameters_media_type.py
- Triggering test(s) (run_test.sh):
  - `tests/test_request_body_parameters_media_type.py::test_openapi_schema`
- Fix touches (file headers of bug_patch.txt): fastapi/dependencies/utils.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-10
- Bug: fastapi #10
- Buggy → fixed revision: `b77a43bcac3ec8e7edbe82543e777c60ae85c178` → `38495fffa560fa57a8f0e6437d8e43c36c8e5612`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_skip_defaults.py
- Triggering test(s) (run_test.sh):
  - `tests/test_skip_defaults.py::test_return_defaults`
- Fix touches (file headers of bug_patch.txt): fastapi/routing.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-11
- Bug: fastapi #11
- Buggy → fixed revision: `bf229ad5d830eb5320f966d51a55e590e8d57008` → `06eb4219345a77d23484528c9d164eb8d2097fec`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_union_body.py;tests/test_union_inherited_body.py
- Triggering test(s) (run_test.sh):
  - `tests/test_union_body.py::test_item_openapi_schema`
  - `tests/test_union_body.py::test_post_other_item`
  - `tests/test_union_body.py::test_post_item`
  - `tests/test_union_inherited_body.py::test_inherited_item_openapi_schema`
  - `tests/test_union_inherited_body.py::test_post_extended_item`
  - `tests/test_union_inherited_body.py::test_post_item`
- Fix touches (file headers of bug_patch.txt): fastapi/dependencies/utils.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-12
- Bug: fastapi #12
- Buggy → fixed revision: `d61f5e4b555b123bf222503fc0e076cbae6a7ebc` → `d262f6e9296993e528e2327f0a73f7bf5514e7c6`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_security_http_bearer_optional.py
- Triggering test(s) (run_test.sh):
  - `tests/test_security_http_bearer_optional.py::test_security_http_bearer_incorrect_scheme_credentials`
- Fix touches (file headers of bug_patch.txt): fastapi/security/http.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-13
- Bug: fastapi #13
- Buggy → fixed revision: `6f7f9268f6b03f42831dcfeaa5c15ba9813333ec` → `c8df3ae57c57e119d115dd3c1f44efa78de1022a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_additional_responses_router.py
- Triggering test(s) (run_test.sh):
  - `tests/test_additional_responses_router.py::test_openapi_schema`
- Fix touches (file headers of bug_patch.txt): fastapi/routing.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-14
- Bug: fastapi #14
- Buggy → fixed revision: `2ddb804940bbcad4ed730b2a910c8fd3c1167127` → `b7d184363fad5f6b55d15ec3a3a844aa81092bbd`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_additional_properties.py
- Triggering test(s) (run_test.sh):
  - `tests/test_additional_properties.py::test_additional_properties_schema`
- Fix touches (file headers of bug_patch.txt): fastapi/openapi/models.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-15
- Bug: fastapi #15
- Buggy → fixed revision: `b16ca54c30644667ab9f65a712704850666a039c` → `6d77e2ac5f2cadc63424f2d85d8d8cded2975922`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_ws_router.py
- Triggering test(s) (run_test.sh):
  - `tests/test_ws_router.py::test_router`
  - `tests/test_ws_router.py::test_prefix_router`
- Fix touches (file headers of bug_patch.txt): fastapi/routing.py
- What broke / the fix, in words: not in the dataset metadata

## fastapi-16
- Bug: fastapi #16
- Buggy → fixed revision: `92c825be6a7362099400c9c3fe8b01ea13add3dc` → `9745a5d1ae86a7fefacf79bdde8e5dd2d59fa2f4`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_datetime_custom_encoder.py;tests/test_jsonable_encoder.py
- Triggering test(s) (run_test.sh):
  - `tests/test_jsonable_encoder.py::test_encode_model_with_config`
- Fix touches (file headers of bug_patch.txt): fastapi/encoders.py
- What broke / the fix, in words: not in the dataset metadata
