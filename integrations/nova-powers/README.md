# Nova-Powers GitHub access for both Nova endpoints

Nova Phone and Nova-Powers use the same PC-side GitHub capability. When the phone is paired to the authenticated Nova-Powers MCP service, its chat request is handled by the PC's shared `runSisterRequest` router. The router invokes `nova-github.mjs`; GitHub authentication stays in the PC's `gh` keyring and is not sent to the phone or model.

Available actions are `auth`, `repos`, `clone`, `status`, `diff`, `branch`, `commit`, `push`, `pull`, `issues`, and `prs`. Commits stage only explicitly named files. Credential and signing-key paths are refused. Pushes are ordinary non-force pushes and stop if remote history is not already included locally. Nova should push only when the owner asks.

The PC runtime imports this helper from `nova-terminal/nova-github.mjs`; `nova-powers.mjs` exposes it as the `github` action. Phone jobs use that same PC runtime through the authenticated MCP task endpoint, so no GitHub token or private key is stored in Nova Phone.