from __future__ import annotations
from pathlib import Path
from chatti.engines.charts.chart_renderer import ChartRendererEngine
from chatti.engines.contracts.assembler import ContractAssembler
from chatti.engines.diagrams.diagram_renderer import DiagramRendererEngine
from chatti.engines.documents.doc_builder import DocumentBuilderEngine
from chatti.engines.seo.seo_builder import SeoSuiteEngine
from chatti.engines.slides.deck_builder import SlideDeckEngine
from chatti.model_gateway import HostModelGateway
from chatti.orchestrator.models import EngineType
from chatti.orchestrator.router import UnifiedOrchestrator

DEFAULT_REPO_ROOT = Path(__file__).resolve().parents[2]

def build_chatti_orchestrator(repo_root: Path | None = None, model_gateway: HostModelGateway | None = None) -> UnifiedOrchestrator:
    base = Path(repo_root) if repo_root else DEFAULT_REPO_ROOT
    schemas_dir = base / "schemas"
    gw = model_gateway or HostModelGateway()
    engines = {
        EngineType.CONTRACTS: ContractAssembler(schemas_dir / "contract_taxonomy.json", schemas_dir / "clause_library.json", model_gateway=gw),
        EngineType.DOCUMENTS: DocumentBuilderEngine(model_gateway=gw),
        EngineType.DIAGRAMS: DiagramRendererEngine(model_gateway=gw),
        EngineType.CHARTS: ChartRendererEngine(model_gateway=gw),
        EngineType.SLIDES: SlideDeckEngine(model_gateway=gw),
        EngineType.SEO: SeoSuiteEngine(model_gateway=gw),
    }
    return UnifiedOrchestrator(engines=engines, model_gateway=gw)
