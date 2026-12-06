# ⚠️ SUPERSEDED — WRONG REFERENCE — DO NOT USE

**Status: VOID.** Owner correction, 2026-11-16 22:14 EST: the uploaded
v15.2.0 APK is **NOT** his face reference. The intake + UI diff against
v15.2.0 was halted mid-inventory on the parent's HOLD order. **No diff
was completed and NO decision points are drawn from the material
below.** It is kept only as a labelled record of the partial work so
nothing from it leaks into a later build by accident.

The correct reference APK/version is awaited from the owner; the same
furniture-only extraction (tabs, icons, layout, look — machinery
excluded) will run on that one instead when it arrives.

---

## Partial inventory of v15.2.0 (vc57) — SUPERSEDED, recorded for provenance only

Provenance checks that WERE completed before the hold:

- Uploaded file: `~/workspace/user/files/Nova-v15.2.0_1_uhgi.apk` —
  44,677,537 B, MD5 `d808df56bd6e763f1c12dfa0b563d0c1`, SHA-256
  `8155a51f90750e6c6a23b6ca8de729c3f2df55812b3baedf684f002a9f19609b`;
  aapt badging: `com.nova.agent`, versionCode 57, versionName 15.2.0.
- Its source lane DOES survive and IS genuine:
  `~/workspace/nova-muse-look/` — its F-AO freeze record names exactly
  this size/MD5/SHA-256 as the frozen vc57 file; the lane manifest
  reads vc=57 / vn=15.2.0; the APK's `assets/phone-core.txt` MD5
  equals the lane's copy. (The lane's own `build/Nova-v15.2.0.apk`
  copy no longer exists on disk; the fix/fix2 lanes carry inherited
  copies of the same fence record and are NOT this build's tree.)

Face facts noted before the hold (from the lane's frozen source —
listed so they can be recognised and excluded, not adopted):

- **Theme (`NovaTheme.kt`):** a logo-family blue palette, not a flat
  neutral one. bg light `#F2F6FF` / dark `#050A18`; surface light
  `#FFFFFF` / dark `#0B1428`; surfaceAlt light `#EAF1FE` / dark
  `#081020`; text light `#0B1526` / dark `#EAF2FF`; muted light
  `#4A5D7E` / dark `#9DB4D8`; faint light `#5F7496` / dark `#6E86AD`;
  accent light `#0F62E6` / dark `#3D8BFF`; accentDeep (violet) light
  `#5B21B6` / dark `#8B5CF6`; hairline light `#D3DFF2` / dark
  `#1E3358`; userBubble light `#CDDEFF` / dark `#2E3A84`. Default
  theme when unpicked: light.
- **Messages:** his messages in a blue-family bubble; HER messages
  are bare text on the sheet (no bubble at all) — per the theme
  file's own spec comment.
- **Tabs:** five (Chat, Ideas, Goals, Library, Her), each a 22dp
  Feather-style line icon OVER a 10.5sp text label, on a surfaceAlt
  tinted strip; active = bold + text-colour tint, inactive = muted;
  user-reorderable (hold ≈240 ms name reveal in accent + swell,
  ≈550 ms reorder). APK ships exactly five tab drawables:
  `ic_tab_chat`, `ic_tab_ideas`, `ic_tab_goals`, `ic_tab_library`,
  `ic_tab_her` (66 vector drawables total in the APK).
- **Header:** centre group = his logo bitmap at 23dp (no tile) +
  serif "Nova" at 19sp + chevron-down, tap opens the chats list;
  right side = bare phone line-icon (voice call) and bare edit
  line-icon (new chat). A centred status row (dot + presence text)
  sits directly under the header.
- **Composer:** an elevated card — 6dp elevation, 26dp radius,
  surface fill, hairline stroke — input on its own line, control row
  beneath: circled + (transparent, hairline ring), model pick with
  chevron, voice-note and dictation glyph buttons, send = 33dp
  accent-blue circle with a white ↑.
- **Files-changed pill:** rounded-full surface chip, hairline
  stroke, 2dp elevation, pencil icon, count with green adds /
  red dels.
- **Treatments present:** elevation (composer, files pill), a
  `herGradient` gradient helper behind the Identity cards in
  `NovaScreens.kt`, a top-centre logo overlay that cycles hues
  while she works.
- **Not yet inventoried when the hold landed:** drawer form, her
  page structure, Monitor chrome, message action rows, model
  picker form, step-box rendering. The v15.2.6 side was never
  read for this diff; no comparison table exists.

**End of superseded record. Awaiting the correct reference.**
