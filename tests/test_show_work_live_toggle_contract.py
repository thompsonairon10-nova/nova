"""Source contract checks for the "Show her work live" toggle.

The toggle (NovaPhoneHands.LIVE_KEY, store key "showWorkLive") governs
the LIVE work displays only: with it ON the steps rail stands in the
chat while she works and the up-top zone stands down; with it OFF no
rail stands and the up-top doing-line is the one home. These checks
catch the wiring going missing again (the rail version was once
computed and then passed as a hardcoded 0L, so the rail never stood
whatever the toggle said). Device checks still cover rendering.
"""
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MAIN = (ROOT / "project/src/com/nova/agent/NovaMainActivity.kt").read_text()
HANDS = (ROOT / "project/src/com/nova/agent/NovaPhoneHands.kt").read_text()


def section(start, end):
    return MAIN.split(start, 1)[1].split(end, 1)[0]


class ShowWorkLiveToggleContract(unittest.TestCase):
    def test_live_rail_version_is_gated_on_the_toggle_and_passed_through(self):
        body = section("private fun chatModelInput(", "/** A local, extractive digest")
        # The gate is computed once, from the one toggle key.
        self.assertIn("NovaPhoneHands.savedLive()", body)
        # The computed rail version reaches the model — never a
        # hardcoded 0L that silently disables the live rail.
        self.assertIn("stepsVersion = stepsVersion", body)
        self.assertNotIn("stepsVersion = 0L", body)

    def test_working_line_is_gated_on_the_toggle(self):
        body = section("private fun chatModelInput(", "/** A local, extractive digest")
        # Input.turnLive (the WORKING tail item's leg) is the turn
        # AND the toggle, so with the switch OFF neither the rail
        # nor the bare working line stands in the chat.
        self.assertIn("turnLive = turnLive && NovaPhoneHands.savedLive()", body)

    def test_up_top_zone_stands_down_while_toggle_on(self):
        # The zone is the OFF home: while the switch is ON the chat
        # rail is the one home and the zone never runs.
        i = MAIN.index("val show = NovaUnderLogo.shouldShow(")
        window = MAIN[i:i + 400]
        self.assertIn("!NovaPhoneHands.savedLive()", window)

    def test_under_composer_toggle_row_restored_from_vc332(self):
        # vc332 wiring: a toggle row under the composer writing the
        # ONE standing setting, kept true by the chrome tick when
        # the setting flips at its Settings home.
        self.assertIn("private var workLiveRow", MAIN)
        self.assertIn("private var workLiveShown", MAIN)
        self.assertIn("workLiveShown != NovaPhoneHands.savedLive()", MAIN)
        i = MAIN.index("private fun refreshWorkLiveRow()")
        body = MAIN[i:i + 700]
        self.assertIn('"Show her work live"', body)
        self.assertIn("NovaPhoneHands.setSavedLive(newOn)", body)

    def test_toggle_defaults_on_when_never_chosen(self):
        # Never-chosen reads ON (his standing word: show her work
        # live); an explicit OFF choice is stored and preserved.
        self.assertIn("optBoolean(LIVE_KEY, true)", HANDS)


if __name__ == "__main__":
    unittest.main()
