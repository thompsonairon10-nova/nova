# NOVA — PROBLEMS, FIXES, AND EVERY BUILD IN THE LINE

**The full report, nothing left out.** Dated 2026-11-21. Covers every build
delivered through **v15.5.37** (the newest one on its way to the phone), every
problem known today, what fixes each one, and every build still in the line
with its full detail.

How to read it: Section 1 lists her problems, numbered. Section 2 gives the
fix for each problem under the same number, so any problem traces straight to
its fix. Section 3 covers every build still coming, in the order they ship.
Sections 4–6 cover what has already been delivered, what only the phone can
prove, and what is waiting on the owner's word.

Status words used throughout, and only these:

- **FIXED AND DELIVERED** — the fix is in a version already sent.
- **FIXED AND BUILT — WAITING ITS TURN** — the fix is built and checked, and
  ships when its build's turn comes.
- **DESIGNED — WAITING HIS WORD** — the fix is designed on paper; no build is
  chartered until the owner says so.
- **WAITING ON HIM** — only the owner can move it (something on his side).
- **STANDING LIMIT** — named honestly; no fix is in flight.

---

# 1. HER PROBLEMS

## The install legs that never ran (one family, one root)

**Problem 1 — The source-library notices that would not stop.**
On the owner's phone, Nova kept posting self-heal notices into chat saying
her own source library was missing and its index was unreadable — over and
over, every few minutes. Found by: his phone report (screenshot, 2026-11-21)
plus a full inspection of the shipped code. The root cause: the piece of her
that *installs* the source library only ever ran when a Linux job or the
setup flow was submitted. His Linux was set up before that piece existed, and
ordinary chat never submits either — so the library was never installed on
his phone, while the piece that *checks* for it ran unconditionally at every
start and every five minutes, and reported the absence forever. The second
notice ("the index has no rows") was an echo of the same fact, not a second
defect: with no library on disk, the checker was handed an empty page. The
shipped index itself was verified clean — all 225 of its rows read correctly,
and the bundle inside the delivered app matched its freeze fingerprint
exactly. A related blindness is part of this problem: her own test for this
machinery fed the checker a made-up index in a shape nothing real ever
produces, so no check on the build side could have caught it.
**Status: FIXED AND DELIVERED — v15.5.37.** (Fix 1.)

**Problem 2 — The Linux payload leg had the same starvation, worse.**
The big Linux box she carries (her tools, her build kit) reinstalls itself
only through one chat setup door. A normal job submission does not install
it — it *refuses to run* when the payload marker is out of date. So the first
future build that changes the payload would have broken Linux on every
upgraded phone until the owner happened to re-run a setup he has no reason
to revisit — while her own manual claimed "first run sets it up by itself,"
which was not true. Found by: the fallback and setups audit (2026-11-21),
reading the shipped code.
**Status: FIXED AND DELIVERED — v15.5.37.** (Fix 2.)

**Problem 3 — Two newer libraries were heading for the same trap.**
Her coding-and-debugging database (coming in the database build) and her
reference indexes (the eleven shelves) were both built with the same
two-trigger shape — install only on a job or setup submission, never on
upgrade. They were less exposed than the source library (nothing screams
about them, and the first job would have installed them before running), but
on an upgraded phone they would have sat uninstalled until that first job,
and a failed install would have been invisible. Found by: the same audit,
checking the two legs before they shipped — the audit's headline question,
answered yes.
**Status: FIXED AND DELIVERED for the indexes — v15.5.37. The database leg
joins the same fix at the database build's freeze, which is its place in the
line.** (Fix 3.)

**Problem 4 — A failed setup forgot itself on restart.**
When her Linux setup failed, the failure was kept only in memory. Restart
the app and the phone read "not set up" instead of "setup failed" — the
failure survived only buried in log files. Found by: the audit.
**Status: FIXED AND DELIVERED — v15.5.37.** (Fix 4.)

**Problem 5 — Blueprint alarms could stay dropped after an upgrade.**
Her scheduled blueprint alarms re-registered only at phone reboot. An app
upgrade is not a reboot, so after upgrading, blueprint alarms could stay
dropped until the phone next restarted. Found by: the audit (marked
conditional there).
**Status: FIXED AND DELIVERED — v15.5.37.** (Fix 5.)

## The Book

**Problem 6 — The Book's chat flow ate his messages.**
Device proof, his phone, 2026-11-21: in the middle of adding a customer
through chat, he typed "Turn off Bluetooth" — an instruction to her — and
the flow swallowed it as the *company name*. He typed it again; it became
the *job title*. "Hey" was taken as another answer. Bluetooth was never
touched, and the half-filled record sat there indefinitely: the flow had no
time-out, and if he ever finished it later, the swallowed words would have
become a real customer record, word for word. The inspection found why:
while a Book flow is live, *every* message in *any* chat was treated as the
flow's next answer; the free-text questions accepted anything non-blank;
there was no check for "this is an instruction, not an answer"; and the one
reliable escape word was "never mind" — typing "stop" or "cancel" was
silently intercepted by a different door and did nothing to the flow. The
Book's setup flow shares the same shape.
**Status: FIXED AND BUILT — WAITING ITS TURN — the Book fix build (Section
3).** (Fix 6.)

**Problem 7 — Adding a customer bounced him out of the tab, and editing a
customer did not exist.**
Tapping "+ New customer" inside the Book tab threw him into chat — that was
the original design ("chat does the work; the tab is for looking"), and his
2026-11-21 ruling replaced it: inside the tab, the form is the road; chat is
for when he doesn't want to go inside. The same inspection found the wider
family: *edit customer had no surface anywhere at all* — a record's details
could never be corrected — and adding a job, a task, a payment, or moving a
deal's stage were all chat-only. Found by: his phone report + the Book
inspection.
**Status: FIXED AND BUILT — WAITING ITS TURN — the Book fix build.** One
piece deliberately not folded in: the Book's own first-time *setup* form —
that belongs to the setup protocol (Problem 11). (Fix 7.)

## Setup flows

**Problem 8 — The email setup card never cleared its answered questions, and
the walk behind it never advanced.**
Confirmed in code from his report: the email setup card keeps its first
question on screen in every later phase, stacked with the next ask; every
door that opens the setup posts a *new* card without settling the old one;
and connecting through the card's own Connect button never told the
first-run walk the door was done — so after a successful connect, the same
questions came back at the next launch. Found by: his report + the setup-flow
inspection.
**Status: DESIGNED — WAITING HIS WORD.** The fix shape is written (Fix 8)
and belongs to the setup protocol lane (Problem 11), which is designed and
unchartered.

**Problem 9 — "Start a new account" for email dead-ended at "paste an API
key."**
Choosing "I need an account" showed, in the same breath, a button that
throws him to the service's home page in a browser *and* a box asking for an
API key — a key only a finished sign-up could produce. Nothing drove the
sign-up for him, even though she already has an automation engine that works
screens with human checkpoints for exactly the steps only he can pass
(passwords, verification codes, CAPTCHAs, terms). The family picture from
the same inspection: the three social connectors (Facebook, Instagram,
Messenger) drive and guide properly; every connector whose credential is a
value from a website (GitHub's fallback road, Zoom's own-app road, the
finance connector) just waits for the value; Spotify, Dropbox and Zoom's
one-tap road stop at an honest "not configured in this build" wall (see
Problem 18). Found by: his report + the setup-flow inspection.
**Status: DESIGNED — WAITING HIS WORD** (same lane as Problem 8). (Fix 9.)

**Problem 10 — The first-run walk's notifications door can never complete
on his phone.**
The walk's second door completes only when Android itself reports her
notifications allowed — it checks the *system's* fact, not *his choice*.
His actual state — her switch On, chosen by him, while Android is blocking
her posts — is a state the door cannot represent. So the door never
finishes, the appearance door behind it is never presented, the walk's
"finished" mark is never set, and the walk re-runs at every start for the
life of the install. The walk also has no default-assistant step at all,
though a complete page for it exists in Settings. Found by: his report +
the setup protocol inspection.
**Status: DESIGNED — WAITING HIS WORD.** (Fix 10.)

**Problem 11 — The first-time setup, as a whole, is not the protocol he
specified.**
His specification (2026-11-21): fresh setup connects *all* connectors,
driving him but asking first, one by one, no skips until finished; it must
*know* — verified, not assumed — that notifications are granted and
connections are connected; then "tell me about yourself" goes to memory;
then her personalities (choose one or combine all); then Nova and her
features; a welcome package; and a Reader tab that knows the app top to
bottom. Today's walk is three doors (email, notifications, appearance) with
the defects in Problems 8–10. A complete design for his protocol exists on
paper — door by door, including the notifications door rebuilt to complete
on his recorded choice, a new default-assistant door, the connector sweep
with yes/no cards and skips recorded so they are never re-asked, the
about-you step, the personality step, the welcome package, and the Reader
tab scoped to her shipped documents only.
**Status: DESIGNED — WAITING HIS WORD.** No lane is chartered until he
charters it. (Fix 11.)

## When she falls back, she didn't always say so

**Problem 12 — Silent provider substitution.**
On a direct-provider turn, if the picked model could not run, she quietly
re-seated the turn on a substitute chain and answered — the note about it
went only to her journal, never into chat. The reply was served by a
different provider than the pick, with nothing on screen saying so. Found
by: the fallback audit. Her shipped manual also claimed "nothing substitutes
for it," which was false for these turns (that text is corrected — see
Problem 23).
**Status: fix designed and its rule written into her documents at
v15.5.37; the code fix rides the fixing lane that follows the database
build.** (Fix 12.)

**Problem 13 — One silent landing on her local brain.**
When a specialist photo answer came back from her local brain, it was
appended with no local label and no announcement — the one user-facing local
landing that didn't say what served it — while quietly arming a "back on my
full brain" line for a state that was never announced. Found by: the audit.
**Status: FIXED AND DELIVERED — v15.5.37.** (Fix 13.)

**Problem 14 — Two legs would dispatch on a dead key and not say so.**
(a) One of her two router dispatch legs never checked whether the router
could run at all — it would send with a key already recorded dead, against
her manual's "dispatches nothing." (b) The image door checked only that a
key existed, not that it was alive: with a dead key it burned both image
roads on failures and returned a both-roads-failed message that never said
the key was dead. Found by: the audit (the manual and one of her own checks
also contradicted each other here; both were settled in favour of the
check-before-dispatch rule).
**Status: FIXED AND DELIVERED — v15.5.37, both legs.** (Fix 14.)

**Problem 15 — The "I'm back" line could land in the wrong chat.**
The note she owes when she returns from her local brain to her full brain
was kept as one global debt while her turns run in parallel per chat — the
line could be spoken in the wrong chat and lost in the right one. Found by:
the audit.
**Status: fix designed; rides the same post-database fixing lane as
Problem 12.** (Fix 15.)

## Her safety net had two holes

**Problem 16 — One rollback road restored backups without verifying them.**
Her law is that restores come only from checksum-verified snapshots. Every
restore road obeyed it except one: the store check's rollback restored the
first snapshot that merely *parsed* — no checksum — so a damaged-but-readable
backup could be restored as if it were good. Found by: the audit.
**Status: FIXED AND DELIVERED — v15.5.37**, and the verified-only rule now
governs every restore road including the Rollback page. (Fix 16.)

**Problem 17 — Restoring an archive snapshot could install corrupt state
and call it success.**
If an archive snapshot's stored data was unparseable, the restore wrote the
corrupt bytes over the live store anyway, journalled it as "landed," and
reported the outcome as restored. Found by: the audit.
**Status: FIXED AND DELIVERED — v15.5.37.** (Fix 17.)

## Connectors

**Problem 18 — Four connectors read "not configured" until he creates
developer apps.**
GitHub, Spotify, Dropbox and Zoom have no public client IDs staged in the
build, so on his phone they honestly read NOT_CONFIGURED. This is not a
code defect — the IDs are his to create, one developer app per service,
on his accounts. Until then those four cannot connect; the other connectors
work. Found by: the connectors build's own record, standing since
v15.5.31.
**Status: WAITING ON HIM** (his-side action, named since delivery). (Fix 18.)

**Problem 19 — The finance connector could keep reading CONNECTED after
its credential died.**
When the bank connection's credential failed (relogin required, token
invalid, 401/403), the error was shown honestly — but the door's verified
flag was never cleared, so the tile could keep saying CONNECTED, unlike
every other connector. Low severity, named by the audit. (Her finance
connector remains read-only by design — no money movement exists in it;
that was verified again in this audit.)
**Status: FIXED AND DELIVERED — v15.5.37.** (Fix 19.)

**Problem 20 — Zoom's one-tap sign-in proof is still unproven.**
Zoom's browser sign-in road (the PKCE flow) has never been proven live;
it is disclosed as unproven in her code and her connector documents. It
also cannot be exercised until Problem 18's Zoom app exists.
**Status: STANDING LIMIT** — named, disclosed, awaiting a live proof when
the Zoom developer app exists. (Fix 20.)

**Problem 21 — The finance connector's hosted-link redirect leg was never
built.**
The finance connection works through its session road; the hosted-link
redirect variant was not built in the connectors build and remains unbuilt.
**Status: STANDING LIMIT** — carried in the connectors build's record
since v15.5.31; no lane currently carries it. (Fix 21.)

## Her start, her seats, her voice

**Problem 22 — The chartered ERNIE start never reached owners who upgraded.**
Her first-open start on ERNIE was seeded only when the provider setting was
absent. An existing install's setting had been seeded by an older build's
default, so an owner who never touched the picker never received the
chartered ERNIE start — and nothing distinguished "inherited default" from
"a pick he made," so a careless fix would have overwritten real picks.
Found by: the setups audit. (This is also why the owner was still on an old
start after upgrading.)
**Status: FIXED AND DELIVERED — v15.5.37**: inherited, never-touched starts
now move to the router and are stamped as seeded; anything stamped as his
pick is never overwritten. (Fix 22.)

**Problem 23 — Her own rulebook carried false statements.**
The rule sweep (286 rulings examined, 2026-11-21) found her shipped
documents stating things that were not true, including the two false
automation claims behind Problems 1–2 ("first run sets it up by itself";
"every update refreshes her source automatically"), the dead-key wording
(Problem 14), the substitution wording (Problem 12), documents still calling
the email connector "her one connector" two builds after nine connectors
shipped, the rollback wording contradicting itself (Problems 16–17), and —
most serious by absence — the Plan/Build gate, a standing owner ruling,
appeared **nowhere** in her shipped documents, so every capability document
read as standing permission to build from talk. Eighteen numbered document
debts (D-01 to D-18) plus three lane debts (FD-B1 to FD-B3) were recorded.
**Status: FIXED AND DELIVERED — v15.5.37**: all eighteen document debts
were corrected in that build's documents pass; FD-B1 discharged in the same
freeze; FD-B2 swept clean (zero hits); FD-B3 was the Settings build's
rebase debt, discharged in its freeze (Section 3). (Fix 23.)

**Problem 24 — The provider tab's fallback face broke the router law as he
restated it.**
His complaint (2026-11-21): the API keys & provider tab showed no fallbacks
and no way to change them, and his local models were nowhere to choose from.
The check found the build had faithfully matched the *earlier* approved
preview — the gaps were against the law as he restated it that day. Three
named gaps: (FB1) with her local brain standing as the fallback, the row
said "on-device — no model id" and never named the model that would
actually serve; (FB2) the fallback chooser never listed his on-phone
models, and the function that would set a chosen local model had **no
caller anywhere** — which local model serves was decided only automatically;
(FB3) the STANDING marker showed only inside the open chooser, not on the
row face. A corrected preview (v2) was approved by him the same day.
**Status: FIXED AND BUILT — the Settings build's freeze has implemented
all three against the approved v2 form; the build is mid-freeze (Section
3).** (Fix 24.)

**Problem 25 — The reasoning seat exists but nothing in the shipped app
switches it on.**
The routing build proved the reasoning seat in its checks, but no shipped
control calls it — the seat is wired and verified, with no on-switch in
chat yet. Carried in the routing build's record since v15.5.32.
**Status: STANDING LIMIT** — named in the record; no lane currently
carries the switch. (Fix 25.)

**Problem 26 — The "which model is serving" field is never written.**
A related routing residual from the steering build: the serving-field
write was designed but did not land. The model shown is the model of
record by the routing rules, but the field that would record the serving
model per turn is not written by any shipped code.
**Status: STANDING LIMIT** — named in the steering build's record since
v15.5.33. (Fix 26.)

**Problem 27 — The voice-conversation latch has nothing that can raise
it.**
Her voice-conversation state now rises only from a genuine
voice-conversation surface — and none ships yet (the voice build was
deleted by his order; see Section 3's close). So the latch stands correct
but unreachable until a voice surface is chartered.
**Status: STANDING LIMIT** — a consequence of his deletion order, named
in the steering build's record. (Fix 27.)

## The phone itself

**Problem 28 — Android is blocking her notifications.**
Her in-app switch is On; Android is not allowing her to post. This is the
same system fact behind Problem 10. Nothing in her code can grant it; the
Settings page already states the truth plainly ("Android is not allowing
Nova to post notifications right now, so nothing can show even with the
switch above on"). It also blocks one Book proof leg (the notification-tap
road) until allowed.
**Status: WAITING ON HIM** — allowed in Android's system settings for the
app, on his phone. (Fix 28.)

**Problem 29 — Four check legs fail in every battery, by the workshop's
nature.**
The link-check suite's four live-socket legs (two health probes, two
socket handshake legs) fail in every build's checks because the workshop
machine blocks Java's direct network connections. This is the owner's
*named exception*, standing since that suite was built — it is not a
product defect and not a precedent for excusing any other failure. Every
battery number in this report carries those same four legs as its only
standing red unless stated otherwise.
**Status: STANDING LIMIT** — the owner's named exception. (Fix 29.)

**Problem 30 — The update-rollback acceptance window is one pass wide.**
After an update, the first healthy self-check settles the update as good.
If a crash loop begins later, recovery falls to the crash-loop road, not
to the pre-update snapshot. The window was not named in her documents
until v15.5.37 (now named — Problem 23's pass); whether to *widen* it is a
design call the evidence does not settle.
**Status: STANDING LIMIT** — named in her documents; widening awaits a
design decision. (Fix 30.)

**Problem 31 — Smaller unproven items, named so they are not lost.**
From the same audit, none counted as defects, none smoothed over: her
export-stamping step can silently return an unstamped export when it hits
a formatting error (imports stay safe; only a refusal may be lost);
reminder catch-up wakes document a re-register-on-open that no start-path
code performs for pre-existing wakes; two advanced local-model routes
(a re-route chain and a decomposed speech route) have no shipped caller;
her small helper calls have no local fallback and degrade silently (a
design call whether that silence is acceptable); and a model file deleted
outright is silent in her model check, within that check's stated
failed-only design.
**Status: STANDING LIMIT** — recorded in the audit; no lane carries them.
(Fix 31.)

**Problem 32 — She drops parts of long messages (the "chat leakage"
complaint).**
His report, and a top-three defect of the whole line: a message with
several parts could get an answer to only some of them. The inspection
found the message reaches her whole — nothing is truncated. What was
missing: no whole-message coverage rule existed anywhere; text written
beside a tool call was demoted and lost on two of her three provider wire
forms; and the answer after tool work owed no return to the original ask.
**Status: FIXED AND BUILT — WAITING ITS TURN — the whole-message build
(Section 3).** (Fix 32.)

**Problem 33 — The persona reading is unconfirmed.**
The build side's stated reading of his 2026-11-21 direction ("take the
assistant out of everything / make it more formal / she doesn't work for
me") — the assistant identity comes out of her self-description, documents
and surfaces (functional system names stay, they are the system's words);
her register goes more formal; her stance is not a servant's — was put to
him and has not been confirmed or corrected. Until it is, her personality
of record stands unchanged.
**Status: WAITING ON HIM.** (Fix 33.)

**Problem 34 — The records themselves disagreed, and some still do.**
The full coding-and-debugging report named 27 places where the build
records contradict each other. The rule sweep resolved 17 with evidence.
The rest stand named and unresolved in the sweep register — among them:
two builds recorded with identical file size but different fingerprints,
with no explanation; one build's delivery (code 116) not provable from
the records either way; one freeze's battery incomplete on its papers
with three undispositioned failures (its delivery later stands on its
bake battery — Section 4); and one build's bake not confirmable from the
records alone. None of these change what is on his phone today; they are
paper debts, listed here because "nothing left out" includes them.
**Status: STANDING LIMIT** — the unresolved items are named in the rule
sweep's register with what would settle each. (Fix 34.)

---

# 2. THE FIXES

Each fix carries its problem's number.

**Fix 1 (source library).** One start-time pass — the *umbrella pass* —
now runs on the first signed-in start after an upgrade, in dependency
order: payload → source library → (the database leg's seat, Fix 3) →
indexes → blueprint alarms. Every leg was already written to verify before
unpacking, write its marker last, and never throw; what was missing in
every generation of this code was the caller. The source leg additionally
runs right before its own checker. The checker's wording was split: a
library never extracted now says exactly that, once, as a fact — the
row-grammar complaint is reserved for an index that exists. The test
blindness was closed in the same freeze: the source check now runs the
real generated index from the built bundle against the bundle's own files.
Shipped in v15.5.37.

**Fix 2 (payload leg).** The same umbrella pass carries the payload leg
first; a payload failure now writes the setup log and the failed-state
witnesses, so the failure the owner sees is the failure on record. Her
manual's false sentence was replaced with the pass's true mechanism in
the same build (debt D-01). Shipped in v15.5.37.

**Fix 3 (database + indexes legs).** The indexes leg was built standalone
on the umbrella road from the start — its own pin, marker and extraction,
called from job submit, setup, and the umbrella pass — and shipped in
v15.5.37. The database leg's seat stands empty and *named in the code* at
the right place in the pass; the database build's freeze inserts its one
call there, inside the pass's per-leg safety catch, and its check pins
both the seat's presence and, until then, the leg's absence. Nothing else
in the pass changes at that freeze.

**Fix 4 (failed setup forgets itself).** The failed state is now derived
from the on-disk setup status file: a failed setup *stands* until a newer
payload marker or a healthy probe supersedes it. Shipped in v15.5.37.

**Fix 5 (blueprint alarms).** The alarms' re-register step is the umbrella
pass's fifth leg — registration only, no store writes from a running app
(the audit's fix, narrowed for that hazard; missed-run bookkeeping stays
with the boot and fire paths). Shipped in v15.5.37.

**Fix 6 (Book flow eating messages).** Built in the Book fix build, three
parts working together: (a) the chat road is now card-driven — questions
arrive as cards, free values are typed into a field *on the card*, and a
new confirm step re-shows the whole record before anything is created;
(b) the flow's message-claim now covers *only* its closed cancel family —
every other typed message is released before any draft write and runs as
itself, so "Turn off Bluetooth" reaches the phone controls and runs, in
any chat, mid-flow; (c) the stop door is un-shadowed — typing "stop" on an
idle chat now cancels a live Book flow instead of vanishing. The polluted
standing draft from his incident is handled by Fix 7's draft hygiene.

**Fix 7 (Book form + edit).** Built in the Book fix build: an in-tab Add
customer form on her existing screen machinery (name required; company,
phone, email, address; first job with stage chips, amount — blank means
no amount, never invented — next step, notes), driving the *same* finish
the chat machine always had — duplicate check first, decision shown inline
(merge / add anyway / back), then creation. An Edit customer surface was
created from nothing: record page → Edit → the same form prefilled →
review → save, with the edit named on the record's timeline. Draft
hygiene: a standing draft is named on the Book tab with resume-in-form
and clear; no road finalizes a draft without re-showing it first. Her
Book manual was rewritten in the same build.

**Fix 8 (email card).** Designed, smallest form, in the card's own file:
connecting through the card records the first-run outcome exactly as the
verify path already does (one call, and the walk advances); opening the
card settles the previous card first, so three doors cannot stack live
question cards; once answered, the question leaves the live card and
stands as a settled record in the thread. Rides the setup protocol lane
(Problem 11) when chartered.

**Fix 9 (sign-up dead end).** Designed: the sign-up branch drives on her
existing automation engine — she opens the sign-up page, walks the form
as a run with steps on the card, fills what is hers to fill, and parks at
the steps only he can pass behind checkpoint cards (password creation,
the verification code, CAPTCHA, terms). The key ask moves to the *end* of
the drive: it arrives as its own checkpoint card once the account exists
and the key is on screen; the paste itself stays his, by her standing
credential rule. The honest walls are named in the design and not promised
away: no sign-up API exists in her tooling; verification, CAPTCHA,
password and terms are his gates by definition. Rides the setup protocol
lane when chartered.

**Fix 10 (notifications door).** Designed in the setup protocol: the door
is rebuilt to complete on *his recorded choice*; Android's grant state
becomes a separate, named state line (so "he chose, Android is blocking"
is representable and stated, not a stuck door). A default-assistant door
is added to the walk on the existing Settings page's verified-state
pattern. Rides the setup protocol lane when chartered.

**Fix 11 (the protocol).** The full design stands at
the setup protocol's design paper: welcome with the brain line he likes
kept → name → email setup (fixed per Fixes 8–9) → notifications (Fix 10)
→ default assistant → the connector sweep (ask-first yes/no per
connector, live state read first, skips recorded and never re-asked,
"not configured" stated as itself) → appearance → about-you (skippable,
goes to memory) → personality (the six strands; combine-all is the
standing blend) → the welcome package (an honest ledger of what is
connected and what is not, plus a tour generated from her real feature
census) → the Reader tab (a scoped chat over her shipped documents only,
naming the page each answer comes from, deflecting everything else to
Chat). The design's recommendation of record: its own lane, chartered by
his word, after the indexes build. Not yet chartered.

**Fix 12 (silent substitution).** The already-composed fallback note gets
surfaced once in the turn (in the step or at the reply's lead) instead of
living only in the journal. Her documents were corrected at v15.5.37 to
scope the no-substitution claim to the router and to state the chain and
the announcement requirement (debt D-09). The code fix rides the fixing
lane after the database build, with Fix 15.

**Fix 13 (silent local landing).** The specialist photo caller now
records the serving-local note beside its local flag, mirroring the
announcement every other local landing makes. Shipped in v15.5.37.

**Fix 14 (dead-key dispatch).** One predicate check per leg: the sync
router dispatch refuses when the router cannot run (the streaming leg
already did), and the image door carries the same gate and says the key
is dead instead of burning both roads. The manual-vs-check contradiction
was settled in favour of the predicate in both documents and checks
(debts D-05, D-14). Shipped in v15.5.37, both legs.

**Fix 15 (switch-back debt).** Scope the debt per chat, so the "back on
my full brain" line is owed to, and spoken in, the chat that fell back.
Rides the post-database fixing lane with Fix 12.

**Fix 16 (unverified rollback).** The store check's rollback now chooses
only through the same verified-snapshot test its sibling roads use —
skip, never quarantine from a read path. The freeze also recorded that
verified-only governs *all* roads, including the Rollback page's
owner-tap restore. Shipped in v15.5.37.

**Fix 17 (corrupt archive restore).** An unparseable snapshot body now
refuses the whole restore — never a write, never a "restored" outcome.
Shipped in v15.5.37.

**Fix 18 (connector IDs).** His side, by design: create one developer app
per service (GitHub, Spotify, Dropbox, Zoom) and give her each public ID;
the builds then carry them and the four doors connect. The finance
connector needs no such step (it is bring-your-own by charter and works
through its own fields). Nothing on the build side can substitute for
this, and no build is blocked on it — the doors read NOT_CONFIGURED
honestly until the IDs exist.

**Fix 19 (finance connector's stale CONNECTED).** The relogin classifier
now clears the verified flag to "key saved" and adds the relogin sentence
on the failure codes, mirroring the Zoom door's standing behaviour.
Shipped in v15.5.37.

**Fix 20 (Zoom sign-in proof).** No code fix is claimed. The proof is a
device leg: once a Zoom developer app exists (Fix 18), the one-tap road
gets its live proof on his phone, and the disclosure comes out of the
documents only when it passes.

**Fix 21 (finance hosted-link leg).** Not built; no lane carries it. It
enters the line only if he charters it.

**Fix 22 (ERNIE start on upgrade).** A provenance rule, standalone by
design (the umbrella pass must never overwrite picks): starts are stamped
"seed" or "owner"; an inherited, un-provenanced start migrates to the
router and is stamped "seed"; a stamped pick is never overwritten.
Shipped in v15.5.37, with its check covering the upgrade case the old
check never pinned.

**Fix 23 (her rulebook).** All eighteen document debts were corrected in
v15.5.37's in-build documents pass — the false automation claims replaced
with the umbrella mechanism, the dead-key and substitution texts settled,
the stale connector lines replaced, the rollback texts made consistent,
the Plan/Build gate written into her shipped documents for the first time
(with the note that the start-time pass is machinery, not a Planning
activity — the gate build's freeze must honour that), and the documents
census re-derived. The census on that base stands at 41 documents plus
the 9 connector documents.

**Fix 24 (fallback tab).** Implemented in the Settings build's freeze
against his approved v2 preview: the fallback row's face names the
serving local model with its real id and state, and carries the STANDING
pill on the row face; the chooser lists the on-phone ladder — Qwen3.5-0.8B
(0.53 GB, the standing pick), Qwen3.5-2B (1.28 GB), Gemma 4 E2B (2.59 GB),
Qwen3.5-4B (2.74 GB), Gemma 4 E4B (3.66 GB), Qwen3.5-9B (5.68 GB, named
unfit on his phone's measured memory) — each with size and state, and
picking one actually sets it (the previously caller-less setter is now
wired). Ships with the Settings build, Section 3.

**Fix 25 (reasoning seat switch).** No fix in flight. The seat is proven;
a shipped switch is a small build whenever he charters one.

**Fix 26 (serving-field write).** No fix in flight; named in the steering
build's record. Lands only with a lane that touches that seam.

**Fix 27 (voice latch).** Nothing to fix in code: the latch waits for a
genuine voice surface. The voice build stands deleted by his order; a
future voice surface, if ever chartered, raises it by design.

**Fix 28 (notifications blocked by Android).** His side: allow Nova's
notifications in Android's app settings. Her side already tells the truth
about the state on the Settings page, and the setup protocol (Fix 10)
stops the walk from depending on it.

**Fix 29 (the four exception legs).** No fix exists or is wanted: the
legs need live network sockets the workshop machine blocks for Java. They
are the owner's named exception in every battery, and they are the only
standing red in every number in Section 4 unless a build's entry says
more.

**Fix 30 (rollback window).** The window is now named in her documents
(v15.5.37). Widening it is a design decision, recorded as unresolved in
the rule sweep; it changes only on a design call.

**Fix 31 (unproven small items).** Recorded in the fallback audit with
their file-and-line evidence; each is a small, named change whenever a
lane next touches its seam. None is silently accepted as fine — they are
listed in Problem 31 so they stay visible.

**Fix 32 (whole-message).** Built in the whole-message build: a coverage
rule written into her core instructions *and* into her local brain's
scope text (a core-only rule would have missed the local brain entire);
a mechanical completeness check at the turn's end — if parts were missed,
exactly one bounded continuation round answers them, with the record kept
in her journal only (no annotation in chat — this is not the removed
review pass); the wire fix at the root — text written beside a tool call
is now carried into the next round on all her provider forms; and the
door-route fix — a door that consumes part of a message leaves a
continuation note so the rest still reaches the turn.

**Fix 33 (persona).** Awaits his confirmation or correction of the stated
reading. On his word, a documents-and-surfaces pass carries it; until
then nothing changes.

**Fix 34 (record disagreements).** Seventeen of the twenty-seven were
resolved with evidence by the rule sweep and corrected in the papers.
The remainder stand in the sweep register, each with the evidence that
would settle it (a byte comparison, a delivery register, a badging of the
surviving file). They are paper debts; no build is blocked on them.

---

# 3. EVERY BUILD IN THE LINE — IN THE ORDER THEY SHIP

The standing order (his, latest first): the Settings build is freezing
now; then the documentation tree; then the Book fix; then Plan/Build;
then the whole-message build; then the chat face; then the AI feed; then
the database; then the full app, last, as one download. Every build
descends from the previous build's frozen tree — each one carries
everything before it — and each is baked, verified from the file, checked
on the shipped binary, and delivered as a chat attachment, one by one.

Two ordering disagreements in the papers, named rather than smoothed:
the Line of Record's governing section was written before the Book fix
and the documentation tree were placed by his later orders on 2026-11-21,
so it does not name them; and the documentation lane's own brief, written
earlier still, says it takes its turn after the database build. The
order above is his latest word and governs; the papers catch up at each
freeze.

## 3.1 The Settings build + the provider tab — stamp 130 / 15.5.38 — FREEZING NOW

**What it adds.** The whole Settings in the approved look — a card index
with honest live state pills, every walked page in its approved form —
and the router law built whole: the router lives inside the Provider &
model tab (the page's settled name at this freeze); every seat is shown
with the model it runs and its real model id; every seat — and Images,
and the Fallback — can be given his own model by typing its real id; a
changed seat stays changed; a master "Use the router" switch governs it
(OFF means she answers through the single provider pick, no seats, no
routing). The three removed providers (the two big direct providers and
the ablation service) are out entire — doors, wire sets, tool lists,
baked slots, catalogue halves — with a one-time migration re-pointing a
stored pick of a removed provider to the router. The fallback face is
fixed per Fix 24. One real defect was found and root-fixed in its
prepared phase: a 48-unit minimum touch floor lost in a row
consolidation, restored.

**Base.** Its prepared work was built on the 15.5.28-era tree; its freeze
rebases that work onto the frozen v15.5.37 tree (the rebase debt FD-B3,
discharged in this freeze). Counts on the frozen base: 34 tools, the
41,700-character tool budget, 41 documents + 9 connector documents.

**Check numbers (worst honest).** Prepared phase: its own check 119 of
119 clean; diagnostic battery 7,155 passes / 40 red, every red classified
— 4 the named exception (Problem 29), 34 named re-pins for this freeze
(including retiring the removed provider's tool legs from an old suite,
which had blocked the record runner's compile), 2 load flakes green on
re-run. Freeze: the build is built and verified from the file (proof
581,725,362 bytes, badging 130/15.5.38, lineage signer, both bundles
inside matching their stamped pins, name-rule scan passing) and its
freeze battery was **still running when this report was written** — no
freeze report exists yet, and no freeze number is claimed here.

**What remains before it ships.** The freeze battery lands and is read
honestly; the §6 re-pins are discharged inside it; then the bake with the
real key, the battery of record on the baked binary, verification, and
delivery. Its device proofs are listed in Section 5.

## 3.2 The documentation tree build — projected stamp 131 — PAPERS COMPLETE, BUILD NOT STARTED

**What it adds.** Her documents reorganized into the layered tree he
approved: a root documentation map (with the edit-triggers table — which
change forces which document to move), branches for product,
architecture, decisions, contracts, security, quality, operations and
prompts; no empty server-shaped branches (each is named not-applicable
with her equivalent). Every document names the source files it describes;
a document naming no source, or a source area with no document, is a
freeze-blocking gap. The closure work rides with it: a suite map
generated from the battery runner, connector contracts generated from
her tool definitions (with an autonomous-action risk-tier column), her
own standing-instructions document, and the seven further pieces answered
by name in its audit (configuration inventory; state-and-lifecycle;
wallet guardrails; interface-and-event contracts; migrations-and-
retention; permissions-and-sandboxing; evaluations-and-benchmarks;
bootstrap-and-updates), plus nine traced seams. The map becomes her 43rd
document surface.

**State of the lane, honestly.** The first work pass ended without a
final report, so the lane was recovered by reading the disk. What is on
disk: the audit (complete, layer by layer), the seams file (the five
framework seams; the four added seams are covered inside the audit's and
brief's evidence rather than as separate traces — a gap against the
charter's letter, named here), the tree proposal with the full migration
table, the freeze brief (including the proposed Definition-of-Done trace
row — every feature traced feature → document → tool/schema → store →
check → fallback → secret — which awaits the build side's sign-off and
is **not yet adopted**), and three of the four drafts: the documentation
map, the suite map, and the connector contracts. **One draft the brief
speaks of as existing — her standing-instructions document — is not on
disk in the lane.** It must be produced (from the owner's supplied text
plus the lane's recorded corrections) before or at the freeze.

**What remains.** A finisher pass to close the named gaps (the missing
draft; the four seams in trace form), then the freeze in line order:
rebase onto the Settings build's frozen tree, execute the migration,
run the two-way census (every path the map names exists; every document
is named in the map), the suite-map and contracts re-derivation checks,
the full battery, bake, verify, deliver.

## 3.3 The Book fix — projected stamp 132 — BUILT, WAITING ITS FREEZE

**What it adds.** Everything in Fixes 6–7: the in-tab Add customer form,
the Edit customer surface that never existed, the card-driven chat road
with its confirm step and its release for real instructions, the
un-shadowed stop word, and standing-draft hygiene on the tab.

**Base.** Prepared on a copy of the frozen v15.5.36 tree; its freeze
rebases onto the chain in line order.

**Check numbers (worst honest).** Battery of record: **7,620 passes /
8 failures**, grudge gate 11/11 — 4 the named exception; 2 giant-entry
legs and 1 store leg environmental (the workshop's temporary space
filled mid-run; all three pass standalone); its own suite 33 of 33
standalone (one leg of it was the check's own design error, corrected —
the shipped code untouched). One debt rides to its freeze openly: eight
legs of the older Book suite still drive the machine through the
message-consumption road this build abolishes by his ruling; they must
be re-driven through the card road at the freeze, with the build side's
named sign-off recorded (the substance those legs guard is covered green
by the new suite and the seam checks in the meantime), and three further
legs behind them get their standalone reading once the crash they cause
in that suite is removed by the re-pin.

**What remains.** The freeze (with the re-pins above), the bake, the
battery on the baked binary, delivery, and its six device proofs
(Section 5).

## 3.4 Plan/Build mode — projected stamp 133 — BUILT, WAITING ITS FREEZE

**What it adds.** She starts in Planning: she talks, plans and researches
with full automation — websites, search, research all stay open — but a
mechanical gate blocks building, setup and changing anything; only
flipping to Build opens it. The flip lives in the + menu (a fifth row);
the + sign never leaves the chat bar. The Thinking display is removed
entire — no header, no typewriter, in either mode; work steps show only
on the Build side. Its freeze also carries the **unreadable rule** (his,
2026-11-21): a message she cannot read gets a plain "I can't read that"
and a request to re-send — never guessed at, never stored as data.

**Base.** Prepared on the frozen 15.5.28-era tree; freezes in line order.

**Check numbers (worst honest).** Battery **7,363 passes / 14 failures**,
grudge gate 11/11: 4 the named exception; 5 stale pins of the removed
Thinking display, left red for the build side's sign-off at freeze (given
under his rules-yield-to-right order); 3 load flakes, green standalone;
its own check 89 of 89. Composition debts are named for the freeze:
every lane that landed after its base must be re-checked against the
gate's map, and the freeze must honour the rule written at v15.5.37 that
the start-time install pass is machinery, not a Planning activity — the
gate must never block it.

**What remains.** Freeze, bake, delivery; its device proofs (Section 5).

## 3.5 The whole-message build — projected stamp 134 — BUILT, WAITING ITS FREEZE

**What it adds.** Fix 32, whole: the coverage rule in both her brains,
the end-of-turn completeness check with its one bounded continuation
round, the wire fix that stops text beside a tool call being lost, and
the door-route continuation note.

**Base.** Prepared on the frozen 15.5.28-era tree.

**Check numbers (worst honest).** Battery of record **7,319 passes /
4 failures** — the 4 are exactly the named exception; its own coverage
suite passes, carrying the owner's original screenshot message word for
word as its named case. Its first battery run caught one real defect of
its own making (a forbidden form of address in the local brain's rule
text) — root-fixed by rewording, then the whole battery re-ran.

**What remains.** Freeze-time re-checks against the routing, steering
and Plan/Build shapes that land before it; bake; delivery; device
proofs.

## 3.6 The chat face build — projected stamp 135 — BUILT, WAITING ITS FREEZE

**What it adds.** Her mark sits centred in the chat bar itself (the
floating overlay version is retired entire, picture file and all), and a
plain token-usage readout stands in the bar — "Token usage NN%" — honest
0% on a fresh chat, refreshed as the conversation grows, with the window
it is measured against stated in her documents where one exists and
named as a working ceiling where it does not.

**Base.** Prepared on the frozen 15.5.28-era tree.

**Check numbers (worst honest).** Battery **7,294 passes / 22 failures**,
grudge gate passing, zero check expectations edited by the lane: 4 the
named exception; 3 shared-slot race artifacts, all discharged green
standalone against its own binary; **15 stale pins** of the retired
floating mark and old flat bar across 8 suites, left red and named one
by one for the freeze re-pin (the underlying invariant they guard — the
48-unit touch floor at the header sites — was verified intact in
substance). Its own header check: all pass. One cleanup rides the
freeze: the retired mark's now-consumerless state fields are deleted
with the re-pin.

**What remains.** Freeze with its re-pins, bake, delivery, device
proofs.

## 3.7 The AI feed build — projected stamp 136 — BUILT, WAITING ITS FREEZE

**What it adds.** Her Feeds tab becomes all AI news: the 17 general and
social sources are replaced by 18 verified AI feeds from 17 publishers
(the major labs' own blogs, the AI press, the research wires). The social
machinery is removed entire; the feed cache is versioned so an old
source-set cache can never surface. Two candidate sources were *not*
shipped — unverified (one's test fetch parsed to zero items) — and two
major labs publish no feed at all; that gap is named in her documents
and covered second-hand through the AI press.

**Check numbers (worst honest).** Battery **7,348 passes / 4 failures** —
exactly the named exception; its own feed suite 56 of 56; the re-based
older feed suites clean; grudge gate 11/11. Every one of the 18 sources
was verified live at build time (all answering, each parsing to at
least 10 valid items). The cleanest battery of the prepared wave —
nothing is left red for its freeze.

**What remains.** Freeze, bake, delivery; the tab's on-device legs.

## 3.8 The database build — projected stamp 137 — BUILT, WAITING ITS FREEZE (LAST OF THE WAVE)

**What it adds.** A coding-and-debugging database carried inside her:
**233 entries** across five stacks (Android/Kotlin 59, Python 50,
JavaScript/TypeScript/Node 44, bash/Linux/git 45, networking/HTTP 35) —
error signatures to ranked causes to proven fixes, consulted at her
debugging loop's ranked-causes step and labelled as database knowledge
when she uses it. Of the 233, **161 were reproduced** on the build side
and 72 are documented, every entry marked which. The count is honest:
235 were authored, then a fresh-eyes review caught two verified-wrong
entries plus boilerplate and duplication, and the set was cut to 233
rather than padded. Its install leg joins the umbrella pass at this
freeze (Fix 3), and its documents take her census to 42 on its base.

**Check numbers (worst honest).** Its own database check: **2,425 of
2,425 standalone**. Its first full run read 128 suites, 121 clean, 7
failed — every failure classified: the named exception; two slot-
contention artifacts (another lane re-staged the shared test slot
mid-battery — both suites pass standalone against its own binary); three
real check failures, root-fixed as pre-freeze corrections with reasons
recorded at the pins; two load-timing suites, clean standalone.

**What remains.** The freeze: rebase onto the whole-message build's
frozen tree, census re-derived there, the database leg inserted into the
umbrella pass, the source bundle regenerated with the database aboard,
then bake, delivery, and its device proofs.

## 3.9 The full app — LAST

When the database build freezes, the full app — everything in this
report, in one download — is delivered as the final delivery of the
line, verified the same way: from the file, on the shipped binary,
against every build before it.

**Not in the line, named so nothing is silently dropped:** the voice
build was deleted by his order (working material purged; its papers
stand as record only). The video pipeline build sheet stands HELD by
his order — not re-raised here. The setup protocol (Problem 11) joins
the line only when he charters it. The database *growth* pass — mining
the reference shelves' sources into new database entries — is offered
and un-ordered; the indexes build carried the shelves, it did not mine
them.

---

# 4. DELIVERED SO FAR

Every build below was baked with the real key (verified live before each
bake: the dedicated key of record, $100 cap, expiry 2027-05-11), verified
from the shipped file (size, fingerprint, version, signer, bundles
matching their freeze pins, no key in plain text), checked on the baked
binary, and sent as a chat attachment. "Checks" = passes on the baked
binary; the only red legs in every one are the 4 named-exception legs
(Problem 29), unless an entry says more.

| Version | Code | Build | One line | Checks |
|---|---|---|---|---|
| v15.5.25 | 117 | Baked keys + mail | She works on first open; full read/write mail; the provider picker; key doors removed; creator credit corrected | of record in its lane |
| v15.5.26 | 118 | Chat edits | She can change what's inside her chat — display and stored record as one truth, original and diff kept | 7,203 |
| v15.5.27 | 119 | The Book | Her customer book as a fifth tab: pipeline, due-today, records with one timeline | 7,322 |
| v15.5.28 | 120 | Briefing removal | The automatic day briefing is gone from chat, entire | 7,303 |
| v15.5.29 | 121 | SDK merge | Her on-phone app factory: the full packaging kit in her Linux, building other apps with their own keys. **This delivery is also the kit build's delivery** — the kit gets no separate send (its tree was older; this one carries its merged superset) | 7,311 |
| v15.5.30 | 122 | She carries her source | Her complete app source inside her, readable and searchable, for failure diagnosis (reading only — never rebuilding herself) | 7,311 |
| v15.5.31 | 123 | Connectors | Connector platform + GitHub, finance (read-only), Spotify, Dropbox, Zoom, and the three social apps by driving them; her tools go 27 → 34 | 7,634 |
| v15.5.32 | 124 | Talk/work routing | Talk and voice on ERNIE, work on the working seat; the name shown is the model actually serving | 7,711 |
| v15.5.33 | 125 | Steering + stop | Messages sent mid-answer steer her; "stop" stops her at once; parallel turns with named serial exceptions | 7,760 |
| v15.5.34 | 126 | The cabinet | Her memory in tiers — one-line scan, overview, full text — and she files what a settled chat taught her, facts and decisions | 7,847 |
| v15.5.35 | 127 | Repo links | A repository link means she clones it into her Linux and reviews it read-only, verdict without asking, nothing run | 7,907 |
| v15.5.36 | 128 | Review backstage | Her answers carry no review annotation; a flagged answer is quietly rewritten once, the catch journalled, not printed | completed across two runs (the first died mid-run under load); exception legs only |
| v15.5.37 | 129 | Indexes + the fix set | All eleven reference shelves inside her; the Termux purge; and the fallback-audit fix set — the umbrella install pass that ends the source-library notices (Fixes 1–5, 13, 14, 16, 17, 19, 22, 23) | 7,532 |

The owner last reported himself on v15.5.28. Every build carries
everything before it, so installing only the newest puts him fully
current.

---

# 5. DEVICE PROOFS STILL OWED

Only his phone can settle these. His report is the final gate and
overrules every paper above.

**For v15.5.37 (the headline first):** on upgrade, her source library
installs itself and **the notices stop**; a never-extracted library is
reported once, in the new plain wording, as a fact — not as a repeating
fault. Indexes legs: (i) fresh install extracts the indexes beside the
source, markers standing, a first scan working; (ii) a real turn citing
a BugsInPy entry word for word, labelled as index knowledge; (iii) a
real turn answering her own build history from the work index,
labelled; (iv) a miss answered with no citation and no announcement;
(v) Planning-mode honesty (once Plan/Build ships); (vi) an update
install re-extracting on the new version marker. Fix-set legs: a failed
setup reads SETUP_FAILED and stands until superseded; the router and
image legs refuse plainly when the router cannot run; a dead finance
credential offers the relogin path and clears the connected flag;
blueprint alarms re-register across a reboot without a boot-time open.

**Settings build:** the router switch round-trip (off = single pick, on
= seats); a typed-in model id staying changed; the fallback announcing
itself on a forced failure; a nonsense model id told plainly; every
page's look against the approved previews; the migration of a stored
pick from a removed provider; the fallback chooser picking a local
model and that model actually serving.

**Book fix (six legs):** add a customer entirely inside the tab,
including the inline duplicate decision; edit a customer in the tab and
see the timeline entry; an instruction typed mid-flow runs as an
instruction with the draft untouched; "stop" typed in chat cancels a
live flow; a standing draft resumes into the form and clears from the
tab; the card road's field and confirm step on a real add.

**Plan/Build:** the incident scenario live on the phone; the menu row's
rendering; Planning still standing after relaunch; a Build-made job
firing while in Planning; steps visible in Build only.

**Whole-message:** the original screenshot scenario on the real ERNIE
seat; the continuation round's added delay, first number on device; a
multi-part turn on her local brain; a live Plan/Build flip with a mixed
message.

**Chat face:** the mark readable on the light bar; the bar's right side
fitting with everything lit; the readout's behaviour on a real ERNIE
chat, including after a long chat compresses.

**AI feed:** the tab's on-device legs — the 18 sources fetching and
rendering on the phone.

**Database:** first-setup extraction; a cited lookup in a real session;
the miss path; the Planning refusal (once Plan/Build ships).

**Standing from earlier deliveries:** the SDK build's app-building legs
(build the standing counter test app on the phone and install what she
makes — the kit's whole point, still unproven on device); the repo-link
legs; the review-removal legs; the cabinet legs; the steering and
routing legs; the connectors' live legs (each connector's first real
connection, on top of Problem 18); the first-open / email / picker legs
from v15.5.25; the image door's live route. The Book's notification-tap
leg stays blocked until Problem 28 is settled on the phone.

---

# 6. WAITING ON HIS WORD

Nothing below moves without him. None of it blocks the line in
Section 3 unless stated.

1. **Charter the First Time Setup Protocol** (Problem 11) — designed
   complete, recommended as its own lane after the indexes build. His
   word charters it; until then the walk keeps Problems 8–10.
2. **Confirm or correct the persona reading** (Problem 33) — stated to
   him 2026-11-21; his confirmation, correction, or silence all stand
   recorded; nothing changes until he rules.
3. **Create the four connector developer apps** (Problem 18) — GitHub,
   Spotify, Dropbox, Zoom, on his accounts; the public IDs come to the
   build side and the four doors connect.
4. **Allow her notifications in Android's settings** (Problem 28) — his
   phone, his setting.
5. **The storage sweep** — beyond the standing purges: dead-lane scratch
   and 18 old app files (≈0.86 GB, the held v15.4.1 file excluded —
   never uploaded, never deleted on this word alone) await his go.
6. **The crash-delivery pick** — whether her reply should survive a
   mid-conversation crash (the card stands unanswered; the lane number
   it once carried now belongs to the Book fix, so it renumbers if
   chartered).
7. **The database growth pass** — mining the shelves' sources into new
   database entries. Offered, un-ordered.
8. **The agentic-loop build** — three named additions from an evaluated
   design (a tool-level pivot rule, a dead-ends record checked before
   retries, per-task iteration caps), offered 2026-11-21, unanswered.
   The evaluation's pushback stands with it: persistence stops at her
   gates — a pivot around a gate would be a breach, not a feature.
9. **The Book setup form question** — whether Book's first-time setup
   also becomes an in-tab form. Flagged, deliberately not folded into
   the Book fix; it belongs with item 1's lane unless he rules
   otherwise.
10. **His end-of-line fix list** — his stated plan: all uploads finish
    first, then he reports what's wrong. The list is collected when the
    queue drains (the defects he has already reported early are each
    inspected and recorded — most are Problems 1, 6, 7, 10 and 24
    above).
11. **Sign-off items riding the freezes** (build-side record, his word
    already given in standing form): the Book suite's re-pins (given at
    its freeze under his rules-yield-to-right order), the Plan/Build
    Thinking-pin corrections (same standing order), and the
    documentation lane's proposed trace-row gate (Section 3.2), which
    is a proposal until signed.

---

*End of report. Sources: the fallback and setups audit (76 fallbacks, 19
setups, 15 unique defects), the source-library inspection, the Book and
email setup inspections, the setup protocol design, the rule sweep
register (286 rulings; debts D-01…D-18, FD-B1…FD-B3), every lane's
steering, fence, final and freeze reports named in Section 3, the Line
of Record, and the build record of 2026-11-21. Where sources disagreed,
the disagreement is stated in place (Sections 3 and 1, Problem 34)
rather than resolved silently. Numbers are the worst honest numbers of
record throughout.*
