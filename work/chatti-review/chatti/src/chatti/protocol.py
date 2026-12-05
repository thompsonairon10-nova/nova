from __future__ import annotations
import json, time, uuid
from dataclasses import dataclass, field
from enum import Enum
from typing import Any

class HandoffDirection(str, Enum):
    TO_CHATTI = "to_chatti"
    FROM_CHATTI = "from_chatti"

class HandoffStatus(str, Enum):
    PENDING = "pending"
    ACCEPTED = "accepted"
    COMPLETED = "completed"
    FAILED = "failed"
    NEEDS_INPUT = "needs_input"

@dataclass
class WorkPacket:
    packet_id: str = field(default_factory=lambda: f"pkt_{uuid.uuid4().hex[:12]}")
    correlation_id: str = field(default_factory=lambda: f"corr_{uuid.uuid4().hex[:12]}")
    source_app: str = "external_app"
    target_app: str = "chatti"
    prompt: str = ""
    engine: str | None = None
    inputs: dict[str, Any] = field(default_factory=dict)
    source_files: list[str] = field(default_factory=list)
    output_dir: str = "exports"
    base_filename: str | None = None
    formats: list[str] = field(default_factory=list)
    context: dict[str, Any] = field(default_factory=dict)
    created_at: float = field(default_factory=time.time)

    def to_dict(self) -> dict[str, Any]:
        return self.__dict__.copy()

    def to_json(self) -> str:
        return json.dumps(self.to_dict())

    @classmethod
    def from_dict(cls, data: dict[str, Any]) -> "WorkPacket":
        return cls(
            packet_id=str(data.get("packet_id") or f"pkt_{uuid.uuid4().hex[:12]}"),
            correlation_id=str(data.get("correlation_id") or f"corr_{uuid.uuid4().hex[:12]}"),
            source_app=str(data.get("source_app", "external_app")),
            target_app=str(data.get("target_app", "chatti")),
            prompt=str(data.get("prompt", "")),
            engine=data.get("engine"),
            inputs=dict(data.get("inputs") or {}),
            source_files=list(data.get("source_files") or []),
            output_dir=str(data.get("output_dir", "exports")),
            base_filename=data.get("base_filename"),
            formats=list(data.get("formats") or []),
            context=dict(data.get("context") or {}),
            created_at=float(data.get("created_at") or time.time()),
        )

@dataclass
class HandoffEnvelope:
    handoff_id: str = field(default_factory=lambda: f"ho_{uuid.uuid4().hex[:12]}")
    correlation_id: str = field(default_factory=lambda: f"corr_{uuid.uuid4().hex[:12]}")
    direction: HandoffDirection = HandoffDirection.FROM_CHATTI
    from_app: str = "chatti"
    to_app: str = "external_app"
    task_type: str = "general_handoff"
    instruction: str = ""
    payload: dict[str, Any] = field(default_factory=dict)
    artifacts: dict[str, Any] = field(default_factory=dict)
    callback_url: str | None = None
    created_at: float = field(default_factory=time.time)

    def to_dict(self) -> dict[str, Any]:
        d = self.__dict__.copy()
        d["direction"] = self.direction.value
        return d

    def to_json(self) -> str:
        return json.dumps(self.to_dict())

    @classmethod
    def from_dict(cls, data: dict[str, Any]) -> "HandoffEnvelope":
        return cls(
            handoff_id=str(data.get("handoff_id") or f"ho_{uuid.uuid4().hex[:12]}"),
            correlation_id=str(data.get("correlation_id") or f"corr_{uuid.uuid4().hex[:12]}"),
            direction=HandoffDirection(str(data.get("direction", HandoffDirection.FROM_CHATTI.value))),
            from_app=str(data.get("from_app", "chatti")),
            to_app=str(data.get("to_app", "external_app")),
            task_type=str(data.get("task_type", "general_handoff")),
            instruction=str(data.get("instruction", "")),
            payload=dict(data.get("payload") or {}),
            artifacts=dict(data.get("artifacts") or {}),
            callback_url=data.get("callback_url"),
            created_at=float(data.get("created_at") or time.time()),
        )

@dataclass
class HandoffReceipt:
    handoff_id: str
    correlation_id: str
    responder_app: str
    status: HandoffStatus = HandoffStatus.COMPLETED
    outputs: dict[str, Any] = field(default_factory=dict)
    artifacts: dict[str, Any] = field(default_factory=dict)
    follow_up_packet: dict[str, Any] | None = None
    error: str | None = None
    completed_at: float = field(default_factory=time.time)

    def to_dict(self) -> dict[str, Any]:
        d = self.__dict__.copy()
        d["status"] = self.status.value
        return d

    def to_json(self) -> str:
        return json.dumps(self.to_dict())

    @classmethod
    def from_dict(cls, data: dict[str, Any]) -> "HandoffReceipt":
        return cls(
            handoff_id=str(data["handoff_id"]),
            correlation_id=str(data["correlation_id"]),
            responder_app=str(data.get("responder_app", "unknown_peer")),
            status=HandoffStatus(str(data.get("status", HandoffStatus.COMPLETED.value))),
            outputs=dict(data.get("outputs") or {}),
            artifacts=dict(data.get("artifacts") or {}),
            follow_up_packet=data.get("follow_up_packet"),
            error=data.get("error"),
            completed_at=float(data.get("completed_at") or time.time()),
        )

@dataclass
class ModelRequest:
    request_id: str = field(default_factory=lambda: f"mreq_{uuid.uuid4().hex[:12]}")
    correlation_id: str = ""
    caller_app: str = "chatti"
    system_prompt: str = ""
    user_prompt: str = ""
    json_schema: dict[str, Any] | None = None
    temperature: float = 0.2
    max_tokens: int = 2048

    def to_dict(self) -> dict[str, Any]:
        return self.__dict__.copy()

    @classmethod
    def from_dict(cls, data: dict[str, Any]) -> "ModelRequest":
        return cls(
            request_id=str(data.get("request_id") or f"mreq_{uuid.uuid4().hex[:12]}"),
            correlation_id=str(data.get("correlation_id", "")),
            caller_app=str(data.get("caller_app", "chatti")),
            system_prompt=str(data.get("system_prompt", "")),
            user_prompt=str(data.get("user_prompt", "")),
            json_schema=data.get("json_schema"),
            temperature=float(data.get("temperature", 0.2)),
            max_tokens=int(data.get("max_tokens", 2048)),
        )

@dataclass
class ModelResponse:
    request_id: str
    provider: str = "host_delegated"
    model: str = "host_active_model"
    content: str = ""
    parsed_json: dict[str, Any] | None = None
    error: str | None = None

    def to_dict(self) -> dict[str, Any]:
        return self.__dict__.copy()

    @classmethod
    def from_dict(cls, data: dict[str, Any]) -> "ModelResponse":
        return cls(
            request_id=str(data["request_id"]),
            provider=str(data.get("provider", "host_delegated")),
            model=str(data.get("model", "host_active_model")),
            content=str(data.get("content", "")),
            parsed_json=data.get("parsed_json"),
            error=data.get("error"),
        )
