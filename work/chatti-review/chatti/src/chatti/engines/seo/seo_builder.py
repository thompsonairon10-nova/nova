from __future__ import annotations
import json, re
from pathlib import Path
from typing import Any
from chatti.engines.base import BaseEngine

class SeoSuiteEngine(BaseEngine):
    engine_name = "seo"
    def check_intake(self, prompt: str, provided_inputs: dict[str, Any], source_files: list[Path]) -> dict[str, Any]:
        inputs = dict(provided_inputs or {})
        kw = str(inputs.get("primary_keyword", "")).strip()
        title_tag = str(inputs.get("title_tag", "")).strip()
        meta_desc = str(inputs.get("meta_description", "")).strip()
        if not kw or not title_tag or not meta_desc:
            return {"status": "INCOMPLETE", "questions": [{"key": "seo_fields", "type": "object", "prompt": "Provide primary_keyword, title_tag, meta_description"}]}
        slug = re.sub(r"[^a-z0-9]+", "-", kw.lower()).strip("-") or "page"
        return {"status": "READY", "validated_inputs": {"primary_keyword": kw, "title_tag": title_tag, "meta_description": meta_desc, "slug": slug, "outline_headings": list(inputs.get("outline_headings") or [])}}

    def execute_and_export(self, validated_inputs: dict[str, Any], source_files: list[Path], output_dir: Path, base_filename: str, formats: tuple[str, ...]) -> dict[str, Any]:
        out = Path(output_dir)
        out.mkdir(parents=True, exist_ok=True)
        artifacts: dict[str, dict[str, Any]] = {}
        if "json" in formats:
            p = out / f"{base_filename}.json"
            p.write_text(json.dumps(validated_inputs, indent=2) + "\n", encoding="utf-8")
            artifacts["json"] = {"path": str(p), "bytes": p.stat().st_size, "verified": True}
        if "md" in formats:
            p = out / f"{base_filename}.md"
            p.write_text(f"# SEO Brief: {validated_inputs['primary_keyword']}\n", encoding="utf-8")
            artifacts["md"] = {"path": str(p), "bytes": p.stat().st_size, "verified": True}
        return {"artifacts": artifacts, "metadata": {"primary_keyword": validated_inputs["primary_keyword"]}}
