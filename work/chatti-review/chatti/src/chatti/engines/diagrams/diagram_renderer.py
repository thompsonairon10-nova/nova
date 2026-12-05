from __future__ import annotations
import html, xml.etree.ElementTree as ET
from pathlib import Path
from typing import Any
from PIL import Image, ImageDraw, ImageFont
from chatti.engines.base import BaseEngine

class DiagramRendererEngine(BaseEngine):
    engine_name = "diagrams"
    def check_intake(self, prompt: str, provided_inputs: dict[str, Any], source_files: list[Path]) -> dict[str, Any]:
        inputs = dict(provided_inputs or {})
        title = str(inputs.get("title", "")).strip()
        nodes = inputs.get("nodes")
        edges = inputs.get("edges", [])
        if not title or not isinstance(nodes, list) or not nodes:
            return {"status": "INCOMPLETE", "questions": [{"key": "title_and_nodes", "type": "object", "prompt": "Provide title and nodes"}]}
        clean_nodes = [{"id": str(n["id"]).strip(), "label": str(n["label"]).strip()} for n in nodes]
        clean_edges = [{"from": str(e["from"]).strip(), "to": str(e["to"]).strip()} for e in edges]
        return {"status": "READY", "validated_inputs": {"title": title, "nodes": clean_nodes, "edges": clean_edges}}

    def execute_and_export(self, validated_inputs: dict[str, Any], source_files: list[Path], output_dir: Path, base_filename: str, formats: tuple[str, ...]) -> dict[str, Any]:
        out = Path(output_dir)
        out.mkdir(parents=True, exist_ok=True)
        nodes, edges, title = validated_inputs["nodes"], validated_inputs["edges"], validated_inputs["title"]
        w, h = 640, 260
        pos = {n["id"]: (40 + i * 260, 100) for i, n in enumerate(nodes)}
        artifacts: dict[str, dict[str, Any]] = {}
        if "svg" in formats:
            lines = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}">', f'<rect width="{w}" height="{h}" fill="#fff"/>', f'<text x="40" y="36" font-size="18">{html.escape(title)}</text>']
            for e in edges:
                x1, y1 = pos[e["from"]]
                x2, y2 = pos[e["to"]]
                lines.append(f'<line x1="{x1+100}" y1="{y1+30}" x2="{x2+100}" y2="{y2+30}" stroke="#334155" stroke-width="2"/>')
            for n in nodes:
                x, y = pos[n["id"]]
                lines.append(f'<rect x="{x}" y="{y}" width="200" height="60" rx="8" fill="#f1f5f9" stroke="#0f172a"/>')
                lines.append(f'<text x="{x+100}" y="{y+35}" text-anchor="middle" font-size="13">{html.escape(n["label"])}</text>')
            lines.append("</svg>")
            p = out / f"{base_filename}.svg"
            p.write_text("\n".join(lines) + "\n", encoding="utf-8")
            ET.fromstring(p.read_text(encoding="utf-8"))
            artifacts["svg"] = {"path": str(p), "bytes": p.stat().st_size, "verified": True}
        if "png" in formats:
            img = Image.new("RGB", (w, h), color=(255, 255, 255))
            draw = ImageDraw.Draw(img)
            font = ImageFont.load_default()
            draw.text((40, 20), title, fill=(15, 23, 42), font=font)
            for n in nodes:
                x, y = pos[n["id"]]
                draw.rectangle([x, y, x + 200, y + 60], outline=(15, 23, 42), width=2)
                draw.text((x + 12, y + 24), n["label"], fill=(15, 23, 42), font=font)
            p = out / f"{base_filename}.png"
            img.save(str(p), format="PNG")
            artifacts["png"] = {"path": str(p), "bytes": p.stat().st_size, "verified": True}
        return {"artifacts": artifacts, "metadata": {"title": title}}
