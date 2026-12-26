"""Integration contract checks for the test build."""
from pathlib import Path
import unittest
ROOT=Path(__file__).resolve().parents[1]
MAIN=(ROOT/"app/src/main/java/org/transitexplorer/veilocity/MainActivity.java").read_text()
class ConnectedJourneyTests(unittest.TestCase):
    def test_gtfs_alighting_column(self):
        self.assertIn("s.c,s.f,s.b,s.h", MAIN)
        self.assertIn("!st.canAlight", MAIN)
    def test_destination_cache_invalidation(self):
        self.assertIn("revision==directTargetRevision", MAIN)
        self.assertIn("BoardBookmarkMode.matches(target,directTargetIdentity)", MAIN)
        self.assertIn("directStop(d,targetStops,target,goal,boarding)", MAIN)
        self.assertIn("BoardBookmarkMode.matches(d.directTarget,destination)", MAIN)
    def test_only_connected_legs_used_for_map_and_gps(self):
        self.assertIn("validation.connected", MAIN)
        self.assertIn("alternatives.addAll(otherBookmarks)", MAIN)
        self.assertIn("display.addAll(alternatives)", MAIN)
        self.assertIn('for(UnifiedLeg leg:legs)mapLegs.put(leg.data)', MAIN)
        self.assertIn('OTHER BOOKMARKS', MAIN)
    def test_distinct_names_in_nested_journey_callbacks(self):
        self.assertIn("result=new ArrayList<>(),otherBookmarks=new ArrayList<>()", MAIN)
        self.assertIn("for(UnifiedLeg displayedLeg:legs)", MAIN)
        self.assertNotIn("for(UnifiedLeg otherBookmarks:legs)", MAIN)
    def test_no_new_periodic_validation(self):
        self.assertEqual(MAIN.count("JourneyConnections.connect("), 1)
        self.assertIn("final String validationMessage=message",MAIN)
if __name__=="__main__": unittest.main()
