---
name: source-graph-documents
description: "Inspect source graphs, skill tool references, and compiled document fallbacks."
version: 1.0.0
author: Nova
license: MIT
platforms: [android]
metadata:
  nova:
    tags: [graphify, source, skills, documentation]
    category: nova
---

# Source graphs and document fallback

Use this skill when asked to inspect code relationships, locate a skill's tools, or refresh the document index.

Keep the two graphs distinct: Graphify describes source code in a repository;
NovaMemoryVault's on-device `vault/index.md` indexes her own memories, learning,
and knowledge notes. Learning updates the local vault index independently of
Graphify. Do not require a Mac or upload source-code graphs to keep her memory
available offline.

1. Start with `graphify explain` for a known symbol. Read `graphify-out/SKILL-TOOL-REFERENCES.md` for explicit skill-to-tool mentions and their source lines. A mention does not prove a tool ran.
2. Check the referenced source before changing behavior. The graph can miss dynamically constructed calls and partially parsed files.
3. After code or skill changes, run `bash tools/update-code-graph.sh` from the repository root on a host with Graphify installed. It rebuilds the code graph and reattaches explicit skill references.
4. After editing Markdown or README files, run `python3 tools/build-document-index.py` from the repository root. Review the index and text fallback bundle. Keep the original Markdown.
5. Verify the relevant source and tests. If the compiled document is stale or absent, read the original Markdown. Protected documents remain in their original locations and are excluded from bundled text.

On the phone, use `shell` to inspect available local source. Use checked-in
`graphify-out/` artifacts when present; if Graphify itself is unavailable in
NovaLinux, a development host can refresh source graphs, while her local memory
vault remains available offline.
