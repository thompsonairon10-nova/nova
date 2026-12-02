# pandas — BugsInPy entries

Project: pandas · Upstream: https://github.com/pandas-dev/pandas · Bugs in this file: 169
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## pandas-1
- Bug: pandas #1
- Buggy → fixed revision: `3fd150c` → `e41ee47a90bb1d8a1fa28fcefcd45ed8ef5cb946`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/dtypes/test_dtypes.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/dtypes/test_dtypes.py::TestCategoricalDtype::test_not_string`
- Fix touches (file headers of bug_patch.txt): pandas/core/dtypes/common.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-2
- Bug: pandas #2
- Buggy → fixed revision: `2740fb4` → `55e8891f6d33be14e0db73ac06513129503f995c`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexing/test_scalar.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexing/test_scalar.py::test_at_with_tuple_index_get`
  - `pandas/tests/indexing/test_scalar.py::test_at_with_tuple_index_set`
  - `pandas/tests/indexing/test_scalar.py::test_multiindex_at_get`
  - `pandas/tests/indexing/test_scalar.py::test_multiindex_at_set`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-3
- Bug: pandas #3
- Buggy → fixed revision: `45fee32` → `d3a6a3a58e1a6eb68b8b8399ff252b8f4501950e`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/series/methods/test_to_period.py;pandas/tests/series/methods/test_to_timestamp.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/series/methods/test_to_period.py::TestToPeriod::test_to_period_raises`
  - `pandas/tests/series/methods/test_to_timestamp.py::TestToTimestamp::test_to_timestamp_raises`
- Fix touches (file headers of bug_patch.txt): pandas/core/series.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-4
- Bug: pandas #4
- Buggy → fixed revision: `cca710b` → `2250ddfaff92abaff20a5bcd78315f5d4bd44981`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/multi/test_join.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/multi/test_join.py::test_join_multi_return_indexers`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/base.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-5
- Bug: pandas #5
- Buggy → fixed revision: `4f4282f8a7c1033fc3efe9f4eab5368a70ae5041` → `0babe10f1f3f19bb6183b6fb4cc958583c6860c8`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_function.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_function.py::test_ops_not_as_index`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/base.py, pandas/tests/indexes/multi/test_join.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-6
- Bug: pandas #6
- Buggy → fixed revision: `21a10d1` → `8cd8ed3657e52ad9f67e17b7f5c20f7340ab6a2c`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_size.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_size.py::test_size_period_index`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/grouper.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-7
- Bug: pandas #7
- Buggy → fixed revision: `27f365d` → `64336ff8414f8977ff94adb9a5bc000a3a4ef454`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/indexing/test_indexing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/indexing/test_indexing.py::TestDataFrameIndexing::test_reindex_nearest_tz`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/base.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-8
- Bug: pandas #8
- Buggy → fixed revision: `ddbeca6` → `d09f20e29bdfa82f5efc071986e2633001d552f6`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/methods/test_replace.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/methods/test_replace.py::TestDataFrameReplace::test_replace_no_replacement_dtypes`
- Fix touches (file headers of bug_patch.txt): pandas/core/internals/blocks.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-9
- Bug: pandas #9
- Buggy → fixed revision: `c557ab5` → `ebb727e5cd8865a7f5d6cfb4b22d3278b6bf5e6b`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/categorical/test_indexing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/categorical/test_indexing.py::TestContains::test_contains_na_dtype`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/categorical.py, pandas/core/indexes/category.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-10
- Bug: pandas #10
- Buggy → fixed revision: `de8ca78` → `e1ee2b0679e5999c993a787606d30e75faaba7a2`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/series/methods/test_update.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/series/methods/test_update.py::TestUpdate::test_update_extension_array_series`
- Fix touches (file headers of bug_patch.txt): pandas/core/internals/blocks.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-11
- Bug: pandas #11
- Buggy → fixed revision: `1c88e6a` → `b7f061c3d24df943e16918ad3932e767f5639a38`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/test_concat.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/test_concat.py::test_duplicate_keys`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/concat.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-12
- Bug: pandas #12
- Buggy → fixed revision: `9bd296c` → `8aa707298428801199280b2b994632080591700a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/methods/test_cov_corr.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/methods/test_cov_corr.py::TestDataFrameCov::test_cov_nullable_integer`
- Fix touches (file headers of bug_patch.txt): pandas/core/frame.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-13
- Bug: pandas #13
- Buggy → fixed revision: `08f9bd2` → `91150d976ac41bd93a0e6516b2090c534f91aff2`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/categorical/test_missing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/categorical/test_missing.py::TestCategoricalMissing::test_use_inf_as_na`
  - `pandas/tests/arrays/categorical/test_missing.py::TestCategoricalMissing::test_use_inf_as_na_outside_context`
- Fix touches (file headers of bug_patch.txt): pandas/core/dtypes/missing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-14
- Bug: pandas #14
- Buggy → fixed revision: `e7b23d4` → `dd71064327721c1ec7366000f357b0c08bcec4d2`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arithmetic/test_datetime64.py;pandas/tests/arithmetic/test_timedelta64.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arithmetic/test_datetime64.py::TestDatetime64DateOffsetArithmetic::test_dt64arr_add_sub_offset_array`
  - `pandas/tests/arithmetic/test_timedelta64.py::TestTimedeltaArraylikeAddSubOps::test_td64arr_add_offset_index`
- Fix touches (file headers of bug_patch.txt): pandas/core/ops/dispatch.py, pandas/tests/arithmetic/conftest.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-15
- Bug: pandas #15
- Buggy → fixed revision: `f3fdab3` → `71d610596ed128055614eb660f13c88168bfe22f`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/datetimes/test_datetime.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/datetimes/test_datetime.py::TestDatetimeIndex::test_pickle_after_set_freq`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/datetimelike.py, pandas/tests/indexes/timedeltas/test_timedelta.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-16
- Bug: pandas #16
- Buggy → fixed revision: `f159734` → `74e8607cb163b76ccf272ac72ae6b7848fe930c8`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arithmetic/test_period.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arithmetic/test_period.py::TestPeriodIndexSeriesMethods::test_pi_sub_period`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/datetimelike.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-17
- Bug: pandas #17
- Buggy → fixed revision: `1e5ff23` → `afb04645b5b3361814f7d00ef68ce8d68e19ddb8`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/datetimes/test_insert.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/datetimes/test_insert.py::TestInsert::test_insert_mismatched_types_raises`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/datetimelike.py, pandas/tests/indexing/test_coercion.py, pandas/tests/indexing/test_partial.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-18
- Bug: pandas #18
- Buggy → fixed revision: `e008a0a` → `cb71376385c33270fa1922aec9eb6c49de4336f4`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/window/test_base_indexer.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/window/test_base_indexer.py::test_rolling_forward_skewness`
- Fix touches (file headers of bug_patch.txt): pandas/core/window/common.py, pandas/core/window/rolling.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-19
- Bug: pandas #19
- Buggy → fixed revision: `17dc6b0` → `c6a1638bcd99df677a8f76f036c0b30027eb243c`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexing/multiindex/test_loc.py;pandas/tests/indexing/multiindex/test_slice.py;pandas/tests/series/indexing/test_getitem.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexing/multiindex/test_loc.py::TestMultiIndexLoc::test_loc_multiindex_list_missing_label`
  - `pandas/tests/indexing/multiindex/test_slice.py::TestMultiIndexSlicers::test_per_axis_per_level_getitem`
  - `pandas/tests/series/indexing/test_getitem.py::TestSeriesGetitemListLike::test_getitem_intlist_multiindex_numeric_level`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-20
- Bug: pandas #20
- Buggy → fixed revision: `ea09d50` → `92afd5c2c08216e4e9c80eb6b92b1660f91846e0`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/tseries/offsets/test_yqm_offsets.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/tseries/offsets/test_yqm_offsets.py::test_apply_index`
- Fix touches (file headers of bug_patch.txt): pandas/tseries/offsets.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-21
- Bug: pandas #21
- Buggy → fixed revision: `4071c3b` → `56d0934092b8296c90f940c56fce3b731e0de81b`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/series/indexing/test_boolean.py;pandas/tests/series/indexing/test_getitem.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/series/indexing/test_getitem.py::TestSeriesGetitemListLike::test_getitem_no_matches`
- Fix touches (file headers of bug_patch.txt): pandas/core/series.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-22
- Bug: pandas #22
- Buggy → fixed revision: `38b669a` → `299e27da8a75d02d84870c1ca5971f4dd0f046e6`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/window/test_base_indexer.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/window/test_base_indexer.py::test_rolling_forward_window`
- Fix touches (file headers of bug_patch.txt): pandas/core/window/common.py, pandas/core/window/rolling.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-23
- Bug: pandas #23
- Buggy → fixed revision: `ab9f3c9` → `38b669a206b151e0a2bb985200d4a493c4ac078f`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/datetimes/test_setops.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/datetimes/test_setops.py::TestDatetimeIndexSetOps::test_intersection_empty`
  - `pandas/tests/indexes/datetimes/test_setops.py::TestBusinessDatetimeIndex::test_intersection_bug`
  - `pandas/tests/indexes/datetimes/test_setops.py::TestCustomDatetimeIndex::test_intersection_bug`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/datetimelike.py, pandas/tests/indexes/datetimes/test_indexing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-24
- Bug: pandas #24
- Buggy → fixed revision: `91dcc3a` → `6367bd23b935a85f1bcd2ae762c7f08433d0efbd`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/datetimes/test_timezones.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/datetimes/test_timezones.py::test_tz_localize_invalidates_freq`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/datetimes.py, pandas/tests/series/test_arithmetic.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-25
- Bug: pandas #25
- Buggy → fixed revision: `ecc3b2e` → `73d614403759831814ef7ab83ef1e4aaa645b33a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/datetimes/test_misc.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/datetimes/test_misc.py::test_isocalendar_returns_correct_values_close_to_new_year_with_tz`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/datetimes.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-26
- Bug: pandas #26
- Buggy → fixed revision: `13dc13f` → `70ca24680d3e51fa4b957366e8093b3cc755462d`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/categorical/test_analytics.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/categorical/test_analytics.py::TestCategoricalAnalytics::test_min_max_only_nan`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/categorical.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-27
- Bug: pandas #27
- Buggy → fixed revision: `6658d89` → `13dc13f12c0fca943979cde065b7484bb0e40d66`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/datetimes/test_to_period.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/datetimes/test_to_period.py::TestToPeriod::test_to_period_infer`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/datetimes.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-28
- Bug: pandas #28
- Buggy → fixed revision: `40fd73a` → `ef9b9387c88cf12b20dd8656dfedfc236e0f3352`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/test_strings.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/test_strings.py::test_cat_different_classes`
- Fix touches (file headers of bug_patch.txt): pandas/core/strings.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-29
- Bug: pandas #29
- Buggy → fixed revision: `6e3537d` → `4334482c348c3adc69683c8332295e22092c1b57`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/interval/test_interval.py;pandas/tests/series/methods/test_convert_dtypes.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/interval/test_interval.py::TestSetitem::test_set_na`
  - `pandas/tests/series/methods/test_convert_dtypes.py::TestSeriesConvertDtypes::test_convert_dtypes`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/interval.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-30
- Bug: pandas #30
- Buggy → fixed revision: `60d6f28` → `d857cd12b3ae11be788ba96015383a5b7464ecc9`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/io/json/test_pandas.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/io/json/test_pandas.py::TestPandasContainer::test_readjson_bool_series`
- Fix touches (file headers of bug_patch.txt): pandas/io/json/_json.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-31
- Bug: pandas #31
- Buggy → fixed revision: `45c13a9` → `8267427bfe567eec9a098aa8c071dddcc1d289f9`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_function.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_function.py::test_groupby_quantile_nullable_array`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/groupby.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-32
- Bug: pandas #32
- Buggy → fixed revision: `467e1c2` → `c82cb179affed1c1136431ce39e4c66f4f3a65c0`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/io/sas/test_xport.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/io/sas/test_xport.py::TestXport::test2_binary`
- Fix touches (file headers of bug_patch.txt): pandas/io/sas/sas_xport.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-33
- Bug: pandas #33
- Buggy → fixed revision: `03dacc1` → `89d8aba76a2bb930e520590d145e3d67b2046e39`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/integer/test_function.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/integer/test_function.py::test_value_counts_empty`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/integer.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-34
- Bug: pandas #34
- Buggy → fixed revision: `02a134b` → `cf9ec7854ecb80709804178e769425f02ddf8c64`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/resample/test_datetime_index.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/resample/test_datetime_index.py::test_downsample_dst_at_midnight`
- Fix touches (file headers of bug_patch.txt): pandas/core/resample.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-35
- Bug: pandas #35
- Buggy → fixed revision: `a7dd3ea` → `f10ec595eccaf86a9f52fe9683e1181a51ba675b`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/multi/test_get_level_values.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/multi/test_get_level_values.py::test_get_level_values_when_periods`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/period.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-36
- Bug: pandas #36
- Buggy → fixed revision: `cb41651` → `51f114b9882a5cf819efddb8be74524814f437e1`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/dtypes//test_missing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/dtypes//test_missing.py::TestIsNA::test_isna_old_datetimelike`
- Fix touches (file headers of bug_patch.txt): pandas/core/dtypes/missing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-37
- Bug: pandas #37
- Buggy → fixed revision: `c69f7d8` → `845c50c9e2ce611c773422ae9db7097fc3e5fba5`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/string_/test_string.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/string_/test_string.py::test_astype_int`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/string_.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-38
- Bug: pandas #38
- Buggy → fixed revision: `c81d90f` → `e7ee418fa7a519225203fef23481c5fa35834dc3`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_reshape.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_reshape.py::TestDataFrameReshape::test_unstack_long_index`
  - `pandas/tests/frame/test_reshape.py::TestDataFrameReshape::test_unstack_multi_level_cols`
  - `pandas/tests/frame/test_reshape.py::TestDataFrameReshape::test_unstack_multi_level_rows_and_cols`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/reshape.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-39
- Bug: pandas #39
- Buggy → fixed revision: `8a5f291` → `a3097b5bd172e76dd3524eb5dbe18b6b4c22df50`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame//test_axis_select_reindex.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame//test_axis_select_reindex.py::TestDataFrameSelectReindex::test_inplace_drop_and_operation`
- Fix touches (file headers of bug_patch.txt): pandas/core/ops/methods.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-40
- Bug: pandas #40
- Buggy → fixed revision: `218cc30` → `8a5f2917e163e09e08af880819fdf44144b1a5fe`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/merge/test_merge.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/merge/test_merge.py::TestMerge::test_merge_preserves_row_order`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/merge.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-41
- Bug: pandas #41
- Buggy → fixed revision: `1b49f69` → `d4273353bc512e3b4e79c361b879633f33ec7289`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexing/test_iloc.py;pandas/tests/internals/test_internals.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexing/test_iloc.py::TestiLoc2::test_iloc_setitem_categorical_updates_inplace`
  - `pandas/tests/internals/test_internals.py::TestShouldStore::test_should_store_categorical`
- Fix touches (file headers of bug_patch.txt): pandas/core/internals/blocks.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-42
- Bug: pandas #42
- Buggy → fixed revision: `b3a0fe4` → `05780a760400e42ce1b00200dd8204ae4f94044a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/util/test_assert_frame_equal.py;pandas/tests/util/test_assert_series_equal.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/util/test_assert_frame_equal.py::test_assert_frame_equal_extension_dtype_mismatch`
  - `pandas/tests/util/test_assert_frame_equal.py::test_assert_frame_equal_interval_dtype_mismatch`
  - `pandas/tests/util/test_assert_series_equal.py::test_assert_series_equal_extension_dtype_mismatch`
  - `pandas/tests/util/test_assert_series_equal.py::test_assert_series_equal_interval_dtype_mismatch`
- Fix touches (file headers of bug_patch.txt): pandas/_testing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-43
- Bug: pandas #43
- Buggy → fixed revision: `81149fb` → `be7bfe6ab7ae2cba056f61dea6c3b0226bf80082`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_arithmetic.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_arithmetic.py::test_pow_with_realignment`
- Fix touches (file headers of bug_patch.txt): pandas/core/ops/__init__.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-44
- Bug: pandas #44
- Buggy → fixed revision: `96d22d4` → `50817487ce5b1a2c4896495509e2b53e22fa3212`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/test_base.py;pandas/tests/indexing/test_loc.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/test_base.py::test_get_indexer_non_unique_wrong_dtype`
  - `pandas/tests/indexing/test_loc.py::test_loc_datetimelike_mismatched_dtypes`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/base.py, pandas/core/indexes/datetimelike.py, pandas/core/indexes/datetimes.py, pandas/core/indexes/period.py, pandas/core/indexes/timedeltas.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-45
- Bug: pandas #45
- Buggy → fixed revision: `74c5306` → `74f6579941fbe71cf7c033f53977047ac872e469`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_constructors.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_constructors.py::TestDataFrameConstructorWithDatetimeTZ::test_construction_from_set_raises`
- Fix touches (file headers of bug_patch.txt): pandas/core/construction.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-46
- Bug: pandas #46
- Buggy → fixed revision: `e734449` → `0ed6d538c38010bcbd540cd6413ae8e4b749d9e6`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/test_pivot.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/test_pivot.py::TestPivotTable::test_pivot_table_retains_tz`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/multi.py, pandas/core/reshape/util.py, pandas/tests/reshape/test_util.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-47
- Bug: pandas #47
- Buggy → fixed revision: `1a5b11d` → `810a4e5b19616efb503767b4518083c9a59c11e6`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/indexing/test_indexing.py;pandas/tests/indexing/test_loc.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/indexing/test_indexing.py::TestDataFrameIndexing::test_setitem_list_missing_columns`
  - `pandas/tests/indexing/test_loc.py::TestLoc2::test_loc_setitem_missing_columns`
- Fix touches (file headers of bug_patch.txt): pandas/core/frame.py, pandas/core/indexing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-48
- Bug: pandas #48
- Buggy → fixed revision: `9bc3ee0` → `9e7cb7c102655d0ba92d2561c178da9254d5cef5`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_function.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_function.py::test_apply_to_nullable_integer_returns_float`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/generic.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-49
- Bug: pandas #49
- Buggy → fixed revision: `113c255` → `37659d47a685ecc5f5117aa56526ece0106c6d0f`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/test_strings.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/test_strings.py::TestStringMethods::test_repeat_with_null`
- Fix touches (file headers of bug_patch.txt): pandas/core/strings.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-50
- Bug: pandas #50
- Buggy → fixed revision: `ebf9668` → `821aa25c9039e72da9a7b236cf2f9e7d549cbb7b`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/extension/test_categorical.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/extension/test_categorical.py::TestComparisonOps::test_not_equal_with_na`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/categorical.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-51
- Bug: pandas #51
- Buggy → fixed revision: `4800ab4` → `ea1d8fadb95fbc7cafe036274006228400817fd4`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/merge/test_merge.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/merge/test_merge.py::test_categorical_non_unique_monotonic`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/category.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-52
- Bug: pandas #52
- Buggy → fixed revision: `20a84a5` → `7017599821e02ba95282848c12f7d3b5f2ce670a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_function.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_function.py::test_series_groupby_nunique`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/generic.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-53
- Bug: pandas #53
- Buggy → fixed revision: `f9b49c8` → `020dcce17e3bd0983fca5b02556bd431140ab371`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexing/test_categorical.py;pandas/tests/indexing/test_loc.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexing/test_categorical.py::TestCategoricalIndex::test_loc_scalar`
  - `pandas/tests/indexing/test_loc.py::TestLoc::test_loc_getitem_int`
  - `pandas/tests/indexing/test_loc.py::test_loc_mixed_int_float`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/base.py, pandas/core/series.py, pandas/tests/indexing/test_scalar.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-54
- Bug: pandas #54
- Buggy → fixed revision: `25443f0` → `00e8e4ab0c5e4c7bfb3e356e660d9f088d4a82a4`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/dtypes/test_dtypes.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/dtypes/test_dtypes.py::TestCategoricalDtype::test_from_values_or_dtype_invalid_dtype`
- Fix touches (file headers of bug_patch.txt): pandas/core/dtypes/dtypes.py, pandas/tests/indexes/common.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-55
- Bug: pandas #55
- Buggy → fixed revision: `6ab00bc` → `628dfba239865adc09c94108b288bcb60c619950`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexing/test_iloc.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexing/test_iloc.py::TestiLoc2::test_is_scalar_access`
- Fix touches (file headers of bug_patch.txt): pandas/core/generic.py, pandas/core/indexing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-56
- Bug: pandas #56
- Buggy → fixed revision: `9e69040` → `dafec63f2e138d0451dae5b37edea2e83f9adc8a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexing/test_scalar.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexing/test_scalar.py::test_iat_dont_wrap_object_datetimelike`
- Fix touches (file headers of bug_patch.txt): pandas/core/frame.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-57
- Bug: pandas #57
- Buggy → fixed revision: `267d2d8` → `84444538a88721c5ee74de8836b716d3c1adc4b8`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/categorical/test_replace.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/categorical/test_replace.py::test_replace`
- Fix touches (file headers of bug_patch.txt): pandas/_testing.py, pandas/core/arrays/categorical.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-58
- Bug: pandas #58
- Buggy → fixed revision: `634a41f` → `16684f2affaf901b42a12e50f9c29e7c034ad7ea`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/categorical/test_constructors.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/categorical/test_constructors.py::TestCategoricalConstructors::test_from_codes_with_nullable_int`
  - `pandas/tests/arrays/categorical/test_constructors.py::TestCategoricalConstructors::test_from_codes_with_nullable_int_na_raises`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/categorical.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-59
- Bug: pandas #59
- Buggy → fixed revision: `292a993` → `8dd9fabd2ad9104e747084437b9ad436d5be087a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/window/test_pairwise.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/window/test_pairwise.py::TestPairwise::test_corr_freq_memory_error`
- Fix touches (file headers of bug_patch.txt): pandas/core/window/rolling.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-60
- Bug: pandas #60
- Buggy → fixed revision: `6bc2dca` → `fcf7258c19b0a6a712f33fb0bcefdae426be7e7f`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/window/test_grouper.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/window/test_grouper.py::TestGrouperGrouping::test_groupby_rolling`
- Fix touches (file headers of bug_patch.txt): pandas/core/window/rolling.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-61
- Bug: pandas #61
- Buggy → fixed revision: `74dad82` → `f7e2b74f1bcc1d1cbebbc42481e33f0abb2843dc`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexing/test_indexing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexing/test_indexing.py::TestFancy::test_getitem_ndarray_3d`
- Fix touches (file headers of bug_patch.txt): pandas/core/series.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-62
- Bug: pandas #62
- Buggy → fixed revision: `46a77f6` → `74dad82827e9b13552df2d6d3fbbeb901821b53f`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexing/test_indexing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexing/test_indexing.py::TestFancy::test_setitem_ndarray_3d`
- Fix touches (file headers of bug_patch.txt): pandas/core/internals/blocks.py, pandas/io/stata.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-63
- Bug: pandas #63
- Buggy → fixed revision: `e5c65bf` → `e1ca66bae38b8026079dfcbe0edad5f278546608`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexing/test_scalar.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexing/test_scalar.py::TestScalar2::test_series_at_raises_type_error`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-64
- Bug: pandas #64
- Buggy → fixed revision: `31c1856` → `d0c84ce57d23a409169daf7232ec7681e42363fe`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/io/excel/test_writers.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/io/excel/test_writers.py::TestExcelWriter::test_write_subset_columns`
- Fix touches (file headers of bug_patch.txt): pandas/io/formats/excel.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-65
- Bug: pandas #65
- Buggy → fixed revision: `2f70e41` → `2f9a44635bd8d468cf008f2855ce2dcfb9e90586`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/io/parser/test_encoding.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/io/parser/test_encoding.py::test_binary_mode_file_buffers`
- Fix touches (file headers of bug_patch.txt): pandas/io/common.py, pandas/io/parsers.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-66
- Bug: pandas #66
- Buggy → fixed revision: `f5409cb` → `d84f9eb32aea33a8f790e8e365cf226eddd5c7a7`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/series/indexing/test_xs.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/series/indexing/test_xs.py::test_xs_datetimelike_wrapping`
- Fix touches (file headers of bug_patch.txt): pandas/core/generic.py, pandas/core/internals/managers.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-67
- Bug: pandas #67
- Buggy → fixed revision: `c3e32d7` → `1996b17599731b889895b0e1edf758588c068fbb`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/indexing/test_indexing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/indexing/test_indexing.py::test_object_casting_indexing_wraps_datetimelike`
- Fix touches (file headers of bug_patch.txt): pandas/core/internals/blocks.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-68
- Bug: pandas #68
- Buggy → fixed revision: `01582c4` → `d28db65bdba16e9400a16469ba2707f94ae63483`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/interval/test_interval.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/interval/test_interval.py::TestMethods::test_shift`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/interval.py, pandas/tests/extension/base/methods.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-69
- Bug: pandas #69
- Buggy → fixed revision: `426d445` → `948f95756c79543bb089a94a85e73011a3730b2d`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/test_numeric.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/test_numeric.py::TestFloat64Index::test_lookups_datetimelike_values`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-70
- Bug: pandas #70
- Buggy → fixed revision: `a05e6c9` → `06ef193a5c1957c0a76e3e88bc7b834b38972c39`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_categorical.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_categorical.py::test_groupby_agg_categorical_columns`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/groupby.py, pandas/core/groupby/ops.py, pandas/tests/groupby/aggregate/test_aggregate.py, pandas/tests/resample/test_datetime_index.py, pandas/tests/resample/test_timedelta.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-71
- Bug: pandas #71
- Buggy → fixed revision: `74a5edc` → `a5daff22e6e37af4946c614f85b110905e063be3`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/test_integer.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/test_integer.py::test_cut`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/tile.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-72
- Bug: pandas #72
- Buggy → fixed revision: `a9b61a9` → `0c50950f2a7e32887eff6be5979f09772091e1de`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/indexing/test_categorical.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/indexing/test_categorical.py::TestDataFrameIndexingCategorical::test_setitem_single_row_categorical`
- Fix touches (file headers of bug_patch.txt): pandas/core/internals/blocks.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-73
- Bug: pandas #73
- Buggy → fixed revision: `f1d7ac6` → `6f93898d32c0f1fdb382d1e9dee434c158998374`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_arithmetic.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_arithmetic.py::TestFrameFlexArithmetic::test_floordiv_axis0`
- Fix touches (file headers of bug_patch.txt): pandas/core/frame.py, pandas/core/ops/missing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-74
- Bug: pandas #74
- Buggy → fixed revision: `9a211aa` → `839e7f1416148caff518a5b75327a2480a2bbbb4`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/timedeltas/test_constructors.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/timedeltas/test_constructors.py::TestTimedeltaIndex::test_infer_from_tdi_mismatch`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/timedeltas.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-75
- Bug: pandas #75
- Buggy → fixed revision: `2038d7a` → `9a211aae9f710db23c9113aea0251e2758904755`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/period/test_indexing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/period/test_indexing.py::TestIndexing::test_contains`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/period.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-76
- Bug: pandas #76
- Buggy → fixed revision: `4da554f` → `47922d3b00edfc264f73b1484589734bbd077c11`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/io/json/test_pandas.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/io/json/test_pandas.py::TestPandasContainer::test_frame_int_overflow`
- Fix touches (file headers of bug_patch.txt): pandas/io/json/_json.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-77
- Bug: pandas #77
- Buggy → fixed revision: `667bb37` → `daef69c1366e31c3c49aea6f2e55f577d0c832fd`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arithmetic/test_array_ops.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arithmetic/test_array_ops.py::test_na_logical_op_2d`
- Fix touches (file headers of bug_patch.txt): pandas/core/ops/array_ops.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-78
- Bug: pandas #78
- Buggy → fixed revision: `f5aa542` → `bd6b395a1e8fb7d099fa17a0e24f8fe3b628822c`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_subclass.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_subclass.py::TestDataFrameSubclassing::test_subclassed_boolean_reductions`
- Fix touches (file headers of bug_patch.txt): pandas/core/frame.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-79
- Bug: pandas #79
- Buggy → fixed revision: `38ea154` → `0b0cd08524e4472eb15835c2b91621dc0a6eeeb0`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/datetimes/test_indexing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/datetimes/test_indexing.py::TestDatetimeIndex::test_get_loc`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/grouper.py, pandas/core/indexes/datetimes.py, pandas/core/indexes/multi.py, pandas/core/series.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-80
- Bug: pandas #80
- Buggy → fixed revision: `d0d93db` → `351760c0655b6c383e449cf857b9a718e3545229`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/sparse/test_arithmetics.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/sparse/test_arithmetics.py::test_invert`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/masked.py, pandas/core/generic.py, pandas/core/indexing.py, pandas/tests/arrays/test_boolean.py, pandas/tests/extension/base/__init__.py, pandas/tests/extension/base/ops.py, pandas/tests/frame/test_operators.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-81
- Bug: pandas #81
- Buggy → fixed revision: `b529857` → `339edcdb7ecc6edc6fde1b7d1413dbb746d2bcca`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/test_integer.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/test_integer.py::TestCasting::test_astype_boolean`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/integer.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-82
- Bug: pandas #82
- Buggy → fixed revision: `6f395ad` → `e83a6bddac8c89b144dfe0783594dd332c5b3030`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/merge/test_merge.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/merge/test_merge.py::test_merge_datetime_upcast_dtype`
- Fix touches (file headers of bug_patch.txt): pandas/core/internals/concat.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-83
- Bug: pandas #83
- Buggy → fixed revision: `964400d` → `7ffcf9d6753e7de2c5318e8e0ecdc63586d502f3`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/test_concat.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/test_concat.py::test_concat_copy_index`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/api.py, pandas/core/reshape/concat.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-84
- Bug: pandas #84
- Buggy → fixed revision: `469b4b7` → `24d7c06130f9c2aeebedc26971b244ce076f7d0a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_reshape.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_reshape.py::TestDataFrameReshape::test_unstack_tuplename_in_multiindex`
  - `pandas/tests/frame/test_reshape.py::TestDataFrameReshape::test_unstack_mixed_type_name_in_multiindex`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/reshape.py, pandas/tests/series/test_analytics.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-85
- Bug: pandas #85
- Buggy → fixed revision: `f1aaf62` → `29edd119d31a9ee7d4f89e8c1dc8af96f0c19dce`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_apply.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_apply.py::test_apply_multi_level_name`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/multi.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-86
- Bug: pandas #86
- Buggy → fixed revision: `55cfabb` → `f792d8c50ee456aa8aa2ae406d8e6b8843f45614`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/test_pivot.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/test_pivot.py::TestPivotTable::test_pivot_columns_none_raise_error`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/pivot.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-87
- Bug: pandas #87
- Buggy → fixed revision: `641346c` → `a890239b7020dec714d9819b718d83f786bfda34`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/test_pivot.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/test_pivot.py::TestCrosstab::test_crosstab_both_tuple_names`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/pivot.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-88
- Bug: pandas #88
- Buggy → fixed revision: `698920f` → `586bcb16023ae870b0ad7769f6d9077903705486`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/test_pivot.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/test_pivot.py::TestPivotTable::test_pivot_table_multiindex_only`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/pivot.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-89
- Bug: pandas #89
- Buggy → fixed revision: `0dc317f` → `feaa5033b7810f7775fd4806c27b2f9f1e9b5051`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_reshape.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_reshape.py::test_unstacking_multi_index_df`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/reshape.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-90
- Bug: pandas #90
- Buggy → fixed revision: `a474a01` → `1c3d64bae7c07b5ae1be337e0ebd751385b7ce27`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/io/test_pickle.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/io/test_pickle.py::test_pickle_buffer_roundtrip`
  - `pandas/tests/io/test_pickle.py::test_pickle_generalurl_read`
- Fix touches (file headers of bug_patch.txt): pandas/_testing.py, pandas/io/pickle.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-91
- Bug: pandas #91
- Buggy → fixed revision: `5c12d4f` → `cb9a1c7d0319c34a97247973ca96af53ead8033a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/test_timedeltas.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/test_timedeltas.py::TestTimedeltaArray::test_searchsorted_invalid_types`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/timedeltas.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-92
- Bug: pandas #92
- Buggy → fixed revision: `f2b213c` → `511a2847f4330c54d079d04b3cac4febe0fe9915`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/methods/test_asof.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/methods/test_asof.py::TestFrameAsof::test_missing`
- Fix touches (file headers of bug_patch.txt): pandas/core/generic.py, pandas/core/indexes/period.py, pandas/core/resample.py, pandas/tests/indexes/period/test_period.py, pandas/tests/indexes/period/test_tools.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-93
- Bug: pandas #93
- Buggy → fixed revision: `425c2fb` → `bde25278ccf4fb2d751c5e99e24b2270e0d62ef7`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/period/test_indexing.py;
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/period/test_indexing.py::TestWhere::test_where_invalid_dtypes`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/datetimelike.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-94
- Bug: pandas #94
- Buggy → fixed revision: `8803056` → `613df15047887957f5964d2a6ce59ea20b0c4c91`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/datetimes/test_constructors.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/datetimes/test_constructors.py::TestDatetimeIndex::test_shallow_copy_inherits_array_freq`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/datetimelike.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-95
- Bug: pandas #95
- Buggy → fixed revision: `036dc88` → `c99dfea33612f44e97c2365f78c0ca6d5754a1bc`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arithmetic/test_period.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arithmetic/test_period.py::TestPeriodIndexComparisons::test_eq_integer_disallowed`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/period.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-96
- Bug: pandas #96
- Buggy → fixed revision: `5e488a0` → `6d67cf9f02dd22cc870fd407f569197512700203`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/datetimes/test_date_range.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/datetimes/test_date_range.py::test_date_range_with_custom_holidays`
- Fix touches (file headers of bug_patch.txt): pandas/tseries/offsets.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-97
- Bug: pandas #97
- Buggy → fixed revision: `f9e524c` → `6f690b088190581552e04c53288819472fdb2dbe`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/timedeltas/test_setops.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/timedeltas/test_setops.py::TestTimedeltaIndex::test_union_sort_false`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/timedeltas.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-98
- Bug: pandas #98
- Buggy → fixed revision: `8105a7e` → `09e4b780f09c5aa72bb2a6ae2832612f81dc047f`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/period/test_constructors.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/period/test_constructors.py::TestPeriodIndex::test_base_constructor_with_period_dtype`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/base.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-99
- Bug: pandas #99
- Buggy → fixed revision: `2b1b3da` → `b8043724c48890e86fda0265ad5b6ac3d31f1940`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/datetimes/test_tools.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/datetimes/test_tools.py::test_nullable_integer_to_datetime`
- Fix touches (file headers of bug_patch.txt): pandas/core/tools/datetimes.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-100
- Bug: pandas #100
- Buggy → fixed revision: `8806ed7` → `2b1b3da4c68fdaf9637d12706c5ba3de1a9b20de`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/methods/test_pct_change.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/methods/test_pct_change.py::test_pct_change_with_duplicated_indices`
- Fix touches (file headers of bug_patch.txt): pandas/core/generic.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-101
- Bug: pandas #101
- Buggy → fixed revision: `765d8db` → `27b713ba677869893552cbeff6bc98a5dd231950`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/dtypes/test_common.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/dtypes/test_common.py::test_astype_nansafe`
- Fix touches (file headers of bug_patch.txt): pandas/core/dtypes/cast.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-102
- Bug: pandas #102
- Buggy → fixed revision: `efaadd5` → `765d8db7eef1befef33f4c99d3e206d26e8444c8`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_constructors.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_constructors.py::TestDataFrameConstructorWithDatetimeTZ::test_from_2d_ndarray_with_dtype`
- Fix touches (file headers of bug_patch.txt): pandas/core/internals/construction.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-103
- Bug: pandas #103
- Buggy → fixed revision: `d1f82f7` → `19578e364fb47ce10dd14174cffc3ecfea1a58cd`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_transform.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_transform.py::test_pct_change`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/generic.py, pandas/core/groupby/groupby.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-104
- Bug: pandas #104
- Buggy → fixed revision: `f738581` → `8e9b3eee812b70197341c26c40200d8a1a77ed9c`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_function.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_function.py::test_groupby_quantile_with_arraylike_q_and_int_columns`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/groupby.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-105
- Bug: pandas #105
- Buggy → fixed revision: `7e6125a` → `cb5f9d1ff407f5ccef7c717e0c23bbd6ed96cf5f`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arithmetic/test_period.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arithmetic/test_period.py::TestPeriodIndexArithmetic::test_pi_add_offset_n_gt1`
  - `pandas/tests/arithmetic/test_period.py::TestPeriodIndexArithmetic::test_parr_add_sub_td64_nat`
  - `pandas/tests/arithmetic/test_period.py::TestPeriodIndexArithmetic::test_parr_add_sub_tdt64_nat_array`
- Fix touches (file headers of bug_patch.txt): pandas/core/frame.py, pandas/core/generic.py, pandas/tests/arithmetic/conftest.py, pandas/tests/extension/base/reshaping.py, pandas/tests/extension/json/test_json.py, pandas/tests/extension/test_numpy.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-106
- Bug: pandas #106
- Buggy → fixed revision: `114d552` → `e46026ff4669a30192b91e362ce8cdcbc9693870`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/multi/test_drop.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/multi/test_drop.py::test_drop_with_non_unique_datetime_index_and_invalid_keys`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/base.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-107
- Bug: pandas #107
- Buggy → fixed revision: `47ac4b3` → `fa4949f27ccfbc255bb8dbcd5ec5464b8663f1d2`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_combine_concat.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_combine_concat.py::TestDataFrameConcatCommon::test_append_timestamps_aware_or_naive`
- Fix touches (file headers of bug_patch.txt): pandas/core/frame.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-108
- Bug: pandas #108
- Buggy → fixed revision: `20e4c18` → `53a0dfd41a65a33dd7b0963734b24c749212e625`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/dtypes/cast/test_infer_dtype.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/dtypes/cast/test_infer_dtype.py::test_infer_from_interval`
- Fix touches (file headers of bug_patch.txt): pandas/core/dtypes/cast.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-109
- Bug: pandas #109
- Buggy → fixed revision: `8b39de1` → `68b3eb4f5a7fbc223accbbeddbf03ec8ea31af00`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/categorical/test_analytics.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/categorical/test_analytics.py::TestCategoricalAnalytics::test_min_max_ordered_empty`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/categorical.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-110
- Bug: pandas #110
- Buggy → fixed revision: `cceef8e` → `96bb151fe1a5b812ecab400adcd297d14fd0e0e4`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexing/test_categorical.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexing/test_categorical.py::TestCategoricalIndex::test_loc_with_non_string_categories`
  - `pandas/tests/indexing/test_categorical.py::TestCategoricalIndex::test_loc_slice`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/base.py, pandas/core/indexes/category.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-111
- Bug: pandas #111
- Buggy → fixed revision: `28715a7` → `27836e93dc3c9d55c60282ccb15c88c42a340d87`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexing/test_categorical.py;pandas/tests/indexing/test_floats.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexing/test_categorical.py::TestCategoricalIndex::test_loc_with_non_string_categories`
  - `pandas/tests/indexing/test_floats.py::TestFloatIndexers::test_scalar_non_numeric`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/base.py, pandas/core/indexes/category.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-112
- Bug: pandas #112
- Buggy → fixed revision: `ebbe2a2` → `8a354b7630f74739212725c38cbaa9b069191a88`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_analytics.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_analytics.py::TestDataFrameAnalytics::test_round_interval_category_columns`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/interval.py, pandas/tests/indexes/interval/test_indexing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-113
- Bug: pandas #113
- Buggy → fixed revision: `b164624` → `8705aad961dd227d38ff93a39697547b98109c9d`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/extension/test_integer.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/extension/test_integer.py::TestComparisonOps::test_compare_to_string`
  - `pandas/tests/extension/test_integer.py::TestComparisonOps::test_compare_to_int`
- Fix touches (file headers of bug_patch.txt): pandas/conftest.py, pandas/core/arrays/integer.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-114
- Bug: pandas #114
- Buggy → fixed revision: `8f0310a` → `9a222ea0300053ff46da984e3b3f68622ccba9c3`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/extension/decimal/test_decimal.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/extension/decimal/test_decimal.py::test_indexing_no_materialize`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/base.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-115
- Bug: pandas #115
- Buggy → fixed revision: `ed20822` → `386494d0dc851be9e86b1576f30fa8705df4d47b`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/series/test_missing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/series/test_missing.py::TestSeriesInterpolateData::test_interpolate_unsorted_index`
- Fix touches (file headers of bug_patch.txt): pandas/core/missing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-116
- Bug: pandas #116
- Buggy → fixed revision: `9333e3d` → `c4fa6a52f7737aecda08f6b0f2d6c27476298ae1`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/merge/test_merge_asof.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/merge/test_merge_asof.py::TestAsOfMerge::test_merge_index_column_tz`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/merge.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-117
- Bug: pandas #117
- Buggy → fixed revision: `fc100fe` → `f98d2b6587b74c9a640b062d94911b199d962119`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/series/test_analytics.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/series/test_analytics.py::TestSeriesAnalytics::test_count`
- Fix touches (file headers of bug_patch.txt): pandas/core/dtypes/missing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-118
- Bug: pandas #118
- Buggy → fixed revision: `6f1accd` → `76e39ebcf584042fab4f224a6bd2c903bb0c8aff`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/test_melt.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/test_melt.py::TestMelt::test_melt_mixed_int_str_id_vars`
  - `pandas/tests/reshape/test_melt.py::TestMelt::test_melt_mixed_int_str_value_vars`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/melt.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-119
- Bug: pandas #119
- Buggy → fixed revision: `3f69d62` → `e0bd4d5dd07cc481cb52de3cf3c7bf199cb2df07`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/test_pivot.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/test_pivot.py::TestPivotTable::test_margins_casted_to_float`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/pivot.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-120
- Bug: pandas #120
- Buggy → fixed revision: `2b0cac7` → `c5a1f9e2c373ced9ef2f02ab64d11eaa7b4248f2`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_categorical.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_categorical.py::test_series_groupby_on_2_categoricals_unobserved`
  - `pandas/tests/groupby/test_categorical.py::test_series_groupby_on_2_categoricals_unobserved_zeroes_or_nans`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/generic.py, pandas/core/groupby/groupby.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-121
- Bug: pandas #121
- Buggy → fixed revision: `ad4c4d5` → `958756af5cb40658e975a70d29089b68aea93040`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_replace.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_replace.py::TestDataFrameReplace::test_replace_replacer_dtype`
- Fix touches (file headers of bug_patch.txt): pandas/core/internals/blocks.py, pandas/core/internals/managers.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-122
- Bug: pandas #122
- Buggy → fixed revision: `07e6b9d` → `30059081e946a2020d08d49bf4fa7b771d10089a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/internals/test_internals.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/internals/test_internals.py::test_dataframe_not_equal`
- Fix touches (file headers of bug_patch.txt): pandas/core/internals/managers.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-123
- Bug: pandas #123
- Buggy → fixed revision: `b6d64d2` → `17fe9a467581ca39f44c89876ebd0d38b9ca77ea`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/test_numeric.py;pandas/tests/indexes/test_range.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/test_numeric.py::TestFloat64Index::test_invalid_dtype`
  - `pandas/tests/indexes/test_range.py::TestRangeIndex::test_constructor_same`
  - `pandas/tests/indexes/test_range.py::TestRangeIndex::test_constructor_range`
  - `pandas/tests/indexes/test_range.py::TestRangeIndex::test_constructor_corner`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/base.py, pandas/core/indexes/numeric.py, pandas/core/indexes/range.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-124
- Bug: pandas #124
- Buggy → fixed revision: `deceebe` → `5a0f7e9e03976020ba52a7473f90cb1c8a4354c0`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/test_strings.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/test_strings.py::TestStringMethods::test_empty_str_methods`
- Fix touches (file headers of bug_patch.txt): pandas/core/strings.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-125
- Bug: pandas #125
- Buggy → fixed revision: `e639af2` → `fb08ceeeeba2ba62f92b47d424b3ae83c20ed9db`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/categorical/test_algos.py;pandas/tests/frame/test_replace.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/categorical/test_algos.py::test_replace`
  - `pandas/tests/frame/test_replace.py::TestDataFrameReplace::test_categorical_replace_with_dict`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/categorical.py, pandas/core/internals/blocks.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-126
- Bug: pandas #126
- Buggy → fixed revision: `29be383` → `e639af2afd18b90ab9063df9c1927ae1f357a418`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_combine_concat.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_combine_concat.py::TestDataFrameConcatCommon::test_append_empty_list`
- Fix touches (file headers of bug_patch.txt): pandas/core/frame.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-127
- Bug: pandas #127
- Buggy → fixed revision: `f7d6b58` → `710d82c0d393c9031e469ec0371660d8187b7dc3`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/series/test_timeseries.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/series/test_timeseries.py::TestTimeSeries::test_pct_change_with_duplicate_axis`
- Fix touches (file headers of bug_patch.txt): pandas/core/generic.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-128
- Bug: pandas #128
- Buggy → fixed revision: `794a1c2` → `112e6b8d054f9adc1303138533ed6506975f94db`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/io/json/test_readlines.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/io/json/test_readlines.py::test_readjson_unicode`
- Fix touches (file headers of bug_patch.txt): pandas/io/json/_json.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-129
- Bug: pandas #129
- Buggy → fixed revision: `5b580fb` → `82c9547ddcaf2fd70e00f1368731f14a03bbac88`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arithmetic/test_timedelta64.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arithmetic/test_timedelta64.py::TestTimedeltaArraylikeAddSubOps::test_td64arr_add_sub_datetimelike_scalar`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/datetimelike.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-130
- Bug: pandas #130
- Buggy → fixed revision: `7adc14a` → `8efc717e4652e1e4bfbc4455da1d40eb676eed91`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_value_counts.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_value_counts.py::test_series_groupby_value_counts_with_grouper`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/ops.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-131
- Bug: pandas #131
- Buggy → fixed revision: `73745be` → `bf5848f111c92fc5c6c11a93a3bc2480f138f1b1`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/series/test_datetime_values.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/series/test_datetime_values.py::TestSeriesDatetimeValues::test_dt_tz_localize_categorical`
  - `pandas/tests/series/test_datetime_values.py::TestSeriesDatetimeValues::test_dt_tz_convert_categorical`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/accessors.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-132
- Bug: pandas #132
- Buggy → fixed revision: `221c8a7` → `bd8f07fb29d2ac819f4c8e8e1b8e6d40f8b0f40c`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reductions/test_reductions.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reductions/test_reductions.py::TestIndexReductions::test_timedelta_ops`
  - `pandas/tests/reductions/test_reductions.py::TestSeriesReductions::test_ops_consistency_on_empty`
- Fix touches (file headers of bug_patch.txt): pandas/core/nanops.py, pandas/core/series.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-133
- Bug: pandas #133
- Buggy → fixed revision: `343544d` → `c983d52e3a3a8a191359814417f375b1dc8b04c1`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_missing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_missing.py::TestDataFrameInterpolate::test_interp_axis_names`
- Fix touches (file headers of bug_patch.txt): pandas/core/generic.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-134
- Bug: pandas #134
- Buggy → fixed revision: `da1401b` → `b1eb97bdfe17f477600eef19e82d65480457bbf5`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/tseries/holiday/test_calendar.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/tseries/holiday/test_calendar.py::test_calendar_2031`
- Fix touches (file headers of bug_patch.txt): pandas/tests/groupby/test_categorical.py, pandas/tseries/holiday.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-135
- Bug: pandas #135
- Buggy → fixed revision: `0df22b6` → `f41219179de69fed5c2a4b7df821394af1aa6559`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/extension/decimal/test_decimal.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/extension/decimal/test_decimal.py::test_groupby_agg`
  - `pandas/tests/extension/decimal/test_decimal.py::test_groupby_agg_ea_method`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/ops.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-136
- Bug: pandas #136
- Buggy → fixed revision: `3954fa7` → `6241b9d3b3b8fd688cf32e45539719f1b9ec25c1`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/merge/test_merge_asof.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/merge/test_merge_asof.py::TestAsOfMerge::test_int_type_tolerance`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/merge.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-137
- Bug: pandas #137
- Buggy → fixed revision: `a1b2c4b` → `48f1a67469c91c38e78ebb2648061fe73dd79e6b`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/extension/test_categorical.py;pandas/tests/reshape/merge/test_merge.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/extension/test_categorical.py::TestCasting::test_cast_category_to_extension_dtype`
  - `pandas/tests/reshape/merge/test_merge.py::test_merge_on_cat_and_ext_array`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/categorical.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-138
- Bug: pandas #138
- Buggy → fixed revision: `3dcbec5` → `c59c2df94e5563819a824f49fa6f55636bdb4445`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/test_qcut.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/test_qcut.py::test_qcut_bool_coercion_to_int`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/tile.py, pandas/tests/reshape/test_cut.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-139
- Bug: pandas #139
- Buggy → fixed revision: `7705cd2` → `0ffdbe36f0df732f2700cda4a84be758084ff901`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_categorical.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_categorical.py::test_preserve_categories`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/grouper.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-140
- Bug: pandas #140
- Buggy → fixed revision: `3b19e1d` → `4375daffeed16531bae3fdaf85324b590d1dcb59`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_apply.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_apply.py::test_apply_datetime_issue`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/generic.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-141
- Bug: pandas #141
- Buggy → fixed revision: `b298696` → `411dd249e755d7e281603fe3e0ab9e0e48383df9`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/test_range.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/test_range.py::TestRangeIndex::test_get_indexer_decreasing`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/range.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-142
- Bug: pandas #142
- Buggy → fixed revision: `7721f31` → `65815e6f33e25991e3d40a53c581ffb3c7daf70f`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/series/test_analytics.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/series/test_analytics.py::TestSeriesAnalytics::test_bool_diff`
- Fix touches (file headers of bug_patch.txt): pandas/core/algorithms.py, pandas/tests/series/test_timeseries.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-143
- Bug: pandas #143
- Buggy → fixed revision: `c13c13b` → `df918becf698741861da0e9b7e810d477b0eb194`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_indexing.py;pandas/tests/indexes/test_range.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_indexing.py::TestDataFrameIndexing::test_reindex_limit`
  - `pandas/tests/indexes/test_range.py::TestRangeIndex::test_get_indexer_limit`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/range.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-144
- Bug: pandas #144
- Buggy → fixed revision: `b106108` → `ffe6cfdbf82d663c3f77567bde11f1666de1df38`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/plotting/test_series.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/plotting/test_series.py::TestSeriesPlots::test_xtick_barPlot`
- Fix touches (file headers of bug_patch.txt): pandas/plotting/_matplotlib/core.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-145
- Bug: pandas #145
- Buggy → fixed revision: `3bd222d` → `f08a1e62e31fc11e7e5bd7bec72b7e6d86473423`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_arithmetic.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_arithmetic.py::TestFrameArithmetic::test_td64_op_nat_casting`
- Fix touches (file headers of bug_patch.txt): pandas/core/ops/__init__.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-146
- Bug: pandas #146
- Buggy → fixed revision: `5ebb1e4` → `74cba561ece511e24abb5145225bf98a929ca6c9`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/dtypes/test_missing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/dtypes/test_missing.py::test_array_equivalent_tzawareness`
- Fix touches (file headers of bug_patch.txt): pandas/core/dtypes/missing.py, pandas/core/indexes/base.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-147
- Bug: pandas #147
- Buggy → fixed revision: `6acfc75` → `773f341c8cc5a481a5a222508718034457ed1ebc`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/dtypes/test_dtypes.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/dtypes/test_dtypes.py::TestDatetimeTZDtype::test_construct_from_string_raises`
- Fix touches (file headers of bug_patch.txt): pandas/core/dtypes/dtypes.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-148
- Bug: pandas #148
- Buggy → fixed revision: `4ac7f9d` → `95edcf1cbee630e42daca0404c44d8128ea156fb`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_apply.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_apply.py::TestDataFrameApply::test_apply_funcs_over_empty`
  - `pandas/tests/frame/test_apply.py::TestDataFrameApply::test_nunique_empty`
- Fix touches (file headers of bug_patch.txt): pandas/core/apply.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-149
- Bug: pandas #149
- Buggy → fixed revision: `0d69d91` → `fa1364d1299a53093bc704f9c34c595b602a568b`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/io/test_gcs.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/io/test_gcs.py::test_to_parquet_gcs_new_file`
- Fix touches (file headers of bug_patch.txt): pandas/io/parquet.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-150
- Bug: pandas #150
- Buggy → fixed revision: `54e9b75` → `d38627b5889db3f663cad339fe8f995af823b76b`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/dtypes/test_missing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/dtypes/test_missing.py::test_array_equivalent_nested`
- Fix touches (file headers of bug_patch.txt): pandas/core/dtypes/missing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-151
- Bug: pandas #151
- Buggy → fixed revision: `6110608` → `5a227a410c520ceec2d94369a44e2ab774a40dc3`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arrays/test_numpy.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arrays/test_numpy.py::test_setitem_object_typecode`
  - `pandas/tests/arrays/test_numpy.py::test_setitem_no_coercion`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/numpy_.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-152
- Bug: pandas #152
- Buggy → fixed revision: `eb8cce0` → `f61deb962ac0853595a43ad024c482b018d1792b`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/series/test_combine_concat.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/series/test_combine_concat.py::TestSeriesCombine::test_append_tuples`
- Fix touches (file headers of bug_patch.txt): pandas/core/series.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-153
- Bug: pandas #153
- Buggy → fixed revision: `ae22b80` → `0c0a0cfbadcf01864d499599712edc9022eea12e`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/io/formats/test_to_csv.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/io/formats/test_to_csv.py::TestToCSV::test_to_csv_na_rep_long_string`
- Fix touches (file headers of bug_patch.txt): pandas/core/internals/blocks.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-154
- Bug: pandas #154
- Buggy → fixed revision: `3f5b5c4` → `e0c63b4cfaa821dfe310f4a8a1f84929ced5f5bd`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_groupby.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_groupby.py::test_shift_bfill_ffill_tz`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/groupby.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-155
- Bug: pandas #155
- Buggy → fixed revision: `4252ab7` → `0bde7cedf46209a9fd4fa8c7f9fbce8b49aa78cd`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/window/test_rolling.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/window/test_rolling.py::TestRolling::test_rolling_datetime`
- Fix touches (file headers of bug_patch.txt): pandas/core/window/rolling.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-156
- Bug: pandas #156
- Buggy → fixed revision: `42d6ee7` → `05cc95971e56b503d4df9911a44cd60a7b74cc79`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/sparse/frame/test_frame.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/sparse/frame/test_frame.py::TestSparseDataFrameArithmetic::test_add_series_retains_dtype`
- Fix touches (file headers of bug_patch.txt): pandas/core/sparse/frame.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-157
- Bug: pandas #157
- Buggy → fixed revision: `b1c871c` → `def01cf7bbb5ef8c9bf2e19737ea918e6a76a143`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/merge/test_merge_asof.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/merge/test_merge_asof.py::TestAsOfMerge::test_timedelta_tolerance_nearest`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/merge.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-158
- Bug: pandas #158
- Buggy → fixed revision: `a76df79` → `b1c871ce4b5e76b3cffe1ebd4216d36379872352`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/series/test_alter_axes.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/series/test_alter_axes.py::TestSeriesAlterAxes::test_rename_with_custom_indexer`
  - `pandas/tests/series/test_alter_axes.py::TestSeriesAlterAxes::test_rename_with_custom_indexer_inplace`
- Fix touches (file headers of bug_patch.txt): pandas/core/series.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-159
- Bug: pandas #159
- Buggy → fixed revision: `e55b698` → `62ab439b168d972546e06d329916c6be7ddd1288`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arithmetic/test_numeric.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arithmetic/test_numeric.py::test_fill_value_inf_masking`
  - `pandas/tests/arithmetic/test_numeric.py::test_dataframe_div_silenced`
- Fix touches (file headers of bug_patch.txt): pandas/core/frame.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-160
- Bug: pandas #160
- Buggy → fixed revision: `489d1ff` → `fb62fcf91c874e9c24fa83693c4e6e613f35f864`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/test_expressions.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/test_expressions.py::TestExpressions::test_frame_series_axis`
- Fix touches (file headers of bug_patch.txt): pandas/core/computation/expressions.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-161
- Bug: pandas #161
- Buggy → fixed revision: `a818281` → `ca5198a6daa7757e398112a17ccadc9e7d078d96`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/series/test_missing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/series/test_missing.py::TestSeriesMissingData::test_fillna_categorical_with_new_categories`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/categorical.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-162
- Bug: pandas #162
- Buggy → fixed revision: `341043d` → `640d9e1f5fe8ab64d1f6496b8216c28185e53225`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/reshape/test_pivot.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/reshape/test_pivot.py::TestCrosstab::test_margin_normalize`
- Fix touches (file headers of bug_patch.txt): pandas/core/reshape/pivot.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-163
- Bug: pandas #163
- Buggy → fixed revision: `61819ab` → `f669f94a186ea444cc771985a915e90eecf218a9`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/window/test_rolling.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/window/test_rolling.py::TestRolling::test_readonly_array`
- Fix touches (file headers of bug_patch.txt): pandas/core/window.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-164
- Bug: pandas #164
- Buggy → fixed revision: `ac69333` → `61819aba14dd7b3996336aaed84d07cd936d92b5`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/datetimes/test_tools.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/datetimes/test_tools.py::TestToDatetimeMisc::test_to_datetime_dta_tz`
- Fix touches (file headers of bug_patch.txt): pandas/core/tools/datetimes.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-165
- Bug: pandas #165
- Buggy → fixed revision: `9fe8a0f` → `9b1c005142fed227081dd454eab1a414168d458e`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/arithmetic/test_datetime64.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/arithmetic/test_datetime64.py::TestDatetimeIndexArithmetic::test_dta_add_sub_index`
- Fix touches (file headers of bug_patch.txt): pandas/core/arrays/datetimelike.py, pandas/tests/arithmetic/test_period.py, pandas/tests/arithmetic/test_timedelta64.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-166
- Bug: pandas #166
- Buggy → fixed revision: `4056ded` → `d44fb07063e9a8bd8a209ddce35b40d8a56c8d02`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_join.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_join.py::test_suppress_future_warning_with_sort_kw`
- Fix touches (file headers of bug_patch.txt): pandas/core/frame.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-167
- Bug: pandas #167
- Buggy → fixed revision: `6af6d51` → `226398224d260d908a1f3d0f23c16fa9ffc8f9b0`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/indexes/datetimes/test_partial_slicing.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/indexes/datetimes/test_partial_slicing.py::TestSlicing::test_slice_reduce_to_series`
- Fix touches (file headers of bug_patch.txt): pandas/core/indexes/base.py, pandas/core/indexes/datetimes.py, pandas/core/indexes/period.py, pandas/core/indexing.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-168
- Bug: pandas #168
- Buggy → fixed revision: `2de4fbb` → `1fa1ad91b29c5474cbb86cbcbcdcd50537cad0ae`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/groupby/test_groupby.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/groupby/test_groupby.py::test_groupby_axis_1`
- Fix touches (file headers of bug_patch.txt): pandas/core/groupby/grouper.py
- What broke / the fix, in words: not in the dataset metadata

## pandas-169
- Bug: pandas #169
- Buggy → fixed revision: `4d9016e` → `01babb590cb15ef5c6e9ad890ea580a5112e6999`
- Python version (bug.info): 3.8.3
- Test file (bug.info): pandas/tests/frame/test_quantile.py
- Triggering test(s) (run_test.sh):
  - `pandas/tests/frame/test_quantile.py::TestDataFrameQuantile::test_quantile_empty_no_columns`
- Fix touches (file headers of bug_patch.txt): pandas/core/frame.py
- What broke / the fix, in words: not in the dataset metadata
