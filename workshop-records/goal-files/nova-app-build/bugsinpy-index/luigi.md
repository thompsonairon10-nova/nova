# luigi — BugsInPy entries

Project: luigi · Upstream: https://github.com/spotify/luigi · Bugs in this file: 33
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## luigi-1
- Bug: luigi #1
- Buggy → fixed revision: `1164eb6b85b8a70f596dbb99452bec513e72c12e` → `aec5dc2ed8db53fc282a0bd24aabe59031b6d1ba`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/server_test.py
- Triggering test(s) (run_test.sh):
  - `test/server_test.py::MetricsHandlerTest::test_get`
- Fix touches (file headers of bug_patch.txt): luigi/server.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-2
- Bug: luigi #2
- Buggy → fixed revision: `baa54c9f4f809692d62d4c3e4497161717c76550` → `24e85945ae39e5975491527e00c3f0f64b42ea6e`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/contrib/beam_dataflow_test.py
- Triggering test(s) (run_test.sh):
  - `test/contrib/beam_dataflow_test.py::BeamDataflowTest::test_get_target_path`
- Fix touches (file headers of bug_patch.txt): luigi/contrib/beam_dataflow.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-3
- Bug: luigi #3
- Buggy → fixed revision: `a0f1db01ddab5b4b2bda3fbe58bad09a6d94a7b4` → `3a0bfbff69addfb3be1107adab3d4914bcae3e4b`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/parameter_test.py
- Triggering test(s) (run_test.sh):
  - `test/parameter_test.py::TestSerializeTupleParameter::testSerialize`
- Fix touches (file headers of bug_patch.txt): luigi/parameter.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-4
- Bug: luigi #4
- Buggy → fixed revision: `ffa51b50103a3adaf3c4d0569fdb037a7ba01e8e` → `8501e5dbb8d3040453a89bb0d3562526086d51e5`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/contrib/redshift_test.py
- Triggering test(s) (run_test.sh):
  - `test/contrib/redshift_test.py::TestS3CopyToTable::test_s3_copy_with_nonetype_columns`
- Fix touches (file headers of bug_patch.txt): luigi/contrib/redshift.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-5
- Bug: luigi #5
- Buggy → fixed revision: `45b5711d1900184ccd66c65216d28c0d69d10d4a` → `1fbec18ceb7c5de352e6d1df12960c61f09e67c2`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/util_test.py
- Triggering test(s) (run_test.sh):
  - `test/util_test.py::BasicsTest::test_inherits_has_effect_MRO`
  - `test/util_test.py::BasicsTest::test_requires_has_effect_MRO`
- Fix touches (file headers of bug_patch.txt): luigi/util.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-6
- Bug: luigi #6
- Buggy → fixed revision: `d9667b7c8ce75f17efa383e8f64e27e5852e6f89` → `ce881b2a95743887c6147ff4ba23ce5f622b3f5e`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/parameter_test.py
- Triggering test(s) (run_test.sh):
  - `test/parameter_test.py::TestParametersHashability::test_list_dict`
  - `test/parameter_test.py::TestParametersHashability::test_tuple_dict`
- Fix touches (file headers of bug_patch.txt): luigi/parameter.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-7
- Bug: luigi #7
- Buggy → fixed revision: `dd1f2ce0061e7787166522a3c75339ba4755dd2c` → `daf9ce99a3a7ed4227d1564570c5fce8848357e5`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/scheduler_api_test.py
- Triggering test(s) (run_test.sh):
  - `test/scheduler_api_test.py::SchedulerApiTest::test_status_wont_override`
- Fix touches (file headers of bug_patch.txt): luigi/scheduler.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-8
- Bug: luigi #8
- Buggy → fixed revision: `61ee32e9968978c32be12a6af0affa3a5750e87e` → `8874b93165953c4f6bbe7b747804654d13290018`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/contrib/redshift_test.py
- Triggering test(s) (run_test.sh):
  - `test/contrib/redshift_test.py::TestS3CopyToSchemaTable::test_s3_copy_to_table`
- Fix touches (file headers of bug_patch.txt): luigi/contrib/redshift.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-9
- Bug: luigi #9
- Buggy → fixed revision: `f7e0b7710fd8b12f27625b1efb62a8fde6e206c4` → `b7115974c3deadf77113686248b39567cb67e38f`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/execution_summary_test.py
- Triggering test(s) (run_test.sh):
  - `test/execution_summary_test.py::ExecutionSummaryTest::test_status_with_task_retry`
- Fix touches (file headers of bug_patch.txt): luigi/execution_summary.py, test/retcodes_test.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-10
- Bug: luigi #10
- Buggy → fixed revision: `f538d1b3d473d542a19d508e5f7e0809b1dfe5ef` → `3c55acd2cd5cf9c6c760bec5bb3159e0bc48a614`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/scheduler_test.py
- Triggering test(s) (run_test.sh):
  - `test/scheduler_test.py::SchedulerWorkerTest::test_get_pending_tasks_with_many_done_tasks`
- Fix touches (file headers of bug_patch.txt): luigi/scheduler.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-11
- Bug: luigi #11
- Buggy → fixed revision: `bf8b5cba573d5d6cd11f7f10a03b458aeaf955c1` → `70d8734d60e168389f425082b41b1936d63c028e`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/scheduler_api_test.py
- Triggering test(s) (run_test.sh):
  - `test/scheduler_api_test.py::SchedulerApiTest::test_batch_ignore_items_not_ready`
- Fix touches (file headers of bug_patch.txt): luigi/scheduler.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-12
- Bug: luigi #12
- Buggy → fixed revision: `c3119757c9ad4141fb446554109fa09cbd31173c` → `b3e9ad57f8502a390686957b69070105fddcfd49`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/hdfs_client_test.py
- Triggering test(s) (run_test.sh):
  - `test/hdfs_client_test.py::HdfsClientTest::test_get_autoconfig_client_cached`
- Fix touches (file headers of bug_patch.txt): luigi/contrib/hdfs/clients.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-13
- Bug: luigi #13
- Buggy → fixed revision: `3c90bcdac63d978dbdaeae408420e22b963c9863` → `a8e64fe7f83d69702166a44c7e8cb9470ff31040`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/file_test.py
- Triggering test(s) (run_test.sh):
  - `test/file_test.py::FileSystemTest::test_move_to_new_dir`
- Fix touches (file headers of bug_patch.txt): luigi/file.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-14
- Bug: luigi #14
- Buggy → fixed revision: `f7219c38121098d464011a094156d99b5b320362` → `43f2de2646c8e1efd6e17ffabbb11accc21e70b6`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/central_planner_test.py
- Triggering test(s) (run_test.sh):
  - `test/central_planner_test.py::CentralPlannerTest::test_no_crash_on_only_disable_hard_timeout`
- Fix touches (file headers of bug_patch.txt): luigi/scheduler.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-15
- Bug: luigi #15
- Buggy → fixed revision: `a822f55d4d7c5adf5b9e3b64f23189d8305e9bf9` → `736c0f1352463c20ece84f2f651bcd37fd2b88ae`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/central_planner_test.py
- Triggering test(s) (run_test.sh):
  - `test/central_planner_test.py::CentralPlannerTest::test_assistants_dont_nurture_finished_statuses`
- Fix touches (file headers of bug_patch.txt): luigi/scheduler.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-16
- Bug: luigi #16
- Buggy → fixed revision: `e38392a1381dd8daee0f180f0ac7f651edb88e0c` → `96f2b5a97c2cc5f63bea0f422c57f93dcec0ebac`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/central_planner_test.py
- Triggering test(s) (run_test.sh):
  - `test/central_planner_test.py::CentralPlannerTest::test_re_enable_failed_task_assistant`
- Fix touches (file headers of bug_patch.txt): luigi/scheduler.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-17
- Bug: luigi #17
- Buggy → fixed revision: `c39922350cba3a93c96c2ed223283bf8cf315a7d` → `e38392a1381dd8daee0f180f0ac7f651edb88e0c`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/scheduler_test.py
- Triggering test(s) (run_test.sh):
  - `test/scheduler_test.py::SchedulerTest::test_local_scheduler_task_history_status`
- Fix touches (file headers of bug_patch.txt): luigi/interface.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-18
- Bug: luigi #18
- Buggy → fixed revision: `6cffbf438d023441f7f42c2019a51c62eecd9018` → `c521d59c5eacf6c19ce3c17a62f73e042fa0556e`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/central_planner_test.py
- Triggering test(s) (run_test.sh):
  - `test/central_planner_test.py::CentralPlannerTest::test_no_automatic_re_enable_after_auto_then_manual_disable`
- Fix touches (file headers of bug_patch.txt): luigi/scheduler.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-19
- Bug: luigi #19
- Buggy → fixed revision: `3d2f75224c7649402927a5ef57558d8c3717cd94` → `6cffbf438d023441f7f42c2019a51c62eecd9018`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/central_planner_test.py
- Triggering test(s) (run_test.sh):
  - `test/central_planner_test.py::CentralPlannerTest::test_automatic_re_enable_with_one_failure_allowed`
- Fix touches (file headers of bug_patch.txt): luigi/scheduler.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-20
- Bug: luigi #20
- Buggy → fixed revision: `b958140c2ec838e590a5be02dbac7414d5d0bf17` → `c3d685e2b03369aab6f4d86ed1c95169c1c2c217`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/task_test.py
- Triggering test(s) (run_test.sh):
  - `test/task_test.py::TaskTest::test_task_to_str_to_task`
- Fix touches (file headers of bug_patch.txt): luigi/task.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-21
- Bug: luigi #21
- Buggy → fixed revision: `b7768da963570bd2223d97c1035f811c2eaf30b4` → `1a6a89d8b510089392bb407d4ec660451deb1f23`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/interface_test.py
- Triggering test(s) (run_test.sh):
  - `test/interface_test.py::InterfaceTest::test_just_run_main_task_cls`
- Fix touches (file headers of bug_patch.txt): luigi/interface.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-22
- Bug: luigi #22
- Buggy → fixed revision: `9c4c47ae449593c55fb67ce51115d0be1fecb163` → `2db9768958c9665c2bb78f040054a25534205fc4`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/scheduler_test.py
- Triggering test(s) (run_test.sh):
  - `test/scheduler_test.py::SchedulerTest::test_worker_prune_after_init`
- Fix touches (file headers of bug_patch.txt): luigi/scheduler.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-23
- Bug: luigi #23
- Buggy → fixed revision: `c707253572deb795a900c3e07d21eee591a55fca` → `dc41727f4de88f86f4e77aa45be51eff4ee6b3be`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/worker_external_task_test.py
- Triggering test(s) (run_test.sh):
  - `test/worker_external_task_test.py::WorkerExternalTaskTest::test_external_dependency_completes_later`
- Fix touches (file headers of bug_patch.txt): luigi/interface.py, luigi/scheduler.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-24
- Bug: luigi #24
- Buggy → fixed revision: `572fce617a3b8133983cdee2b2cc336a65af5abe` → `8a4f73296f237fcf8182c342e62c2cb201c717df`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/contrib/spark_test.py
- Triggering test(s) (run_test.sh):
  - `test/contrib/spark_test.py::SparkSubmitTaskTest::test_run`
  - `test/contrib/spark_test.py::SparkSubmitTaskTest::test_defaults`
- Fix touches (file headers of bug_patch.txt): luigi/contrib/spark.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-25
- Bug: luigi #25
- Buggy → fixed revision: `d7ec31609c88503391d12d65b6037f397feff816` → `040bbc9ef8d1703b64d13c60f271fded63e13601`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/contrib/redshift_test.py
- Triggering test(s) (run_test.sh):
  - `test/contrib/redshift_test.py::TestS3CopyToTable::test_s3_copy_to_table`
- Fix touches (file headers of bug_patch.txt): luigi/contrib/redshift.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-26
- Bug: luigi #26
- Buggy → fixed revision: `ed351ca3c3baf3657de584db08dfe0414fa000a3` → `13673fd488c25325db633b1d49e664fb937fabc2`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/contrib/hadoop_jar_test.py
- Triggering test(s) (run_test.sh):
  - `test/contrib/hadoop_jar_test.py::HadoopJarJobTaskTest::test_missing_jar`
- Fix touches (file headers of bug_patch.txt): luigi/contrib/hadoop_jar.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-27
- Bug: luigi #27
- Buggy → fixed revision: `69dfec33dc7c34d551ddc71742fa9c847295b01f` → `fa17292ebb54c8b83db8cf0995618a2a057103a6`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/parameter_test.py
- Triggering test(s) (run_test.sh):
  - `test/parameter_test.py::TestParamWithDefaultFromConfig::testCommandLineWithDefault`
  - `test/parameter_test.py::TestParamWithDefaultFromConfig::testCommandLineNoDefault`
- Fix touches (file headers of bug_patch.txt): luigi/parameter.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-28
- Bug: luigi #28
- Buggy → fixed revision: `e37cb0ea1d97e6340840128a68c8d59bd05c28c3` → `e2be971226c34a193d7029c51206e488b6a037cd`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/contrib/hive_test.py
- Triggering test(s) (run_test.sh):
  - `test/contrib/hive_test.py::HiveCommandClientTest::test_table_exists`
  - `test/contrib/hive_test.py::HiveCommandClientTest::test_apacheclient_table_exists`
- Fix touches (file headers of bug_patch.txt): luigi/contrib/hive.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-29
- Bug: luigi #29
- Buggy → fixed revision: `07efdd9136966ffe143ea57e15b1a57b5698fd5a` → `2898a2d2d178499435892d7a69bb1dfc90c70b29`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/task_test.py
- Triggering test(s) (run_test.sh):
  - `test/task_test.py::TaskTest::test_external_tasks_loadable`
- Fix touches (file headers of bug_patch.txt): luigi/task_register.py, test/cmdline_test.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-30
- Bug: luigi #30
- Buggy → fixed revision: `97fa4afea3748f0d714482d2c97990bb467bc9d1` → `f1e3fb48fe9877e511a2d079636fd75eaaba4573`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/test_event_callbacks.py
- Triggering test(s) (run_test.sh):
  - `test/test_event_callbacks.py::TestEventCallbacks::test_failure`
  - `test/test_event_callbacks.py::TestEventCallbacks::test_processing_time_handler_failure`
- Fix touches (file headers of bug_patch.txt): luigi/worker.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-31
- Bug: luigi #31
- Buggy → fixed revision: `554850f32784537796383db5ee188d0455863ca9` → `c0857e9e06012b696017e0a353ae74f4f621d066`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/central_planner_test.py
- Triggering test(s) (run_test.sh):
  - `test/central_planner_test.py::CentralPlannerTest::test_assistant_get_work_external_task`
- Fix touches (file headers of bug_patch.txt): luigi/scheduler.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-32
- Bug: luigi #32
- Buggy → fixed revision: `7233a0cc3e34c7c14259b1fa046f66332914f410` → `027ac3fbcf66d5d21554c9ac6da26eee5c2e0f3d`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/instance_test.py
- Triggering test(s) (run_test.sh):
  - `test/instance_test.py::InstanceTest::test_unhashable_type`
- Fix touches (file headers of bug_patch.txt): luigi/task_register.py
- What broke / the fix, in words: not in the dataset metadata

## luigi-33
- Bug: luigi #33
- Buggy → fixed revision: `a7c0662eab78fd226fd7ef6b4461d7199336cbb1` → `fccb631a14e1d52138d39f06004be14ca8f3337d`
- Python version (bug.info): 3.8.3
- Test file (bug.info): test/parameter_test.py
- Triggering test(s) (run_test.sh):
  - `test/parameter_test.py::ParameterTest::test_local_insignificant_param`
  - `test/parameter_test.py::TestRemoveGlobalParameters::test_global_significant_param`
  - `test/parameter_test.py::TestRemoveGlobalParameters::test_mixed_params`
  - `test/parameter_test.py::TestRemoveGlobalParameters::test_mixed_params_inheritence`
- Fix touches (file headers of bug_patch.txt): luigi/task.py
- What broke / the fix, in words: not in the dataset metadata
