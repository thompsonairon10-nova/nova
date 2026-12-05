from __future__ import annotations
import re
from pathlib import Path
from chatti.engines.base import BaseEngine, EngineExecutionError
from chatti.model_gateway import DelegatedModelError, HostModelGateway
from chatti.orchestrator.classifier import classify_engine
from chatti.orchestrator.models import EngineType, ExecutionStatus, OrchestratorRequest, OrchestratorResponse

DEFAULT_FORMATS: dict[EngineType, tuple[str, ...]] = {
    EngineType.CONTRACTS: ("md", "docx", "pdf"),
    EngineType.DOCUMENTS: ("md", "docx", "pdf"),
    EngineType.DIAGRAMS: ("svg", "png"),
    EngineType.CHARTS: ("png", "svg", "csv"),
    EngineType.SLIDES: ("pptx", "pdf"),
    EngineType.SEO: ("md", "json"),
}

def _slug_filename(prompt: str, engine: EngineType) -> str:
    cleaned = re.sub(r"[^a-z0-9]+", "_", (prompt or "").lower()).strip("_")
    return cleaned[:40] or f"{engine.value}_deliverable"

class UnifiedOrchestrator:
    def __init__(self, engines: dict[EngineType, BaseEngine], model_gateway: HostModelGateway | None = None) -> None:
        self.engines = engines
        self.model_gateway = model_gateway

    def dispatch(self, request: OrchestratorRequest) -> OrchestratorResponse:
        engine_type, confidence = classify_engine(request.prompt, request.explicit_engine)
        engine = self.engines.get(engine_type)
        if engine is None:
            return OrchestratorResponse(ExecutionStatus.FAILED, engine_type, confidence, f"No engine for {engine_type.value}")
        try:
            intake = engine.check_intake(request.prompt, dict(request.provided_inputs or {}), [Path(p) for p in (request.source_files or [])])
        except (EngineExecutionError, DelegatedModelError) as exc:
            return OrchestratorResponse(ExecutionStatus.FAILED, engine_type, confidence, str(exc))
        if intake.get("status") != "READY":
            return OrchestratorResponse(ExecutionStatus.INCOMPLETE_INTAKE, engine_type, confidence, f"Missing inputs for {engine_type.value}", missing_questions=list(intake.get("questions") or []))
        formats = request.formats if request.formats else DEFAULT_FORMATS[engine_type]
        base_name = request.base_filename or _slug_filename(request.prompt, engine_type)
        try:
            result = engine.execute_and_export(intake["validated_inputs"], [Path(p) for p in (request.source_files or [])], Path(request.output_dir), base_name, formats)
        except (EngineExecutionError, DelegatedModelError) as exc:
            return OrchestratorResponse(ExecutionStatus.FAILED, engine_type, confidence, str(exc))
        meta = dict(result.get("metadata") or {})
        if self.model_gateway and self.model_gateway.last_model_meta:
            meta["delegated_model"] = dict(self.model_gateway.last_model_meta)
        return OrchestratorResponse(ExecutionStatus.VERIFIED_SUCCESS, engine_type, confidence, f"Verified {engine_type.value} deliverable.", artifacts=dict(result.get("artifacts") or {}), metadata=meta)
