# Main chat group routing

Group mode keeps the conversation in Nova's main chat. It does not fan an
unaddressed message out to every agent: only participants named with an
`@mention` receive it. A message may mention more than one participant, and
each distinct mention is dispatched once.

| Mention | Route | Reply label |
| --- | --- | --- |
| `@OpenCode` | Existing paired OpenCode session and its live event stream | OpenCode |
| `@Powers` | Existing NovaLink PC job route | Powers |
| `@Antigravity` | Nova-Powers MCP tool `nova_powers_antigravity` | Antigravity |
| `@Hermes` | Nova-Powers MCP tool `nova_powers_hermes` | Hermes |
| `@Codex` | Nova-Powers MCP tool `nova_powers_capabilities` with `run_assistant` for `codex` | Codex |

Each response is added to the active main chat with its participant name and
stable participant color. The app uses the configured **Nova-Powers PC** MCP
server for the three external CLI agents; the PC tool adapters report missing
installations, sign-in, or runtime errors as failures rather than presenting
them as successful replies. The agent runs only when its `@mention` is present.

Type the task after the mentions, for example:

```text
@Hermes @Codex review the new routing for edge cases
```

Attachments are not dispatched in group mode; send a text task or switch back
to regular Nova chat to use an attachment.

The routing implementation is in `project/src/com/nova/agent/NovaChat.kt` and
the explicit-mention parser and participant colors are in
`project/src/com/nova/agent/NovaGroupChat.kt`. Build and install the updated
phone app before expecting these source changes on the device.
