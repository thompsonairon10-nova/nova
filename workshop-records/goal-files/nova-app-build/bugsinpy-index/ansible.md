# ansible — BugsInPy entries

Project: ansible · Upstream: https://github.com/ansible/ansible · Bugs in this file: 18
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## ansible-1
- Bug: ansible #1
- Buggy → fixed revision: `25c5388fdec9e56517a93feb5e8d485680946c25` → `343ffaa18b63c92e182b16c3ad84b8d81ca4df69`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/galaxy/test_collection.py
- Triggering test(s) (run_test.sh):
  - `test/units/galaxy/test_collection.py::test_verify_collections_no_version`
- Fix touches (file headers of bug_patch.txt): lib/ansible/galaxy/collection.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-2
- Bug: ansible #2
- Buggy → fixed revision: `de59b17c7f69d5cfb72479b71776cc8b97e29a6b` → `5b9418c06ca6d51507468124250bb58046886be6`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/utils/test_version.py
- Triggering test(s) (run_test.sh):
  - `test/units/utils/test_version.py::test_alpha`
  - `test/units/utils/test_version.py::test_numeric`
- Fix touches (file headers of bug_patch.txt): lib/ansible/utils/version.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-3
- Bug: ansible #3
- Buggy → fixed revision: `70219df9056ffb1e2766f572fbe71f7a1800c9f5` → `9d48884e36fb4fd9551f000b87d264383de74e75`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/module_utils/test_distribution_version.py
- Triggering test(s) (run_test.sh):
  - `test/units/module_utils/test_distribution_version.py::test_distribution_version`
- Fix touches (file headers of bug_patch.txt): lib/ansible/module_utils/facts/system/distribution.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-4
- Bug: ansible #4
- Buggy → fixed revision: `d91658ec0c8434c82c3ef98bfe9eb4e1027a43a3` → `18a66e291dad71128a32d662aa808213acefe0e9`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/playbook/test_collectionsearch.py
- Triggering test(s) (run_test.sh):
  - `test/units/playbook/test_collectionsearch.py::test_collection_static_warning`
- Fix touches (file headers of bug_patch.txt): lib/ansible/playbook/collectionsearch.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-5
- Bug: ansible #5
- Buggy → fixed revision: `2af76f16be8cf2239daaec4c2f31c3dcb4e3469e` → `3c3ffc09c203d1b2262f6a319cceadd727749761`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/module_utils/common/validation/test_check_required_arguments.py
- Triggering test(s) (run_test.sh):
  - `test/units/module_utils/common/validation/test_check_required_arguments.py::test_check_required_arguments_missing_multiple`
- Fix touches (file headers of bug_patch.txt): lib/ansible/module_utils/common/validation.py, test/units/module_utils/common/validation/test_check_mutually_exclusive.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-6
- Bug: ansible #6
- Buggy → fixed revision: `90898132e456ee1993db99a1531379f1b98ee915` → `4881af2e7e0506ada0225fd764e874e20569d5b2`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/galaxy/test_collection_install.py
- Triggering test(s) (run_test.sh):
  - `test/units/galaxy/test_collection_install.py::test_build_requirement_from_path_with_manifest`
  - `test/units/galaxy/test_collection_install.py::test_build_requirement_from_path_no_version`
  - `test/units/galaxy/test_collection_install.py::test_add_collection_requirement_to_unknown_installed_version`
- Fix touches (file headers of bug_patch.txt): lib/ansible/galaxy/collection.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-7
- Bug: ansible #7
- Buggy → fixed revision: `cd146b836e032df785ecd9eb711c6ef23c2228b8` → `4ec1437212b2fb3c313e44ed5a76b105f2151622`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/modules/network/eos/test_eos_vlans.py
- Triggering test(s) (run_test.sh):
  - `test/units/modules/network/eos/test_eos_vlans.py::TestEosVlansModule::test_eos_vlan_replaced`
- Fix touches (file headers of bug_patch.txt): lib/ansible/module_utils/network/eos/config/vlans/vlans.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-8
- Bug: ansible #8
- Buggy → fixed revision: `81378b3e744cd0d13b33d18a4f8a38aeb8a6e97a` → `fc7980af9a42676913b4054163570ee438b82e9c`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/plugins/shell/test_powershell.py
- Triggering test(s) (run_test.sh):
  - `test/units/plugins/shell/test_powershell.py::test_join_path_unc`
- Fix touches (file headers of bug_patch.txt): lib/ansible/plugins/shell/powershell.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-9
- Bug: ansible #9
- Buggy → fixed revision: `9276dd2007a73172ed99ab5a56cded4298d3cd2b` → `6f1bb37feb81acd99157f5ba0933fecd747015a2`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/modules/packaging/os/test_redhat_subscription.py
- Triggering test(s) (run_test.sh):
  - `test/units/modules/packaging/os/test_redhat_subscription.py::test_redhat_subscribtion`
- Fix touches (file headers of bug_patch.txt): lib/ansible/modules/packaging/os/redhat_subscription.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-10
- Bug: ansible #10
- Buggy → fixed revision: `e368f788f71c338cd3f049d5d6bdc643a51c0514` → `a4b59d021368285490f7cda50c11ac4f7a8030b5`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/modules/system/test_pamd.py
- Triggering test(s) (run_test.sh):
  - `test/units/modules/system/test_pamd.py::PamdServiceTestCase::test_remove_first_rule`
  - `test/units/modules/system/test_pamd.py::PamdServiceTestCase::test_remove_last_rule`
- Fix touches (file headers of bug_patch.txt): lib/ansible/modules/system/pamd.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-11
- Bug: ansible #11
- Buggy → fixed revision: `da07b98b7a433493728ddb7ac7efbd20b8988776` → `52f3ce8a808f943561803bd664e695fed1841fe8`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/modules/network/ios/test_ios_banner.py
- Triggering test(s) (run_test.sh):
  - `test/units/modules/network/ios/test_ios_banner.py::TestIosBannerModule::test_ios_banner_nochange`
  - `test/units/modules/network/ios/test_ios_banner.py::TestIosBannerIos12Module::test_ios_banner_nochange`
- Fix touches (file headers of bug_patch.txt): lib/ansible/modules/network/ios/ios_banner.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-12
- Bug: ansible #12
- Buggy → fixed revision: `05e2e1806162393d76542a75c2520c7d61c2d855` → `2fa8f9cfd80daf32c7d222190edf7cfc7234582a`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/plugins/lookup/test_env.py
- Triggering test(s) (run_test.sh):
  - `test/units/plugins/lookup/test_env.py`
- Fix touches (file headers of bug_patch.txt): lib/ansible/plugins/lookup/env.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-13
- Bug: ansible #13
- Buggy → fixed revision: `41472ee3878be215af8b933b2b04b4a72b9165ca` → `694ef5660d45fcb97c9beea5b2750f6eadcf5e93`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/cli/test_galaxy.py
- Triggering test(s) (run_test.sh):
  - `test/units/cli/test_galaxy.py::test_collection_install_with_url`
- Fix touches (file headers of bug_patch.txt): lib/ansible/cli/galaxy.py, lib/ansible/galaxy/collection.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-14
- Bug: ansible #14
- Buggy → fixed revision: `a1ab093ddbd32f1002cbf6d6f184c7d0041d890d` → `7acae62fa849481b2a5e2e2d56961c5e1dcea96c`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/galaxy/test_api.py
- Triggering test(s) (run_test.sh):
  - `test/units/galaxy/test_api.py::test_get_role_versions_pagination`
- Fix touches (file headers of bug_patch.txt): lib/ansible/galaxy/api.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-15
- Bug: ansible #15
- Buggy → fixed revision: `b1e8a6c1cbd2a668b462995487b819ef7dd8ba4b` → `68de182555b185737353e780882159a3d213908c`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/modules/network/eos/test_eos_eapi.py
- Triggering test(s) (run_test.sh):
  - `test/units/modules/network/eos/test_eos_eapi.py::TestEosEapiModule::test_eos_eapi_vrf`
- Fix touches (file headers of bug_patch.txt): lib/ansible/modules/network/eos/eos_eapi.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-16
- Bug: ansible #16
- Buggy → fixed revision: `2a9964ede8b2b77a62a005f6f5abc964b2819b0e` → `93d9d640380252084855885ad27873b4377898ec`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/module_utils/facts/hardware/test_linux_get_cpu_info.py
- Triggering test(s) (run_test.sh):
  - `test/units/module_utils/facts/hardware/test_linux_get_cpu_info.py::test_get_cpu_info_missing_arch`
- Fix touches (file headers of bug_patch.txt): lib/ansible/module_utils/facts/hardware/linux.py, test/units/module_utils/facts/hardware/linux_data.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-17
- Bug: ansible #17
- Buggy → fixed revision: `9cb47832d15c61884b30d70f9d4e0f816b064b05` → `b38cb37728df76e0529243bdce694b18ca0e1163`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/module_utils/facts/test_facts.py
- Triggering test(s) (run_test.sh):
  - `test/units/module_utils/facts/test_facts.py::TestFactsLinuxHardwareGetMountFacts::test_get_mount_facts`
- Fix touches (file headers of bug_patch.txt): lib/ansible/module_utils/facts/hardware/linux.py
- What broke / the fix, in words: not in the dataset metadata

## ansible-18
- Bug: ansible #18
- Buggy → fixed revision: `bb1256ca9aa4c22225dbeef0ef23a20fa9388b2f` → `056aac1e3012d0e65991b73f2478b844b7cbdfc8`
- Python version (bug.info): 3.6.9
- Test file (bug.info): test/units/cli/test_galaxy.py
- Triggering test(s) (run_test.sh):
  - `test/units/cli/test_galaxy.py::test_collection_default`
- Fix touches (file headers of bug_patch.txt): lib/ansible/cli/galaxy.py
- What broke / the fix, in words: not in the dataset metadata
