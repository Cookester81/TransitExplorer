from pathlib import Path
import unittest
ROOT=Path(__file__).resolve().parents[1]/"app/src/main/java/org/transitexplorer/veilocity"
MAIN=(ROOT/"MainActivity.java").read_text()
BOARD=(ROOT/"UnifiedBoard.java").read_text()
class LocationResources(unittest.TestCase):
    def test_one_android_subscription_no_one_shot_requests(self):
        self.assertEqual(MAIN.count("manager.requestLocationUpdates("),1)
        self.assertEqual(MAIN.count("manager.removeUpdates("),1)
        self.assertNotIn("getCurrentLocation(",MAIN)
        self.assertNotIn("requestSingleUpdate(",MAIN)
        self.assertNotIn("locationRequest.cancel",MAIN)
        self.assertIn("LocationCoordinator.OFF",MAIN)
        self.assertIn("locationActivation,750",MAIN)
        self.assertIn("gpsForeground=false;syncSharedLocation()",MAIN)
    def test_queued_lookup_and_release(self):
        self.assertNotIn("newSingleThreadExecutor",MAIN)
        self.assertIn('exploreWorker.executeLatest("explore"',MAIN)
        self.assertIn('finderWorker.executeLatest("finder"',MAIN)
        self.assertIn('worker.executeLatest(searchWorkKey',BOARD)
        self.assertIn('queue.awaitTermination',MAIN)
        self.assertIn('closingFeed.close()',MAIN)
        self.assertIn('disposeJourneyMap(map)',MAIN)
if __name__=="__main__":unittest.main()
