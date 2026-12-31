"""Source checks for compact Journey controls and their existing actions."""
from pathlib import Path
import unittest

MAIN = (Path(__file__).resolve().parents[1] / "app/src/main/java/org/transitexplorer/veilocity/MainActivity.java").read_text()

class JourneyActionLabelsTest(unittest.TestCase):
    def test_compact_labels_and_handlers(self):
        self.assertIn('String[] actionLabels={"New","Chart","Save","Load"};', MAIN)
        self.assertIn('Runnable[] journeyActions={()->openNearbyBoard(),()->showAutomaticChartOptions(dialog),()->saveNamedJourney(()->showChart()),()->savedJourneyLibrary()};', MAIN)
        self.assertIn('final Runnable action=journeyActions[i];', MAIN)
        self.assertIn('button.setOnClickListener(v->{if(!chartAction)dialog.dismiss();action.run();});', MAIN)
    def test_clear_retained(self):
        self.assertIn('clear.setText("Clear");', MAIN)
        self.assertIn('clear.setOnClickListener(v->{dialog.dismiss();confirmJourneyChange(()->{clearActiveJourney();showChart();});});', MAIN)
