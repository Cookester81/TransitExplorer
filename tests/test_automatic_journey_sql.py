"""Exercise the actual Chart SQL expression against a local GTFS fixture."""
import json
import re
import sqlite3
import unittest
from pathlib import Path

SOURCE=Path(__file__).resolve().parents[1]/"app/src/main/java/org/transitexplorer/veilocity"
DATA=(SOURCE/"AutomaticJourneyData.java").read_text()
MAIN=(SOURCE/"MainActivity.java").read_text()

def literal(expr):
    return "".join(json.loads(part) for part in re.findall(r'"(?:[^"\\]|\\.)*"',expr))

class AutomaticJourneySqlTest(unittest.TestCase):
    def test_sql_calendar_and_midnight(self):
        dep=re.search(r'DEP_SECONDS=("[^"]+");',DATA).group(1)
        arr=re.search(r'ARR_SECONDS=("[^"]+");',DATA).group(1)
        active="EXISTS(SELECT 1 FROM data x WHERE x.kind='calendar_dates' AND x.feed=t.feed AND x.a=t.c AND x.b='20261225' AND x.c='1')"
        expr=DATA.split('String sql="SELECT t.a,',1)[1].split(';',1)[0]
        expr='"SELECT t.a,'+expr
        expr=expr.replace('+active+', '+'+json.dumps(active)+'+').replace('DEP_SECONDS',dep).replace('ARR_SECONDS',arr)
        sql=literal(expr)
        with sqlite3.connect(":memory:") as db:
            db.executescript("CREATE TABLE data(feed TEXT, kind TEXT,a TEXT,b TEXT,c TEXT,e TEXT,f TEXT,g TEXT,h TEXT,i TEXT,j TEXT,k TEXT);CREATE INDEX lookup ON data(kind,feed,a);")
            def add(kind,a,b="",c="",e="",f="",g="",h=""):
                db.execute("INSERT INTO data VALUES(?,?,?,?,?,?,?,?,?,?,?,?)",("GO",kind,a,b,c,e,f,g,h,"","",""))
            add("routes","r","94","","3")
            add("stops","A","Origin","43.8","-79.1")
            add("stops","B","Destination","43.8","-79.3")
            add("stops","C","Outside","44.5","-79.3")
            add("trips","trip","r","service","Destination")
            add("trips","off","r","inactive","Destination")
            add("calendar_dates","service","20261225","1")
            add("stop_times","trip","A","24:05:00","2","24:05:00","0","1")
            add("stop_times","trip","B","24:40","11","24:40","1","0")
            add("stop_times","trip","C","24:20:00","3","24:20:00")
            add("stop_times","off","B","24:40:00","1","24:40:00")
            rows=db.execute(sql,("GO",86400,90000,86400,90000,43.0,44.0,-80.0,-79.0)).fetchall()
            self.assertEqual([(r[4],r[5],r[8],r[9]) for r in rows],[("A","2","0","1"),("B","11","1","0")])
            self.assertEqual(rows[0][1:3],("94","3"))
    def test_on_demand_and_preserve_saved_snapshots(self):
        self.assertEqual(MAIN.count("AutomaticJourneyData.search("),1)
        self.assertIn('()->showAutomaticChartOptions(dialog)',MAIN)
        section=MAIN.split("void startAutomaticChart(",1)[1].split("void showCurrentJourney(",1)[0]
        self.assertIn('signal.throwIfCanceled()',section)
        self.assertIn('if(result==null||result.chart==null)',section)
        self.assertIn('putString("chartedJourney",result.chart.toString())',section)
        self.assertNotIn('writeLibrary(',section)
        self.assertIn('getStringSet("departureMarks"',section)
