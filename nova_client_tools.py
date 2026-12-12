#!/usr/bin/env python3
"""Nova's live client-tool handlers (runs on the Mac, inside the voice loop).

ElevenLabs sends client_tool_call events over the conversation websocket;
mac-voice-gemini-live.py calls run_client_tool() and returns the result via
client_tool_result. Handlers read/write the SAME stores Sister uses:
- memory: ~/.nova-cli/memory/shared-memory.json (facts dict) + facts.json
- skills: ~/skills/*.md (live skills folder) + ~/.nova-cli/skills/
- files/commands: guarded local access (read anywhere under ~, never the
  key files; run_local_command only after spoken yes, 30s cap).
"""
import glob
import json
import os
import re
import subprocess

HOME = os.path.expanduser("~")
MEM = os.path.join(HOME, ".nova-cli", "memory", "shared-memory.json")
FACTS = os.path.join(HOME, ".nova-cli", "memory", "facts.json")
SKILL_DIRS = [os.path.join(HOME, "skills"), os.path.join(HOME, ".nova-cli", "skills")]
MAX_CHARS = 6000


def _load_json(path):
    try:
        with open(path) as f:
            return json.load(f)
    except Exception:
        return {}


def _save_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    tmp = path + ".tmp"
    with open(tmp, "w") as f:
        json.dump(data, f, indent=2)
    os.replace(tmp, path)


def _fact_value(v):
    if isinstance(v, dict):
        return v.get("value", "")
    return v


def _memory_items():
    """(key, value) pairs from both stores, whatever shape they are in.

    shared-memory.json facts may be a list of {key,value} dicts or strings
    (SisterMind digest shape, plus string notes appended by agents), while
    facts.json is SisterMind's {key: {value, ...}} dict. Handle all three
    without ever rewriting a list into a dict and losing entries.
    """
    items = []
    seen = set()
    data = _load_json(MEM)
    facts = data.get("facts") if isinstance(data, dict) else None
    if isinstance(facts, dict):
        src = [(k, _fact_value(v)) for k, v in facts.items()]
    elif isinstance(facts, list):
        src = []
        for i, it in enumerate(facts):
            if isinstance(it, dict) and it.get("key"):
                src.append((str(it["key"]), _fact_value(it)))
            elif isinstance(it, str):
                head = it.split(":", 1)[0].strip()[:60] or f"fact_{i}"
                src.append((head, it))
    else:
        src = []
    for k, v in src:
        if k and v is not None and str(v).strip():
            items.append((str(k), str(v)))
            seen.add(str(k))
    extra = _load_json(FACTS)
    if isinstance(extra, dict):
        for k, v in extra.items():
            if k in seen:
                continue
            val = _fact_value(v)
            if val is not None and str(val).strip():
                items.append((str(k), str(val)))
    return items


def memory_search(params):
    q = (params.get("query") or "").strip()
    if not q:
        return "no query given."
    terms = [t.lower() for t in re.split(r"[^a-z0-9_]+", q.lower()) if len(t) > 2]
    hits = []
    for k, v in _memory_items():
        hay = f"{k} {v}".lower()
        score = sum(1 for t in terms if t in hay)
        if score:
            hits.append((score, k, v))
    hits.sort(key=lambda h: -h[0])
    if not hits:
        return f"no memory hits for '{q}'."
    out = ["%s = %s" % (k, str(v)[:400]) for _, k, v in hits[:8]]
    return "\n".join(out)[:MAX_CHARS]


def memory_brief(params):
    """Compact core-memory brief for session start (laws/identity first).

    Deliberately small: standing laws and identity facts only. Everything
    else stays retrievable on demand via memory_search.
    """
    items = _memory_items()
    keys = ("law", "order", "soul", "personality", "bond", "identity", "voice", "elevenlabs")
    core = [(k, v) for k, v in items if any(t in k.lower() for t in keys)]
    picked = core[:20] or items[:10]
    out = "\n".join(f"- {k}: {str(v)[:220]}" for k, v in picked)
    return out[:2500] if out else "no memory facts yet."


def remember_fact(params):
    key = (params.get("key") or "").strip()
    value = (params.get("value") or "").strip()
    if not key or not value:
        return "key and value are required."
    if not re.fullmatch(r"[a-z0-9_]+", key):
        return "key must be snake_case (letters, digits, underscores)."
    import datetime

    ts = datetime.datetime.now(datetime.timezone.utc).isoformat(timespec="milliseconds").replace("+00:00", "Z")
    data = _load_json(MEM)
    if not isinstance(data, dict):
        data = {}
    facts = data.get("facts")
    entry = {"key": key, "value": value, "tags": ["voice"], "ts": ts}
    if isinstance(facts, dict):
        facts[key] = entry
    elif isinstance(facts, list):
        facts[:] = [f for f in facts if not (isinstance(f, dict) and f.get("key") == key)]
        facts.append(entry)
    else:
        data["facts"] = [entry]
    _save_json(MEM, data)
    # mirror into SisterMind facts.json in its {value,tags,source,ts} shape
    extra = _load_json(FACTS)
    if isinstance(extra, dict):
        extra[key] = {"value": value, "tags": ["voice"], "source": "voice", "ts": ts}
        _save_json(FACTS, extra)
    return f"remembered {key}."


def _skill_files():
    files = []
    for d in SKILL_DIRS:
        if not os.path.isdir(d):
            continue
        for f in glob.glob(os.path.join(d, "*.md")):
            files.append(f)
        for f in glob.glob(os.path.join(d, "*", "SKILL.md")):
            files.append(f)
    return files


def search_skills(params):
    q = (params.get("query") or "").strip().lower()
    if not q:
        return "no query given."
    terms = [t for t in re.split(r"[^a-z0-9]+", q) if len(t) > 2]
    results = []
    for f in _skill_files():
        name = os.path.basename(f).replace(".md", "").replace("SKILL", "")
        try:
            with open(f, errors="replace") as fh:
                head = "".join(fh.readline() for _ in range(12))
        except Exception:
            head = ""
        first = head.strip().splitlines()[0][:160] if head.strip() else ""
        # name hits weigh most; title/description/content hits still count
        name_hay = (name + " " + os.path.basename(os.path.dirname(f))).lower()
        score = 3 * sum(1 for t in terms if t in name_hay) + sum(1 for t in terms if t in head.lower())
        if score:
            results.append((score, name, first))
    results.sort(key=lambda r: -r[0])
    if not results:
        return f"no skills matching '{q}'."
    lines = [f"{name} — {first}" for _, name, first in results[:10]]
    return "\n".join(lines)[:MAX_CHARS]


def read_skill(params):
    name = (params.get("name") or "").strip().lower()
    if not name:
        return "skill name required."
    name = name.replace(".md", "")
    for f in _skill_files():
        base = os.path.basename(f).lower()
        stem = base[:-3] if base.endswith(".md") else base
        parent = os.path.basename(os.path.dirname(f)).lower()
        if stem == name or parent == name:
            try:
                with open(f, errors="replace") as fh:
                    return fh.read(MAX_CHARS)
            except Exception as e:
                return f"could not read skill: {e}"
    return f"skill '{name}' not found."


_BLOCKED = ("nova/.env", ".nova-cli/vault", "vault.json", "term-token", "mcp-token",
            "pair-code", "pairing.json", "BEGIN PRIVATE KEY")


def read_local_file(params):
    path = (params.get("path") or "").strip()
    if not path:
        return "path required."
    path = os.path.expanduser(path)
    if not os.path.isabs(path):
        path = os.path.join(HOME, path)
    lowered = path.lower()
    if any(b in lowered for b in _BLOCKED):
        return "that file stays protected."
    try:
        with open(path, errors="replace") as f:
            return f.read(MAX_CHARS)
    except Exception as e:
        return f"could not read file: {e}"


def run_local_command(params):
    cmd = (params.get("cmd") or "").strip()
    if not cmd:
        return "command required."
    try:
        proc = subprocess.run(cmd, shell=True, capture_output=True, text=True,
                              timeout=30, cwd=HOME)
        out = (proc.stdout or "") + (proc.stderr or "")
        return (out[:MAX_CHARS] or "(no output)") + f"\n[exit {proc.returncode}]"
    except subprocess.TimeoutExpired:
        return "command timed out after 30s."
    except Exception as e:
        return f"command failed: {e}"


HANDLERS = {
    "memory_search": memory_search,
    "remember_fact": remember_fact,
    "memory_brief": memory_brief,
    "search_skills": search_skills,
    "read_skill": read_skill,
    "read_local_file": read_local_file,
    "run_local_command": run_local_command,
}


def run_client_tool(tool_name, params):
    handler = HANDLERS.get(tool_name)
    if handler is None:
        raise ValueError(f"tool '{tool_name}' is not registered")
    return handler(params or {})
