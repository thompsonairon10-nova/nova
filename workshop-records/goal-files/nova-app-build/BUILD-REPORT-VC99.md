# BUILD REPORT — vc99 / Nova v15.5.12

Owner order, 2026-11-19 13:59 EST: two complete premium themes, token for
token from his specification. This build supersedes the White Professional /
Midnight Professional palettes of record — the long-open palette question
closes by replacement, by his word.

## The file

- [Nova-v15.5.12.apk](sandbox://workspace/Nova-v15.5.12.apk) — 44,078,523 B,
  MD5 5990ec1f9568b94ec74a6c99eaeecc7e, SHA-256
  b0a1302ecfb135428f9f4ec1bb76196e40532342c2843a9b0ab0bb6df0b46971
- com.nova.agent, versionCode 99, versionName 15.5.12, minSdk 26,
  targetSdk 35, lineage signer
  0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6;
  extractNativeLibs="false" in the shipped manifest; installs over
  v15.5.11, data preserved. All verified from the binary.
- Battery of record: 104 suites, 6,032 PASS / 0 FAIL, grudge gate green.
  Full record: ~/workspace/nova-vc99/FENCE-RECORD-VC99.md. The separate
  theme report: THEME-IMPLEMENTATION-AND-TESTING-REPORT-VC99.md (same
  folder).

## What shipped

1. **Her light theme** — white surfaces (#FFFFFF), secondary surfaces
   #F7F7F8, dividers #E5E5E5, charcoal text, his messages on subtle
   light-grey with charcoal ink, primary buttons charcoal with white
   text, input on #F7F7F8 with a dark send icon.
2. **Her dark theme** — deep charcoal #212121 (not pure black), secondary
   #2F2F2F, elevated panels #303030, dividers #424242, soft white text,
   his messages on #2F2F2F with white ink, primary buttons light with
   dark text, white send icon.
3. **One token source paints everything** — chat, her four tabs, the
   panel, Settings and every page, dialogs, menus, inputs, steps and
   thinking, code surfaces, self-healing surfaces. Identical layout,
   dimensions, typography, spacing and radii in both themes; only the
   colours changed. A new census gate fails the build if an untokenised
   colour literal appears outside the token source beyond a named
   exception table (terminal ANSI palette, avatar identity colours,
   connector brand fills, the steps editor's real-editor palette).
4. **Switching** — Dark / Light / System as before, immediate, no
   restart, preference saved per account; the whole face rebuilds so
   nothing stays in the previous theme, and the System pick now
   re-resolves on resume if the phone's own mode flipped while she was
   away. The system status and navigation bars are painted from the
   theme too.
5. **The tab selected-state in the theme's grey** — the marker that
   follows the remembered tab (the vc96 mechanism, untouched) now wears
   the spec's grey instead of the old teal glow.
6. **Retired: the chat-accent presets.** The Pine/Lagoon overrides of
   bubbles and buttons are gone — the theme alone colours the chat now.
   The stored pick is preserved in her data; the Appearance rows are
   removed.
7. **Stay-dark surfaces re-based** — her terminal, monitor and the steps
   editor boxes keep their dark faces in both themes, now on the new
   dark family (#212121 and its steps); the editor keeps its real-editor
   palette.
8. **Documents** — a new Themes document ships in-app (29 documents,
   indexed), the index and updates records rewritten to the new themes,
   the capabilities master updated. The separate theme implementation
   and testing report stands as its own document, as ordered.

## Honest limits

- DEVICE PROOF PENDING for everything: both themes are proven only when
  his phone shows them — every screen in both themes, a switch with the
  terminal open, the System pick against a phone dark-mode flip. Any
  drift he reports is a defect to fix at root.
- Named residuals: the platform dialog frame behind her own dialog
  content at two builder sites, platform-rendered dialog title/message
  text, the splash moment's system bars, and the system-rendered
  surfaces (notification shade, share sheet, pickers) that no app theme
  can reach.
- Contrast was computed and gated in-fixture (4.5:1 on text pairings,
  both themes); two ink families were adjusted minimally to clear it on
  the new grounds, each recorded in the fence.
