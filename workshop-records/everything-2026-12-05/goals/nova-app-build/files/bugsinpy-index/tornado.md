# tornado — BugsInPy entries

Project: tornado · Upstream: https://github.com/tornadoweb/tornado · Bugs in this file: 16
Generated 2026-11-21 from the BugsInPy dataset's own metadata files (bug.info, run_test.sh, bug_patch.txt). Nothing from the dataset was executed.
Each entry is headed `## <project>-<bug id>` so one entry can be sliced out on its own.

## tornado-1
- Bug: tornado #1
- Buggy → fixed revision: `6a5a0bfa370b6c0d3dbbf9589a560a98202d2baa` → `4677c54cc18bbfbdf0f4dadf11610fab6203fd63`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/websocket_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.websocket_test.WebSocketTest.test_nodelay`
- Fix touches (file headers of bug_patch.txt): tornado/websocket.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-2
- Bug: tornado #2
- Buggy → fixed revision: `2ca8821d006f6693f920a4b183a3a7c985a5c8ad` → `4f486a4aec746e9d66441600ee3b0743228b061c`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/httpclient_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.httpclient_test.HTTPClientCommonTestCase.test_redirect_put_without_body`
- Fix touches (file headers of bug_patch.txt): tornado/http1connection.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-3
- Bug: tornado #3
- Buggy → fixed revision: `940fd87fe9145d1154c8457221f86d56ea063c65` → `aa622e724f80e0f7fcee369f75d69d1db13d72f2`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/httpclient_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.httpclient_test.SyncHTTPClientSubprocessTest`
- Fix touches (file headers of bug_patch.txt): tornado/httpclient.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-4
- Bug: tornado #4
- Buggy → fixed revision: `a8420fc681c5423d072978f00eab4d0645057d16` → `db529031a1e1a6e951826aba0b7d0b18f05cd4c7`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/web_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.web_test.StaticFileTest.test_static_with_range_neg_past_start`
  - `tornado.test.web_test.StaticFileTest.test_static_unsatisfiable_range_end_less_than_start`
- Fix touches (file headers of bug_patch.txt): tornado/web.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-5
- Bug: tornado #5
- Buggy → fixed revision: `2d4053daa56c609d642b214399e046671d4a593e` → `886643965b5cb782503d8d7b374b7a794ec2077b`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/ioloop_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.ioloop_test.TestPeriodicCallbackMath.test_clock_backwards`
- Fix touches (file headers of bug_patch.txt): tornado/ioloop.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-6
- Bug: tornado #6
- Buggy → fixed revision: `fb74e4816ccfa7fc6a7abd8c8aab1f415cfc1b13` → `2905ee4fb3c283d40b10f609359e189c83a0dc06`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/asyncio_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.asyncio_test.LeakTest.test_ioloop_close_leak`
  - `tornado.test.asyncio_test.LeakTest.test_asyncio_close_leak`
- Fix touches (file headers of bug_patch.txt): tornado/ioloop.py, tornado/platform/asyncio.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-7
- Bug: tornado #7
- Buggy → fixed revision: `fa3409179588536f2f743d16e537f6f9827fa92f` → `a3b44cd701e0e82693363701bc0346b0125d2362`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/ioloop_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.ioloop_test.TestIOLoopFutures.test_run_in_executor_native`
- Fix touches (file headers of bug_patch.txt): tornado/ioloop.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-8
- Bug: tornado #8
- Buggy → fixed revision: `34c43f4775971ab9b2b8ed43356f218add6387b2` → `5d4a9ab26372efd255bbb29fde55c41395ed17b1`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/websocket_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.websocket_test.WebSocketTest.test_missing_websocket_key`
- Fix touches (file headers of bug_patch.txt): tornado/websocket.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-9
- Bug: tornado #9
- Buggy → fixed revision: `c9d2a3fa573987629ad576e991c2f3b65f4daab4` → `86cc31f52992fb9d11f92de6fd5496842fea2265`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/httputil_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.httputil_test.TestUrlConcat.test_url_concat_none_params`
- Fix touches (file headers of bug_patch.txt): tornado/httputil.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-10
- Bug: tornado #10
- Buggy → fixed revision: `ecd8968c5135b810cd607b5902dda2cd32122b39` → `5931d913b4ea250891a0b582f1f8b2901b868c79`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/websocket_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.websocket_test.WebSocketTest.test_render_message`
- Fix touches (file headers of bug_patch.txt): tornado/web.py, tornado/websocket.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-11
- Bug: tornado #11
- Buggy → fixed revision: `79ef301eb05cac82c075198e502d94dad296f6aa` → `1131c9b50a6a4c0868d0d6fa5e0be077cf8fd1ca`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/httpserver_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.httpserver_test.HTTPServerRawTest.test_chunked_request_uppercase`
- Fix touches (file headers of bug_patch.txt): tornado/http1connection.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-12
- Bug: tornado #12
- Buggy → fixed revision: `4ee9ba94de11aaa4f932560fa2b3d8ceb8c61d2a` → `301f52b532c071a0d2fec1eb7c23f2714bb38567`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/auth_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.auth_test.AuthTest.test_facebook_login`
- Fix touches (file headers of bug_patch.txt): tornado/auth.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-13
- Bug: tornado #13
- Buggy → fixed revision: `d7d9c467cda38f4c9352172ba7411edc29a85196` → `34903f9e1a99441b2729bbe6f1d65d46cf352ea7`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/http1connection_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.http1connection_test.HTTP1ConnectionTest.test_http10_no_content_length`
- Fix touches (file headers of bug_patch.txt): tornado/http1connection.py, tornado/test/runtests.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-14
- Bug: tornado #14
- Buggy → fixed revision: `81ee310adcd905fbdf7c98d9fb6ef0c5a46026c2` → `1d02ed606f1c52636462633d009bdcbaac644331`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/ioloop_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.ioloop_test.TestIOLoopCurrent.test_force_current`
- Fix touches (file headers of bug_patch.txt): tornado/ioloop.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-15
- Bug: tornado #15
- Buggy → fixed revision: `fdfaf3dffa49479c7461050eacca07bc5ee8d207` → `ecb3ea7543cc942659faf3d2144853018afa6139`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/web_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.web_test.StaticFileTest.test_path_traversal_protection`
- Fix touches (file headers of bug_patch.txt): setup.py, tornado/web.py
- What broke / the fix, in words: not in the dataset metadata

## tornado-16
- Bug: tornado #16
- Buggy → fixed revision: `b450ff270df0395ee80f4ee5896a92bfe7f9b6ae` → `d1676810ef5972c4defb0a710a1d8f8a0018983b`
- Python version (bug.info): 3.7.0
- Test file (bug.info): tornado/test/gen_test.py
- Triggering test(s) (run_test.sh):
  - `tornado.test.gen_test.WaitIteratorTest.test_no_ref`
- Fix touches (file headers of bug_patch.txt): tornado/gen.py
- What broke / the fix, in words: not in the dataset metadata
