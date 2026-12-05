from __future__ import annotations
from dataclasses import dataclass, field
from enum import Enum
from pathlib import Path
from typing import Any

class EngineType(str, Enum):
    CONTRACTS = "contracts"
    DOCUMENTS = "documents"
    DIAGRAMS = "diagrams"
    CHARTS = "charts"
    SLIDES = "slides"
    SEO = "seo"

class ExecutionStatus(str, Enum):
    VERIFIED_SUCCESS = "verified_success"
    INCOMPLETE_INTAKE = "incomplete_intake"
    FAILED = "failed"

@dataclass
class OrchestratorRequest:
    prompt: str
    explicit_engine: EngineType | None = None
    provided_inputs: dict[str, Any] = field(default_factory=dict)
    source_files: list[Path] = field(default_factory=list)
    output_dir: Path = Path("exports")
    base_filename: str | None = None
    formats: tuple[str, ...] = ()

@dataclass
class OrchestratorResponse:
    status: ExecutionStatus
    engine: EngineType | None
    confidence_score: float
    message: str
    missing_questions: list[dict[str, Any]] = field(default_factory=list)
    artifacts: dict[str, dict[str, Any]] = field(default_factory=dict)
    metadata: dict[str, Any] = field(default_factory=dict)
