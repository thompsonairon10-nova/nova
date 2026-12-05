from __future__ import annotations
import zipfile
from pathlib import Path
from typing import Any
from fpdf import FPDF
from pptx import Presentation
from chatti.engines.base import BaseEngine, EngineExecutionError

class SlideDeckEngine(BaseEngine):
    engine_name = "slides"
    def check_intake(self, prompt: str, provided_inputs: dict[str, Any], source_files: list[Path]) -> dict[str, Any]:
        inputs = dict(provided_inputs or {})
        deck_title = str(inputs.get("deck_title", "")).strip()
        slides = inputs.get("slides")
        if not deck_title or not isinstance(slides, list) or not slides:
            return {"status": "INCOMPLETE", "questions": [{"key": "slides", "type": "object", "prompt": "Provide deck_title and slides"}]}
        return {"status": "READY", "validated_inputs": {"deck_title": deck_title, "slides": slides}}

    def execute_and_export(self, validated_inputs: dict[str, Any], source_files: list[Path], output_dir: Path, base_filename: str, formats: tuple[str, ...]) -> dict[str, Any]:
        out = Path(output_dir)
        out.mkdir(parents=True, exist_ok=True)
        artifacts: dict[str, dict[str, Any]] = {}
        deck_title, slides = validated_inputs["deck_title"], validated_inputs["slides"]
        if "pptx" in formats:
            p = out / f"{base_filename}.pptx"
            prs = Presentation()
            t = prs.slides.add_slide(prs.slide_layouts[0])
            t.shapes.title.text = deck_title
            for s in slides:
                sl = prs.slides.add_slide(prs.slide_layouts[1])
                sl.shapes.title.text = str(s.get("title", "Slide"))
            prs.save(str(p))
            if not zipfile.is_zipfile(p): raise EngineExecutionError("Invalid PPTX")
            artifacts["pptx"] = {"path": str(p), "bytes": p.stat().st_size, "verified": True}
        if "pdf" in formats:
            p = out / f"{base_filename}.pdf"
            pdf = FPDF()
            pdf.add_page()
            pdf.set_font("Helvetica", size=14)
            pdf.cell(0, 10, deck_title)
            pdf.output(str(p))
            artifacts["pdf"] = {"path": str(p), "bytes": p.stat().st_size, "verified": True}
        return {"artifacts": artifacts, "metadata": {"deck_title": deck_title}}
