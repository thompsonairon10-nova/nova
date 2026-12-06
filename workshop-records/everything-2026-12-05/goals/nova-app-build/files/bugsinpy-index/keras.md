# keras — BugsInPy entries

Project: keras · Upstream: https://github.com/keras-team/keras · Bugs in this file: 45
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## keras-1
- Bug: keras #1
- Buggy → fixed revision: `331d5b0102ab0cc79cece1f03cc551d8105db3c9` → `8e23a3ec47a2ccbf6cdd222a80886c6b9f17264f`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/initializers_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/initializers_test.py::test_statefulness`
- Fix touches (file headers of bug_patch.txt): keras/backend/tensorflow_backend.py, keras/backend/theano_backend.py, keras/initializers.py, tests/keras/backend/backend_test.py
- What broke / the fix, in words: not in the dataset metadata

## keras-2
- Bug: keras #2
- Buggy → fixed revision: `2f55055a9f053b35fa721d3eb75dd07ea5a5f1e3` → `c24d16af155e20976bdf61e468ba760408e676ff`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/backend/backend_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/backend/backend_test.py::TestBackend::test_in_top_k`
- Fix touches (file headers of bug_patch.txt): keras/backend/numpy_backend.py
- What broke / the fix, in words: not in the dataset metadata

## keras-3
- Bug: keras #3
- Buggy → fixed revision: `c0d1709cbae3d05efc6dd224230012bc120be8e5` → `c13d2723d01212d09dfdda39b0ad439803ec9230`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/test_sequential_model.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/test_sequential_model.py::test_clone_functional_model_with_multi_outputs`
- Fix touches (file headers of bug_patch.txt): keras/models.py
- What broke / the fix, in words: not in the dataset metadata

## keras-4
- Bug: keras #4
- Buggy → fixed revision: `b0bfd5201da2bfced84028bcc5bda05bdfd75af7` → `4185cbb50bfcae9cc30b0fc7b67e81d67a50a8ac`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/optimizers_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/optimizers_test.py::test_tfoptimizer_pass_correct_named_params_to_native_tensorflow_optimizer`
- Fix touches (file headers of bug_patch.txt): keras/optimizers.py
- What broke / the fix, in words: not in the dataset metadata

## keras-5
- Bug: keras #5
- Buggy → fixed revision: `b847b4601d608050bab6eccd049fce28b7bf1b1f` → `e11c48d9ce3ee47bb8a966549b14cbd5b10ee70d`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/utils/data_utils_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/utils/data_utils_test.py::test_data_utils`
- Fix touches (file headers of bug_patch.txt): keras/utils/data_utils.py
- What broke / the fix, in words: not in the dataset metadata

## keras-6
- Bug: keras #6
- Buggy → fixed revision: `88af7d0c97497b5c3a198ee9416b2accfbc72c36` → `4b54657ab4806b0aaef8f8eeb973edb83c3d3483`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/test_loss_masking.py
- Triggering test(s) (run_test.sh):
  - `tests/test_loss_masking.py::test_masking_is_all_zeros`
- Fix touches (file headers of bug_patch.txt): keras/engine/training_utils.py
- What broke / the fix, in words: not in the dataset metadata

## keras-7
- Bug: keras #7
- Buggy → fixed revision: `26b620fb37c885d60183f83abc744f43775ce75a` → `c05ef1fd95a6024155ab59656fef8dac5a45c335`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/wrappers/scikit_learn_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/wrappers/scikit_learn_test.py::test_regression_predict_shape_correct_num_test_1`
- Fix touches (file headers of bug_patch.txt): keras/wrappers/scikit_learn.py
- What broke / the fix, in words: not in the dataset metadata

## keras-8
- Bug: keras #8
- Buggy → fixed revision: `87540a2a2f42e00c4a2ca7ca35d19f96e62e6cb0` → `d78c982b326adeed6ac25200dc6892ff8f518ca6`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/engine/test_topology.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/engine/test_topology.py::test_layer_sharing_at_heterogeneous_depth_order`
- Fix touches (file headers of bug_patch.txt): keras/engine/network.py
- What broke / the fix, in words: not in the dataset metadata

## keras-9
- Bug: keras #9
- Buggy → fixed revision: `0cd3b07eb5de1aaaad84d1ff7f7c2ed7dab4b23c` → `0505393746d56ddacc34bb1c016dba79429c9ac9`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/test_doc_auto_generation.py
- Triggering test(s) (run_test.sh):
  - `tests/test_doc_auto_generation.py::test_doc_lists[docs_descriptor1]`
- Fix touches (file headers of bug_patch.txt): docs/autogen.py
- What broke / the fix, in words: not in the dataset metadata

## keras-10
- Bug: keras #10
- Buggy → fixed revision: `8f41e41eda6e8ea96403cae5798a5a89c8bb5605` → `c1c4afe60b1355a6c0e83577791a0423f37a3324`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/engine/test_training.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/engine/test_training.py::test_sample_weights`
- Fix touches (file headers of bug_patch.txt): keras/engine/training_utils.py
- What broke / the fix, in words: not in the dataset metadata

## keras-11
- Bug: keras #11
- Buggy → fixed revision: `36b9e4c055f32718a036cabaf767325b010c7485` → `d6b5c5ebb410e3366c9d7aca41977a60134bfe10`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/integration_tests/test_image_data_tasks.py
- Triggering test(s) (run_test.sh):
  - `tests/integration_tests/test_image_data_tasks.py::test_image_data_generator_training`
- Fix touches (file headers of bug_patch.txt): keras/engine/training_generator.py, keras/engine/training_utils.py, keras/utils/data_utils.py, tests/keras/utils/data_utils_test.py, tests/test_multiprocessing.py
- What broke / the fix, in words: not in the dataset metadata

## keras-12
- Bug: keras #12
- Buggy → fixed revision: `6dff721a3a8755356b2e89d02ef63ad8ab38ec95` → `6dff721a3a8755356b2e89d02ef63ad8ab38ec95`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/metrics_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/metrics_test.py::test_sparse_categorical_accuracy_correctness[shape1]`
  - `tests/keras/metrics_test.py::test_sparse_categorical_accuracy_correctness[shape2]`
- Fix touches (file headers of bug_patch.txt): not in the dataset metadata
- What broke / the fix, in words: not in the dataset metadata

## keras-13
- Bug: keras #13
- Buggy → fixed revision: `2bfd1f2c950df5fc3f40b903c1966f1b0a48bee4` → `a07253d8269e1b750f0a64767cc9a07da8a3b7ea`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/engine/test_training.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/engine/test_training.py::test_model_methods`
- Fix touches (file headers of bug_patch.txt): keras/engine/training_generator.py
- What broke / the fix, in words: not in the dataset metadata

## keras-14
- Bug: keras #14
- Buggy → fixed revision: `98465b85d020f1326bcef7632f1261a9a7a84e92` → `02bc5010a04bb11c8e91835cc9775c8149dec754`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/metrics_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/metrics_test.py::test_sparse_top_k_categorical_accuracy[y_pred1-y_true1]`
- Fix touches (file headers of bug_patch.txt): keras/metrics.py
- What broke / the fix, in words: not in the dataset metadata

## keras-15
- Bug: keras #15
- Buggy → fixed revision: `5b6243485acc20cc36f2db4f258512c332d691ec` → `f60313e29657b2afb6a02f28dba5936bc0dd09e6`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/test_callbacks.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/test_callbacks.py::test_CSVLogger`
- Fix touches (file headers of bug_patch.txt): keras/callbacks.py
- What broke / the fix, in words: not in the dataset metadata

## keras-16
- Bug: keras #16
- Buggy → fixed revision: `514aca20c6f076a86819d7180f36c3b2e8bcc33b` → `fe38f9dfc8c732a77ac03507b63c79b1d2acfba2`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/test_sequential_model.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/test_sequential_model.py::test_sequential`
  - `tests/keras/test_sequential_model.py::test_sequential_deferred_build`
- Fix touches (file headers of bug_patch.txt): keras/engine/sequential.py
- What broke / the fix, in words: not in the dataset metadata

## keras-17
- Bug: keras #17
- Buggy → fixed revision: `c913b6da92f6ab9a3f4c897caa4085e782a14680` → `5a6af4bc6d44e9adbc2a21804bfcd18c4ce849ef`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/metrics_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/metrics_test.py::test_sparse_categorical_accuracy_correctness`
- Fix touches (file headers of bug_patch.txt): keras/metrics.py
- What broke / the fix, in words: not in the dataset metadata

## keras-18
- Bug: keras #18
- Buggy → fixed revision: `9400be98783135a1d42dd238f4e6c3aa048eceea` → `244546c2fe5165b6770eb456afd5fac8878473c5`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/backend/backend_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/backend/backend_test.py::TestBackend::test_function_tf_run_options_with_run_metadata`
- Fix touches (file headers of bug_patch.txt): keras/backend/tensorflow_backend.py
- What broke / the fix, in words: not in the dataset metadata

## keras-19
- Bug: keras #19
- Buggy → fixed revision: `f9210387088fe91b5bc8999cf0cb41a0fe9eacf6` → `66f8cc7ac4942f7f9fe0164a2a854a6264b87735`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/layers/recurrent_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/layers/recurrent_test.py::test_inconsistent_output_state_size`
  - `tests/keras/layers/recurrent_test.py::test_minimal_rnn_cell_non_layer_multiple_states`
- Fix touches (file headers of bug_patch.txt): keras/backend/cntk_backend.py, keras/layers/recurrent.py
- What broke / the fix, in words: not in the dataset metadata

## keras-20
- Bug: keras #20
- Buggy → fixed revision: `76da5f0a21ca98e4bf6706e182fb825243e76204` → `6dd087ab73b09e449144ff17450cc14f981b9ac2`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/layers/convolutional_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/layers/convolutional_test.py::test_conv2d_transpose_dilation`
- Fix touches (file headers of bug_patch.txt): keras/backend/cntk_backend.py, keras/backend/tensorflow_backend.py, keras/backend/theano_backend.py, keras/layers/convolutional.py, keras/utils/conv_utils.py
- What broke / the fix, in words: not in the dataset metadata

## keras-21
- Bug: keras #21
- Buggy → fixed revision: `c7b7328cc99fd5d7c298e57c6020043451d89a61` → `1fc585adb57f20a2acf69f0cd08b731259b8d2f8`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/test_callbacks.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/test_callbacks.py::test_EarlyStopping_final_weights_when_restoring_model_weights`
- Fix touches (file headers of bug_patch.txt): keras/callbacks.py
- What broke / the fix, in words: not in the dataset metadata

## keras-22
- Bug: keras #22
- Buggy → fixed revision: `54386efa549f850dff13f79fc3af67799a4e5d4f` → `ee02d256611b17d11e37b86bd4f618d7f2a37d84`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/layers/core_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/layers/core_test.py::test_sequential_as_downstream_of_masking_layer`
- Fix touches (file headers of bug_patch.txt): keras/engine/input_layer.py
- What broke / the fix, in words: not in the dataset metadata

## keras-23
- Bug: keras #23
- Buggy → fixed revision: `3dcd9c767ce6875fc8b69c74971ac8a552e23131` → `69c30a150f0b2caee7961ca1c0080960ef5ad6f6`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/test_sequential_model.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/test_sequential_model.py::test_nested_sequential_deferred_build`
- Fix touches (file headers of bug_patch.txt): keras/engine/sequential.py
- What broke / the fix, in words: not in the dataset metadata

## keras-24
- Bug: keras #24
- Buggy → fixed revision: `d7884570b10951d156aa086ee29a4df9eab79cf3` → `bcf0031b54d555179be81c088cc3df0a723d7907`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/test_callbacks.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/test_callbacks.py::test_TensorBoard_multi_input_output`
- Fix touches (file headers of bug_patch.txt): keras/callbacks.py
- What broke / the fix, in words: not in the dataset metadata

## keras-25
- Bug: keras #25
- Buggy → fixed revision: `b470a595f7278acf5e7e47521edf25d3c4f479f1` → `84e168b5fa55933e02e767ff7c86fcc0232aecc6`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/applications/imagenet_utils_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/applications/imagenet_utils_test.py::test_preprocess_input`
- Fix touches (file headers of bug_patch.txt): keras/applications/imagenet_utils.py
- What broke / the fix, in words: not in the dataset metadata

## keras-26
- Bug: keras #26
- Buggy → fixed revision: `87417470c8168772559be0531e297120c569a422` → `97d5fa920e4f8248128f7c1b460fd9bb20d3478f`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/backend/backend_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/backend/backend_test.py::TestBackend::test_rnn_additional_states`
- Fix touches (file headers of bug_patch.txt): keras/backend/tensorflow_backend.py
- What broke / the fix, in words: not in the dataset metadata

## keras-27
- Bug: keras #27
- Buggy → fixed revision: `49f5b931410bc2e56378f20a15e8ac919e0efb88` → `b076e227da6beaf87d6c84eff1a92285e4662acf`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/layers/wrappers_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/layers/wrappers_test.py::test_Bidirectional_updates`
  - `tests/keras/layers/wrappers_test.py::test_Bidirectional_losses`
- Fix touches (file headers of bug_patch.txt): keras/layers/wrappers.py
- What broke / the fix, in words: not in the dataset metadata

## keras-28
- Bug: keras #28
- Buggy → fixed revision: `6171b3656ebd9b6038f709ba83f7475de284ba4e` → `5422fdd38baad36730cb6aeb946e17eeae6a551c`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/preprocessing/sequence_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/preprocessing/sequence_test.py::test_TimeSeriesGenerator_doesnt_miss_any_sample`
  - `tests/keras/preprocessing/sequence_test.py::test_TimeseriesGenerator`
- Fix touches (file headers of bug_patch.txt): keras/preprocessing/sequence.py
- What broke / the fix, in words: not in the dataset metadata

## keras-29
- Bug: keras #29
- Buggy → fixed revision: `a341c014412cbfc86a9dd9816ae228e398dff3a2` → `adc321b4d7a4e22f6bdb00b404dfe5e23d4887aa`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/metrics_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/metrics_test.py::test_stateful_metrics[dict]`
- Fix touches (file headers of bug_patch.txt): keras/engine/training.py
- What broke / the fix, in words: not in the dataset metadata

## keras-30
- Bug: keras #30
- Buggy → fixed revision: `c08ef613af27da896cee168daeee5c6fad1980b6` → `2c8d1d03599cc03243bce8f07ed9c4a3d5f384f9`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/engine/test_training.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/engine/test_training.py::test_model_with_external_loss`
- Fix touches (file headers of bug_patch.txt): keras/engine/training.py
- What broke / the fix, in words: not in the dataset metadata

## keras-31
- Bug: keras #31
- Buggy → fixed revision: `ced81968b0e9d8b1389e6580721ac60d9cf3ca60` → `e2a10a5e6e156a45e946c4d08db7133f997c1f9a`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/backend/backend_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/backend/backend_test.py::TestBackend::test_ctc`
- Fix touches (file headers of bug_patch.txt): keras/backend/tensorflow_backend.py
- What broke / the fix, in words: not in the dataset metadata

## keras-32
- Bug: keras #32
- Buggy → fixed revision: `a3d160b9467c99cbb27f9aa0382c759f45c8ee66` → `709f791af201caaab4aa180bda259989087cfe47`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/test_callbacks.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/test_callbacks.py::test_ReduceLROnPlateau_patience`
  - `tests/keras/test_callbacks.py::test_ReduceLROnPlateau_backwards_compatibility`
- Fix touches (file headers of bug_patch.txt): keras/callbacks.py
- What broke / the fix, in words: not in the dataset metadata

## keras-33
- Bug: keras #33
- Buggy → fixed revision: `1c9a49781da2101507db23e2014e4e5d16bd2e52` → `70ad0d6e4a569701ef106058397ad0540ec08340`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/preprocessing/text_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/preprocessing/text_test.py::test_text_to_word_sequence_multichar_split`
  - `tests/keras/preprocessing/text_test.py::test_text_to_word_sequence_unicode_multichar_split`
- Fix touches (file headers of bug_patch.txt): keras/preprocessing/text.py
- What broke / the fix, in words: not in the dataset metadata

## keras-34
- Bug: keras #34
- Buggy → fixed revision: `7ef5244a2f1f7f7b76e3c804b82cbb20cdf4d139` → `4b74fc5418944c9f449eb88ed4b40ada280fa5ca`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/test_multiprocessing.py
- Triggering test(s) (run_test.sh):
  - `tests/test_multiprocessing.py::test_multiprocessing_training`
- Fix touches (file headers of bug_patch.txt): keras/engine/training.py, keras/utils/data_utils.py
- What broke / the fix, in words: not in the dataset metadata

## keras-35
- Bug: keras #35
- Buggy → fixed revision: `06eaeebecfb73c23bfd531013ca172ee3bf5069c` → `738819de0b7e6bc45abed8d0640f02b81c6ac4e9`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/preprocessing/image_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/preprocessing/image_test.py::TestImage::test_directory_iterator`
- Fix touches (file headers of bug_patch.txt): keras/preprocessing/image.py
- What broke / the fix, in words: not in the dataset metadata

## keras-36
- Bug: keras #36
- Buggy → fixed revision: `85f011df5a5c0fcf1f01b39eca338eb6b7e58401` → `fb1887d132a8ce8548ff53d868a6ba531cd63b34`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/layers/convolutional_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/layers/convolutional_test.py::test_separable_conv_1d`
- Fix touches (file headers of bug_patch.txt): keras/backend/tensorflow_backend.py
- What broke / the fix, in words: not in the dataset metadata

## keras-37
- Bug: keras #37
- Buggy → fixed revision: `81f6b3aa5b2b6215a533180e848a3b4dff851d03` → `1d2ad790dd43a2d702176c1170b2f3fd592a385a`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/layers/wrappers_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/layers/wrappers_test.py::test_Bidirectional_state_reuse`
- Fix touches (file headers of bug_patch.txt): keras/layers/recurrent.py, keras/layers/wrappers.py
- What broke / the fix, in words: not in the dataset metadata

## keras-38
- Bug: keras #38
- Buggy → fixed revision: `53ec990d54130dd0a457dd235c93d39de32d571d` → `64f80d6077edd5f277a1181df94bf4510ea0517a`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/layers/recurrent_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/layers/recurrent_test.py::test_minimal_rnn_cell_layer`
- Fix touches (file headers of bug_patch.txt): keras/layers/recurrent.py
- What broke / the fix, in words: not in the dataset metadata

## keras-39
- Bug: keras #39
- Buggy → fixed revision: `3a431ea52d090fb3ef8a1e0e5d7f796d9a42e097` → `a5ecde595c47f35fd7293d52eba48efd687ca94e`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/utils/generic_utils_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/utils/generic_utils_test.py::test_progbar`
- Fix touches (file headers of bug_patch.txt): keras/utils/generic_utils.py
- What broke / the fix, in words: not in the dataset metadata

## keras-40
- Bug: keras #40
- Buggy → fixed revision: `871007dbb0e6211459b9d16244cc3c9683459df7` → `4cad455ef4da600c96ddc69800bab39d0e52b677`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/layers/recurrent_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/layers/recurrent_test.py::test_stacked_rnn_compute_output_shape`
- Fix touches (file headers of bug_patch.txt): keras/layers/recurrent.py
- What broke / the fix, in words: not in the dataset metadata

## keras-41
- Bug: keras #41
- Buggy → fixed revision: `a27b4a51f4880ad3a7669531b667c1ef44b173ef` → `4a58b178073f0ba3b166220f7ebd7d56149bfb20`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/utils/data_utils_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/utils/data_utils_test.py::test_generator_enqueuer_fail_threads`
- Fix touches (file headers of bug_patch.txt): keras/utils/data_utils.py, tests/test_multiprocessing.py
- What broke / the fix, in words: not in the dataset metadata

## keras-42
- Bug: keras #42
- Buggy → fixed revision: `67a432c273cbd65866b1d2cb1e2c62714b633b6e` → `2f3edf96078d78450b985bdf3bfffe7e0c627169`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/engine/test_training.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/engine/test_training.py::test_model_methods`
- Fix touches (file headers of bug_patch.txt): keras/engine/training.py, keras/models.py
- What broke / the fix, in words: not in the dataset metadata

## keras-43
- Bug: keras #43
- Buggy → fixed revision: `e3e97c401aa8251e957b73fba8ed4d108c106f12` → `b17169ca5d6cd1c8aeb237fc2bb0555c9e1b6a02`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/utils/np_utils_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/utils/np_utils_test.py::test_to_categorical`
- Fix touches (file headers of bug_patch.txt): keras/utils/np_utils.py
- What broke / the fix, in words: not in the dataset metadata

## keras-44
- Bug: keras #44
- Buggy → fixed revision: `cc08f0f01fe97a9659e3da8fa9b290a54992c74a` → `3292aa5a30350c67627f173ceac713956f68271f`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/layers/recurrent_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/layers/recurrent_test.py::test_trainability`
- Fix touches (file headers of bug_patch.txt): keras/layers/recurrent.py
- What broke / the fix, in words: not in the dataset metadata

## keras-45
- Bug: keras #45
- Buggy → fixed revision: `d368dc870bfd8fdd4ca0ff82bd5b61aa549291c5` → `159bb1aac17a8de0f96997d35703b8f26926a848`
- Python version (bug.info): 3.7.3
- Test file (bug.info): tests/keras/layers/recurrent_test.py
- Triggering test(s) (run_test.sh):
  - `tests/keras/layers/recurrent_test.py::test_implementation_mode[LSTM]`
- Fix touches (file headers of bug_patch.txt): keras/layers/recurrent.py
- What broke / the fix, in words: not in the dataset metadata
