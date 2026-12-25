"""Source contract for instant phone commands and screen guards."""
import unittest
from pathlib import Path

SRC = Path(__file__).resolve().parent.parent / "project/src/com/nova/agent"


class NovaUltronGuardContract(unittest.TestCase):
    def test_instant_door_is_wired(self):
        doors = (SRC / "NovaChatDoors.kt").read_text()
        self.assertIn("NovaInstantPhone.match(low)", doors)
        self.assertIn("NovaInstantPhone.Command.Flashlight", doors)
        self.assertIn("NovaInstantPhone.Command.Timer", doors)
        self.assertIn("NovaInstantPhone.Command.Volume", doors)
        self.assertIn("NovaInstantPhone.Command.Battery", doors)

    def test_screen_read_is_scrubbed(self):
        adb = (SRC / "NovaAdbUi.kt").read_text()
        self.assertIn("NovaScreenGuard.scrub", adb)

    def test_sensitive_apps_are_refused(self):
        hands = (SRC / "NovaPhoneHands.kt").read_text()
        self.assertIn("NovaScreenGuard.sensitivePackage", hands)
        self.assertIn("NovaScreenGuard.refuseLine", hands)
        self.assertIn('action != "back" && action != "home"', hands)


if __name__ == "__main__":
    unittest.main()
