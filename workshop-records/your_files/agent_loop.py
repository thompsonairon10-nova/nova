# agent_loop.py — CONSOLIDATED FINAL (unified loop, owner's design of record, 2026-11-21)
# Assembled from the owner's filed specimens 03-12 (intake/): specimen 12
# (save_checkpoint tool) verified as the union of all layers, with ONE merge:
# specimen 09's __main__ JSON round-trip serialization check, restored below.
# Reference implementation — the design Nova's Kotlin harness is shaped from.
# See UNIFIED-LOOP.md in this folder for the design of record.
#
from __future__ import annotations

import ast
import copy
import hashlib
import json
import os
import subprocess
import tempfile
from dataclasses import asdict, dataclass, field
from pathlib import Path
from typing import Any, Callable, Protocol

from google import genai
from google.genai import types


@dataclass(frozen=True)
class ToolCall:
    name: str
    arguments: dict[str, Any]
    call_id: str | None = None

    def to_dict(self) -> dict[str, Any]:
        return {
            "name": self.name,
            "arguments": copy.deepcopy(self.arguments),
            "call_id": self.call_id,
        }

    @classmethod
    def from_dict(cls, data: dict[str, Any]) -> ToolCall:
        raw_args = data.get("arguments")
        return cls(
            name=str(data["name"]),
            arguments=copy.deepcopy(raw_args) if isinstance(raw_args, dict) else {},
            call_id=data.get("call_id"),
        )


@dataclass(frozen=True)
class Observation:
    tool_name: str
    ok: bool
    output: dict[str, Any]

    def to_dict(self) -> dict[str, Any]:
        return {
            "tool_name": self.tool_name,
            "ok": bool(self.ok),
            "output": copy.deepcopy(self.output),
        }

    @classmethod
    def from_dict(cls, data: dict[str, Any]) -> Observation:
        raw_out = data.get("output")
        return cls(
            tool_name=str(data["tool_name"]),
            ok=bool(data.get("ok", False)),
            output=copy.deepcopy(raw_out) if isinstance(raw_out, dict) else {"value": raw_out},
        )


@dataclass(frozen=True)
class AstSafetyPolicy:
    """Static AST rules evaluated prior to workspace writes and sandbox runs."""

    blocked_imports: frozenset[str] = frozenset(
        {
            "os",
            "sys",
            "subprocess",
            "socket",
            "shutil",
            "pathlib",
            "ctypes",
            "cffi",
            "importlib",
            "pkgutil",
            "pickle",
            "cPickle",
            "shelve",
            "marshal",
            "tempfile",
            "urllib",
            "http",
            "ftplib",
            "smtplib",
            "telnetlib",
            "requests",
            "httpx",
            "aiohttp",
            "multiprocessing",
            "threading",
            "signal",
            "resource",
            "pty",
            "fcntl",
            "winreg",
        }
    )
    blocked_calls: frozenset[str] = frozenset(
        {
            "eval",
            "exec",
            "compile",
            "__import__",
            "open",
            "input",
            "breakpoint",
            "globals",
            "locals",
            "vars",
            "getattr",
            "setattr",
            "delattr",
            "memoryview",
        }
    )
    blocked_dunder_attrs: frozenset[str] = frozenset(
        {
            "__globals__",
            "__builtins__",
            "__code__",
            "__closure__",
            "__subclasses__",
            "__bases__",
            "__mro__",
            "__dict__",
            "__import__",
            "__loader__",
            "__spec__",
        }
    )
    allow_dunder_names: bool = False

    def to_dict(self) -> dict[str, Any]:
        return {
            "blocked_imports": sorted(self.blocked_imports),
            "blocked_calls": sorted(self.blocked_calls),
            "blocked_dunder_attrs": sorted(self.blocked_dunder_attrs),
            "allow_dunder_names": self.allow_dunder_names,
        }

    @classmethod
    def from_dict(cls, data: dict[str, Any] | None) -> AstSafetyPolicy:
        if not data:
            return cls()
        defaults = cls()
        return cls(
            blocked_imports=frozenset(
                data.get("blocked_imports", defaults.blocked_imports)
            ),
            blocked_calls=frozenset(
                data.get("blocked_calls", defaults.blocked_calls)
            ),
            blocked_dunder_attrs=frozenset(
                data.get("blocked_dunder_attrs", defaults.blocked_dunder_attrs)
            ),
            allow_dunder_names=bool(
                data.get("allow_dunder_names", defaults.allow_dunder_names)
            ),
        )


@dataclass(frozen=True)
class DockerSandboxConfig:
    """Resource and isolation settings for ephemeral Docker container runs."""

    image: str = "python:3.12-slim"
    memory_limit: str = "256m"
    memory_swap_limit: str = "256m"
    cpus: str = "1.0"
    pids_limit: int = 64
    tmpfs_size: str = "64m"
    default_timeout_sec: float = 5.0
    max_timeout_sec: float = 30.0
    docker_binary: str = "docker"

    def to_dict(self) -> dict[str, Any]:
        return asdict(self)

    @classmethod
    def from_dict(cls, data: dict[str, Any] | None) -> DockerSandboxConfig:
        if not data:
            return cls()
        defaults = cls()
        return cls(
            image=str(data.get("image", defaults.image)),
            memory_limit=str(data.get("memory_limit", defaults.memory_limit)),
            memory_swap_limit=str(
                data.get("memory_swap_limit", defaults.memory_swap_limit)
            ),
            cpus=str(data.get("cpus", defaults.cpus)),
            pids_limit=int(data.get("pids_limit", defaults.pids_limit)),
            tmpfs_size=str(data.get("tmpfs_size", defaults.tmpfs_size)),
            default_timeout_sec=float(
                data.get("default_timeout_sec", defaults.default_timeout_sec)
            ),
            max_timeout_sec=float(
                data.get("max_timeout_sec", defaults.max_timeout_sec)
            ),
            docker_binary=str(data.get("docker_binary", defaults.docker_binary)),
        )


def _atomic_write_json(path: str | Path, payload: dict[str, Any], indent: int = 2) -> Path:
    target = Path(path)
    target.parent.mkdir(parents=True, exist_ok=True)
    serialized = json.dumps(payload, indent=indent, sort_keys=True, default=str)

    fd, tmp_name = tempfile.mkstemp(
        prefix=f".{target.name}.",
        suffix=".tmp",
        dir=target.parent,
    )
    tmp_path = Path(tmp_name)
    try:
        with os.fdopen(fd, "w", encoding="utf-8") as handle:
            handle.write(serialized)
            handle.flush()
            os.fsync(handle.fileno())
        os.replace(tmp_path, target)
    except Exception:
        if tmp_path.exists():
            tmp_path.unlink(missing_ok=True)
        raise
    return target


@dataclass
class AgentWorkspace:
    """Typed workspace state with explicit serialization and runtime policies."""

    files: dict[str, str] = field(default_factory=dict)
    ast_policy: AstSafetyPolicy = field(default_factory=AstSafetyPolicy)
    docker_config: DockerSandboxConfig = field(default_factory=DockerSandboxConfig)

    def clone(self) -> AgentWorkspace:
        return AgentWorkspace(
            files=copy.deepcopy(self.files),
            ast_policy=self.ast_policy,
            docker_config=self.docker_config,
        )

    def to_dict(self) -> dict[str, Any]:
        return {
            "files": dict(sorted(self.files.items())),
            "ast_policy": self.ast_policy.to_dict(),
            "docker_config": self.docker_config.to_dict(),
        }

    def to_json(self, indent: int = 2) -> str:
        return json.dumps(self.to_dict(), indent=indent, sort_keys=True)

    @classmethod
    def from_dict(cls, data: dict[str, Any] | None) -> AgentWorkspace:
        if not data:
            return cls()
        raw_files = data.get("files") or {}
        files = {str(k): str(v) for k, v in raw_files.items()}
        return cls(
            files=files,
            ast_policy=AstSafetyPolicy.from_dict(data.get("ast_policy")),
            docker_config=DockerSandboxConfig.from_dict(data.get("docker_config")),
        )

    @classmethod
    def from_json(cls, payload: str) -> AgentWorkspace:
        return cls.from_dict(json.loads(payload))

    def save_checkpoint(self, path: str | Path, indent: int = 2) -> Path:
        """Atomically persist workspace state as JSON to disk."""
        envelope = {
            "schema_version": 1,
            "kind": "workspace",
            "workspace": self.to_dict(),
        }
        return _atomic_write_json(path, envelope, indent=indent)

    @classmethod
    def load_checkpoint(cls, path: str | Path) -> AgentWorkspace:
        """Load an AgentWorkspace from a JSON checkpoint file."""
        raw_data = json.loads(Path(path).read_text(encoding="utf-8"))
        if isinstance(raw_data, dict) and "workspace" in raw_data:
            return cls.from_dict(raw_data["workspace"])
        if isinstance(raw_data, dict):
            return cls.from_dict(raw_data)
        raise ValueError(f"Invalid workspace checkpoint format in '{path}'")


@dataclass(frozen=True)
class StateSnapshot:
    step: int
    state_hash: str
    goal: str
    workspace: AgentWorkspace
    history_length: int
    last_observation: Observation | None

    def to_dict(self) -> dict[str, Any]:
        return {
            "step": int(self.step),
            "state_hash": str(self.state_hash),
            "goal": str(self.goal),
            "workspace": self.workspace.to_dict(),
            "history_length": int(self.history_length),
            "last_observation": (
                self.last_observation.to_dict()
                if self.last_observation is not None
                else None
            ),
        }

    @classmethod
    def from_dict(cls, data: dict[str, Any]) -> StateSnapshot:
        raw_obs = data.get("last_observation")
        return cls(
            step=int(data["step"]),
            state_hash=str(data["state_hash"]),
            goal=str(data["goal"]),
            workspace=AgentWorkspace.from_dict(data.get("workspace")),
            history_length=int(data["history_length"]),
            last_observation=(
                Observation.from_dict(raw_obs) if isinstance(raw_obs, dict) else None
            ),
        )


class _AstSafetyVisitor(ast.NodeVisitor):
    def __init__(self, policy: AstSafetyPolicy) -> None:
        self.policy = policy
        self.violations: list[str] = []

    def _root_module(self, module_name: str | None) -> str:
        if not module_name:
            return ""
        return module_name.split(".", 1)[0]

    def visit_Import(self, node: ast.Import) -> None:
        for alias in node.names:
            root = self._root_module(alias.name)
            if root in self.policy.blocked_imports:
                self.violations.append(
                    f"Line {node.lineno}: blocked import '{alias.name}'"
                )
        self.generic_visit(node)

    def visit_ImportFrom(self, node: ast.ImportFrom) -> None:
        if node.level and node.level > 0:
            self.violations.append(
                f"Line {node.lineno}: relative imports are disallowed"
            )
        root = self._root_module(node.module)
        if root in self.policy.blocked_imports:
            self.violations.append(
                f"Line {node.lineno}: blocked import from '{node.module}'"
            )
        for alias in node.names:
            if alias.name == "*":
                self.violations.append(
                    f"Line {node.lineno}: wildcard imports are disallowed"
                )
            elif (
                alias.name in self.policy.blocked_calls
                or alias.name in self.policy.blocked_imports
            ):
                self.violations.append(
                    f"Line {node.lineno}: blocked imported symbol '{alias.name}'"
                )
        self.generic_visit(node)

    def visit_Call(self, node: ast.Call) -> None:
        func = node.func
        if isinstance(func, ast.Name):
            if func.id in self.policy.blocked_calls:
                self.violations.append(
                    f"Line {node.lineno}: blocked call '{func.id}()'"
                )
        elif isinstance(func, ast.Attribute):
            if func.attr in self.policy.blocked_calls:
                self.violations.append(
                    f"Line {node.lineno}: blocked method/attribute call '.{func.attr}()'"
                )
        self.generic_visit(node)

    def visit_Attribute(self, node: ast.Attribute) -> None:
        if node.attr in self.policy.blocked_dunder_attrs:
            self.violations.append(
                f"Line {node.lineno}: access to restricted attribute '{node.attr}' is blocked"
            )
        elif (
            not self.policy.allow_dunder_names
            and node.attr.startswith("__")
            and node.attr.endswith("__")
            and node.attr not in {"__name__", "__main__"}
        ):
            self.violations.append(
                f"Line {node.lineno}: dunder attribute '{node.attr}' is blocked"
            )
        self.generic_visit(node)

    def visit_Name(self, node: ast.Name) -> None:
        if (
            not self.policy.allow_dunder_names
            and node.id.startswith("__")
            and node.id.endswith("__")
            and node.id not in {"__name__", "__main__"}
        ):
            self.violations.append(
                f"Line {node.lineno}: dunder identifier '{node.id}' is blocked"
            )
        self.generic_visit(node)


def analyze_python_ast(
    source: str,
    policy: AstSafetyPolicy | None = None,
) -> dict[str, Any]:
    """Parse Python source into an AST and validate against AstSafetyPolicy."""
    active_policy = policy or AstSafetyPolicy()
    try:
        tree = ast.parse(source)
    except SyntaxError as exc:
        line_info = f"line {exc.lineno}" if exc.lineno is not None else "unknown line"
        return {
            "safe": False,
            "violations": [f"SyntaxError at {line_info}: {exc.msg}"],
        }

    visitor = _AstSafetyVisitor(active_policy)
    visitor.visit(tree)
    return {
        "safe": len(visitor.violations) == 0,
        "violations": visitor.violations,
    }


class ModelBackend(Protocol):
    def next_action(
        self,
        goal: str,
        workspace: AgentWorkspace,
        history: list[tuple[ToolCall, Observation]],
        tool_declarations: list[types.FunctionDeclaration],
    ) -> ToolCall | str:
        """Return a ToolCall to execute or a final text string when complete."""
        ...


class ToolSpec:
    """Pairs a Python handler with its Gemini FunctionDeclaration schema."""

    def __init__(
        self,
        declaration: types.FunctionDeclaration,
        handler: Callable[[dict[str, Any], AgentWorkspace, "UnifiedAgent"], dict[str, Any]],
    ) -> None:
        self.declaration = declaration
        self.handler = handler


class ToolRegistry:
    def __init__(self) -> None:
        self._tools: dict[str, ToolSpec] = {}

    def register(self, spec: ToolSpec) -> None:
        self._tools[spec.declaration.name] = spec

    def declarations(self) -> list[types.FunctionDeclaration]:
        return [spec.declaration for spec in self._tools.values()]

    def execute(
        self,
        call: ToolCall,
        workspace: AgentWorkspace,
        agent: "UnifiedAgent",
    ) -> Observation:
        spec = self._tools.get(call.name)
        if spec is None:
            return Observation(
                tool_name=call.name,
                ok=False,
                output={"error": f"Unknown tool: '{call.name}'"},
            )
        try:
            result = spec.handler(call.arguments, workspace, agent)
            ok = bool(result.get("ok", True))
            return Observation(tool_name=call.name, ok=ok, output=result)
        except Exception as exc:  # noqa: BLE001
            return Observation(
                tool_name=call.name,
                ok=False,
                output={"error": f"{type(exc).__name__}: {exc}"},
            )


class GeminiBackend:
    """Drives a single Gemini conversation using explicit function call/response turns."""

    def __init__(
        self,
        model_name: str = "gemini-2.5-flash",
        system_instruction: str = (
            "You are a disciplined software engineer and debugger. "
            "Use tools to write files, run tests inside an isolated Docker sandbox "
            "with no network access and strict memory/CPU/PID limits, persist "
            "checkpoints via `save_checkpoint` after key milestones, and inspect or "
            "roll back snapshots via `list_snapshots` / `rollback_to_step` when a "
            "series of edits goes off track. "
            "If an AST safety check rejects code, fix the AST violations without "
            "using blocked modules, dynamic evaluation, or restricted dunder attributes. "
            "When a command fails or times out, inspect stderr/stdout/timed_out, "
            "patch the code, and re-run until all checks pass before giving a final answer."
        ),
        api_key: str | None = None,
    ) -> None:
        self.client = genai.Client(api_key=api_key or os.environ.get("GEMINI_API_KEY"))
        self.model_name = model_name
        self.system_instruction = system_instruction
        self._contents: list[types.Content] = []
        self._initialized_goal: str | None = None
        self._synced_history_len: int = 0

    def _sync_contents(
        self,
        goal: str,
        workspace: AgentWorkspace,
        history: list[tuple[ToolCall, Observation]],
    ) -> None:
        """Rebuild or append conversation turns if history was modified (e.g., rollback/resume)."""
        if self._initialized_goal != goal or len(history) < self._synced_history_len:
            file_list = sorted(workspace.files.keys())
            initial_prompt = (
                f"Goal: {goal}\n"
                f"Current workspace files: {file_list if file_list else 'none'}\n"
                f"Prior tool actions in history: {len(history)}"
            )
            self._contents = [
                types.Content(
                    role="user",
                    parts=[types.Part.from_text(text=initial_prompt)],
                )
            ]
            self._synced_history_len = 0
            self._initialized_goal = goal

        for call, obs in history[self._synced_history_len :]:
            call_part = types.Part.from_function_call(
                name=call.name,
                args=call.arguments,
            )
            self._contents.append(types.Content(role="model", parts=[call_part]))

            resp_part = types.Part.from_function_response(
                name=call.name,
                response=obs.output,
            )
            self._contents.append(types.Content(role="user", parts=[resp_part]))

        self._synced_history_len = len(history)

    def next_action(
        self,
        goal: str,
        workspace: AgentWorkspace,
        history: list[tuple[ToolCall, Observation]],
        tool_declarations: list[types.FunctionDeclaration],
    ) -> ToolCall | str:
        self._sync_contents(goal, workspace, history)

        config = types.GenerateContentConfig(
            system_instruction=self.system_instruction,
            tools=[types.Tool(function_declarations=tool_declarations)],
            automatic_function_calling=types.AutomaticFunctionCallingConfig(disable=True),
            temperature=0.0,
        )

        response = self.client.models.generate_content(
            model=self.model_name,
            contents=self._contents,
            config=config,
        )

        if response.function_calls:
            fc = response.function_calls[0]
            return ToolCall(
                name=fc.name,
                arguments=dict(fc.args) if fc.args else {},
                call_id=fc.id,
            )

        return response.text or ""


@dataclass
class UnifiedAgent:
    goal: str
    model: ModelBackend
    tools: ToolRegistry
    workspace: AgentWorkspace = field(default_factory=AgentWorkspace)
    max_steps: int = 15
    max_rollbacks_per_step: int = 2
    history: list[tuple[ToolCall, Observation]] = field(default_factory=list)
    snapshots: list[StateSnapshot] = field(default_factory=list)
    rollback_counts_by_step: dict[int, int] = field(default_factory=dict)
    checkpoint_path: Path | None = None
    checkpoint_dir: Path = field(default_factory=lambda: Path("checkpoints"))
    auto_checkpoint: bool = False

    def __post_init__(self) -> None:
        if self.checkpoint_path is not None:
            self.checkpoint_path = Path(self.checkpoint_path)
        self.checkpoint_dir = Path(self.checkpoint_dir)
        if not self.snapshots:
            self._record_snapshot(step=0, last_observation=None)

    def _compute_hash(self) -> str:
        payload = json.dumps(
            {
                "goal": self.goal,
                "workspace": self.workspace.to_dict(),
                "history": [
                    {
                        "tool": call.name,
                        "args": call.arguments,
                        "ok": obs.ok,
                        "output": obs.output,
                    }
                    for call, obs in self.history
                ],
            },
            sort_keys=True,
            default=str,
        )
        return hashlib.sha256(payload.encode("utf-8")).hexdigest()[:12]

    def _record_snapshot(self, step: int, last_observation: Observation | None) -> None:
        snap = StateSnapshot(
            step=step,
            state_hash=self._compute_hash(),
            goal=self.goal,
            workspace=self.workspace.clone(),
            history_length=len(self.history),
            last_observation=last_observation,
        )
        self.snapshots.append(snap)

    def to_checkpoint_dict(self) -> dict[str, Any]:
        return {
            "schema_version": 1,
            "kind": "agent_checkpoint",
            "goal": self.goal,
            "max_steps": int(self.max_steps),
            "max_rollbacks_per_step": int(self.max_rollbacks_per_step),
            "workspace": self.workspace.to_dict(),
            "history": [
                {"call": call.to_dict(), "observation": obs.to_dict()}
                for call, obs in self.history
            ],
            "snapshots": [snap.to_dict() for snap in self.snapshots],
            "rollback_counts_by_step": {
                str(k): int(v) for k, v in self.rollback_counts_by_step.items()
            },
        }

    def save_checkpoint(self, path: str | Path | None = None, indent: int = 2) -> Path:
        """Atomically persist full agent state (workspace, history, snapshots) to JSON."""
        target = Path(path) if path is not None else self.checkpoint_path
        if target is None:
            raise ValueError("No checkpoint path provided and agent.checkpoint_path is None.")
        self.checkpoint_path = target
        return _atomic_write_json(target, self.to_checkpoint_dict(), indent=indent)

    @classmethod
    def load_checkpoint(
        cls,
        path: str | Path,
        model: ModelBackend,
        tools: ToolRegistry,
        *,
        max_steps_override: int | None = None,
        checkpoint_dir: str | Path | None = None,
        auto_checkpoint: bool = False,
    ) -> UnifiedAgent:
        """Restore a UnifiedAgent from a JSON checkpoint file so execution can resume."""
        ckpt_path = Path(path)
        data = json.loads(ckpt_path.read_text(encoding="utf-8"))
        if not isinstance(data, dict) or "goal" not in data:
            raise ValueError(f"Invalid agent checkpoint file: '{ckpt_path}'")

        history: list[tuple[ToolCall, Observation]] = [
            (
                ToolCall.from_dict(entry["call"]),
                Observation.from_dict(entry["observation"]),
            )
            for entry in (data.get("history") or [])
        ]

        snapshots: list[StateSnapshot] = [
            StateSnapshot.from_dict(snap_dict)
            for snap_dict in (data.get("snapshots") or [])
        ]

        rollback_counts = {
            int(k): int(v)
            for k, v in (data.get("rollback_counts_by_step") or {}).items()
        }

        resolved_dir = (
            Path(checkpoint_dir)
            if checkpoint_dir is not None
            else ckpt_path.parent
        )

        return cls(
            goal=str(data["goal"]),
            model=model,
            tools=tools,
            workspace=AgentWorkspace.from_dict(data.get("workspace")),
            max_steps=(
                int(max_steps_override)
                if max_steps_override is not None
                else int(data.get("max_steps", 15))
            ),
            max_rollbacks_per_step=int(data.get("max_rollbacks_per_step", 2)),
            history=history,
            snapshots=snapshots,
            rollback_counts_by_step=rollback_counts,
            checkpoint_path=ckpt_path,
            checkpoint_dir=resolved_dir,
            auto_checkpoint=auto_checkpoint,
        )

    def rollback(self, step: int, force: bool = False) -> StateSnapshot:
        """Revert goal, workspace, and history to snapshot `step`."""
        target = next((s for s in self.snapshots if s.step == step), None)
        if target is None:
            available = [s.step for s in self.snapshots]
            raise ValueError(f"No snapshot found for step {step}. Available: {available}")

        current_count = self.rollback_counts_by_step.get(step, 0)
        if not force and current_count >= self.max_rollbacks_per_step:
            raise RuntimeError(
                f"Rollback limit ({self.max_rollbacks_per_step}) reached for target step {step}."
            )

        self.rollback_counts_by_step[step] = current_count + 1
        self.goal = target.goal
        self.workspace = target.workspace.clone()
        self.history = copy.deepcopy(self.history[: target.history_length])
        self.snapshots = [s for s in self.snapshots if s.step <= step]
        if self.auto_checkpoint and self.checkpoint_path is not None:
            self.save_checkpoint(self.checkpoint_path)
        return target

    def run(self) -> str:
        decls = self.tools.declarations()
        start_step = len(self.snapshots)
        for offset in range(1, self.max_steps + 1):
            step_num = start_step + offset
            action = self.model.next_action(
                goal=self.goal,
                workspace=self.workspace,
                history=self.history,
                tool_declarations=decls,
            )

            if isinstance(action, str):
                self._record_snapshot(step=step_num, last_observation=None)
                if self.auto_checkpoint and self.checkpoint_path is not None:
                    self.save_checkpoint(self.checkpoint_path)
                return action

            observation = self.tools.execute(action, self.workspace, self)
            self.history.append((action, observation))
            self._record_snapshot(step=step_num, last_observation=observation)
            if self.auto_checkpoint and self.checkpoint_path is not None:
                self.save_checkpoint(self.checkpoint_path)

        raise RuntimeError(f"Reached max_steps={self.max_steps} without completing goal.")


# --- Typed Workspace, Sandbox, Snapshot, and Checkpoint Tools ---


def _safe_rel_path(rel_path: str) -> Path:
    p = Path(rel_path)
    if p.is_absolute() or ".." in p.parts:
        raise ValueError(f"Invalid relative workspace path: '{rel_path}'")
    return p


def _decode_stream(stream: bytes | str | None) -> str:
    if isinstance(stream, bytes):
        return stream.decode("utf-8", errors="replace")
    return stream or ""


def write_file_handler(
    args: dict[str, Any],
    workspace: AgentWorkspace,
    agent: UnifiedAgent,
) -> dict[str, Any]:
    del agent
    rel_path = _safe_rel_path(str(args["path"]))
    content = str(args["content"])

    if rel_path.suffix == ".py":
        ast_check = analyze_python_ast(content, policy=workspace.ast_policy)
        if not ast_check["safe"]:
            return {
                "ok": False,
                "stage": "ast_check_before_write",
                "path": rel_path.as_posix(),
                "error": "Code rejected by AST safety policy.",
                "violations": ast_check["violations"],
            }

    workspace.files[rel_path.as_posix()] = content
    return {
        "ok": True,
        "path": rel_path.as_posix(),
        "bytes_written": len(content.encode("utf-8")),
    }


def run_python_docker_handler(
    args: dict[str, Any],
    workspace: AgentWorkspace,
    agent: UnifiedAgent,
) -> dict[str, Any]:
    del agent
    rel_path = _safe_rel_path(str(args["path"])).as_posix()
    cfg = workspace.docker_config

    raw_timeout = float(args.get("timeout_sec", cfg.default_timeout_sec))
    timeout_sec = max(0.2, min(raw_timeout, cfg.max_timeout_sec))

    if rel_path not in workspace.files:
        return {
            "ok": False,
            "error": f"File '{rel_path}' not found in workspace.",
            "available_files": sorted(workspace.files.keys()),
        }

    for fname, fcontent in sorted(workspace.files.items()):
        if Path(fname).suffix == ".py":
            ast_check = analyze_python_ast(fcontent, policy=workspace.ast_policy)
            if not ast_check["safe"]:
                return {
                    "ok": False,
                    "stage": "ast_check_before_docker",
                    "file": fname,
                    "error": f"AST safety violation in '{fname}' prior to sandbox execution.",
                    "violations": ast_check["violations"],
                }

    container_name = (
        f"agent_sandbox_{os.getpid()}_"
        f"{hashlib.sha256(f'{rel_path}:{len(workspace.files)}'.encode()).hexdigest()[:10]}"
    )

    with tempfile.TemporaryDirectory(prefix="agent_docker_ctx_") as tmpdir:
        tmp_root = Path(tmpdir)
        for fname, fcontent in workspace.files.items():
            target_file = tmp_root / _safe_rel_path(fname)
            target_file.parent.mkdir(parents=True, exist_ok=True)
            target_file.write_text(fcontent, encoding="utf-8")

        docker_cmd: list[str] = [
            cfg.docker_binary,
            "run",
            "--rm",
            "--name",
            container_name,
            "--network=none",
            f"--memory={cfg.memory_limit}",
            f"--memory-swap={cfg.memory_swap_limit}",
            f"--cpus={cfg.cpus}",
            f"--pids-limit={cfg.pids_limit}",
            "--read-only",
            "--cap-drop=ALL",
            "--security-opt=no-new-privileges",
            "--env",
            "PYTHONHASHSEED=1",
            "--env",
            "PYTHONIOENCODING=utf-8",
            "--env",
            "PYTHONPATH=/workspace",
            "--mount",
            f"type=bind,src={tmp_root.resolve()},dst=/workspace,readonly",
            "--tmpfs",
            f"/tmp:rw,noexec,nosuid,size={cfg.tmpfs_size}",
            "--workdir",
            "/workspace",
            cfg.image,
            "python",
            "-I",
            f"/workspace/{rel_path}",
        ]

        try:
            proc = subprocess.run(
                docker_cmd,
                capture_output=True,
                text=True,
                timeout=timeout_sec,
            )
            return {
                "ok": proc.returncode == 0,
                "returncode": proc.returncode,
                "stdout": proc.stdout[-4000:],
                "stderr": proc.stderr[-4000:],
                "timed_out": False,
                "sandbox": {
                    "engine": "docker",
                    "image": cfg.image,
                    "network": "none",
                    "memory": cfg.memory_limit,
                    "cpus": cfg.cpus,
                    "pids_limit": cfg.pids_limit,
                },
            }
        except subprocess.TimeoutExpired as exc:
            subprocess.run(
                [cfg.docker_binary, "rm", "-f", container_name],
                capture_output=True,
                text=True,
                timeout=5.0,
            )
            return {
                "ok": False,
                "returncode": None,
                "stdout": _decode_stream(exc.stdout)[-4000:],
                "stderr": _decode_stream(exc.stderr)[-4000:],
                "timed_out": True,
                "error": f"Docker execution timed out after {timeout_sec}s",
            }
        except FileNotFoundError:
            return {
                "ok": False,
                "error": f"Docker binary '{cfg.docker_binary}' not found on PATH.",
            }


def rollback_to_step_handler(
    args: dict[str, Any],
    workspace: AgentWorkspace,
    agent: UnifiedAgent,
) -> dict[str, Any]:
    del workspace
    raw_step = args.get("step")
    if isinstance(raw_step, bool) or not isinstance(raw_step, (int, float)):
        return {
            "ok": False,
            "error": "Parameter 'step' must be an integer snapshot step number.",
            "available_steps": [s.step for s in agent.snapshots],
        }
    target_step = int(raw_step)

    try:
        restored = agent.rollback(step=target_step, force=False)
    except (ValueError, RuntimeError) as exc:
        return {
            "ok": False,
            "error": str(exc),
            "available_steps": [s.step for s in agent.snapshots],
        }

    return {
        "ok": True,
        "restored_step": restored.step,
        "state_hash": restored.state_hash,
        "history_length": restored.history_length,
        "files_present": sorted(restored.workspace.files.keys()),
        "rollbacks_used_for_step": agent.rollback_counts_by_step.get(target_step, 0),
    }


def list_snapshots_handler(
    args: dict[str, Any],
    workspace: AgentWorkspace,
    agent: UnifiedAgent,
) -> dict[str, Any]:
    del args, workspace
    summaries = []
    for snap in agent.snapshots:
        obs = snap.last_observation
        summaries.append(
            {
                "step": snap.step,
                "state_hash": snap.state_hash,
                "history_length": snap.history_length,
                "files": sorted(snap.workspace.files.keys()),
                "last_observation": (
                    {"tool": obs.tool_name, "ok": obs.ok} if obs is not None else None
                ),
            }
        )
    return {
        "ok": True,
        "snapshots": summaries,
        "rollback_counts_by_step": dict(agent.rollback_counts_by_step),
    }


def save_checkpoint_handler(
    args: dict[str, Any],
    workspace: AgentWorkspace,
    agent: UnifiedAgent,
) -> dict[str, Any]:
    del workspace
    raw_path = args.get("path")
    base_dir = agent.checkpoint_dir.resolve()

    if raw_path is not None and str(raw_path).strip():
        rel_name = _safe_rel_path(str(raw_path).strip())
        target_path = (base_dir / rel_name).resolve()
        if base_dir != target_path and base_dir not in target_path.parents:
            raise ValueError(f"Checkpoint path escapes checkpoint directory: '{raw_path}'")
    elif agent.checkpoint_path is not None:
        target_path = Path(agent.checkpoint_path)
    else:
        current_step = agent.snapshots[-1].step if agent.snapshots else 0
        target_path = base_dir / f"checkpoint_step_{current_step}.json"

    saved_path = agent.save_checkpoint(target_path)
    current_step = agent.snapshots[-1].step if agent.snapshots else 0

    return {
        "ok": True,
        "checkpoint_path": str(saved_path),
        "step": current_step,
        "state_hash": agent._compute_hash(),
        "history_length": len(agent.history),
        "files_present": sorted(agent.workspace.files.keys()),
    }


def build_default_registry() -> ToolRegistry:
    registry = ToolRegistry()

    registry.register(
        ToolSpec(
            declaration=types.FunctionDeclaration(
                name="write_file",
                description=(
                    "Write or overwrite a file in the agent workspace. "
                    "Python (.py) files undergo an AST safety check before being saved."
                ),
                parameters=types.Schema(
                    type=types.Type.OBJECT,
                    properties={
                        "path": types.Schema(
                            type=types.Type.STRING,
                            description="Relative file path inside workspace, e.g. 'solution.py'.",
                        ),
                        "content": types.Schema(
                            type=types.Type.STRING,
                            description="Full file contents to write.",
                        ),
                    },
                    required=["path", "content"],
                ),
            ),
            handler=write_file_handler,
        )
    )

    registry.register(
        ToolSpec(
            declaration=types.FunctionDeclaration(
                name="run_python_docker",
                description=(
                    "Run AST safety checks on workspace Python files and execute the target "
                    "script inside an isolated Docker container with --network=none, "
                    "memory/CPU/PID limits, read-only rootfs, and a timeout."
                ),
                parameters=types.Schema(
                    type=types.Type.OBJECT,
                    properties={
                        "path": types.Schema(
                            type=types.Type.STRING,
                            description="Relative path of the Python script to run.",
                        ),
                        "timeout_sec": types.Schema(
                            type=types.Type.NUMBER,
                            description="Execution timeout in seconds (default 5.0, max 30.0).",
                        ),
                    },
                    required=["path"],
                ),
            ),
            handler=run_python_docker_handler,
        )
    )

    registry.register(
        ToolSpec(
            declaration=types.FunctionDeclaration(
                name="rollback_to_step",
                description=(
                    "Revert workspace files and execution history back to an earlier "
                    "recorded StateSnapshot step number."
                ),
                parameters=types.Schema(
                    type=types.Type.OBJECT,
                    properties={
                        "step": types.Schema(
                            type=types.Type.INTEGER,
                            description="Target snapshot step number to revert to.",
                        ),
                    },
                    required=["step"],
                ),
            ),
            handler=rollback_to_step_handler,
        )
    )

    registry.register(
        ToolSpec(
            declaration=types.FunctionDeclaration(
                name="list_snapshots",
                description=(
                    "List available StateSnapshot checkpoints with step numbers, hashes, "
                    "workspace files, and last tool observation status."
                ),
                parameters=types.Schema(
                    type=types.Type.OBJECT,
                    properties={},
                ),
            ),
            handler=list_snapshots_handler,
        )
    )

    registry.register(
        ToolSpec(
            declaration=types.FunctionDeclaration(
                name="save_checkpoint",
                description=(
                    "Persist the current agent state (workspace files, history, and "
                    "snapshots) as a JSON checkpoint file inside the checkpoint directory."
                ),
                parameters=types.Schema(
                    type=types.Type.OBJECT,
                    properties={
                        "path": types.Schema(
                            type=types.Type.STRING,
                            description=(
                                "Optional relative filename inside the checkpoint directory, "
                                "e.g. 'milestone_1.json'. Defaults to the active checkpoint "
                                "path or a step-indexed filename."
                            ),
                        ),
                    },
                ),
            ),
            handler=save_checkpoint_handler,
        )
    )

    return registry


if __name__ == "__main__":
    registry = build_default_registry()
    backend = GeminiBackend(model_name="gemini-2.5-flash")
    ckpt_dir = Path("checkpoints")
    ckpt_file = ckpt_dir / "moving_avg_ckpt.json"

    initial_workspace = AgentWorkspace(
        files={},
        ast_policy=AstSafetyPolicy(),
        docker_config=DockerSandboxConfig(
            image="python:3.12-slim",
            memory_limit="256m",
            memory_swap_limit="256m",
            cpus="1.0",
            pids_limit=64,
            default_timeout_sec=5.0,
        ),
    )
    # Round-trip JSON serialization check (merged back from specimen 09)
    serialized = initial_workspace.to_json()
    initial_workspace = AgentWorkspace.from_json(serialized)

    initial_workspace.save_checkpoint(ckpt_dir / "initial_workspace.json")

    if ckpt_file.exists():
        agent = UnifiedAgent.load_checkpoint(
            ckpt_file,
            model=backend,
            tools=registry,
            max_steps_override=12,
            checkpoint_dir=ckpt_dir,
            auto_checkpoint=True,
        )
    else:
        agent = UnifiedAgent(
            goal=(
                "Create `moving_avg.py` with `sliding_window_average(values, window_size)` "
                "(raising ValueError if window_size <= 0 or window_size > len(values)), "
                "run self-tests via `run_python_docker`, save a checkpoint via "
                "`save_checkpoint`, and verify exit code 0."
            ),
            model=backend,
            tools=registry,
            workspace=AgentWorkspace.load_checkpoint(ckpt_dir / "initial_workspace.json"),
            max_steps=12,
            max_rollbacks_per_step=2,
            checkpoint_path=ckpt_file,
            checkpoint_dir=ckpt_dir,
            auto_checkpoint=True,
        )

    final_output = agent.run()
    agent.save_checkpoint(ckpt_file)

    print("\n=== FINAL RESPONSE ===")
    print(final_output)

    print("\n=== SNAPSHOT TIMELINE ===")
    for snap in agent.snapshots:
        obs = snap.last_observation
        obs_info = f"{obs.tool_name} (ok={obs.ok})" if obs else "none"
        print(f"Step {snap.step:2d} | hash={snap.state_hash} | hist={snap.history_length:2d} | {obs_info}")
