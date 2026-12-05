from __future__ import annotations
import json, tempfile, threading, urllib.request
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from chatti.adapter import ChattiHttpBridge, ChattiUniversalAdapter, ExternalAppClient
from chatti.protocol import WorkPacket

def run_test() -> dict[str, object]:
    with tempfile.TemporaryDirectory() as tmp:
        tmp_path = Path(tmp)
        handoffs = []
        class AndroidHandler(BaseHTTPRequestHandler):
            def log_message(self, format: str, *args: object) -> None: return
            def do_POST(self) -> None:
                data = json.loads(self.rfile.read(int(self.headers.get("Content-Length", "0"))).decode("utf-8"))
                if self.path == "/v1/model/complete":
                    resp = {"request_id": data["request_id"], "provider": "android_active_provider", "model": "android_active_model", "content": "", "parsed_json": {"title": "Mobile Spec", "sections": [{"level": 2, "heading": "Zero-Key", "body": "Delegated to phone model."}]}, "error": None}
                elif self.path == "/v1/peer/handoff":
                    handoffs.append(data)
                    resp = {"handoff_id": data["handoff_id"], "correlation_id": data["correlation_id"], "responder_app": "android_sdk_app", "status": "completed", "outputs": {"ok": True}, "artifacts": data.get("artifacts", {}), "follow_up_packet": None, "error": None}
                else:
                    resp = {"error": "not_found"}
                raw = json.dumps(resp).encode("utf-8")
                self.send_response(200)
                self.send_header("Content-Type", "application/json")
                self.send_header("Content-Length", str(len(raw)))
                self.end_headers()
                self.wfile.write(raw)
        srv = ThreadingHTTPServer(("127.0.0.1", 0), AndroidHandler)
        threading.Thread(target=srv.serve_forever, daemon=True).start()
        android_url = f"http://127.0.0.1:{srv.server_address[1]}"
        bridge = ChattiHttpBridge(ChattiUniversalAdapter("chatti", export_root=tmp_path / "exports"), host="127.0.0.1", port=0)
        chatti_url = bridge.start()
        try:
            client = ExternalAppClient(chatti_url, "android_sdk_app")
            res = client.send_packet(WorkPacket(prompt="Draft spec", engine="documents", formats=["md", "docx", "pdf"], base_filename="spec", context={"model_callback_url": f"{android_url}/v1/model/complete", "handoff_to_peer": "android_sdk_app", "handoff_callback_url": f"{android_url}/v1/peer/handoff"}))
            assert res["status"] == "verified_success"
            assert res["metadata"]["delegated_model"]["model"] == "android_active_model"
            assert len(handoffs) == 1
            dl = res["artifacts"]["pdf"]["download_endpoint"]
            with urllib.request.urlopen(f"{chatti_url}{dl}", timeout=10) as r:
                assert r.read().startswith(b"%PDF-")
            return {"status": "PASSED", "model": res["metadata"]["delegated_model"], "artifacts": list(res["artifacts"].keys())}
        finally:
            bridge.stop()
            srv.shutdown()

if __name__ == "__main__":
    print(json.dumps(run_test(), indent=2))
