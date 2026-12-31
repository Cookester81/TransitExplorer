"""Source contracts and a GTFS fixture for the unified board's guided rows."""
from pathlib import Path
import re, sqlite3, unittest
ROOT=Path(__file__).resolve().parents[1]
MAIN=(ROOT/"app/src/main/java/org/transitexplorer/veilocity/MainActivity.java").read_text()
BOARD=(ROOT/"app/src/main/java/org/transitexplorer/veilocity/UnifiedBoard.java").read_text()
class GuidedExplorationTests(unittest.TestCase):
    def test_one_existing_direct_pass(self):
        check=MAIN.split("BoardStop directStop(",1)[1].split("boolean guidedDeparture(",1)[0]
        self.assertEqual(check.count("boardStops(d,guide)"),1)
        self.assertIn("!st.canAlight",check)
        self.assertIn("st.time<d.minute",check)
        self.assertIn("GuidedExploration.meaningful",check)
        self.assertIn("directTargetPoint=point",MAIN)
    def test_groups_and_bookmark_precedence(self):
        self.assertIn('saved?pinnedRows:item.direct!=null?directRows:guidedDeparture(item)?guidedRows:otherRows',MAIN)
        self.assertIn('saved||endpoint?0xff50451b:',MAIN)
        self.assertIn('"TOWARDS DESTINATION"',MAIN)
        self.assertNotIn('indices.sort(Comparator.comparingLong(i->orderedDepartures.get(i).minute))',MAIN)
    def test_browsing_and_endpoint_changes(self):
        self.assertIn('guideDestination=filter.browsing?null:destination',MAIN)
        self.assertIn('guideEnabled=start!=null&&guideDestination!=null',MAIN)
        self.assertIn('if(endChanged||startAvailabilityChanged)reloadOpenBoards()',BOARD)
        self.assertIn('if(role==8||hadStart!=(a.start!=null))reloadOpenBoards()',BOARD)
    def test_coordinates_join_and_alighting_rule(self):
        section=MAIN.split('ArrayList<BoardStop> boardStops(Departure d,boolean positions)',1)[1].split('return result;}',1)[0]
        sql=re.search(r'rawQuery\("([^"]+)"\+\(positions\?"([^"]+)":""\)\+"([^"]+)"',section)
        self.assertIsNotNone(sql)
        query=''.join(sql.groups())
        with sqlite3.connect(':memory:') as db:
            db.executescript('CREATE TABLE data(feed TEXT,kind TEXT,a TEXT,b TEXT,c TEXT,e TEXT,f TEXT,g TEXT,h TEXT,i TEXT,j TEXT,k TEXT);')
            def insert(kind,a,b,c,e,f,g='',h=''):
                db.execute('INSERT INTO data VALUES (?,?,?,?,?,?,?,?,?,?,?,?)',('GO',kind,a,b,c,e,f,g,h,'','',''))
            insert('stops','A','Origin','43.8','-79.1','0')
            insert('stops','B','Terminal','43.81','-79.2','1')
            insert('stops','C','Restricted','43.82','-79.3','0')
            insert('stop_times','T','A','22:00:00','1','22:00:00','0','0')
            insert('stop_times','T','B','22:25:00','2','22:24:00','0','0')
            insert('stop_times','T','C','22:40:00','11','22:39:00','0','1')
            rows=db.execute(query,('GO','T','1')).fetchall()
            self.assertEqual(rows,[('Terminal','22:25:00','22:24:00','B','0','43.81','-79.2','1'),('Restricted','22:40:00','22:39:00','C','1','43.82','-79.3','0')])
        self.assertIn('st.canAlight&&st.time!=Long.MIN_VALUE&&st.time>=d.minute',MAIN)
