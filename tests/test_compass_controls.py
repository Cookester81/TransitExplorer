"""Source checks for visual compass order and matching direction callbacks."""
from pathlib import Path
import unittest

BOARD = (Path(__file__).resolve().parents[1] / "app/src/main/java/org/transitexplorer/veilocity/UnifiedBoard.java").read_text()

class CompassControlOrderTest(unittest.TestCase):
    def test_control_order_and_matching_label_names(self):
        self.assertIn('directions = {"All", "↑ N", "↓ S", "← W", "→ E"};', BOARD)
        self.assertIn('directionLabels = {"All", "North", "South", "West", "East"};', BOARD)
        self.assertIn("for(int i=1;i<directions.length;i++)", BOARD)
        self.assertIn("CompassFilter.toggle(settings.direction,directions[index])", BOARD)
        self.assertIn("tile.setContentDescription(directionLabels[index])", BOARD)
        self.assertIn("boolean active=directions[i].equals(settings.direction)", BOARD)
