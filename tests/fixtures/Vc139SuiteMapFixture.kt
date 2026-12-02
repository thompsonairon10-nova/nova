package com.nova.agent

import java.io.File

/**
 * vc139 — THE SUITE MAP'S FRESHNESS LEG.
 *
 * quality/suite-map.md is a GENERATED surface: it states the
 * battery's shape (named suites, direct legs, executions) and
 * lists every suite by key. This fixture re-counts the freeze
 * runner (tests/run-fixtures-vc139freeze.sh) from the tree and
 * compares both the counts and the listed set, both ways:
 * a suite registered without its line in the map fails, and a
 * line in the map with no suite behind it fails. Registered
 * under vc139-suite-map-check in the freeze runner.
 *
 * vc132 FREEZE RE-POINT (2026-11-21, harness mechanics — not
 * a gate change: the expectation, map == runner of record,
 * is unchanged): the runner of record is this freeze's
 * run-fixtures-vc132freeze.sh, so the fixture reads that
 * file. Each freeze re-points the name the same way vc139's
 * own derivation re-pointed its paths.
 *
 * vc140 FREEZE RE-POINT (2026-11-21, harness mechanics —
 * same standing note): the runner of record is
 * run-fixtures-vc140freeze.sh. vc140's A7 adds the
 * run_census invocation form (the removal censuses, with
 * a completion-marker check); run_census lines count as
 * named suites exactly as run_suite lines do.
 *
 * vc141 FREEZE RE-POINT (2026-11-21, harness mechanics —
 * same standing note): the runner of record is
 * run-fixtures-vc141freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (136 named / 29
 * direct / 165 executions — the one added suite is
 * vc141-docs-sweep-check, the sweep's own fixture).
 *
 * NOVA1 FREEZE RE-POINT (2026-11-21, harness mechanics —
 * same standing note): the runner of record is
 * run-fixtures-nova1freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (135 named / 29
 * direct / 164 executions — vc101-router-check and
 * vc130-router-law-check retired with the seat router,
 * nova1-routes-check registered; vc141-docs-sweep-check
 * stands).
 *
 * SIX-PICK FREEZE RE-POINT (2026-11-22, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-sixpickfreeze.sh, and suite-map.md is
 * regenerated for it at this freeze (137 named / 29
 * direct / 166 executions — the loop freeze's counts
 * hold: nova1-routes-check retired, sixpick-check
 * registered in its place, one for one).
 *
 * TAB BUILD FREEZE RE-POINT (2026-11-22, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-tabfreeze.sh, and suite-map.md is
 * regenerated for it at this freeze (138 named / 29
 * direct / 167 executions — the tab-check suite is
 * registered one-for-one in addition: 137+1).
 *
 * ASSISTANT-FACE FREEZE RE-POINT (2026-11-22, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-assistfreeze.sh, and suite-map.md is
 * regenerated for it at this freeze (139 named / 29
 * direct / 168 executions — assist-face-check registered
 * in addition: 138+1).
 *
 * CHAT RENDER FREEZE RE-POINT (2026-11-22, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-chatrenderfreeze.sh, and suite-map.md
 * is regenerated for it at this freeze (140 named / 29
 * direct / 169 executions — chatrender-check registered
 * in addition: 139+1).
 *
 * PHONE HANDS FREEZE RE-POINT (2026-11-22, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-phonehandsfreeze.sh, and suite-map.md
 * is regenerated for it at this freeze (141 named / 29
 * direct / 170 executions — phone-hands-check registered
 * in addition: 140+1).
 *
 * DEFECT-FIX FREEZE RE-POINT (2026-11-22, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc142freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (145 named / 29
 * direct / 174 executions — deliver-check,
 * grounding-check, defect-chatbar-check and
 * defect-icons-check registered in addition: 141+4).
 *
 * SHARPENING FREEZE RE-POINT (2026-11-22, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc143freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (147 named / 29
 * direct / 176 executions — sharp-hands-check and
 * hands-state-check registered in addition: 145+2).
 *
 * MEMORY BUILD FREEZE RE-POINT (2026-11-22, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc144freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (149 named / 29
 * direct / 178 executions — vault-check and
 * memory-law-check registered in addition: 147+2).
 *
 * THINKING FILTER FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc145freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (152 named / 29
 * direct / 181 executions — thinkfilter-check,
 * linux-access-check and hung-step-check registered in
 * addition: 149+3).
 *
 * SCROLL BUILD FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc146freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (153 named / 29
 * direct / 182 executions — scroll-stage-b-check
 * registered in addition: 152+1).
 *
 * LD-1 FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc147freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (153 named / 29
 * direct / 182 executions — the counts hold: LD-1 is a
 * documents-only build and registers no suite of its
 * own).
 *
 * LD-2 FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc148freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (154 named / 29
 * direct / 183 executions — ld2-quarantine-check
 * registered in addition: 153+1, the lane's own
 * fixture carried from its prepared runner).
 *
 * LD-2 FREEZE ADDENDUM (2026-11-23, launch-defect
 * order): dex-closure-check registered in addition
 * (155 named / 29 direct / 184 executions) — the
 * referenced-vs-defined closure gate over the baked
 * dex, Vc148DexClosureFixture, added after builds
 * 54+55 flash-closed on the missing poolingcontainer
 * classes. Suite-map.md regenerated again for the
 * same runner at the same freeze.
 *
 *
 * LD-3 FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc149freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (156 named / 29
 * direct / 185 executions — ld3-snapshot-check
 * registered in addition: 155+1, the lane's own
 * fixture carried from its prepared runner;
 * dex-closure-check stands from the LD-2 addendum).
 *
 * BUILD 58 FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc150freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (161 named / 29
 * direct / 190 executions — ld4-packets-check,
 * autoreply-check, pinpoint-check,
 * vault-completeness-check and learning-law-check
 * registered in addition: 156+5, the five scopes'
 * fixtures carried from their prepared runners).
 *
 * BUILD 59 FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc151freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (163 named / 29
 * direct / 192 executions — secure-settings-check and
 * helper-best-check registered in addition: 161+2, the
 * phone-power set's fixtures carried from their
 * prepared runners).
 *
 * BUILD 60 FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc152freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (164 named / 29
 * direct / 193 executions — self-view-check registered
 * in addition: 163+1, the self-view lane's fixture
 * carried from its prepared runner).
 *
 * BUILD 61 FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc153freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (165 named / 29
 * direct / 194 executions — cli-hub-check registered
 * in addition: 164+1, the CLI-Anything lane's fixture
 * carried from its prepared runner).
 *
 * BUILD 62 FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc154freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (166 named / 29
 * direct / 195 executions — rollback-check registered
 * in addition: 165+1, the rollback lane's fixture
 * carried from its prepared runner).
 *
 * BUILD 63 FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc155freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (169 named / 29
 * direct / 198 executions — snaga-check,
 * think-bullets-check and blank-return-check registered
 * in addition: 166+3, the three scopes' fixtures
 * carried from their prepared runners).
 *
 * BUILD 64 FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc156freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (170 named / 29
 * direct / 199 executions — concurrent-check registered
 * in addition: 169+1, the Slot 64 lane's fixture
 * carried from its prepared runner).
 *
 * BUILD 65 FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc157freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (186 named / 29
 * direct / 215 executions — the sixteen merge-scope
 * suites registered in addition: 170+16, each scope's
 * fixture carried from its standalone proof on the
 * merged tree).
 *
 * BUILD 66 FREEZE RE-POINT (2026-11-23, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc158freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (188 named / 29
 * direct / 217 executions — slash-commands-check and
 * videowatch-check registered in addition: 186+2, the
 * build 66 scopes' fixtures).
 *
 * BUILD 67 FREEZE RE-POINT (2026-11-24, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc159freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (193 named / 29
 * direct / 222 executions — vc159-wallform-check,
 * vc159-stepwords-check, vc159-optionscard-check,
 * vc159-showme-check and vc159-clipdelivery-check
 * registered in addition: 188+5, the build 67 scopes'
 * fixtures).
 *
 * BUILD 68 (vc160) FREEZE RE-POINT (2026-11-24, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc160freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (195 named / 29
 * direct / 224 executions — slot65-browser-check and
 * voicecall-restore-check registered in addition:
 * 193+2, this freeze's Slot 65 + voice-guard fixtures).
 *
 * BUILD 69 (vc161) FREEZE RE-POINT (2026-11-24, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc161freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (196 named / 29
 * direct / 225 executions — smooth-set-check registered
 * in addition: 195+1, this build's smoothness-set
 * fixture).
 *
 * BUILD 70 (vc162) FREEZE RE-POINT (2026-11-24, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc162freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (205 named / 29
 * direct / 234 executions — cabinet-check,
 * laws-registry-check, inhand-cabinet-check,
 * study-roads-check, loop-harness-check, confirm-check,
 * context-strip-check and diff-settle-check registered
 * in addition: 196+8, the Cabinet build's fixtures;
 * router-intent-check in addition: 204+1, the router
 * feeder's branch-independent classification fixture,
 * merged at this freeze prep).
 *
 * BUILD 70 (vc162) PHASE 2 ADDENDUM (2026-11-24, harness
 * mechanics — same standing note): suite-map.md is
 * regenerated for the same runner at this freeze's
 * Phase 2 (206 named / 29 direct / 235 executions —
 * router-seat-check registered in addition: 205+1, the
 * owner's seat wiring's fixture, landed with the seat
 * disposition of 2026-11-24 18:09 + 18:27 EST).
 *
 * BUILD 71 (vc163) FREEZE RE-POINT (2026-11-25, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc163freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (206 named / 28
 * direct / 234 executions — the WeatherFixture direct
 * leg retired with its subject: 29−1 direct, the
 * cleanup build's Class 5 owner-ruled weather removal,
 * re-based onto the vc162 frozen tree at this freeze;
 * no named suite added or removed).
 *
 * BUILD 72 (vc164) FREEZE RE-POINT (2026-11-25, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc164freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (207 named / 28
 * direct / 235 executions — multijob-check registered:
 * 206+1 named, the multi-job lane's Freeze 1 fixture;
 * no direct leg added or removed).
 *
 * BUILD 73 (vc165) FREEZE RE-POINT (2026-11-25, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc165freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (213 named / 28
 * direct / 241 executions — six suites registered:
 * linux-liveness-check, html-engine-check,
 * agent-perms-check, steps-top-check, agent-use-check,
 * whisper-hear-check: 207+6 named, the combined build's
 * lanes; no direct leg added or removed).
 *
 * BUILD 74 (vc166) FREEZE RE-POINT (2026-11-25, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc166freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (212 named / 28
 * direct / 240 executions — one suite retired:
 * steps-top-check, removed with the vc165 set-6 steps
 * pill it checked, on the owner's order; 213-1 named,
 * the revert freeze's only registration change;
 * no direct leg added or removed).
 *
 * BUILD 75 (vc167) FREEZE RE-POINT (2026-11-25, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc167freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (212 named / 29
 * direct / 241 executions — one direct leg added:
 * StepsFeedFixture in its SF8-extended form, carried
 * from the steps-fix-all lane; the named census stands
 * at 212, 28+1 direct).
 *
 * BUILD 76 (vc168) FREEZE RE-POINT (2026-11-25, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc168freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (213 named / 29
 * direct / 242 executions — one suite registered:
 * auto-resume-check, carried from the auto-resume
 * amendment lane; the SO-168-1 legs ride inside
 * vc159-wallform-check and move no count; 212+1 named).
 *
 * BUILD 77 (vc169) FREEZE RE-POINT (2026-11-25, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc169freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (213 named / 30
 * direct / 243 executions — one direct leg added:
 * StepsAgentsFeedFixture, carried from the steps
 * build-over lane; the named census stands at 213,
 * 29+1 direct).
 *
 * BUILD 78 (vc170) FREEZE RE-POINT (2026-11-26, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc170freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (213 named / 31
 * direct / 244 executions — one direct leg added:
 * AppearanceIconFixture, carried from the appearance
 * lane; the named census stands at 213, 30+1 direct).
 * (This entry REPLACES a router-deletion lane re-point
 * that reached this file through a shared hardlink after
 * the vc169 freeze — the vc169 freeze of record pointed
 * this fixture at run-fixtures-vc169freeze.sh; the lane
 * entry and its runner path are removed here, at the
 * first freeze after the lapse, and the lapse is named
 * in the vc170 FREEZE-PREP-REPORT.)
 *
 * BUILD 79 (vc171) FREEZE RE-POINT (2026-11-26, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc171freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (213 named / 33
 * direct / 246 executions — two direct legs added:
 * Episode34Fixture, carried from the Episode 34 fix
 * lane, and MicFixFixture, carried from the mic fix
 * lane; the named census stands at 213, 31+2 direct).
 *
 * BUILD 80 (vc172) FREEZE RE-POINT (2026-11-26, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc172freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (213 named / 41
 * direct / 254 executions — three direct legs added:
 * PaletteBwFixture, carried from the black+white
 * palette lane, MessageDeleteFixture, carried from the
 * message-delete fix lane, and AttachFixFixture,
 * carried from the attachment fix lane; the named
 * census stands at 213, 38+3 direct).
 *
 * BUILD 81 (vc173) FREEZE RE-POINT (2026-11-26, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc173freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (213 named / 42
 * direct / 255 executions — one direct leg added:
 * LiveSwitchFixture, carried from the live-switches
 * lane; the named census stands at 213, 41+1 direct).
 *
 * BUILD 82 (vc174) FREEZE RE-POINT (2026-11-26, harness
 * mechanics — same standing note): the runner of record
 * is run-fixtures-vc174freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (213 named / 43
 * direct / 256 executions — one direct leg added:
 * RollbackRestoreFixture, carried from the rollback-
 * restore lane; the named census stands at 213, 42+1
 * direct).
 *
 * BUILD 83 (vc175) FREEZE RE-POINT (2026-11-27, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc175freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (213 named / 44
 * direct / 257 executions - one direct leg added:
 * ReadMessagesFixture, carried from the read-messages
 * lane; the named census stands at 213, 43+1 direct).
 *
 * BUILD 84 (vc176) FREEZE RE-POINT (2026-11-27, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc176freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (213 named / 44
 * direct / 257 executions - the counts HOLD: no
 * registration moves; the mic lane extends
 * WhisperHearFixture in place under its standing
 * whisper-hear-check registration, 59 checks).
 *
 * BUILD 85 (vc177) FREEZE RE-POINT (2026-11-27, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc177freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (211 named / 45
 * direct / 256 executions - the router's final shape:
 * router-intent-check and router-seat-check retired
 * with the classifier and the seat wiring they pinned,
 * and OneModelFixture added as a direct leg carrying
 * the final shape's pins, 36 checks).
 *
 * BUILD 86 (vc178) FREEZE RE-POINT (2026-11-27, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc178freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (211 named / 46
 * direct / 257 executions - the thinking box out of
 * the chat: ThinkingOutFixture added as a direct leg
 * carrying the removal's pins, 10 checks; the three
 * thinking neighbourhood re-pins ride inside their
 * fixtures, dated 2026-11-27 in place).
 *
 * BUILD 87 (vc179) FREEZE RE-POINT (2026-11-27, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc179freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (211 named / 50
 * direct / 261 executions - the Episode 51 set:
 * ScreenStepSettleFixture, StopAutomationFixture,
 * SystemResetFixture and WallMechanicsFixture added
 * as direct legs carrying the set's pins, 26 / 25 / 54
 * / 36 checks; the four re-pins ride inside their
 * fixtures, dated 2026-11-27 in place).
 *
 * BUILD 88 (vc180) FREEZE RE-POINT (2026-11-27, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc180freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (211 named / 51
 * direct / 262 executions - the third-ear set:
 * ThirdEarFixture added as a direct leg carrying the
 * set's pins, 67 checks; the Vc96NativeLibsFixture
 * shipped-set re-pin rides inside its fixture under
 * SO-180-1, dated 2026-11-27 in place).
 *
 * BUILD 89 (vc181) FREEZE RE-POINT (2026-11-27, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc181freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (211 named / 52
 * direct / 263 executions - the Firefox set:
 * BrowserPickFixture added as a direct leg carrying
 * the set's pins, 52 checks; no re-pin rides this
 * freeze).
 *
 * BUILD 90 (vc182) FREEZE RE-POINT (2026-11-27, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc182freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (211 named / 58
 * direct / 269 executions - the call sets:
 * CallAudioFixture, BargeInFixture, CallServiceFixture,
 * CallNetworkFixture, CallSilenceFixture and
 * CallSightFixture added as direct legs carrying the
 * sets' pins, 39 / 39 / 32 / 45 / 26 / 52 checks; no
 * re-pin rides this freeze).
 *
 * BUILD 91 (vc183) FREEZE RE-POINT (2026-11-27, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc183freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (211 named / 59
 * direct / 270 executions - the blocker log:
 * BlockerLogFixture added as a direct leg carrying
 * the set's pins, 42 checks; no re-pin rides this
 * freeze).
 *
 * BUILD 92 (vc184) FREEZE RE-POINT (2026-11-27, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc184freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (211 named / 60
 * direct / 271 executions - the small message-actions row:
 * MessageActionsFixture added as a direct leg carrying
 * the set's pins, 21 checks; no re-pin rides this
 * freeze).
 *
 * BUILD 93 (vc185) FREEZE RE-POINT (2026-11-27, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc185freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (209 named / 54
 * direct / 263 executions - the voice strip: the named
 * suites VoiceCallRestoreFixture and Vc94VoicesFixture
 * retired, the direct legs ThirdEarFixture,
 * CallAudioFixture, BargeInFixture, CallServiceFixture,
 * CallNetworkFixture, CallSilenceFixture and
 * CallSightFixture retired, and VoiceStripFixture
 * added as a direct leg carrying the set's pins, 46
 * checks; no re-pin rides this freeze).
 *
 * BUILD 94 (vc186) FREEZE RE-POINT (2026-11-28, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc186freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (209 named / 60
 * direct / 269 executions - build 94's six new lane
 * fixtures SettingsTabsFixture, VoicesPickersFixture,
 * CabinetDoorsFixture, CabinetDoorsBaseFixture,
 * ExportAllFixture and AccountsHelpSpeakerFixture
 * added as direct legs carrying their sets' pins, 40 +
 * 38 + 66 + 31 + 25 + 43 checks; the gate-expectation
 * re-pins RP-94S-1..3, RP-94-1..4 ride their own
 * fixtures, named in the freeze report).
 *
 * BUILD 95 (vc187) FREEZE RE-POINT (2026-11-28, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc187freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (209 named / 61
 * direct / 270 executions - build 95's lane fixture
 * ProgramBlockersFixture added as a direct leg carrying
 * its set's pins, 48 checks; the gate-expectation
 * re-pins RP-95-1 and RP-95-2 stand requested in the
 * freeze's PARENT-SIGNOFFS.md, not applied by the
 * freeze).
 *
 * BUILD 96 (vc188) FREEZE RE-POINT (2026-11-28, harness
 * mechanics - same standing note): the runner of record
 * is run-fixtures-vc188freeze.sh, and suite-map.md is
 * regenerated for it at this freeze (209 named / 62
 * direct / 271 executions - build 96's lane fixture
 * BlockerSayFixture added as a direct leg carrying
 * its set's pins, 18 checks; no gate-expectation
 * re-pin stands at this freeze - the lane packeted
 * none, and RP-95-1 / RP-95-2 ride in the base tree,
 * granted + applied by the parent at the vc187 bake).
 *
 * Args: [0] scratch dir (unused beyond signature parity),
 * [1] tree root.
 */
object Vc139SuiteMapFixture {
    private var failures = 0
    private var checks = 0
    private fun check(name: String, ok: Boolean, detail: String = "") {
        checks++
        if (ok) println("PASS $name")
        else { failures++; println("FAIL $name :: $detail") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val runner = File(tree, "tests/run-fixtures-vc188freeze.sh").readText()
        val map = File(tree, "project/assets/docs/quality/suite-map.md").readText()

        // The runner's own shape, counted the way the map states it.
        val named = mutableListOf<String>()
        var direct = 0
        for (line in runner.lines()) {
            if (line.startsWith("run_suite ")) {
                named += line.removePrefix("run_suite ").substringBefore(' ')
            }
            if (line.startsWith("run_census ")) {
                named += line.removePrefix("run_census ").substringBefore(' ')
            }
            if (line.startsWith("record_suite island-feed-absence-check")) {
                named += "island-feed-absence-check"
            }
            if (line.startsWith("timeout 180")) direct++
        }

        // The map's stated counts.
        val counts = Regex("""Named suites: (\d+)\. Direct legs: (\d+)\. Executions: (\d+)\.""")
            .find(map)
        check("counts.stated", counts != null, "the map states its counts in the pinned form")
        if (counts != null) {
            val (n, d, e) = counts.destructured
            check("counts.named", n.toInt() == named.size, "map $n vs runner ${named.size}")
            check("counts.direct", d.toInt() == direct, "map $d vs runner $direct")
            check("counts.executions", e.toInt() == named.size + direct,
                "map $e vs runner ${named.size + direct}")
        }

        // The map's listed set, read within its own sections:
        // section 1's "- <key> — …" lines name the suites;
        // section 2's "- <ClassName> — …" lines name the
        // direct legs. (Sections 3–4 list fixtures by class
        // for other reasons and are not the battery's shape.)
        val listedNamed = mutableListOf<String>()
        val listedDirect = mutableListOf<String>()
        var section = 0
        for (line in map.lines()) {
            if (line.startsWith("## 1")) section = 1
            else if (line.startsWith("## 2")) section = 2
            else if (line.startsWith("## ")) section = 0
            if (!line.startsWith("- ")) continue
            val token = line.removePrefix("- ").substringBefore(" — ")
            if (token.isEmpty()) continue
            if (section == 1 && token.contains('-')) listedNamed += token
            if (section == 2 && token.first().isUpperCase()) listedDirect += token
        }
        check("set.named-doc-to-runner", (listedNamed - named.toSet()).isEmpty(),
            "in the map, not in the runner: ${listedNamed - named.toSet()}")
        check("set.named-runner-to-doc", (named - listedNamed.toSet()).isEmpty(),
            "in the runner, not in the map: ${named - listedNamed.toSet()}")
        check("set.direct-count", listedDirect.size == direct,
            "map lists ${listedDirect.size} direct legs, runner has $direct")

        println("VC139-SUITE-MAP: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
