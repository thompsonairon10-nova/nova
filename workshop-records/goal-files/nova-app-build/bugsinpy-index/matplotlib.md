# matplotlib — BugsInPy entries

Project: matplotlib · Upstream: https://github.com/matplotlib/matplotlib · Bugs in this file: 30
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## matplotlib-1
- Bug: matplotlib #1
- Buggy → fixed revision: `c404d1f716e8aaefd4d7371ff49673e9c1f7f07c` → `5324adaec6a7fd3d78dea7b28451d5f6e95392a6`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_bbox_tight.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_bbox_tight.py::test_noop_tight_bbox`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/backend_bases.py, lib/matplotlib/figure.py, lib/matplotlib/tight_layout.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-2
- Bug: matplotlib #2
- Buggy → fixed revision: `2a3707d9c3472b1a010492322b6946388d4989ae` → `d86cc2bab8183fd3288ed474e4dfd33e0f018908`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::TestScatter::test_scatter_unfilled`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axes/_axes.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-3
- Bug: matplotlib #3
- Buggy → fixed revision: `5e046f72ae82788788c7e9b9354b87b131891cd8` → `2a3707d9c3472b1a010492322b6946388d4989ae`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_marker.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_marker.py::test_marker_fillstyle`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/markers.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-4
- Bug: matplotlib #4
- Buggy → fixed revision: `793c6b05381231371267b44b107726f3878e14f2` → `fafa132484872141431a5be3727eab1d8b3c7b82`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_vlines_default`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axes/_axes.py, lib/matplotlib/pyplot.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-5
- Bug: matplotlib #5
- Buggy → fixed revision: `49593b73854e10ace8f3c05343220328def6a328` → `66289c4f1895b8c65ca92a03d92f6b1cfa552267`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::TestScatter::test_scatter_linewidths`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axes/_axes.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-6
- Bug: matplotlib #6
- Buggy → fixed revision: `fb9e72309aeefb51d1a56ecbdb1e7399d105ff06` → `d84f4a7ac8d43d1288cb8ce11ab60ae557306b7e`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::TestScatter::test_scatter_single_color_c`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axes/_axes.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-7
- Bug: matplotlib #7
- Buggy → fixed revision: `969513e2a5227331a2eb9e4bc4ba8448a0f9831d` → `ac400b51bb31b91920ee9aae02a0606a67983a8f`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_colors.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_colors.py::test_light_source_shading_empty_mask`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/colors.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-8
- Bug: matplotlib #8
- Buggy → fixed revision: `54bd6f19b23dc940a4d572583c449613b6b1ae3c` → `2f41868de465b86d2fc357f7ed58ff323d58030f`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_unautoscaley;pytest`
  - `lib/matplotlib/tests/test_axes.py::test_unautoscalex`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axes/_base.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-9
- Bug: matplotlib #9
- Buggy → fixed revision: `8673167d4c44dc2ede02fedd718dadf7f88e102d` → `c01f9d3eff9b6239446c1bb2d205eccd69054aeb`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_polar.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_polar.py::test_polar_invertedylim_rorigin`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/projections/polar.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-10
- Bug: matplotlib #10
- Buggy → fixed revision: `b31d64ce3910e8d297d8300690e459587f77181f` → `1986da3968ee76c6bce8f4c04aed80e23bd4ecfa`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_offset_text_visible`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axis.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-11
- Bug: matplotlib #11
- Buggy → fixed revision: `f8459a513c3f67447ceb1a07c29760d504517ff2` → `af745264376a10782bd0d8b96d255f958c2950f3`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_text.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_text.py::test_non_default_dpi`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/text.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-12
- Bug: matplotlib #12
- Buggy → fixed revision: `e92685a26442bfced06067934f34c104487583a8` → `382be60aec3e6ebbf92f3d5792ba059bf3cfe6cf`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_lines_with_colors`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axes/_axes.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-13
- Bug: matplotlib #13
- Buggy → fixed revision: `2c845db9d961ddea6e072c3e6dbb0bec823ac25e` → `eb4b15b47a4d019f0e9edb2fb0587aebc2dbd8e8`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_path.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_path.py::test_make_compound_path_stops`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/path.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-14
- Bug: matplotlib #14
- Buggy → fixed revision: `dbc35a9d625e162445f864b9f463c9961888e901` → `c986a12b6d0d0d44f5a87f7cd4408f38040e2537`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_text.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_text.py::test_fontproperties_kwarg_precedence`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/text.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-15
- Bug: matplotlib #15
- Buggy → fixed revision: `6a8e39f4eba28e99d7b1dd454b001b987dd0bbca` → `c7df5d2770030fe4588a0fc1ab4449a689554dfc`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_colors.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_colors.py::test_SymLogNorm`
- Fix touches (file headers of bug_patch.txt): examples/userdemo/colormap_normalizations.py, examples/userdemo/colormap_normalizations_symlognorm.py, lib/matplotlib/colors.py, tutorials/colors/colormapnorms.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-16
- Bug: matplotlib #16
- Buggy → fixed revision: `89ff308306bafac22647c050a42141f040210216` → `5d99e151be80bcb0b3b6d081fd3038330f573d94`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_colorbar.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_colorbar.py::test_colorbar_int`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/transforms.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-17
- Bug: matplotlib #17
- Buggy → fixed revision: `58c66982d98851c56b045137ced803fd62c6c5e8` → `05a5db0fec2eced55076736f0b9520641b279ad6`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_colorbar.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_colorbar.py::test_colorbar_int`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/transforms.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-18
- Bug: matplotlib #18
- Buggy → fixed revision: `7d958c63f4fbcd8a28df666d738400b251f89af7` → `47479b04b6718a65ebaac094db106d44b40da509`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_polar_no_data`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/projections/polar.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-19
- Bug: matplotlib #19
- Buggy → fixed revision: `47cfa35fc01af26498f493affcd8cb42b8fb2fc8` → `670d5614e884be8013cf5dbb2160b4d33314d771`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_polar_no_data`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/projections/polar.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-20
- Bug: matplotlib #20
- Buggy → fixed revision: `805f451b7122d1ef595c7a01592bb2f500aed41f` → `5375487ab28c877c8008c5a178e0b81a6e267957`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_invisible_axes`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/_constrained_layout.py, lib/matplotlib/backend_bases.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-21
- Bug: matplotlib #21
- Buggy → fixed revision: `e240493a899ac05cb992cdb88f5487386586090e` → `6fceb054369445d0b20d2864957e8bcfd8d2cb87`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_boxplot_marker_behavior`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axes/_axes.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-22
- Bug: matplotlib #22
- Buggy → fixed revision: `a87cd8a4c43688137155accdc57ed64fb95e2d40` → `2349d826a170a10510d1ee8be02eaff51f7ee89f`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_hist_datetime_datasets_bins`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axes/_axes.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-23
- Bug: matplotlib #23
- Buggy → fixed revision: `bb6a4af984778dbac55c8391ae29fa2b5b201361` → `418a1adf597b4d7759dcd64b864bd64cc1b507f4`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_aspect_nonlinear_adjustable_datalim`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axes/_base.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-24
- Bug: matplotlib #24
- Buggy → fixed revision: `9a5473dbac05f3d6773b42c8e16d58a7dc3159b8` → `407a9fe71a4c0a8ba4914b8f54f21d32d6dd2d74`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_set_ticks_inverted`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axis.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-25
- Bug: matplotlib #25
- Buggy → fixed revision: `9a5473dbac05f3d6773b42c8e16d58a7dc3159b8` → `184225bc5639fbd2f29c1253602806a8b6462d9f`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_collections.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_collections.py::test_EventCollection_nosort`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/collections.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-26
- Bug: matplotlib #26
- Buggy → fixed revision: `04d9d28b820af0b4df230a3c67314ed5b0af8fdd` → `557375ff91f64c1b827f6014da2d369513a69316`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_set_ticks_inverted`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axis.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-27
- Bug: matplotlib #27
- Buggy → fixed revision: `11269123d516cda369764a081ddfb8c1a10ddc53` → `02f25d60139b160fd9b321802b4a2f6c6f3f8672`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_colorbar.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_colorbar.py::test_colorbar_label`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/colorbar.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-28
- Bug: matplotlib #28
- Buggy → fixed revision: `896fb8140a600341ebb5eaa4191584f23df2d2a0` → `94ac78a47cfaed9a09e5fd8295b88e8248b67f55`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_log_scales_invalid`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axes/_base.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-29
- Bug: matplotlib #29
- Buggy → fixed revision: `cdf9e30e4f3fb7747b178ee9c3849dfdebee7bd0` → `fc51b411ba5d0984544ecff97e0a28ea4b6a6d03`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_axes.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_axes.py::test_inverted_cla`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/axis.py
- What broke / the fix, in words: not in the dataset metadata

## matplotlib-30
- Bug: matplotlib #30
- Buggy → fixed revision: `3b26ee6f6b31bc0cca4be0407dbb40f44756030d` → `d4de838fe7b38abb02f061540fd93962cc063fc4`
- Python version (bug.info): 3.8.1
- Test file (bug.info): lib/matplotlib/tests/test_colors.py
- Triggering test(s) (run_test.sh):
  - `lib/matplotlib/tests/test_colors.py::test_makeMappingArray`
- Fix touches (file headers of bug_patch.txt): lib/matplotlib/colors.py
- What broke / the fix, in words: not in the dataset metadata
