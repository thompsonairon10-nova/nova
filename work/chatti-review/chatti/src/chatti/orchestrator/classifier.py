from __future__ import annotations
from chatti.orchestrator.models import EngineType

ENGINE_KEYWORDS: dict[EngineType, tuple[str, ...]] = {
    EngineType.CONTRACTS: ("contract", "agreement", "msa", "nda", "sow", "clause", "lease"),
    EngineType.DOCUMENTS: ("document", "report", "spec", "memo", "proposal", "docx", "markdown"),
    EngineType.DIAGRAMS: ("diagram", "flowchart", "sequence", "architecture", "erd", "svg"),
    EngineType.CHARTS: ("chart", "plot", "graph", "bar", "line", "scatter", "funnel", "metric"),
    EngineType.SLIDES: ("slide", "deck", "presentation", "pptx", "pitch"),
    EngineType.SEO: ("seo", "keyword", "meta description", "title tag", "json-ld", "serp"),
}

def classify_engine(prompt: str, explicit_engine: EngineType | None = None) -> tuple[EngineType, float]:
    if explicit_engine is not None:
        return explicit_engine, 1.0
    lower = (prompt or "").lower()
    best_engine = EngineType.DOCUMENTS
    best_hits = 0
    for eng, kws in ENGINE_KEYWORDS.items():
        hits = sum(1 for kw in kws if kw in lower)
        if hits > best_hits:
            best_hits = hits
            best_engine = eng
    return best_engine, (min(0.99, 0.55 + 0.15 * best_hits) if best_hits > 0 else 0.50)
