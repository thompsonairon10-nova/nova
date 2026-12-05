from __future__ import annotations
import csv
from pathlib import Path
from typing import Any
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from chatti.engines.base import BaseEngine

class ChartRendererEngine(BaseEngine):
    engine_name = "charts"
    def check_intake(self, prompt: str, provided_inputs: dict[str, Any], source_files: list[Path]) -> dict[str, Any]:
        inputs = dict(provided_inputs or {})
        title = str(inputs.get("title", "")).strip()
        labels, values = inputs.get("labels"), inputs.get("values")
        if not title or not isinstance(labels, list) or not isinstance(values, list) or len(labels) != len(values):
            return {"status": "INCOMPLETE", "questions": [{"key": "chart_data", "type": "object", "prompt": "Provide title, labels, values"}]}
        return {"status": "READY", "validated_inputs": {"title": title, "labels": [str(x) for x in labels], "values": [float(v) for v in values]}}

    def execute_and_export(self, validated_inputs: dict[str, Any], source_files: list[Path], output_dir: Path, base_filename: str, formats: tuple[str, ...]) -> dict[str, Any]:
        out = Path(output_dir)
        out.mkdir(parents=True, exist_ok=True)
        labels, values = validated_inputs["labels"], validated_inputs["values"]
        artifacts: dict[str, dict[str, Any]] = {}
        if "csv" in formats:
            p = out / f"{base_filename}.csv"
            with open(p, "w", encoding="utf-8", newline="") as f:
                w = csv.writer(f)
                w.writerow(["Label", "Value"])
                for lbl, val in zip(labels, values): w.writerow([lbl, val])
            artifacts["csv"] = {"path": str(p), "bytes": p.stat().st_size, "verified": True}
        if "png" in formats or "svg" in formats:
            fig, ax = plt.subplots(figsize=(6, 4), dpi=100)
            ax.bar(labels, values)
            ax.set_title(validated_inputs["title"])
            fig.tight_layout()
            if "png" in formats:
                p = out / f"{base_filename}.png"
                fig.savefig(p, format="png")
                artifacts["png"] = {"path": str(p), "bytes": p.stat().st_size, "verified": True}
            if "svg" in formats:
                p = out / f"{base_filename}.svg"
                fig.savefig(p, format="svg")
                artifacts["svg"] = {"path": str(p), "bytes": p.stat().st_size, "verified": True}
            plt.close(fig)
        return {"artifacts": artifacts, "metadata": {"title": validated_inputs["title"]}}
