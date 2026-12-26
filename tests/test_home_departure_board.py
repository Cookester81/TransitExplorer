"""Source contracts for the home-screen shortcut and board return path."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "app/src/main/java/org/transitexplorer/veilocity"
MAIN = (JAVA / "MainActivity.java").read_text()
BOARD = (JAVA / "UnifiedBoard.java").read_text()


class HomeDepartureBoardTests(unittest.TestCase):
    def test_home_actions_share_row_before_map(self):
        row = MAIN.split(" LinearLayout homeActions=", 1)[1].split("corridorKm=getPreferences", 1)[0]
        self.assertIn("setOrientation(LinearLayout.HORIZONTAL)", row)
        self.assertIn('departureBoard.setText("Departure Board")', row)
        self.assertIn('journey.setText("Journey")', row)
        self.assertIn("new Button[]{departureBoard,journey}", row)
        self.assertIn("lp.width=0;lp.height=-1;lp.weight=1;", row)
        self.assertIn("homeActions.addView(action,lp)", row)

    def test_shortcut_reuses_board_and_returns_to_origin(self):
        self.assertIn("departureBoard.setOnClickListener(v->openNearbyBoard(false))", MAIN)
        self.assertIn("journey.setOnClickListener(v->showChart())", MAIN)
        self.assertIn("void openNearbyBoard(){openNearbyBoard(true);}", MAIN)
        self.assertIn("departureSessionJourney=fromJourney;", MAIN)
        self.assertIn('new UnifiedBoard(this,null,Long.MIN_VALUE,fromJourney,false,false,"All",false).open();', MAIN)
        self.assertIn("journeyOrigin=fromJourney;", BOARD)
        self.assertIn("close.setOnClickListener(v -> leaveBoards(journeyOrigin));", BOARD)
        self.assertIn("if(journey&&!isDestroyed()", MAIN)

if __name__ == "__main__":
    unittest.main()
