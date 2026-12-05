# UI AUDIT REPORT — Nova v15.5.6 (vc93)

Ordered by the owner 2026-11-19 (urgent): a complete audit of
Nova's interface — every screen, tab, layout and animation —
with the known defect named first: **the tab glow was stuck on
the first tab**. This report lists every issue the audit found,
its root cause, the repair performed, and whether the repair
passed testing — and by what test. Anything only a real phone
can prove is marked **DEVICE PROOF PENDING** and is not claimed
passed. The build record (binary identity, battery totals,
gate register) is in `nova-vc93/FENCE-RECORD-VC93.md`.

## How the audit was done

Four inspection lanes read the whole shipped interface in code
before anything was touched: (A1) the panel, dock and tab
system; (A2) the chat thread and the steps/thinking form;
(A3) every other screen and Settings; (A4) themes, geometry
and animation machinery across the app. 76 findings, each with
file/line evidence, a severity and a root cause. Repairs were
then made in six lanes with exclusive file ownership, every
repair aimed at the cause. Verification is the fixture battery
(77 suites, all passing on the shipped build, including two
new vc93 suites written for this audit) plus source pins where
a fixture cannot reach. Preservation held throughout: no
screen, feature, colour, database or datum was redesigned or
removed; the two places where a finding could not be repaired
without the owner's own decision are named in §5, untouched.

The owner's 15 inspection points map to the lanes as follows:
alignment, spacing, overlap, broken controls, colours/glow,
animations, flicker, text clipping, screen-size fit, scrolling/
navigation, style consistency, performance, themes, touch
targets — A1 covered the tab/navigation system, A2 the chat
surface, A3 the screens, A4 the theme/geometry/animation
substrate; every point produced findings in at least one lane.

**Status words used below:** REPAIRED — TESTED (the named
fixture or pin passes on the shipped build) · REPAIRED —
DEVICE PROOF PENDING (the code repair is pinned; the visible
behaviour needs the phone) · NOT REPAIRED (named, with the
reason).

---

## §1 — The tab glow and the panel system (Lane A1)

### A1-1 — BLOCKER — The tab glow sticks on the first tab (docked panel)
**Root cause.** In the docked left panel, the tab rows are
rendered under a render-once flag whose only invalidation
input was the dock's visibility. Changing the selected tab
never invalidated it, so after switching tabs with the dock
already open, the rows were never redrawn and the active
treatment stayed on the row that was selected when the dock
first rendered. A second leg made it intermittent: during the
dock's 280 ms slide animation a guard could skip the
visibility invalidation, and the settle that would have
recovered it could be cancelled without firing — the
rapid-switching case. The tab-derivation and landing-write
code underneath was correct for every steady state, which is
why the test battery was green while the phone was wrong.
**Repair.** The render decision became a pure policy seam —
the dock re-renders whenever the selected tab differs from
the tab its standing rows were rendered for, not only when
visibility flips.
**Test.** New fixture (Vc93PanelLifecycleFixture) drives the
policy through return-to-tab, rapid switching inside the
animation window (including a leg proving the old policy
contradicts itself there), animator supersede and cold start
— ALL PASS. Whether the halo visibly sits on the right row on
the phone is the Tier-2 device script in §6 — **DEVICE PROOF
PENDING** (host fixtures cannot paint a row; that gap is
itself finding A1-2).

### A1-2 — MAJOR — No test could see the glow defect
**Root cause.** The carried fixtures modelled tab state but
none built a view or asserted a row's rendered treatment, so
a render-invalidation defect was invisible to the battery.
**Repair.** The lifecycle fixture above is now the standing
gate, wired into the battery as its own suite; the rule it
embodies — a glow fix is never accepted on fixture evidence
alone — is why §6 exists.
**Test.** REPAIRED — TESTED (suite runs and passes in the
battery).

### A1-3 — MAJOR — Dock-internal chat-list actions escaped into full-page navigation
**Root cause.** The refresh call the chats list uses after
reorder/rename/delete/compact was intercepted only for the
drawer form of the panel; from the dock it navigated the
whole screen and tore the dock state down.
**Repair.** The intercept now covers the dock: the list
refreshes in place and the screen underneath does not move.
**Test.** REPAIRED — TESTED (fixture leg P-3: source pins on
the intercept plus a behavioural leg — dock rendered, refresh
called, screen unchanged, rows re-rendered).

### A1-4 — MAJOR — Opening the panel from Her page poisoned tab memory
**Root cause.** Both panel-open paths recorded the Her page
as the "last tab" — a value the tab system can never select —
so on close, the remembered-tab derivation fell back to Chat
instead of the tab the owner had actually been on.
**Repair.** Neither capture records the Her page any more;
the remembered tab is the real tab underneath.
**Test.** REPAIRED — TESTED (fixture leg P-5: behavioural —
land on Goals, open Her page, open the panel, the remembered
tab is Goals and the return target is a real tab).

### A1-5 — MINOR — Same poison, second symptom
The fallback described in A1-4 also mis-derived the panel's
return chevron. Repaired by the same change; covered by the
same P-5 leg. REPAIRED — TESTED.

### A1-6 — MINOR — The current tab is not restored after process death
**Root cause.** The selected tab lives only in memory; a
killed-and-relaunched app starts on Chat.
**Disposition.** NOT REPAIRED — the inspection lane's own
ruling was that this is the owner's call: today's behaviour
is consistent (screen and glow agree after a cold start);
what is absent is only the convenience of landing back on
the same tab. Named here for his word.

### A1-7 — NIT — A closing drawer stayed clickable for ~220 ms
**Root cause.** The outgoing drawer kept its click handling
during its exit animation, so a fast tap could land on a
half-gone surface.
**Repair.** The outgoing drawer is made non-clickable for
the whole exit. **Test.** REPAIRED — DEVICE PROOF PENDING
(code-pinned; the tap race needs the phone).

---

## §2 — Chat, steps and thinking (Lane A2)

### A2-1 — MAJOR — A settled thinking episode could stay truncated when reopened
**Root cause.** The thinking reveal is a timed typewriter;
reopening a settled episode inside its reveal window had no
driver left to finish the text, so the box could sit
half-written.
**Repair.** The reveal target now updates in place and a
self-stopping 120 ms ticker drives any incomplete reveal to
completion; a settled episode opened after its window shows
its full text immediately.
**Test.** REPAIRED — TESTED (pins on the live-only reveal
prefix and the ticker's self-stop). Reopen feel on the phone:
DEVICE PROOF PENDING.

### A2-2 — MAJOR — Spinner and thinking dot restarted their phase on every render
**Root cause.** Both were driven by view animations started
at build time; the chat rebuilds its thread per render, so
every render restarted the pulse/spin from zero — visible
stutter and flicker.
**Repair.** Both are now drawn views whose phase is computed
from the system clock in the draw itself; a rebuild lands
mid-cycle, exactly where the animation would have been.
**Test.** REPAIRED — TESTED (pins: no startAnimation /
AlphaAnimation / ObjectAnimator remains in the steps view's
code; both views derive phase from the clock). Smoothness on
the phone: DEVICE PROOF PENDING.

### A2-3 — MAJOR — Every chat render paid full-thread costs
**Root cause.** Three compounding costs per render: drawable
lookups by name for every icon on every row (uncached), the
live-episode list serialized twice to measure growth, and
reveal updates rebuilding instead of updating in place.
**Repair.** Resource ids are cached after first resolution;
growth is measured by counters, not serialization; the
reveal updates its existing view. (Full incremental thread
rendering is a build, not a patch — named as a limitation in
the fence; this repair takes the specced minimum.)
**Test.** REPAIRED — TESTED (pins on the cache seam, the
counter form, and the absence of the serialization in the
render path). Long-thread frame rate: DEVICE PROOF PENDING.

### A2-4 — MAJOR — The secure-entry card lost focus and keyboard on re-render
**Root cause.** The PIN/key entry card lived inside the
rebuilt thread; any re-render destroyed the view holding
focus and the soft keyboard with it.
**Repair.** The card is hoisted to a stable host above the
composer that re-renders never touch, and its buttons split
the width evenly.
**Test.** REPAIRED — DEVICE PROOF PENDING (the host seam is
pinned; focus and keyboard behaviour need the phone).

### A2-5 — MAJOR — Steps text was near-illegible in the White theme
**Root cause.** The flat (unboxed) step texts — the telling
line, tool names, links — used inks chosen for the dark
surface; on the White ground the telling ink sat at roughly
1.9:1 contrast.
**Repair.** The flat inks are now theme-selected functions:
the dark theme keeps the exact established values; the White
theme gets deepened values (#1E4FA3 / #0B6E63 / #0B57D0). The
boxed editor-style pieces stay dark in both themes, as the
steps form specifies.
**Test.** REPAIRED — TESTED (pins on the theme functions and
their values). Legibility on the phone: DEVICE PROOF PENDING.

### A2-6 — MAJOR — Touch targets below size across the chat surface
**Root cause.** Icon buttons were laid out at their glyph
size (the dock's close button was 17×17dp); several controls
in the steps form were 40dp or less.
**Repair.** Icon buttons at the header, composer and panel
sites now sit in 48dp hit containers with their visuals
unchanged. Inside the steps form, the owner's approved form
governs: the Working header is 44dp, the blue status bar
40dp, diff-index rows and the thinking header 48dp, the
terminal Run chip 40dp — a deliberate, recorded deviation
from the 48dp guideline at those two in-thread controls,
made to preserve the approved steps/thinking form exactly.
**Test.** REPAIRED — TESTED (pins on every named size). Tap
comfort: DEVICE PROOF PENDING.

### A2-7 — MAJOR — Long option chips clipped off the screen edge
**Root cause.** The option row was a single non-wrapping
horizontal layout; long labels pushed later chips off-screen
with no way to reach them.
**Repair.** The options now lay out in wrapping rows.
**Test.** REPAIRED — DEVICE PROOF PENDING (layout pinned;
the wrap needs the phone to see).

### A2-8 — MINOR — Floating logo vs thread text (the vc92 fix, re-verified)
**Finding.** The vc92 clearance repair was re-verified line
by line in this audit and HOLDS: the thread's top inset is
derived from the measured header bottom plus the logo's
measured image bottom, and the sticky thinking tab's inset
reads the same value — no overlap on either geometry. Three
residues: (1) the clearance band stayed reserved when the
logo was hidden — REPAIRED (the inset now stands down);
(2) in landscape the fixed band takes over 45% of a short
viewport — NOT REPAIRED (shrinking his mark in landscape is
a design decision, owner's call); (3) a one-frame lag on
configuration change — recorded as harmless, not repaired.
**Test.** Residue 1 REPAIRED — TESTED (pin on the stand-down);
residues 2–3 as stated.

### A2-9 — MINOR — The files-changed bar counted steps, not files
**Root cause.** The tally summed edit steps; three edits to
one file read as three files.
**Repair.** Both tallies (settled and live) now dedupe by
file, and the diff index groups per file.
**Test.** REPAIRED — TESTED (behavioural: two episodes on one
file plus one on another read as 2 files / 8 changes / 3
steps, through both seams).

### A2-10 — MINOR — The diff index showed bare file names
**Root cause.** Index rows carried only the file's last path
segment, so two same-named files were indistinguishable.
**Repair.** Rows carry the full direct path, as the steps
form requires. **Test.** REPAIRED — DEVICE PROOF PENDING
(grouping pinned; rendering needs the phone).

### A2-11 — MINOR — The step-detail sheet could print raw "null" text
**Root cause.** The detail sheet bypassed the clean-text
seams every other surface uses.
**Repair.** It now reads through the same display-title and
clean-text seams. **Test.** REPAIRED — TESTED (pin).

### A2-12 — MINOR — A checkmark glyph shipped in the thread
**Root cause.** The chosen-option chip and a Review fallback
carried a ✓ — the steps form forbids checkmarks.
**Repair.** The chip's glyph is struck; the fallback now
uses "!". **Test.** REPAIRED — TESTED (census pin: no ✓
remains in the main activity).

### A2-13 — NIT — A dead spacing constant contradicted the layout
A named gap constant said 8dp where the layout uses 16dp and
was referenced nowhere. Deleted; the comment now records the
real 16dp. REPAIRED — TESTED (source).

### A2-14 — MINOR — Secure-card buttons could size unevenly
Covered by the A2-4 repair (even weight split). REPAIRED —
DEVICE PROOF PENDING with A2-4.

### A2-15 — NIT — The worker dependency bar could squeeze names to nothing
**Root cause.** The name column had no wrap protection and
the state view rendered even when empty.
**Repair.** Names wrap with a max width; the state view only
exists when there is state to show. **Test.** REPAIRED —
DEVICE PROOF PENDING (visual).

---

## §3 — Screens and Settings (Lane A3)

### A3-1 — MAJOR — Calendar weekday header disagreed with the grid
**Root cause.** The header row was hard-coded Monday-first
while the grid starts on the locale's first weekday; on a
US phone every date sat under the wrong weekday name.
**Repair.** The header is rotated from the grid's own
calendar, so header and grid can never disagree.
**Test.** REPAIRED — TESTED (fixture: under US and GB
locales, every one of the seven columns' header names the
weekday of the date beneath it, month and week views).

### A3-2 — MAJOR — Calendar day math corrupted the DST fall-back week
**Root cause.** Days were advanced by adding a fixed
86,400,000 ms; across the November fall-back that lands on
the same local date twice and skips the day after.
**Repair.** Day advancement goes through the calendar (local
midnight to local midnight).
**Test.** REPAIRED — TESTED (fixture: America/New_York,
November 2026 — 35 strictly consecutive cell dates, no
duplicates, every cell midnight-aligned). A related Minor
residual is named in the fence: fixed-ms bounds elsewhere in
the calendar file bound list horizons, not day identity, and
were left untouched to keep the repair surgical.

### A3-3 — MAJOR — Five pages exist with no door to them
**Finding.** Today, Project detail, Languages, Sites and
People are routed and built but no surface in the app leads
to them; they are reachable only by deep link.
**Disposition.** NOT REPAIRED — dooring them, deleting them,
or keeping them deep-link-only is the owner's word. The
cheapest dooring, if he wants it: one "More" row on the Her
sheet naming the five. Nothing was doored or deleted.

### A3-4 — MAJOR — The Plaid test verdict erased itself
**Root cause.** The page re-rendered itself after the test,
wiping the verdict it had just drawn — a refused key looked
like nothing had happened.
**Repair.** The verdict has its own persistent slot in the
page state. **Test.** REPAIRED — DEVICE PROOF PENDING
(slot pinned; the refused-key run needs the phone).

### A3-5 — MAJOR — The Wallet page could hijack navigation after OAuth
**Root cause.** A stored refresh lambda from an earlier
visit could fire on return from the browser sign-in and
navigate from wherever the owner then was.
**Repair.** The refresh is guarded to fire only while the
Wallet page is the screen showing, and the stored lambdas
are cleared when the page is left. **Test.** REPAIRED —
DEVICE PROOF PENDING (guard pinned; the OAuth round trip
needs the phone).

### A3-6 — MAJOR — Goals and Ideas deleted on a single tap
**Root cause.** The ✕ on a goal/idea card deleted instantly
— no confirm, no undo.
**Repair.** Furniture-wide armed delete: the first tap arms
the button ("Delete?"), the second confirms; anything else
disarms it. **Test.** REPAIRED — DEVICE PROOF PENDING
(arming pinned; the tap flow needs the phone).

### A3-7 — MAJOR — Exports could not leave the app
**Root cause.** Chat/memory exports were written to
app-private storage with no share door — the round trip the
import side exists for was impossible.
**Repair.** Both export pages gained a Share button using
the app's established file-provider idiom. **Test.**
REPAIRED — DEVICE PROOF PENDING (door pinned; the share
round trip needs the phone).

### A3-8 — MAJOR — Settings pages lost scroll position on every refresh
**Root cause.** Every Settings refresh rebuilt the whole
scroll view, resetting scroll to the top — including
refreshes the page triggered itself.
**Repair.** The navigation seam now saves and restores
scroll for self-refreshes. **Test.** REPAIRED — DEVICE
PROOF PENDING (seam pinned; scroll feel needs the phone).

### A3-9 — MINOR — The Voice page's test verdict erased itself
Same defect class as A3-4, same repair (a persistent status
slot). REPAIRED — DEVICE PROOF PENDING.

### A3-10 — MINOR — The Identity door still promised a removed Google link
**Root cause.** Copy from before the sign-in removal
("name, picture and the Google link") survived on the door
and in a code comment.
**Repair.** The line now names what the page holds (name and
picture); the comment was tidied in the same pass.
REPAIRED — TESTED (text pinned by the stale-text census).

### A3-11 — MINOR — Settings rows sat below touch size
Three row helpers floored at 40dp. All three now floor at
48dp. REPAIRED — TESTED (pins on all three helpers).

### A3-12 — MINOR — Rows gave no press feedback
**Root cause.** The shared row builders had no pressed
state; taps felt dead.
**Repair.** One shared press-background helper (the theme's
pressed ink at the row's own radius), adopted by the shared
rows, the Settings index and connector rows, and the
calendar cells. **Test.** REPAIRED — DEVICE PROOF PENDING
(helper pinned; press feel needs the phone).

### A3-13 — MINOR — Her colour dots were hard to hit
The theme-colour dots on the Her page sat at glyph size;
they now sit on 40dp login-style holders, visuals unchanged.
REPAIRED — DEVICE PROOF PENDING.

### A3-14 — MINOR — Settings titles and chips could crowd
The account name could shrink its row and section chips sat
tight; the title got a floor and the chips 12dp of air.
REPAIRED — DEVICE PROOF PENDING (visual).

### A3-15 — MINOR — Calendar cells were cramped and unresponsive-looking
Cells gained padding and the shared press background (with
A3-12). REPAIRED — DEVICE PROOF PENDING (visual).

### A3-16 — NIT — Two cards ignored the radius token
The connectors card and Feeds cards used literal radii; both
now use the theme's medium radius token. REPAIRED — TESTED
(pin follows the token).

### A3-17 — MINOR — The Goals delete button read as decoration
It now carries the danger treatment the design system
reserves for destructive actions. REPAIRED — DEVICE PROOF
PENDING (visual).

### A3-18 — MINOR — Log out did not read as the exit it is
The Settings index Log out row now carries the danger ink on
label and chevron. REPAIRED — DEVICE PROOF PENDING (visual).

### A3-19 — MINOR — Email Verify out-shouted its page's primary action
Demoted to the secondary button treatment. REPAIRED —
DEVICE PROOF PENDING (visual).

### A3-20 — NIT — Rollback stamps printed twice
The snapshot row composed its stamp into the string twice;
deduplicated. REPAIRED — DEVICE PROOF PENDING (visual).

### A3-21 — MINOR — The create-PIN field accepted a seventh digit
**Root cause.** The field capped input by watcher, not by
filter, so a paste could overshoot before the watcher ran.
**Repair.** A hard length filter at six, plus a minimum
height for the status line so messages don't shift the form.
REPAIRED — DEVICE PROOF PENDING.

### A3-22 — MINOR — Feeds refresh gave no state and hid failures
**Root cause.** A refresh showed nothing while running, and
a total failure silently kept the old picture.
**Repair.** A "Refreshing…" state while a refresh runs, and
on total failure one honest line: "Feeds refresh didn't
reach any source — showing the last good picture."
REPAIRED — DEVICE PROOF PENDING (airplane-mode test).

### A3-23 — MINOR — A down vault dead-ended the login
The vault-unavailable state offered no way forward; it now
offers "Try again". REPAIRED — DEVICE PROOF PENDING.

### A3-24 — MINOR — The /systems sheet could take the whole screen
Capped at 85% of the display height. REPAIRED — DEVICE
PROOF PENDING (visual).

### A3-25 — MINOR — Shared input text size drifted
The shared input builder now pins 15sp, matching the rest of
the form system. REPAIRED — DEVICE PROOF PENDING (visual).

### A3-26 — NIT — Button-width inconsistency between the two button builders
The auto-live buttons now span full width like the primary
builder. The remaining half — an 8dp bottom margin one
builder carries and the other doesn't — is an accepted
inconsistency, recorded here and in the fence; harmonising
it would shift layouts app-wide for no user-visible gain.
PARTIALLY REPAIRED, as stated.

### A3-27 — MINOR — A shown credential card could outlive its page
**Root cause.** The "credential shown" flag was never
cleared on navigation, so a later page could inherit a
stale shown state.
**Repair.** The flag has a proper clearing seam, called on
every screen change. REPAIRED — DEVICE PROOF PENDING.

### A3-28 — MINOR — Two Settings doors were mis-wired
The account page's "Open her page" button called the wrong
door (now opens Her page), and turning App lock OFF from
its page skipped verification — it now verifies the account
PIN in-page before switching off, using the accounts
system's own check. REPAIRED — DEVICE PROOF PENDING.

### A3-29 — NIT — The Settings dispatcher could strand an unknown route
Its fallback did nothing; it now goes back. REPAIRED —
TESTED (source pin).

### A3-30 — NIT — Connectors search kept its query and its door mis-measured returns
**Root cause.** Returning to Connectors from a connector's
page kept the old search text, and the fresh-entry guard
that should reset it read a value navigation had already
overwritten — the guard was inert as written.
**Repair.** Navigation now records the screen it came from
before switching, and the guard reads that; the "See all"
row also gained the padding its siblings carry.
**Test.** REPAIRED — TESTED (pin on the guard's input);
the return-and-reset behaviour on the phone: DEVICE PROOF
PENDING.

### A3-31 — MINOR — Document pages rendered through two divergent helpers
Both document surfaces now render through one helper (the
same one the documents home uses). REPAIRED — DEVICE PROOF
PENDING (visual).

### A3-32 — NIT — A lone pill row floated on the Her page
A single-entry pill list left over from the removed Monitor
view; removed entire — the page forces its one real view.
REPAIRED — TESTED (pin follows the stronger shipped form).

### A3-33 — MINOR — Key-page radio rows truncated, and the page went stale after the model picker
**Root cause.** Radio rows forced title and subtitle onto
one line each, and dismissing the model picker left the
Keys page showing pre-picker state.
**Repair.** Rows split title and subtitle onto their own
lines; the page re-renders when it regains focus or resumes
(the picker is a dialog, so dismissal returns focus to the
page — the seam fires there). REPAIRED — DEVICE PROOF
PENDING.

### A3-34 — MINOR — An unknown route could strand the app
The router's fall-through did nothing; it now leaves a note
in chat and goes back. REPAIRED — TESTED (source pin).

### A3-35 — NIT — Search had no empty state and clipped chat hits
Search now says plainly when nothing matches, and chat hits
get two lines. REPAIRED — DEVICE PROOF PENDING (visual).

### A3-36 — NIT — Record only: no visual skills shelf exists
The skills surface is a documents-and-toggles page by
design; there is no shelf component to audit. No defect;
recorded so the point is answered, not skipped.

### A3-37 — MINOR — Site pages double-scrolled and truncated content
**Root cause.** The embedded web view carried its own fixed
height inside the page's scroll, so content clipped and two
scrolls fought.
**Repair.** The view sizes to its content and the page owns
the scroll; touch handling consumes only vertical drags so
links stay tappable. REPAIRED — DEVICE PROOF PENDING.

---

## §4 — Themes, geometry, animation substrate (Lane A4)

### A4-1 — MAJOR — The dark theme diverges from Midnight Professional — OWNER DECISION
**Finding.** The light theme matches White Professional
hex-for-hex. The dark theme does not match Midnight
Professional: 8 of 10 values differ (background #121417
shipped vs #090B10 of record; primary #0B6E63 shipped vs
#426FD1 of record; success and warning match). But the
shipped values are not drift — they are the owner's own
later "Standard Look" (vc73 Amendment 8), and in vc88 he
ordered his dark mode left alone outside that build's scope.
**Disposition.** NOT REPAIRED — no palette value was
touched. Two of the owner's own artefacts disagree; only
his word can settle which is of record. The full side-by-side
value table is in the audit lane's findings
(`nova-vc93/workers/laneA4/FINDINGS.md`, finding A4-1).

### A4-2 — MAJOR — The signed-out gate ignored the owner's theme pick
**Root cause.** The gate hard-coded the dark theme, so an
owner on White (or System) got a dark sign-in screen.
**Repair.** The gate resolves the pick from a device-level
record written whenever the pick changes (the account store
is sealed while signed out, so the pick is mirrored at
device level); System resolves by the device's night mode.
**Test.** REPAIRED — TESTED (pins: the hard-code is gone;
the resolver exists and is called). Gate appearance in
White/System: DEVICE PROOF PENDING.

### A4-3 — MINOR — The theme file's own header misdescribed its contents
The header's naming note contradicted the code beneath it
(it denied a System mode the code implements). Corrected as
documentation; no values changed. REPAIRED — TESTED.

### A4-4 — MINOR — The editor-style colour set lived outside the theme
The steps form's boxed colours were literals scattered in
the steps view. They now live in the theme as one named set,
values byte-identical, with the stay-dark-in-both-themes
exception written down where the set is defined. REPAIRED —
TESTED (value pins). The White-mode steps look is unchanged
by design: DEVICE PROOF PENDING to eyeball.

### A4-5 — MINOR — Terminal chips hard-coded their colours
Both chip colours now read theme tokens (with their comments
corrected to match). REPAIRED — TESTED (pin: no raw colour
remains in the terminal panel).

### A4-6 — MINOR — A raw-pixel holdout in the login shake
The theme census cleared the app of raw colour literals
except documented sites; the one geometry holdout (A4-13)
was the login shake. This finding records the census result.
REPAIRED — TESTED (census stands in the battery).

### A4-7 — MAJOR — The thinking dot's animation leaked and restarted
**Root cause.** An infinite alpha animation on a view the
thread rebuilds: never cleaned up, restarted per render.
**Repair.** Replaced by the clock-drawn pulsing dot of A2-2
— nothing to leak, phase from the clock. REPAIRED — TESTED
(no such animation remains in the code census). A long
thinking episode's steadiness: DEVICE PROOF PENDING.

### A4-8 — MAJOR — Animation phase restarted on every rebuild (three sites)
**Root cause.** The steps spinner, the thinking dot and the
working dots all derived their phase from animator start
times inside views the render rebuilds, so every rebuild
reset them.
**Repair.** All three now derive phase from the system clock
while drawing (the working dots as one clock-drawn view
keeping the same waveform, stagger, geometry and ink — that
third site was caught by coordinator verification after the
first freeze candidate and repaired before the freeze of
record; the fence tells the whole sequence).
**Test.** REPAIRED — TESTED (pins on all three sites).
Smoothness on the phone: DEVICE PROOF PENDING.

### A4-9 — MINOR — The status ticker kept running on hidden screens
**Root cause.** The once-a-second chrome ticker posted its
callbacks regardless of pause.
**Repair.** It now pauses and resumes with the activity.
REPAIRED — TESTED (pin: pause removes the callbacks).

### A4-10 — MINOR — Dock animators survived the activity
They are now cancelled in onDestroy. REPAIRED — TESTED (pin).

### A4-11 — MINOR — The thinking reveal had no driver after settle
Same root as A2-1; repaired by the A2-1 ticker. REPAIRED —
TESTED with A2-1.

### A4-12 — NIT — A posted Her-sheet build could land on a dead screen
The post is now guarded on the overlay's identity.
REPAIRED — TESTED (source).

### A4-13 — NIT — The login shake was written in raw pixels
Now in dp like everything else. REPAIRED — TESTED (source).

### A4-14 — NIT — Record only: a misleading constant name
A steps constant's name suggests the opposite of its effect.
No defect; renaming it is recorded as available hygiene, not
done, so this build's diff stays repairs-only.

### A4-15 — MINOR — The voice ticker had two repost owners
Exactly one repost site remains. REPAIRED — TESTED (pin:
the site count is one).

### A4-16 — MAJOR — The theme fixtures pinned a superseded world
**Root cause.** Carried fixtures asserted that no System
mode exists and counted one theme-apply call site where
three ship — expectations made false by vc88's shipped
behaviour, plus a provenance error naming the shipped dark
values "Midnight Professional".
**Repair.** The expectations were reconciled pre-freeze,
each with its dated reason in the fence's gate register: the
System-mode expectation now asserts the three-way truth and
pins the System branch itself; the call-site count follows
the real three; provenance prose corrected while every dark
value pin keeps pinning the shipped values exactly. No value
pin was weakened. REPAIRED — TESTED (battery green with the
corrected expectations).

### A4-17 — NIT — The logo's width formula was buried in the face builder
Hoisted into its own seam so the geometry fixtures pin it
where it lives; the formula itself (min(34vw, 150dp), the
asset's aspect) is unchanged. REPAIRED — TESTED (pins read
the seam).

---

## §5 — Unresolved, stated plainly

1. **A4-1** — Dark palette: Midnight Professional vs the
   shipped Standard Look. Owner decision; untouched.
2. **A3-3** — Five doorless pages (Today, Project detail,
   Languages, Sites, People). Owner decision; untouched.
3. **A1-6** — No return-to-tab after process death. Owner's
   call; behaviour today is consistent.
4. **A2-8 residue** — The logo's clearance band dominates
   short landscape viewports. Owner's call (his mark).
5. **A3-26 residue** — An 8dp margin inconsistency between
   two button builders. Accepted, recorded.
6. **Calendar horizon bounds** — Fixed-ms list bounds
   outside the repaired grid sites. Named Minor residual.
7. **A2-3 limitation** — Incremental thread rendering not
   built; the specced minimum shipped instead. Named in the
   fence.
8. Everything marked DEVICE PROOF PENDING is unproven until
   the phone says otherwise — §6.

## §6 — Device proof list (owner's phone, after installing v15.5.6)

**The glow (Tier-2 acceptance script).** For each way of
opening the panel (edge swipe, the dock, the full-page form)
and each tab (Chat, Ideas, Goals, Feeds): switch to the tab
and confirm the glow/active treatment sits on that tab's row
and no other. Then: switch tabs rapidly ten times and
confirm the glow lands on the final tab; switch away and
back and confirm the previous tab's state is restored;
rotate the phone and repeat once.

**The rest.** Long thinking episode: the dot pulses steadily
and the spinner never visibly restarts mid-turn; reopen a
settled thinking box — full text. Working dots during a
quiet turn: the wave never re-syncs. A long chat thread:
scroll and watch the frame rate. The secure-entry card: tap
into it, let a message arrive — keyboard and focus stay.
Settings: scroll halfway down a category page, toggle
something that refreshes it — the scroll stays. Goals/Ideas:
tap ✕ once — it arms, doesn't delete. Wallet: connect a
service and return — no surprise navigation. Memory/Chat
export: share the file out and back. Feeds: airplane mode,
refresh — the failure line shows. Appearance: pick White,
sign out — the gate renders White; pick System and repeat
with the phone's dark mode on and off. Steps in White:
telling lines are readable. Terminal chips, calendar (US
locale: weekday names over the right dates; November 2026
shows no doubled date), option chips with long labels,
press feedback on rows — a look each.
