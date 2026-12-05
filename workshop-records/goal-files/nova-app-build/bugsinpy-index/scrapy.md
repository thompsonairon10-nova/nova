# scrapy — BugsInPy entries

Project: scrapy · Upstream: https://github.com/scrapy/scrapy · Bugs in this file: 40
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## scrapy-1
- Bug: scrapy #1
- Buggy → fixed revision: `c57512fa669e6f6b1b766a7639206a380f0d10ce` → `9d9dea0d69709ef0f7aef67ddba1bd7bda25d273`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_spidermiddleware_offsite.py
- Triggering test(s) (run_test.sh):
  - `tests.test_spidermiddleware_offsite.TestOffsiteMiddleware4._get_spiderargs`
  - `tests.test_spidermiddleware_offsite.TestOffsiteMiddleware4.test_process_spider_output`
- Fix touches (file headers of bug_patch.txt): scrapy/spidermiddlewares/offsite.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-2
- Bug: scrapy #2
- Buggy → fixed revision: `f02c3d1dcf3e4880388d19e961e7911be5dc54ff` → `439a3e59b8e858441f8d97dbc32f398db392330d`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_utils_datatypes.py
- Triggering test(s) (run_test.sh):
  - `tests.test_utils_datatypes.LocalCacheTest.test_cache_without_limit`
- Fix touches (file headers of bug_patch.txt): scrapy/utils/datatypes.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-3
- Bug: scrapy #3
- Buggy → fixed revision: `be2e910dd06ba4904e7b10eb5a7e3251e8dab099` → `66cbceeb0a9104fc0fa238898e38d0d9ce9cbcf6`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_downloadermiddleware_redirect.py
- Triggering test(s) (run_test.sh):
  - `tests.test_downloadermiddleware_redirect.RedirectMiddlewareTest.test_redirect_302_relative`
- Fix touches (file headers of bug_patch.txt): scrapy/downloadermiddlewares/redirect.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-4
- Bug: scrapy #4
- Buggy → fixed revision: `c8f3d07e86dd41074971b5423fb932c2eda6db1e` → `16dad81715d3970149c0cf7a318e73a0d84be1ff`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_contracts.py
- Triggering test(s) (run_test.sh):
  - `tests.test_contracts.ContractsManagerTest.test_errback`
- Fix touches (file headers of bug_patch.txt): scrapy/contracts/__init__.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-5
- Bug: scrapy #5
- Buggy → fixed revision: `426da0ed07637e7efbcfb0fe49546e187d5d7f67` → `acd2b8d43b5ebec7ffd364b6f335427041a0b98d`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_http_response.py
- Triggering test(s) (run_test.sh):
  - `tests.test_http_response.BaseResponseTest.test_follow_None_url`
- Fix touches (file headers of bug_patch.txt): scrapy/http/response/__init__.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-6
- Bug: scrapy #6
- Buggy → fixed revision: `8aa2e4f9976d31bbe3a0014b4f1f96ace1b87043` → `25f609e2a3c27ca7d7d98dbfddb2c049735935bb`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_pipeline_images.py
- Triggering test(s) (run_test.sh):
  - `tests.test_pipeline_images.ImagesPipelineTestCase.test_convert_image`
- Fix touches (file headers of bug_patch.txt): scrapy/pipelines/images.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-7
- Bug: scrapy #7
- Buggy → fixed revision: `e1ceaf3b5fa29326f032c4ed3f50943384b9e63d` → `074caf434e255bc96f106e57e3e288028f372485`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_http_request.py
- Triggering test(s) (run_test.sh):
  - `tests.test_http_request.FormRequestTest.test_spaces_in_action`
- Fix touches (file headers of bug_patch.txt): scrapy/http/request/form.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-8
- Bug: scrapy #8
- Buggy → fixed revision: `f2f9350c47db73bdfb60773601b59b0633e1595a` → `4e765acaed7a914630ee5320fa6f6523890a2b9d`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_item.py
- Triggering test(s) (run_test.sh):
  - `tests.test_item.ItemMetaTest.test_new_method_propagates_classcell`
  - `tests.test_item.ItemMetaClassCellRegression.test_item_meta_classcell_regression`
- Fix touches (file headers of bug_patch.txt): scrapy/item.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-9
- Bug: scrapy #9
- Buggy → fixed revision: `a9c69458ff1667cc4d20ba25bb6a0dd9a5a08ce6` → `ff3aec661355a82a6f77355a95e1f391fa586c2b`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_mail.py
- Triggering test(s) (run_test.sh):
  - `tests.test_mail.MailSenderTest.test_send_single_values_to_and_cc`
- Fix touches (file headers of bug_patch.txt): scrapy/mail.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-10
- Bug: scrapy #10
- Buggy → fixed revision: `6cc83c041eac36e7688dbd9c4c55487a43b622e0` → `db408528928b2d15043593032913fe40d6eb6783`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_downloadermiddleware_redirect.py
- Triggering test(s) (run_test.sh):
  - `tests.test_downloadermiddleware_redirect.RedirectMiddlewareTest.test_latin1_location`
  - `tests.test_downloadermiddleware_redirect.RedirectMiddlewareTest.test_utf8_location`
- Fix touches (file headers of bug_patch.txt): scrapy/downloadermiddlewares/redirect.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-11
- Bug: scrapy #11
- Buggy → fixed revision: `241bd00e76df142a24699819f8496bdec8f5c83a` → `9de6f1ca757b7f200d15e94840c9d431cf202276`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_utils_gz.py
- Triggering test(s) (run_test.sh):
  - `tests.test_utils_gz.GunzipTest.test_gunzip_illegal_eof`
- Fix touches (file headers of bug_patch.txt): scrapy/utils/gz.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-12
- Bug: scrapy #12
- Buggy → fixed revision: `34e7dadf38ba1796094c0c76e92ea8d9837681cc` → `2c9a38d1f54a12c33d7c9a19e021c840c4a32dee`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_selector.py
- Triggering test(s) (run_test.sh):
  - `tests.test_selector.SelectorTestCase.test_selector_bad_args`
- Fix touches (file headers of bug_patch.txt): scrapy/selector/unified.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-13
- Bug: scrapy #13
- Buggy → fixed revision: `fa78849e335994a1617ed63221a70940c21cca20` → `414857a593ad5b82fa21d6344928f43f93dc9f14`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_pipeline_images.py
- Triggering test(s) (run_test.sh):
  - `tests.test_pipeline_images.ImagesPipelineTestCaseCustomSettings`
- Fix touches (file headers of bug_patch.txt): scrapy/pipelines/images.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-14
- Bug: scrapy #14
- Buggy → fixed revision: `b7553d921afe356ec858bb1d2e5b1702df05ea24` → `d43a35735a062a4260b002cfbcd3236c77ef9399`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_utils_gz.py
- Triggering test(s) (run_test.sh):
  - `tests.test_utils_gz.GunzipTest.test_is_gzipped_case_insensitive`
  - `tests.test_utils_gz.GunzipTest.test_is_gzipped_with_charset`
- Fix touches (file headers of bug_patch.txt): scrapy/utils/gz.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-15
- Bug: scrapy #15
- Buggy → fixed revision: `b7925e42202d79d2ba9d00b6aded3a451c92fe81` → `1aec5200bc81493623f2a4e077b4e80e104e47d5`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_utils_url.py
- Triggering test(s) (run_test.sh):
  - `tests.test_utils_url.CanonicalizeUrlTest.test_canonicalize_url_idna_exceptions`
- Fix touches (file headers of bug_patch.txt): scrapy/utils/url.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-16
- Bug: scrapy #16
- Buggy → fixed revision: `73a5571c6044d5aea47b4f973e325c2f3d4e25dc` → `68dedf54cb27847f6d035099b61aa06226549fad`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_utils_url.py
- Triggering test(s) (run_test.sh):
  - `tests.test_utils_url.CanonicalizeUrlTest.test_canonicalize_url_unicode_query_string`
  - `tests.test_utils_url.CanonicalizeUrlTest.test_normalize_percent_encoding_in_paths`
  - `tests.test_utils_url.CanonicalizeUrlTest.test_normalize_percent_encoding_in_query_arguments`
  - `tests.test_utils_url.CanonicalizeUrlTest.test_canonicalize_idns`
  - `tests.test_utils_url.CanonicalizeUrlTest.test_canonicalize_urlparsed`
  - `tests.test_utils_url.CanonicalizeUrlTest.test_canonicalize_parse_url`
- Fix touches (file headers of bug_patch.txt): scrapy/utils/url.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-17
- Bug: scrapy #17
- Buggy → fixed revision: `ebef6d7c6dd8922210db8a4a44f48fe27ee0cd16` → `65c7c05060fd2d1fc161d4904243d5e0b31e202b`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_utils_response.py
- Triggering test(s) (run_test.sh):
  - `tests.test_utils_response.ResponseUtilsTest.test_response_status_message`
- Fix touches (file headers of bug_patch.txt): scrapy/utils/response.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-18
- Bug: scrapy #18
- Buggy → fixed revision: `41588397c04356f2b0c393b61ed68271a08d6ccd` → `cabed6f183cfb2ab778c57be8c75802fec5e54d4`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_responsetypes.py
- Triggering test(s) (run_test.sh):
  - `tests.test_responsetypes.ResponseTypesTest.test_from_content_disposition`
- Fix touches (file headers of bug_patch.txt): scrapy/responsetypes.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-19
- Bug: scrapy #19
- Buggy → fixed revision: `e328a9b9dfa4fbc79c59ed4f45f757e998301c31` → `1f743996ff00a7b728d59b93d0967e1eb50072f0`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_http_cookies.py
- Triggering test(s) (run_test.sh):
  - `tests.test_http_cookies.WrappedRequestTest.test_get_full_url`
  - `tests.test_http_cookies.WrappedRequestTest.test_get_host`
  - `tests.test_http_cookies.WrappedRequestTest.test_get_type`
  - `tests.test_http_cookies.WrappedRequestTest.test_get_origin_req_host`
- Fix touches (file headers of bug_patch.txt): scrapy/http/cookies.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-20
- Bug: scrapy #20
- Buggy → fixed revision: `e328a9b9dfa4fbc79c59ed4f45f757e998301c31` → `25c56159b86288311630cc0cf6db9d755aeeff1e`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_spider.py
- Triggering test(s) (run_test.sh):
  - `tests.test_spider.SitemapSpiderTest.test_get_sitemap_urls_from_robotstxt`
- Fix touches (file headers of bug_patch.txt): scrapy/spiders/sitemap.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-21
- Bug: scrapy #21
- Buggy → fixed revision: `43a53aca1207a82b663fe7a90c375546ce340a8e` → `a8a6f050e71fbb7881076a8d6e2867e868d26016`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_downloadermiddleware_robotstxt.py
- Triggering test(s) (run_test.sh):
  - `tests.test_downloadermiddleware_robotstxt.RobotsTxtMiddlewareTest.test_robotstxt_immediate_error`
- Fix touches (file headers of bug_patch.txt): scrapy/downloadermiddlewares/robotstxt.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-22
- Bug: scrapy #22
- Buggy → fixed revision: `a35aec71e96b0c0288c370afa425e8e700dca8b3` → `bb2cf7c0d7199fffe0aa100e5c8a51c6b4b82fc2`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_exporters.py
- Triggering test(s) (run_test.sh):
  - `tests.test_exporters.XmlItemExporterTest.test_nonstring_types_item`
- Fix touches (file headers of bug_patch.txt): scrapy/exporters.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-23
- Bug: scrapy #23
- Buggy → fixed revision: `c9e046d11dc63fbdc40effce4e6d15bcecd44593` → `f042ad0f39594d59a1a2032e6294ff1890638138`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_downloadermiddleware_httpproxy.py
- Triggering test(s) (run_test.sh):
  - `tests.test_downloadermiddleware_httpproxy.TestDefaultHeadersMiddleware.test_proxy_auth`
  - `tests.test_downloadermiddleware_httpproxy.TestDefaultHeadersMiddleware.test_proxy_auth_empty_passwd`
- Fix touches (file headers of bug_patch.txt): scrapy/downloadermiddlewares/httpproxy.py, tests/test_downloadermiddleware_retry.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-24
- Bug: scrapy #24
- Buggy → fixed revision: `98c060d0b2cc76934e16abc03a033f21850fd565` → `0f527849f2e8eddaf5d756b061699f2eca522a18`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_downloader_handlers.py
- Triggering test(s) (run_test.sh):
  - `tests.test_downloader_handlers.HttpProxyTestCase.test_download_with_proxy_https_timeout`
- Fix touches (file headers of bug_patch.txt): scrapy/core/downloader/handlers/http11.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-25
- Bug: scrapy #25
- Buggy → fixed revision: `57f87b95d4d705f8afdd8fb9f7551033a7d88ee2` → `9548691fdd47077a53f85daace091ef4af599cb9`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_http_request.py
- Triggering test(s) (run_test.sh):
  - `tests.test_http_request.FormRequestTest.test_html_base_form_action`
- Fix touches (file headers of bug_patch.txt): scrapy/http/request/form.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-26
- Bug: scrapy #26
- Buggy → fixed revision: `f249b309ab779b5ab518f54f309d7a4ac6661ec7` → `03f1720afb4a437314659a306286f440df664a0b`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_settings/__init__.py
- Triggering test(s) (run_test.sh):
  - `tests.test_settings.__init__.BaseSettingsTest.test_getcomposite`
- Fix touches (file headers of bug_patch.txt): scrapy/settings/__init__.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-27
- Bug: scrapy #27
- Buggy → fixed revision: `280eab241680c93a763a3ef3a9ccd0c257259ca0` → `d164398a27736f75286cc435eca69b06ff7c1c06`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_downloadermiddleware_redirect.py
- Triggering test(s) (run_test.sh):
  - `tests.test_downloadermiddleware_redirect.RedirectMiddlewareTest.test_request_meta_handling`
- Fix touches (file headers of bug_patch.txt): scrapy/downloadermiddlewares/redirect.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-28
- Bug: scrapy #28
- Buggy → fixed revision: `e2f31f3018c0037f65982209c22f93b80a5d6e7b` → `457b97c13ccf9a84f3dc7800c180cf059822c09a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_dupefilters.py
- Triggering test(s) (run_test.sh):
  - `tests.test_dupefilters.RFPDupeFilterTest.test_dupefilter_path`
- Fix touches (file headers of bug_patch.txt): scrapy/dupefilters.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-29
- Bug: scrapy #29
- Buggy → fixed revision: `5c4666a3d489bd3efa2e188de58721a125a5bfad` → `8d45b3c4810cb5304ba1193b45697a0df1157326`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_utils_request.py
- Triggering test(s) (run_test.sh):
  - `tests.test_utils_request.UtilsRequestTest.test_request_httprepr_for_non_http_request`
- Fix touches (file headers of bug_patch.txt): scrapy/utils/request.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-30
- Bug: scrapy #30
- Buggy → fixed revision: `4d41cc0dc4821da07d467b368528c61ce48a0df2` → `3e6d6c43ac0763adf2cd92efdb4a1dc2ba165440`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_command_version.py
- Triggering test(s) (run_test.sh):
  - `tests.test_command_version.VersionTest.test_output`
- Fix touches (file headers of bug_patch.txt): scrapy/cmdline.py, scrapy/utils/testproc.py, tests/test_cmdline/__init__.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-31
- Bug: scrapy #31
- Buggy → fixed revision: `5f02ef82e8560242eb34b336f385addfdef3211d` → `dba7e39f61cbe2c22d3c9064f32f6e36d74f14b2`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_downloadermiddleware_cookies.py
- Triggering test(s) (run_test.sh):
  - `tests.test_downloadermiddleware_cookies.CookiesMiddlewareTest.test_do_not_break_on_non_utf8_header`
- Fix touches (file headers of bug_patch.txt): scrapy/http/cookies.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-32
- Bug: scrapy #32
- Buggy → fixed revision: `342cb622f1ea93268477da557099010bbd72529a` → `aa6a72707daabfb6217f52e4774f2ff038f83dcc`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_crawler.py
- Triggering test(s) (run_test.sh):
  - `tests.test_crawler.CrawlerProcessTest.test_crawler_process_accepts_dict`
- Fix touches (file headers of bug_patch.txt): scrapy/crawler.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-33
- Bug: scrapy #33
- Buggy → fixed revision: `2d216771976cd7aedfb88ae97418c2d4dcc84917` → `6dccb3a9b320a8d0808764ac8e6e88e663e2d52c`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_pipeline_media.py;tests/test_utils_log.py
- Triggering test(s) (run_test.sh):
  - `tests.test_pipeline_media.BaseMediaPipelineTestCase.test_default_item_completed`
  - `tests.test_utils_log.FailureToExcInfoTest.test_failure`
  - `tests.test_utils_log.FailureToExcInfoTest.test_non_failure`
- Fix touches (file headers of bug_patch.txt): scrapy/core/engine.py, scrapy/core/scraper.py, scrapy/downloadermiddlewares/robotstxt.py, scrapy/extensions/feedexport.py, scrapy/log.py, scrapy/pipelines/files.py, scrapy/pipelines/media.py, scrapy/utils/signal.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-34
- Bug: scrapy #34
- Buggy → fixed revision: `e521740b3951bacc80d3c9c1db8652ed5e914b89` → `773ea5a5ef76426dd91a8669542d2602082a5746`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_item.py
- Triggering test(s) (run_test.sh):
  - `tests.test_item.ItemTest.test_metaclass_with_fields_attribute`
  - `tests.test_item.ItemTest.test_metaclass_multiple_inheritance_simple`
  - `tests.test_item.ItemTest.test_metaclass_multiple_inheritance_diamond`
- Fix touches (file headers of bug_patch.txt): scrapy/item.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-35
- Bug: scrapy #35
- Buggy → fixed revision: `0a5bbbaed3e182d2151b6b34357667901ece353f` → `c3d3a9491412d2a91b0927a05908593dcd329e4a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_crawler.py
- Triggering test(s) (run_test.sh):
  - `tests.test_crawler.CrawlerRunnerTestCase.test_spidermanager_deprecation`
- Fix touches (file headers of bug_patch.txt): scrapy/crawler.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-36
- Bug: scrapy #36
- Buggy → fixed revision: `cb8140a42a27ede87b0880372024f2f1804618b8` → `cf9be5344a89dd8e14f8241ec69de9c984ec1e05`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_utils_misc/__init__.py
- Triggering test(s) (run_test.sh):
  - `tests.test_utils_misc.__init__.UtilsMiscTestCase.test_create_instance`
- Fix touches (file headers of bug_patch.txt): scrapy/utils/misc.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-37
- Bug: scrapy #37
- Buggy → fixed revision: `1d5c270ce8caf954ce83c8db262e2a35707e0c5e` → `f701f5b0db10faef08e4ed9a21b98fd72f9cfc9a`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_http_request.py
- Triggering test(s) (run_test.sh):
  - `tests.test_http_request.RequestTest.test_url_no_scheme`
- Fix touches (file headers of bug_patch.txt): scrapy/http/request/__init__.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-38
- Bug: scrapy #38
- Buggy → fixed revision: `6cc6bbb5fc5c102271829a554772effb0444023c` → `6c3970e6722191b642fd99c6c1bfed0d93010cab`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_http_request.py
- Triggering test(s) (run_test.sh):
  - `tests.test_http_request.FormRequestTest.test_from_response_clickdata_does_not_ignore_image`
- Fix touches (file headers of bug_patch.txt): scrapy/http/request/form.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-39
- Bug: scrapy #39
- Buggy → fixed revision: `692975acb40c6394424dfb728b1ffa46b3b3c55d` → `a1e8a8525d2312842c7e1cca8ba6e4e1a83084b7`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_spider.py
- Triggering test(s) (run_test.sh):
  - `tests.test_spider.DeprecationTest.test_make_requests_from_url_deprecated`
- Fix touches (file headers of bug_patch.txt): scrapy/spiders/__init__.py
- What broke / the fix, in words: not in the dataset metadata

## scrapy-40
- Bug: scrapy #40
- Buggy → fixed revision: `7d24df37380cd5a5b7394cd2534e240bd2eff0ca` → `f1d971a5c0cdfe0f4fe5619146cd6818324fc98e`
- Python version (bug.info): 3.8.3
- Test file (bug.info): tests/test_exporters.py
- Triggering test(s) (run_test.sh):
  - `tests.test_exporters.PythonItemExporterTest.test_other_python_types_item`
- Fix touches (file headers of bug_patch.txt): scrapy/exporters.py
- What broke / the fix, in words: not in the dataset metadata
