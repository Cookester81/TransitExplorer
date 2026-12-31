"""Verify the shared board applies the default role at endpoint transitions."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
BOARD = (ROOT / "app/src/main/java/org/transitexplorer/veilocity/UnifiedBoard.java").read_text()


class AutomaticBookmarkModeTests(unittest.TestCase):
    def test_initial_and_returning_board(self):
        opening = BOARD.split("scroll.setDepartureHeader(!searchMode);", 1)[1].split("setContentView(panel);", 1)[0]
        self.assertIn("selectDefaultBookmarkMode();", opening)
        sync = BOARD.split("private void syncExternalEndpoints()", 1)[1].split("private void selectDefaultBookmarkMode()", 1)[0]
        self.assertIn("if(!startChanged&&!endChanged)return;", sync)
        self.assertIn("selectDefaultBookmarkMode();", sync)

    def test_assignment_and_clear(self):
        assignment = BOARD.split("private void setEndpoint(", 1)[1].split("private void confirmClearAllBookmarks", 1)[0]
        self.assertIn("a.start=value", assignment)
        self.assertIn("a.destination=value", assignment)
        self.assertIn("selectDefaultBookmarkMode();", assignment)
        clear = BOARD.split("private void clearAllBookmarks(){", 1)[1].split("private void cancelPendingAutoBookmark", 1)[0]
        self.assertIn("a.start=null", clear)
        self.assertIn("selectDefaultBookmarkMode();", clear)

    def test_default_role_changes_only_presentation(self):
        method = BOARD.split("private void selectDefaultBookmarkMode(){", 1)[1].split("private void selectEndpoint", 1)[0]
        self.assertIn("BoardBookmarkMode.defaultRole(a.start!=null)", method)
        self.assertIn("departureBookmarkMode=role==DEPARTURE_FLAG;", method)
        self.assertIn("updateFlagSelection();", method)
        self.assertIn("refreshBookmarkMode();", method)
        self.assertNotIn("prefs.edit()", method)
        self.assertNotIn("reloadOpenBoards()", method)

    def test_manual_selection_and_drag_still_supported(self):
        self.assertIn("if(role==DEPARTURE_FLAG)selectDepartureBookmark();else selectEndpoint(role);", BOARD)
        self.assertIn("settings.endpointDrop=(role,item)->{if(!disposed)setEndpoint(role,item,false);};", BOARD)
        self.assertIn("settings.endpointToggle=(role,item)->{if(!disposed)toggleEndpoint(role,item);};", BOARD)
