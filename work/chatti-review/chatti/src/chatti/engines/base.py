from __future__ import annotations
from abc import ABC, abstractmethod
from pathlib import Path
from typing import Any
from chatti.model_gateway import HostModelGateway

class EngineExecutionError(RuntimeError):
    pass

class BaseEngine(ABC):
    engine_name: str = "base"
    def __init__(self, model_gateway: HostModelGateway | None = None) -> None:
        self.model_gateway = model_gateway
    @abstractmethod
    def check_intake(self, prompt: str, provided_inputs: dict[str, Any], source_files: list[Path]) -> dict[str, Any]:
        raise NotImplementedError
    @abstractmethod
    def execute_and_export(self, validated_inputs: dict[str, Any], source_files: list[Path], output_dir: Path, base_filename: str, formats: tuple[str, ...]) -> dict[str, Any]:
        raise NotImplementedError
