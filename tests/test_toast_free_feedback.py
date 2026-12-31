"""Regression checks for removing app-generated toast calls while retaining guidance."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "app/src/main/java/org/transitexplorer/veilocity"
MAIN = (JAVA / "MainActivity.java").read_text()
BOARD = (JAVA / "UnifiedBoard.java").read_text()

class ToastFreeFeedbackTest(unittest.TestCase):
    def test_no_app_toast_calls(self):
        for file in (ROOT / "app/src").rglob("*"):
            if file.suffix in (".java", ".kt"):
                with self.subTest(file=file.name):
                    self.assertNotRegex(file.read_text(), r"\bToast\b")

    def test_important_feedback_survives(self):
        self.assertIn('showActionProblem("Save failed","Could not save journey")', MAIN)
        self.assertIn('showActionProblem("Rename failed","Could not rename journey")', MAIN)
        self.assertIn('showActionProblem("Real-time import failed",msg)', MAIN)
        self.assertIn('e.setError("Invalid coordinates")', MAIN)
        self.assertIn('estimated — verify timetable', MAIN)
        self.assertIn('not used for live predictions', MAIN)
        self.assertIn('mapHint.setText(error);buildBoards(visible)', MAIN)
        self.assertIn('resultHeader.setText("Import GO GTFS to view departure boards")', BOARD)
        self.assertIn('Select Start or Stop to bookmark an address', BOARD)

    def test_manual_location_coordinate_array_does_not_shadow_listener(self):
        manual = MAIN.split("void manualLocation(int i){",1)[1].split("final java.util.concurrent.ExecutorService addressWorker",1)[0]
        self.assertIn('String[] coordinates=e.getText().toString().split(",",-1);',manual)
        self.assertIn("coordinates.length!=2",manual)
        self.assertIn("Double.parseDouble(coordinates[0].trim())",manual)
        self.assertIn("Double.parseDouble(coordinates[1].trim())",manual)
        self.assertNotIn("String[] v=",manual)

    def test_destructive_action_confirmations_remain(self):
        self.assertIn('setTitle("Clear all bookmarks?")', BOARD)
        self.assertIn('setTitle("Restore backup?")', MAIN)

if __name__ == "__main__":
    unittest.main()
