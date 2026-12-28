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
        self.assertIn("homeActions.addView(departureGroup,homeControlParams())", row)
        self.assertIn("homeActions.addView(journey,homeControlParams())", row)
        self.assertLess(row.index("homeActions.addView(departureGroup"),row.index("homeActions.addView(journey"))
        self.assertIn("departureGroup.addView(departureBoard,homeSplitLabelParams())", row)
        self.assertIn('favouriteStarButton("Favourites",()->showFavouriteDepartureBoards())', row)

    def test_home_favourites_star_is_filled(self):
        row = MAIN.split(" LinearLayout homeActions=", 1)[1].split("corridorKm=getPreferences", 1)[0]
        self.assertIn("favourites.setImageDrawable(favouriteStarIcon(true,screenTitleColor()))", row)
        self.assertNotIn("favourites.setImageDrawable(favouriteStarIcon(false))", row)
        self.assertIn("button.setImageDrawable(favouriteStarIcon(saved))", MAIN)

    def test_home_shortcut_colours_match(self):
        self.assertIn("favourites.setImageDrawable(favouriteStarIcon(true,screenTitleColor()))", MAIN)
        self.assertIn("finderButton.setTextColor(finderActive?0xfffff4ce:screenTitleColor())", MAIN)
        self.assertIn("return favouriteStarIcon(saved,saved?0xffe6c454:screenTitleColor());", MAIN)
        self.assertIn("star.close();paint.setColor(color);", MAIN)
        self.assertIn("saved?android.graphics.Paint.Style.FILL_AND_STROKE:android.graphics.Paint.Style.STROKE", MAIN)

    def test_explore_and_refresh_swapped(self):
        row = MAIN.split(" void setupStationMap(",1)[1].split("mapHint=new TextView",1)[0]
        self.assertLess(row.index("bar.addView(exploreGroup,homeControlParams())"), row.index("bar.addView(reload,homeControlParams())"))
        self.assertIn("exploreGroup.addView(clear,homeSplitLabelParams())",row)
        self.assertIn('reload.setText("Refresh stations")',row)
        self.assertIn('clear.setText("Explore")',row)
        self.assertIn('reload.setText(exploreMode?"Filters":"Refresh stations")',MAIN)

    def test_matched_split_shortcut_geometry(self):
        self.assertIn("LinearLayout departureGroup=homeSplitGroup()",MAIN)
        self.assertIn("LinearLayout exploreGroup=homeSplitGroup()",MAIN)
        self.assertIn("departureGroup.addView(favourites,homeShortcutParams())",MAIN)
        self.assertIn("exploreGroup.addView(finderButton,homeShortcutParams())",MAIN)
        params=MAIN.split("LinearLayout.LayoutParams homeShortcutParams(){",1)[1].split("void configureHomeSplitLabel",1)[0]
        self.assertIn("new LinearLayout.LayoutParams(0,dp46(44),3)",params)
        self.assertIn("lp.leftMargin=dp46(6)",params)
        self.assertIn("homeSplitLabelParams(){return new LinearLayout.LayoutParams(0,-2,7);}",MAIN)
        column=MAIN.split("LinearLayout.LayoutParams homeControlParams(){",1)[1].split("LinearLayout homeSplitGroup",1)[0]
        self.assertIn("new LinearLayout.LayoutParams(0,-1,1)",column)
        self.assertIn("lp.setMargins(dp46(2),dp46(2),dp46(2),dp46(2))",column)

    def test_favourites_title_and_original_button_actions(self):
        self.assertIn('screenTitle("Favourites",26,R.font.caveat_bold)',MAIN)
        self.assertNotIn('screenTitle("Favourite Departures"',MAIN)
        self.assertIn('clear.setOnClickListener(v->{toggleExplore(clear);',MAIN)
        self.assertIn('reload.setOnClickListener(v->{if(exploreMode)',MAIN)
        self.assertIn('finderButton.setOnClickListener(v->{if(!mapReady)return;',MAIN)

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
