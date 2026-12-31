"""Actual route-discovery SQL against a small locally constructed GTFS fixture."""
import json, re, sqlite3, unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]/"app/src/main/java/org/transitexplorer/veilocity"
ROUTE=(ROOT/"RouteSearch.java").read_text()
BOARD=(ROOT/"UnifiedBoard.java").read_text()
MAIN=(ROOT/"MainActivity.java").read_text()
def sql(name):
    expr=re.search(r"static final String "+name+r"\s*=\s*(.*?);",ROUTE,re.S).group(1)
    return "".join(json.loads(v) for v in re.findall(r'"(?:[^"\\]|\\.)*"',expr))
class RouteSearchSQL(unittest.TestCase):
    def test_route_number_heads_and_boarding(self):
        with sqlite3.connect(":memory:") as db:
            db.executescript("CREATE TABLE data(feed TEXT,kind TEXT,a TEXT,b TEXT,c TEXT,e TEXT,f TEXT,g TEXT,h TEXT,i TEXT,j TEXT,k TEXT); CREATE INDEX lookup ON data(kind,feed,a);CREATE INDEX stoplookup ON data(kind,feed,b);")
            def row(feed,kind,a,b="",c="",e="",f="",g="",h=""):
                db.execute("INSERT INTO data VALUES(?,?,?,?,?,?,?,?,?,?,?,?)",(feed,kind,a,b,c,e,f,g,h,"","",""))
            row("YRT","routes","r","165","Weston","3")
            row("YRT","routes","r2","1650","Different","3")
            row("TTC","routes","r","165","Other agency","3")
            for feed in ("YRT","TTC"):
                row(feed,"stops","14","Pioneer Village","43.78","-79.53")
                row(feed,"stops","4310","Major Mackenzie / Vellore Woods","43.84","-79.56")
                row(feed,"trips","n","r","service","MAJOR MACKENZIE WEST TERMINAL" if feed=="YRT" else "Wrong agency")
                row(feed,"stop_times","n","14","08:10:00","1","08:10:00","0","1")
                row(feed,"stop_times","n","4310","08:40:00","2","08:40:00","0","0")
            row("YRT","trips","s","r","service","PIONEER VILLAGE")
            row("YRT","stop_times","s","4310","08:00:00","1","08:00:00","0","1")
            row("YRT","stop_times","s","14","08:30:00","2","08:30:00","0","0")
            rows=db.execute(sql("ROUTES_SQL"),("165%",)).fetchall()
            self.assertEqual(len(rows),3) # Java Query.matchesNumber excludes 1650.
            calls=db.execute(sql("CALLS_SQL"),("YRT","r")).fetchall()
            self.assertEqual({(r[0],r[1],r[5]) for r in calls},{
                ("MAJOR MACKENZIE WEST TERMINAL","14",1),
                ("MAJOR MACKENZIE WEST TERMINAL","4310",0),
                ("PIONEER VILLAGE","4310",1),
                ("PIONEER VILLAGE","14",0)})
    def test_route_results_are_not_endpoints(self):
        entry=BOARD.split("private final class RouteEntry",1)[1].split("private void cancelStopSearch",1)[0]
        self.assertIn("filter.routeId=route.id",entry)
        self.assertIn("filter.routeHead=route.head",entry)
        self.assertIn("a.explorerDepartures(",entry)
        self.assertNotIn("setEndpoint(",entry)
        self.assertIn("TRANSIT ROUTES",BOARD)
        self.assertIn("STOPS / ADDRESSES",BOARD)
        self.assertIn("Address · endpoint only",BOARD)
    def test_enter_uses_local_search_and_address_is_explicit(self):
        search=BOARD.split("private void makeJourneySearch",1)[1].split("private void makeBoardControls",1)[0]
        self.assertIn("Look up street address online",search)
        self.assertIn("hideKeyboard();searchStops(); return true;",search)
        self.assertIn("getRepeatCount()==0){hideKeyboard();searchStops();}",search)
    def test_exact_route_head_filter_and_shared_estimates(self):
        self.assertIn("AND t.b=? AND COALESCE(t.e,'')=?",MAIN)
        self.assertIn("filter.routePlatforms",MAIN)
        self.assertIn("hub(target[2])?JourneyConnections.WALK_RADIUS_METRES:150",MAIN)
        self.assertIn('futureEstimates.setChecked(getPreferences(0).getBoolean("futureFallback",true))',MAIN)
        self.assertIn('expiredEstimates.setChecked(getPreferences(0).getBoolean("expiredFallback",true))',MAIN)
        self.assertIn("DIRECT TO DESTINATION",MAIN)
if __name__=="__main__": unittest.main()
