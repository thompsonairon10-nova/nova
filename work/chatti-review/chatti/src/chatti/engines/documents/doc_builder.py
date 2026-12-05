from __future__ import annotations
import json, re, zipfile
from pathlib import Path
from typing import Any
from docx import Document
from fpdf import FPDF
from chatti.engines.base import BaseEngine, EngineExecutionError

PLACEHOLDER_RE = re.compile(r"\{\{[^{}]+\}\}")

class DocumentBuilderEngine(BaseEngine):
    engine_name = "documents"
    def check_intake(self, prompt: str, provided_inputs: dict[str, Any], source_files: list[Path]) -> dict[str, Any]:
        inputs = dict(provided_inputs or {})
        title = str(inputs.get("title", "")).strip()
        sections = inputs.get("sections")
        if (not title or not sections) and prompt.strip() and self.model_gateway and self.model_gateway.has_bound_model():
            resp = self.model_gateway.complete(
                system_prompt="Return strict JSON with keys title and sections (list of {level, heading, body}). Never use {{placeholders}}.",
                user_prompt=prompt,
                json_schema={"type": "object", "required": ["title", "sections"]},
            )
            data = resp.parsed_json or json.loads(resp.content)
            title = title or str(data.get("title", "")).strip()
            sections = sections or data.get("sections")
        questions: list[dict[str, Any]] = []
        if not title:
            questions.append({"key": "title", "type": "string", "prompt": "Document title"})
        if not isinstance(sections, list) or not sections:
            questions.append({"key": "sections", "type": "list[object]", "prompt": "List of sections"})
        if questions:
            return {"status": "INCOMPLETE", "questions": questions}
        clean_sections = []
        for idx, s in enumerate(sections):
            h = str(s.get("heading", f"Section {idx + 1}")).strip()
            b = str(s.get("body", "")).strip()
            if PLACEHOLDER_RE.search(h) or PLACEHOLDER_RE.search(b):
                raise EngineExecutionError("Unresolved placeholder in document section.")
            clean_sections.append({"level": int(s.get("level", 2)), "heading": h, "body": b})
        return {"status": "READY", "validated_inputs": {"title": title, "sections": clean_sections}}

    def execute_and_export(self, validated_inputs: dict[str, Any], source_files: list[Path], output_dir: Path, base_filename: str, formats: tuple[str, ...]) -> dict[str, Any]:
        out = Path(output_dir)
        out.mkdir(parents=True, exist_ok=True)
        title = validated_inputs["title"]
        sections = validated_inputs["sections"]
        md_lines = [f"# {title}", ""]
        for s in sections:
            md_lines.append(("#" * s["level"]) + " " + s["heading"])
            md_lines.append("")
            md_lines.append(s["body"])
            md_lines.append("")
        md_text = "\n".join(md_lines).strip() + "\n"
        artifacts: dict[str, dict[str, Any]] = {}
        if "md" in formats:
            p = out / f"{base_filename}.md"
            p.write_text(md_text, encoding="utf-8")
            artifacts["md"] = {"path": str(p), "bytes": p.stat().st_size, "verified": True}
        if "docx" in formats:
            p = out / f"{base_filename}.docx"
            doc = Document()
            doc.add_heading(title, level=0)
            for s in sections:
                doc.add_heading(s["heading"], level=min(4, max(1, s["level"] - 1)))
                doc.add_paragraph(s["body"])
            doc.save(str(p))
            if not zipfile.is_zipfile(p): raise EngineExecutionError("Invalid DOCX")
            artifacts["docx"] = {"path": str(p), "bytes": p.stat().st_size, "verified": True}
        if "pdf" in formats:
            p = out / f"{base_filename}.pdf"
            pdf = FPDF()
            pdf.set_auto_page_break(auto=True, margin=15)
            pdf.add_page()
            w = pdf.w - pdf.l_margin - pdf.r_margin
            pdf.set_font("Helvetica", style="B", size=16)
            pdf.multi_cell(w, 10, title.encode("latin-1", errors="replace").decode("latin-1"))
            for s in sections:
                pdf.ln(3)
                pdf.set_font("Helvetica", style="B", size=13)
                pdf.multi_cell(w, 8, s["heading"].encode("latin-1", errors="replace").decode("latin-1"))
                pdf.set_font("Helvetica", size=11)
                pdf.multi_cell(w, 6, s["body"].encode("latin-1", errors="replace").decode("latin-1"))
            pdf.output(str(p))
            raw = p.read_bytes()
            if not raw.startswith(b"%PDF-"): raise EngineExecutionError("Invalid PDF")
            artifacts["pdf"] = {"path": str(p), "bytes": len(raw), "verified": True}
        return {"artifacts": artifacts, "metadata": {"title": title, "section_count": len(sections)}}
