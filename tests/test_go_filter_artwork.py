"""Source-level regression checks for the filter-only composite artwork."""
from pathlib import Path
import unittest

JAVA = Path(__file__).resolve().parents[1] / "app/src/main/java/org/transitexplorer/veilocity"
MAIN = (JAVA / "MainActivity.java").read_text()
BOARD = (JAVA / "UnifiedBoard.java").read_text()
MODE = (JAVA / "BoardTransportMode.java").read_text()

class GoFilterArtworkTest(unittest.TestCase):
    def test_composite_reuses_existing_vehicle_glyphs(self):
        composite = MAIN.split("private void drawGoFilterGlyph", 1)[1].split("void drawTransportGlyph", 1)[0]
        self.assertLess(composite.index('drawTransportGlyph(c,"Train",color)'), composite.index("c.drawLine(37,10,37,32,divider)"))
        self.assertLess(composite.index("c.drawLine(37,10,37,32,divider)"), composite.index('drawTransportGlyph(c,"GO Bus",color)'))
        self.assertIn("transportGlyphCache.put(key,bitmap)", MAIN)

    def test_single_filter_and_unchanged_route_glyphs(self):
        self.assertIn('new String[]{"Train","Subway","Bus"}', BOARD)
        self.assertIn('if(!settings.modes.add(mode))settings.modes.remove(mode);', BOARD)
        self.assertIn('if("Bus".equals(mode)&&"GO".equals(net))return "Train";', MODE)
        self.assertIn('if("GO".equals(network)&&"Bus".equals(mode))return "GO Bus";', MODE)
        self.assertEqual(MAIN.count("transportGlyphDrawable(BoardTransportMode.routeGlyphCategory("), 2)
        self.assertIn('transportGlyphDrawable(go?GO_FILTER_GLYPH:mode,color,go?66:36,32,false)', MAIN)

    def test_composite_fits_small_button(self):
        self.assertIn("Math.min(bounds.width()/(float)w,bounds.height()/(float)h)", MAIN)
        self.assertIn("canvas.drawBitmap(artwork,null,dest,paint)", MAIN)

if __name__ == "__main__":
    unittest.main()
