"""Run the actual stop-mode query against a small GTFS-shaped SQLite fixture."""
import json
from pathlib import Path
import re
import sqlite3
import unittest

JAVA = Path(__file__).resolve().parents[1] / "app/src/main/java/org/transitexplorer/veilocity/BoardTransportMode.java"
def sql(name):
    expr = re.search(r"static final String " + name + r"\s*=\s*(.*?);", JAVA.read_text(), re.S).group(1)
    return "".join(json.loads(v) for v in re.findall(r'"(?:[^"\\]|\\.)*"', expr))

class StopModeSQLTest(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        self.db.executescript("""
        CREATE TABLE data(feed TEXT,kind TEXT,a TEXT,b TEXT,c TEXT,e TEXT,f TEXT,g TEXT,h TEXT,i TEXT,j TEXT,k TEXT);
        CREATE INDEX lookup ON data(kind,feed,a);
        CREATE INDEX stoplookup ON data(kind,feed,b);
        """)
        def row(feed, kind, a, b, e=None, f=None, g=None):
            self.db.execute("INSERT INTO data(feed,kind,a,b,e,f,g) VALUES(?,?,?,?,?,?,?)",
                            (feed,kind,a,b,e,f,g))
        for feed, typ, short, stop, route in [
            ("GO","3","94","same","r1"),
            ("DRT","3","900","same","r1"),
            ("TTC","1","1","platform","r1"),
            ("TTC","3","112","mixed","r2"),
            ("TTC","1","1","mixed","r1"),
            ("GO","2","LE","rail","r2"),
            ("DRT","3","121","terminal","r2"),
        ]:
            row(feed,"routes",route,short,typ)
            trip = route + stop
            row(feed,"trips",trip,route)
            row(feed,"stop_times",trip,stop,"1",g="1" if stop=="terminal" else "0")
        row("TTC","stops","station","Station",f="1")
        row("TTC","stops","platform","Platform",f="0",g="station")
        row("TTC","stops","mixed","Mixed",f="0",g="station")
        row("GO","stops","unserved","Unserved")
        row("OTHER","trips","missing-route","missing")
        row("OTHER","stop_times","missing-route","unknown")
    def tearDown(self):
        self.db.close()
    def routes(self,feed,stop):
        return set(self.db.execute(sql("STOP_ROUTES_SQL"),(feed,stop)))
    def test_feed_identity_and_go_bus(self):
        self.assertEqual(self.routes("GO","same"),{("3","94")})
        self.assertEqual(self.routes("DRT","same"),{("3","900")})
    def test_mixed_mode(self):
        self.assertEqual(self.routes("TTC","mixed"),{("1","1"),("3","112")})
    def test_station_children(self):
        children=[r[0] for r in self.db.execute(sql("CHILD_STOPS_SQL"),("TTC","station"))]
        self.assertEqual(set(children),{"mixed","platform"})
        routes=set().union(*(self.routes("TTC",child) for child in children))
        self.assertEqual(routes,{("1","1"),("3","112")})
    def test_missing_and_unserved(self):
        self.assertEqual(self.routes("GO","unserved"),set())
        self.assertEqual(self.routes("OTHER","unknown"),{(None,None)})
    def test_arrival_only_endpoint(self):
        self.assertEqual(self.routes("DRT","terminal"),{("3","121")})
    def test_rail(self):
        self.assertEqual(self.routes("GO","rail"),{("2","LE")})

if __name__ == "__main__":
    unittest.main()
