"""Exercise favourite lookup using the actual production SQL, plus UI wiring checks."""
import json
from pathlib import Path
import re
import sqlite3
import unittest

ROOT = Path(__file__).resolve().parents[1] / "app/src/main/java/org/transitexplorer/veilocity"
MAIN = (ROOT / "MainActivity.java").read_text()
BOARD = (ROOT / "UnifiedBoard.java").read_text()

class FavouriteDepartureTests(unittest.TestCase):
    def test_favourite_scope_uses_actual_board_query(self):
        start = MAIN.index('rawQuery("SELECT s.a,s.e,s.c,r.b,t.e,r.e,t.b FROM data s')
        base = re.match(r'rawQuery\(("(?:[^"\\]|\\.)*")', MAIN[start:]).group(1)
        station_sql = json.loads(base) + '1=1'
        sql = station_sql
        clause = re.search(r'routeId==null\?"":(" AND t\.b=\? AND COALESCE\(t\.e,\x27\x27\)=\?")', MAIN[start:]).group(1)
        sql += json.loads(clause)
        with sqlite3.connect(":memory:") as db:
            db.executescript("CREATE TABLE data(feed TEXT,kind TEXT,a TEXT,b TEXT,c TEXT,e TEXT,f TEXT,g TEXT,h TEXT,i TEXT,j TEXT,k TEXT);")
            def insert(feed,kind,a,b,c="",e="",g="",h=""):
                db.execute("INSERT INTO data VALUES(?,?,?,?,?,?,?,?,?,?,?,?)",(feed,kind,a,b,c,e,"",g,h,"","",""))
            for feed in ("GO","YRT"):
                insert(feed,"routes","r92","92",e="3")
                insert(feed,"routes","other","92",e="3")
                for trip,route,head,stop,pickup in [
                    ("early","r92","OSHAWA","00019","0"),
                    ("later","r92","OSHAWA","00019","0"),
                    ("conditional","r92","OSHAWA","00019","2"),
                    ("reverse","r92","YORKDALE","00019","0"),
                    ("wrong_platform","r92","OSHAWA","00020","0"),
                    ("wrong_route","other","OSHAWA","00019","0"),
                    ("arrival_only","r92","OSHAWA","00019","1"),
                ]:
                    insert(feed,"trips",trip,route,e=head)
                    insert(feed,"stop_times",trip,stop,c="08:10:00",e="1",g=pickup)
                    insert(feed,"stop_times",trip,"end",c="08:30:00",e="2",h="0")
            actual = db.execute(sql,("GO","00019","r92","OSHAWA")).fetchall()
            self.assertEqual({r[0] for r in actual},{"early","later","conditional"})
            self.assertTrue(all(r[6]=="r92" for r in actual))
            self.assertEqual({r[0] for r in db.execute(sql,("GO","00019","r92","YORKDALE"))},{"reverse"})
            # A whole station can show multiple services and directions, but
            # still excludes an arrival-only platform call and other agencies.
            station_results=db.execute(station_sql,("GO","00019")).fetchall()
            self.assertEqual({r[0] for r in station_results},
                {"early","later","conditional","reverse","wrong_route"})
    def test_only_favourite_item_names_use_dot_matrix(self):
        screen=MAIN.split("void showFavouriteDepartureBoards(){",1)[1].split("// Home and Journey share",1)[0]
        self.assertEqual(screen.count("digitalBoardLabel("),2)
        self.assertIn("digitalBoardLabel(item.boardingStop()[2],0xfff2e7bf,16)",screen)
        self.assertIn('digitalBoardLabel(item.head.isEmpty()?"Scheduled departures":item.head,0xfff2e7bf,16)',screen)
        self.assertIn('screenTitle("Favourites",26,R.font.caveat_bold)',screen)
        self.assertIn('TextView count=boardLabel("",0xffe6dda3,14)',screen)
        self.assertIn('boardLabel(item.isStation()?"STOPS & STATIONS":"SERVICES",0xffe6dda3,13)',screen)
        self.assertIn("supportText(routeName,0xffe6c454,13,true)",screen)
        self.assertIn("boardLabel(item.boardingStop()[2],0xffdddddd,14)",screen)
        self.assertIn('boardLabel("All scheduled departures · Stop "+item.stop,0xffbbbbbb,12)',screen)
        self.assertIn('boardLabel("Stop "+item.stop,0xffbbbbbb,12)',screen)
        self.assertIn('browse.setText("Departure Board")',screen)

    def test_favourites_are_not_journey_bookmarks(self):
        section=MAIN.split('static final String DEPARTURE_FAVOURITES=',1)[1].split('// Home and Journey share',1)[0]
        self.assertIn('putString(DEPARTURE_FAVOURITES,values.toString())',section)
        self.assertNotIn('departureMarks',section)
        self.assertNotIn('saveEndpoint(',section)
        self.assertNotIn('recordChart(',section)
        self.assertIn('DepartureFavourite.toggle(favourites,item.withStopName(stopName))',section)
        self.assertIn('new UnifiedBoard(this,favourite.boardingStop(),Long.MIN_VALUE,false,false,false,"All",false,favourite).open()',section)
    def test_favourite_board_retains_exact_platform_and_current_window(self):
        self.assertIn('settings.routeId=favourite.routeId;',BOARD)
        self.assertIn('settings.routeHead=favourite.head;',BOARD)
        self.assertIn('settings.routePlatforms=Collections.singletonList(stationStop);',BOARD)
        self.assertIn('settings.favourite=true;',BOARD)
        self.assertIn('LocalDateTime.now(ZoneId.of("America/Toronto"))',BOARD)
        self.assertIn('if(incoming!=Long.MIN_VALUE)',BOARD)
        self.assertIn('a.explorerDepartures(stationStop,stationBody,window,7200,settings)',BOARD)
        self.assertIn('d.routeId=c.getString(6)',MAIN)
    def test_star_survives_responsive_layout_and_updates_on_preference_change(self):
        self.assertIn('new View[]{head,map,bookmark,favourite}',MAIN)
        self.assertIn('destinationRow.addView(favourite,new LinearLayout.LayoutParams(dp46(44),dp46(48)))',MAIN)
        self.assertIn('line.addView(favourite,new LinearLayout.LayoutParams(dp46(48),dp46(48)))',MAIN)
        self.assertIn('DEPARTURE_FAVOURITES.equals(key))paintFavourite.run()',MAIN)
        self.assertIn('button.setImageDrawable(favouriteStarIcon(saved))',MAIN)
    def test_favourite_board_returns_to_library(self):
        self.assertIn("boolean returnToFavourites=departureSessionFavourites&&!journey", MAIN)
        self.assertIn("departureSessionFavourites=true;",MAIN)
        self.assertIn("else if(returnToFavourites)handler.post",MAIN)
        self.assertIn("departureSessionJourney=fromJourney;departureSessionFavourites=false;",MAIN)
    def test_whole_station_uses_unrestricted_board(self):
        constructor=BOARD.split("this.favourite=favourite;",1)[1].split("if(incoming!=Long.MIN_VALUE)",1)[0]
        self.assertIn("if(favourite!=null&&!favourite.isStation()){",constructor)
        self.assertIn("settings.routePlatforms=Collections.singletonList(stationStop);",constructor)
        self.assertIn("routePlatforms==null?boardPlatforms(stop)",MAIN)
        self.assertIn("routePlatforms==null?feed.stationChildStops",MAIN)
    def test_station_and_service_storage_and_legacy_upgrade(self):
        self.assertIn('j.optString("kind","service")',MAIN)
        self.assertIn('if("station".equals(kind))item=DepartureFavourite.station',MAIN)
        self.assertIn('else if("service".equals(kind))item=new DepartureFavourite',MAIN)
        self.assertIn('.put("kind",item.isStation()?"station":"service")',MAIN)
        self.assertIn('item.isStation()?"STOPS & STATIONS":"SERVICES"',MAIN)
        self.assertIn('"All scheduled departures · Stop "+item.stop',MAIN)
    def test_star_on_stop_results_and_station_header(self):
        self.assertIn("a.addStationFavouriteIcon(status,stationStop);",BOARD)
        self.assertIn("if(isTransit())a.addStationFavouriteIcon(marks,data.stop);",BOARD)
        self.assertIn("LinearLayout target=below?markLine:line;",BOARD)
        helper=MAIN.split("ImageButton addStationFavouriteIcon",1)[1].split("void openFavouriteDeparture",1)[0]
        self.assertIn("DepartureFavourite.station(stop[0],stop[1],stop[2])",helper)
        self.assertIn("if(!item.valid())return null",helper)
        self.assertIn("prefs.registerOnSharedPreferenceChangeListener(listener)",helper)
        self.assertIn("prefs.unregisterOnSharedPreferenceChangeListener(listener)",helper)
        self.assertNotIn("departureMarks",helper)
    def test_backups_include_favourites(self):
        backup=(ROOT / "TransitBackup.java").read_text()
        self.assertIn('a.getPreferences(0).getAll().entrySet()',backup)
        self.assertIn('case "string":ed.putString(k,pref.getString("value"))',backup)
if __name__=="__main__":
    unittest.main()
