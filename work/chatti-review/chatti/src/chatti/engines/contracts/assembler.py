from __future__ import annotations
import json, re, zipfile
from pathlib import Path
from typing import Any
from docx import Document
from fpdf import FPDF
from chatti.engines.base import BaseEngine, EngineExecutionError
from chatti.model_gateway import HostModelGateway

PLACEHOLDER_RE = re.compile(r"\{\{[^{}]+\}\}")

class ContractAssembler(BaseEngine):
    engine_name = "contracts"
    def __init__(self, taxonomy_path: Path, clause_library_path: Path, model_gateway: HostModelGateway | None = None) -> None:
        super().__init__(model_gateway=model_gateway)
        self.taxonomy = json.loads(Path(taxonomy_path).read_text(encoding="utf-8"))
        self.clause_library = json.loads(Path(clause_library_path).read_text(encoding="utf-8"))

    def check_intake(self, prompt: str, provided_inputs: dict[str, Any], source_files: list[Path]) -> dict[str, Any]:
        inputs = dict(provided_inputs or {})
        domain_key = str(inputs.get("domain_key", "business_corporate")).strip()
        contract_key = str(inputs.get("contract_key", "msa")).strip()
        spec = self.taxonomy.get("domains", {}).get(domain_key, {}).get("contracts", {}).get(contract_key)
        if not spec:
            return {"status": "INCOMPLETE", "questions": [{"key": "contract_key", "type": "string", "prompt": "Unknown contract_key"}]}
        missing = [f for f in spec.get("required_inputs", []) if not str(inputs.get(f, "")).strip()]
        if missing:
            return {"status": "INCOMPLETE", "questions": [{"key": f, "type": "string", "prompt": f"Provide {f}"} for f in missing]}
        merged = dict(inputs)
        merged.update({"domain_key": domain_key, "contract_key": contract_key, "contract_title": spec["title"], "clause_keys": list(spec.get("clauses", []))})
        merged.setdefault("payment_schedule", "Net 30")
        return {"status": "READY", "validated_inputs": merged}

    def execute_and_export(self, validated_inputs: dict[str, Any], source_files: list[Path], output_dir: Path, base_filename: str, formats: tuple[str, ...]) -> dict[str, Any]:
        v = validated_inputs
        lines = [f"# {v['contract_title']}", f"**Party A:** {v['party_a_legal_name']} | **Party B:** {v['party_b_legal_name']}", f"**Effective Date:** {v['effective_date']} | **Governing Law:** {v['governing_state_country']}", ""]
        for ckey in v["clause_keys"]:
            cobj = self.clause_library["clauses"][ckey]
            body = cobj["body"]
            for k, val in v.items():
                if isinstance(val, (str, int, float)):
                    body = body.replace("{{" + k + "}}", str(val))
            lines.append(f"## {cobj['heading']}")
            lines.append("")
            lines.append(body)
            lines.append("")
        md_text = "\n".join(lines).strip() + "\n"
        if PLACEHOLDER_RE.search(md_text):
            raise EngineExecutionError("Unresolved contract placeholders.")
        out = Path(output_dir)
        out.mkdir(parents=True, exist_ok=True)
        artifacts: dict[str, dict[str, Any]] = {}
        if "md" in formats:
            p = out / f"{base_filename}.md"
            p.write_text(md_text, encoding="utf-8")
            artifacts["md"] = {"path": str(p), "bytes": p.stat().st_size, "verified": True}
        if "docx" in formats:
            p = out / f"{base_filename}.docx"
            doc = Document()
            for line in md_text.splitlines():
                if line.startswith("# "): doc.add_heading(line[2:], level=1)
                elif line.startswith("## "): doc.add_heading(line[3:], level=2)
                elif line.strip(): doc.add_paragraph(line)
            doc.save(str(p))
            if not zipfile.is_zipfile(p): raise EngineExecutionError("Invalid DOCX")
            artifacts["docx"] = {"path": str(p), "bytes": p.stat().st_size, "verified": True}
        if "pdf" in formats:
            p = out / f"{base_filename}.pdf"
            pdf = FPDF()
            pdf.set_auto_page_break(auto=True, margin=15)
            pdf.add_page()
            pdf.set_font("Helvetica", size=11)
            w = pdf.w - pdf.l_margin - pdf.r_margin
            for line in md_text.splitlines():
                pdf.multi_cell(w, 6, line.encode("latin-1", errors="replace").decode("latin-1"))
            pdf.output(str(p))
            raw = p.read_bytes()
            if not raw.startswith(b"%PDF-"): raise EngineExecutionError("Invalid PDF")
            artifacts["pdf"] = {"path": str(p), "bytes": len(raw), "verified": True}
        return {"artifacts": artifacts, "metadata": {"title": v["contract_title"]}}
