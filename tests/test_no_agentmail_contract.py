"""Source contract: AgentMail and its wiring are removed.

Owner order: remove AgentMail and its wiring from Nova. Remaining
in production source would be dead wiring (the door, the email_*
tools, the connect card and the first-run door all rode it).
Historical freeze batteries under tests/run-fixtures-*.sh pin
frozen lanes and are records, not production wiring.
"""
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "project/src/com/nova/agent"
ASSETS = ROOT / "project/assets"


def read(name):
    p = SRC / name
    return p.read_text() if p.exists() else ""


class NoAgentMailContract(unittest.TestCase):
    def test_dedicated_files_gone(self):
        for name in ("NovaMail.kt", "NovaSettingsEmail.kt",
                     "NovaAgentMailCard.kt", "NovaBookMail.kt"):
            self.assertFalse((SRC / name).exists(), name)
        self.assertFalse((ASSETS / "skills/email/agentmail").exists())

    def test_no_email_tool_dispatch(self):
        chat = read("NovaChat.kt")
        self.assertNotIn('"email_list" ->', chat)
        self.assertNotIn("NovaMail.", chat)
        brains = read("NovaBrains.kt")
        self.assertNotIn("toolOaEmailList", brains)
        self.assertNotIn("toolGEmailList", brains)

    def test_no_connector_tile_or_book_send_seam(self):
        self.assertNotIn('Tile("agentmail"', read("NovaConnectors.kt"))
        self.assertNotIn("NovaMail.sendMessage", read("NovaBookTool.kt"))
        self.assertNotIn("NovaMail.sendMessage", read("NovaBookPage.kt"))
        self.assertNotIn("NovaMail.sendMessage", read("NovaLogin.kt"))
        self.assertNotIn("NovaMail.sendMessage", read("NovaSupportMail.kt"))
        self.assertNotIn("NovaMail.fetchInboxItems", read("NovaBookDoor.kt"))

    def test_first_run_doors_without_agentmail(self):
        fr = read("NovaFirstRun.kt")
        self.assertNotIn("DOOR_AGENTMAIL", fr)
        self.assertIn("listOf(DOOR_NOTIFICATIONS, DOOR_APPEARANCE)", fr)

    def test_no_settings_door_wiring(self):
        self.assertNotIn("NovaSettingsEmail", read("NovaSettings.kt"))
        self.assertNotIn("NovaAgentMailCard", read("NovaMainActivity.kt"))
        self.assertNotIn("NovaSettingsEmail", read("NovaPowersPaneActivity.kt"))


if __name__ == "__main__":
    unittest.main()
