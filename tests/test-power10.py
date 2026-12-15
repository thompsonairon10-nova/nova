"""Verify the bundled Power-10 skills and their runtime references."""
import json
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]



class Power10Tests(unittest.TestCase):
    def test_bundled_skill_and_guidance(self):
        assets = ROOT / "project/assets"
        index = json.loads((assets / "nova-skills-index.json").read_text())
        entry = next(s for s in index["skills"] if s["name"] == "youtube-powerful-10")
        self.assertEqual(index["count"], len(index["skills"]))
        skill = (assets / entry["repoPath"] / "SKILL.md").read_text()
        for number in range(1, 11):
            self.assertIn(f"{number}. **", skill)
        self.assertIn("youtube-powerful-10", (ROOT / "project/src/com/nova/agent/NovaSkillShelf.kt").read_text())
        self.assertIn("youtube.com/watch?", (ROOT / "documents/YOUTUBE-POWERFUL-10.md").read_text())


if __name__ == "__main__":
    unittest.main()
