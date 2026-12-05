from __future__ import annotations
import json, mimetypes, threading, urllib.error, urllib.parse, urllib.request
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from typing import Any, Callable
from chatti.app import build_chatti_orchestrator
from chatti.model_gateway import HostModelGateway
from chatti.orchestrator.models import EngineType, OrchestratorRequest
from chatti.protocol import HandoffDirection, HandoffEnvelope, HandoffReceipt, HandoffStatus, WorkPacket

PeerHandoffFn = Callable[[HandoffEnvelope], HandoffReceipt]

class ChattiUniversalAdapter:
    def __init__(self, app_name: str = "chatti", repo_root: Path | None = None, export_root: Path | None = None, peer_handlers: dict[str, PeerHandoffFn] | None = None, default_peer: str | None = None, model_gateway: HostModelGateway | None = None) -> None:
        self.app_name = app_name
        self.export_root = (export_root or Path("exports")).resolve()
        self.export_root.mkdir(parents=True, exist_ok=True)
        self.model_gateway = model_gateway or HostModelGateway()
        self.orchestrator = build_chatti_orchestrator(repo_root=repo_root, model_gateway=self.model_gateway)
        self.peer_handlers: dict[str, PeerHandoffFn] = dict(peer_handlers or {})
        self.default_peer = default_peer
        self.handoff_log: list[dict[str, Any]] = []

    def register_peer(self, peer_name: str, handler: PeerHandoffFn, set_default: bool = False) -> None:
        self.peer_handlers[peer_name] = handler
        if set_default or self.default_peer is None:
            self.default_peer = peer_name

    def execute_packet(self, packet: WorkPacket | dict[str, Any]) -> dict[str, Any]:
        pkt = packet if isinstance(packet, WorkPacket) else WorkPacket.from_dict(packet)
        self.model_gateway.bind_packet_context(pkt.source_app, pkt.correlation_id, pkt.context)
        rel_dir = Path(pkt.output_dir)
        out_dir = (self.export_root / rel_dir.name).resolve() if rel_dir.is_absolute() else (self.export_root / rel_dir).resolve()
        if not str(out_dir).startswith(str(self.export_root)):
            out_dir = self.export_root
        explicit_engine = EngineType(pkt.engine) if pkt.engine else None
        req = OrchestratorRequest(pkt.prompt, explicit_engine, pkt.inputs, [Path(p) for p in pkt.source_files], out_dir, pkt.base_filename, tuple(pkt.formats))
        resp = self.orchestrator.dispatch(req)
        enriched: dict[str, dict[str, Any]] = {}
        for fmt, info in resp.artifacts.items():
            item = dict(info)
            art_path = Path(item["path"]).resolve()
            if str(art_path).startswith(str(self.export_root)):
                rel_path = art_path.relative_to(self.export_root).as_posix()
                item["download_endpoint"] = f"/v1/files?path={urllib.parse.quote(rel_path)}"
            enriched[fmt] = item
        result: dict[str, Any] = {
            "packet_id": pkt.packet_id,
            "correlation_id": pkt.correlation_id,
            "handled_by": self.app_name,
            "status": resp.status.value,
            "engine": resp.engine.value if resp.engine else None,
            "confidence_score": resp.confidence_score,
            "message": resp.message,
            "missing_questions": resp.missing_questions,
            "artifacts": enriched,
            "metadata": resp.metadata,
        }
        next_peer = pkt.context.get("handoff_to_peer")
        if next_peer and resp.status.value == "verified_success":
            receipt = self.handoff_to_peer(str(next_peer), str(pkt.context.get("handoff_task_type", "downstream_execution")), str(pkt.context.get("handoff_instruction", "Process artifacts")), {"chatti_result": result}, enriched, pkt.correlation_id, pkt.context.get("handoff_callback_url"))
            result["peer_handoff_receipt"] = receipt.to_dict()
        return result

    def handoff_to_peer(self, to_app: str | None, task_type: str, instruction: str, payload: dict[str, Any] | None = None, artifacts: dict[str, Any] | None = None, correlation_id: str | None = None, callback_url: str | None = None) -> HandoffReceipt:
        target = to_app or self.default_peer
        if not target:
            raise ValueError("No target peer app specified.")
        envelope = HandoffEnvelope(correlation_id=correlation_id or f"corr_{len(self.handoff_log)+1:04d}", direction=HandoffDirection.FROM_CHATTI, from_app=self.app_name, to_app=target, task_type=task_type, instruction=instruction, payload=dict(payload or {}), artifacts=dict(artifacts or {}), callback_url=callback_url)
        if target in self.peer_handlers:
            receipt = self.peer_handlers[target](envelope)
        elif callback_url:
            receipt = self._post_handoff_http(callback_url, envelope)
        else:
            receipt = HandoffReceipt(envelope.handoff_id, envelope.correlation_id, target, HandoffStatus.FAILED, error=f"No handler for {target}")
        self.handoff_log.append({"envelope": envelope.to_dict(), "receipt": receipt.to_dict()})
        if receipt.follow_up_packet:
            receipt.outputs["follow_up_execution"] = self.execute_packet(receipt.follow_up_packet)
        return receipt

    def receive_handoff_from_peer(self, envelope: HandoffEnvelope | dict[str, Any]) -> HandoffReceipt:
        env = envelope if isinstance(envelope, HandoffEnvelope) else HandoffEnvelope.from_dict(envelope)
        pkt_data = dict(env.payload)
        pkt_data.setdefault("prompt", env.instruction or env.task_type)
        pkt_data.setdefault("source_app", env.from_app)
        pkt_data.setdefault("target_app", self.app_name)
        pkt_data.setdefault("correlation_id", env.correlation_id)
        exec_result = self.execute_packet(pkt_data)
        status = HandoffStatus.COMPLETED if exec_result["status"] == "verified_success" else (HandoffStatus.NEEDS_INPUT if exec_result["status"] == "incomplete_intake" else HandoffStatus.FAILED)
        receipt = HandoffReceipt(env.handoff_id, env.correlation_id, self.app_name, status, exec_result, exec_result.get("artifacts", {}), error=None if status != HandoffStatus.FAILED else exec_result.get("message"))
        self.handoff_log.append({"envelope": env.to_dict(), "receipt": receipt.to_dict()})
        return receipt

    def _post_handoff_http(self, url: str, envelope: HandoffEnvelope) -> HandoffReceipt:
        req = urllib.request.Request(url, data=envelope.to_json().encode("utf-8"), headers={"Content-Type": "application/json"}, method="POST")
        try:
            with urllib.request.urlopen(req, timeout=30) as resp:
                return HandoffReceipt.from_dict(json.loads(resp.read().decode("utf-8")))
        except Exception as exc:
            return HandoffReceipt(envelope.handoff_id, envelope.correlation_id, envelope.to_app, HandoffStatus.FAILED, error=str(exc))

class ChattiHttpBridge:
    def __init__(self, adapter: ChattiUniversalAdapter, host: str = "0.0.0.0", port: int = 8765) -> None:
        self.adapter = adapter
        self.host = host
        self._server = ThreadingHTTPServer((host, port), self._make_handler())
        self.port = self._server.server_address[1]
        self._thread: threading.Thread | None = None

    @property
    def base_url(self) -> str:
        return f"http://{self.host}:{self.port}"

    def _make_handler(self) -> type[BaseHTTPRequestHandler]:
        adapter = self.adapter
        class Handler(BaseHTTPRequestHandler):
            def log_message(self, format: str, *args: Any) -> None: return
            def _send_json(self, code: int, payload: dict[str, Any]) -> None:
                raw = json.dumps(payload).encode("utf-8")
                self.send_response(code)
                self.send_header("Content-Type", "application/json")
                self.send_header("Content-Length", str(len(raw)))
                self.end_headers()
                self.wfile.write(raw)
            def do_GET(self) -> None:
                parsed = urllib.parse.urlparse(self.path)
                if parsed.path == "/health":
                    self._send_json(200, {"status": "ok", "app": adapter.app_name, "zero_api_keys": True})
                elif parsed.path == "/v1/files":
                    rel = urllib.parse.parse_qs(parsed.query).get("path", [""])[0]
                    target = (adapter.export_root / rel).resolve()
                    if not rel or not str(target).startswith(str(adapter.export_root)) or not target.is_file():
                        self._send_json(404, {"error": "file_not_found"})
                        return
                    data = target.read_bytes()
                    self.send_response(200)
                    self.send_header("Content-Type", mimetypes.guess_type(target.name)[0] or "application/octet-stream")
                    self.send_header("Content-Length", str(len(data)))
                    self.end_headers()
                    self.wfile.write(data)
                else:
                    self._send_json(404, {"error": "not_found"})
            def do_POST(self) -> None:
                length = int(self.headers.get("Content-Length", "0"))
                data = json.loads(self.rfile.read(length).decode("utf-8") if length > 0 else "{}")
                if self.path == "/v1/packet": self._send_json(200, adapter.execute_packet(data))
                elif self.path == "/v1/handoff": self._send_json(200, adapter.receive_handoff_from_peer(data).to_dict())
                else: self._send_json(404, {"error": "not_found"})
        return Handler

    def start(self) -> str:
        if self._thread is None:
            self._thread = threading.Thread(target=self._server.serve_forever, daemon=True)
            self._thread.start()
        return self.base_url

    def stop(self) -> None:
        self._server.shutdown()
        self._server.server_close()
        if self._thread is not None:
            self._thread.join(timeout=5)
            self._thread = None

class ExternalAppClient:
    def __init__(self, base_url: str, app_name: str) -> None:
        self.base_url = base_url.rstrip("/")
        self.app_name = app_name
    def send_packet(self, packet: WorkPacket) -> dict[str, Any]:
        packet.source_app = self.app_name
        req = urllib.request.Request(f"{self.base_url}/v1/packet", data=packet.to_json().encode("utf-8"), headers={"Content-Type": "application/json"}, method="POST")
        with urllib.request.urlopen(req, timeout=30) as resp:
            return json.loads(resp.read().decode("utf-8"))
