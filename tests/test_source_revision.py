"""Source contract for Nova's installed-library and workshop revision markers."""
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / 'project/src/com/nova/agent'


def source(name):
    return (ROOT / ('Nova' + name + '.kt')).read_text(encoding='utf-8')


class RevisionContract(unittest.TestCase):
    def test_same_marker_location_as_installer(self):
        linux = source('Linux')
        self.assertIn('SOURCE_MARKER_NAME: String = ".source-marker"', linux)
        self.assertIn('File(linuxRoot, SOURCE_MARKER_NAME).writeText(', linux)
        door = source('SelfMaintainDoor')
        self.assertIn('File(NovaLinux.rootDir(ctx), NovaLinuxCore.SOURCE_MARKER_NAME)', door)
        self.assertNotIn('File(lib, "SOURCE-MARKER.txt")', door)

    def test_reader_checks_pin_and_tree(self):
        reader = source('SelfMaintainDoor').split('private fun markerText(')[1].split('private fun today')[0]
        for token in ('NovaLinux.isSourceInstalled(ctx)', 'NovaLinuxCore.sourceMarkerCurrent(',
                      'NovaSourcePin.VERSION_CODE', 'NovaLinuxCore.SOURCE_SHA256'):
            self.assertIn(token, reader)
        self.assertNotIn('writeText(', reader)
        self.assertIn('return sourceTreeWitness(File(linuxRoot, SOURCE_NAME))', source('Linux'))

    def test_refusal_before_staging(self):
        door = source('SelfMaintainDoor')
        check = door.index('if (verifiedMarker.isEmpty())')
        stage = door.index('val buildId = NovaSelfMaintain.nextBuildId')
        self.assertIn('return "SelfMaintain:', door[check:stage])
        self.assertIn('sourceMarker = verifiedMarker,', door[stage:])

    def test_crossing_still_requires_valid_record_and_own_tree_hash(self):
        self.assertIn('if (rec.sourceMarker.isEmpty())', source('SelfMaintain'))
        self.assertIn('NovaSelfEvolve.crossingProblems(rec, recordJson)', source('SelfEvolveDoor'))
        self.assertIn('NovaSelfEvolve.libraryDeskHash(lib)', source('SelfEvolveDoor'))
        self.assertIn('libraryMarker(rec.baseVersionCode, libraryDeskHash)', source('SelfEvolve'))


if __name__ == '__main__':
    unittest.main()
