"""Source and resource checks for the shared Journey-derived screen palette."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app/src/main/res"
JAVA = ROOT / "app/src/main/java/org/transitexplorer/veilocity"
MAIN = (JAVA / "MainActivity.java").read_text()
BOARD = (JAVA / "UnifiedBoard.java").read_text()
ANDROID = "{http://schemas.android.com/apk/res/android}"

class ScreenPaletteTest(unittest.TestCase):
    def test_preserve_existing_journey_colors(self):
        colors = ET.parse(RES / "values/launcher_colors.xml").getroot()
        self.assertEqual(colors.find("color[@name='screen_title_color']").text, "#E6DDA3")
        self.assertIn("return getColor(R.color.screen_title_color);", MAIN)
        self.assertIn("SCREEN_BORDER_COLOR=0xffe5b52c;", MAIN)

    def test_common_title_color(self):
        self.assertIn("ink.setColor(screenTitleColor())", MAIN)
        self.assertNotIn("brandIcon.setImageTintList(", MAIN)
        self.assertIn("brandIcon.setImageResource(R.drawable.gta_header_icon)", MAIN)
        self.assertIn("title.toUpperCase(Locale.ROOT),screenTitleColor(),size", MAIN)
        self.assertIn('screenTitle("Journey",26,R.font.caveat_bold)', MAIN)
        self.assertNotIn('boardLabel("CURRENT JOURNEY"', MAIN)
        self.assertIn('a.digitalBoardLabel(stationStop==null?"DEPARTURE BOARD":stationStop[2],a.screenTitleColor(),23)', BOARD)
        self.assertIn("boardHeading.setAccessibilityHeading(true)", BOARD)

    def test_shared_border_renderer(self):
        self.assertIn("root.setBackground(goldPanel(0xff15171a,20))", MAIN)
        self.assertIn("panel.setBackground(goldPanel(0xff303236,24))", MAIN)
        self.assertIn("panel.setBackground(a.goldPanel(0xff303236, 20))", BOARD)
        self.assertIn("g.setStroke(dp46(2),SCREEN_BORDER_COLOR)", MAIN)

    def test_bundled_fonts_and_licenses(self):
        self.assertIn("label.setTypeface(getResources().getFont(fontId))", MAIN)
        for name, license_name in (("oxanium_semibold", "Oxanium"), ("caveat_bold", "Caveat")):
            self.assertEqual((RES / "font" / (name + ".ttf")).read_bytes()[:4], b"\x00\x01\x00\x00")
            notice = ROOT / "app/src/main/assets/font_licenses" / (license_name + "-OFL.txt")
            self.assertIn("SIL OPEN FONT LICENSE", notice.read_text().upper())

    def test_map_captions_match_corner_radius(self):
        self.assertIn("MAP_CORNER_RADIUS_DP=20;", MAIN)
        self.assertIn("supportShape(0xff15171a,0,MAP_CORNER_RADIUS_DP)", MAIN)
        self.assertIn("int inset=dp46(MAP_CORNER_RADIUS_DP)", MAIN)
        self.assertIn("caption.setPaddingRelative(inset,caption.getPaddingTop(),inset,caption.getPaddingBottom())", MAIN)
        self.assertIn("alignMapCaption(mapHint);root.addView(mapHint)", MAIN)
        self.assertIn("alignMapCaption(stationGpsStatus);root.addView(stationGpsStatus)", MAIN)

    def test_map_controls_match_title(self):
        for name in ("ic_coffee", "ic_settings", "ic_map_close"):
            vector = ET.parse(RES / "drawable" / (name + ".xml")).getroot()
            paths = list(vector.iter("path"))
            self.assertTrue(paths)
            for path in paths:
                self.assertEqual(path.get(ANDROID + "strokeColor"), "@color/screen_title_color")
        self.assertIn("finderButton.setImageTintList(android.content.res.ColorStateList.valueOf(finderActive?0xfffff4ce:screenTitleColor()))", MAIN)
        self.assertIn("stationExploreButton.setTextColor(exploreMode?0xff30280f:screenTitleColor())", MAIN)

    def test_two_colour_launcher_uses_un_tinted_artwork(self):
        adaptive = ET.parse(RES / "mipmap-anydpi-v26/ic_launcher.xml").getroot()
        self.assertEqual(adaptive.find("foreground").get(ANDROID + "drawable"), "@drawable/launcher_foreground")
        self.assertEqual(adaptive.find("background").get(ANDROID + "drawable"), "@color/launcher_background")
        self.assertEqual(adaptive.find("monochrome").get(ANDROID + "drawable"), "@drawable/launcher_monochrome")
        self.assertFalse((RES / "drawable/launcher_foreground_tinted.xml").exists())
        self.assertFalse((RES / "mipmap-anydpi/ic_launcher.xml").exists())
        for density in ("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"):
            self.assertTrue((RES / f"mipmap-{density}/ic_launcher.png").is_file())
            self.assertTrue((RES / f"drawable-{density}/launcher_foreground.png").is_file())
            self.assertTrue((RES / f"drawable-{density}/launcher_monochrome.png").is_file())


if __name__ == "__main__":
    unittest.main()
