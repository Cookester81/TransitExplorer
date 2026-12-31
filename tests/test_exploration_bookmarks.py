"""Integration source contracts for reversible stop exploration."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "app/src/main/java/org/transitexplorer/veilocity"
MAIN = (JAVA / "MainActivity.java").read_text()
BOARD = (JAVA / "UnifiedBoard.java").read_text()


class ExplorationBookmarkTests(unittest.TestCase):
    def test_follow_stop_uses_loaded_path_without_persisting(self):
        follow = MAIN.split("void followStop(", 1)[1].split("JSONObject createChartLeg", 1)[0]
        self.assertIn("canExploreLeg(d,st,false)", follow)
        self.assertIn("i<=index", follow)
        self.assertIn("preview=createChartLeg(d,st,path)", follow)
        self.assertIn('openStationBoard(new String[]{d.feed,st.id,st.name},st.time,false,false,false,"All",false,preview)', follow)
        self.assertNotIn("recordChart(", follow)
        self.assertNotIn("toggleMark(", follow)
        self.assertNotIn("boardStops(", follow)
        self.assertNotIn("prefs.edit()", follow)

    def test_stop_icon_and_row_click(self):
        self.assertIn("boolean chartable=canExploreLeg(d,stop,browsing)", MAIN)
        self.assertIn("endpointRole||chartable?View.VISIBLE:View.GONE", MAIN)
        self.assertIn('bookmarkIcon(selected,0xffe6c454)', MAIN)
        self.assertIn('stop.time==leg.optLong("arr",Long.MIN_VALUE)', MAIN)
        self.assertIn("row.setOnClickListener(v->explore.run())", MAIN)
        self.assertIn("else if(chartable)explore.run()", MAIN)
        self.assertIn("filter.endpointToggle.accept(role,stopItem)", MAIN)
        self.assertIn("if(chartable&&filter.selectDepartureBookmark!=null)filter.selectDepartureBookmark.run()", MAIN)

    def test_child_owns_temporary_selection(self):
        self.assertIn('explorationBookmarks.add(board,previewLeg.optString("key"),previewLeg)', MAIN)
        self.assertIn("a.discardExplorationBookmark(this);dismiss();return;", BOARD)
        self.assertIn("a.activeDepartureBoards.remove(this);\n            a.discardExplorationBookmark(this);", BOARD)
        self.assertIn("clearExplorationBookmarks();\n  java.util.ArrayList<Dialog>", MAIN)
        self.assertIn('Selected stop • Back to undo', BOARD)

    def test_explicit_commit_and_clear(self):
        commit = MAIN.split("boolean commitExplorationBookmarks(){",1)[1].split("// Worker-owned cache",1)[0]
        self.assertIn('replaceChartLeg(saved,entry.getValue());marks.add(entry.getKey())',commit)
        self.assertIn('putString("chartedJourney",saved.toString()).putStringSet("departureMarks",marks)',commit)
        self.assertIn("explorationBookmarks.clear()",commit)
        self.assertIn("leaveBoards(true,true)",BOARD)
        self.assertIn("if(!keepExplored||a.commitExplorationBookmarks())a.exitDepartureBoards(toJourney)",BOARD)
        self.assertIn("a.clearExplorationBookmarks();a.autoGpsMark=",BOARD)
        self.assertIn("a.clearExplorationBookmarks();\n        a.autoGpsMark=",BOARD)

if __name__ == "__main__":
    unittest.main()
