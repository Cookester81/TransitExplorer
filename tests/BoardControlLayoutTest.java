package org.transitexplorer.veilocity;

public final class BoardControlLayoutTest {
    private static int checks;
    private static void check(boolean condition){
        checks++;
        if(!condition)throw new AssertionError("Board layout check "+checks+" failed");
    }
    public static void main(String[] args){
        check(!BoardControlLayout.fullCompassLabels(320,1));
        check(!BoardControlLayout.fullCompassLabels(360,1));
        check(!BoardControlLayout.fullCompassLabels(480,1));
        check(!BoardControlLayout.fullCompassLabels(639,1));
        check(BoardControlLayout.fullCompassLabels(640,1));
        check(BoardControlLayout.fullCompassLabels(900,1));
        check(!BoardControlLayout.fullCompassLabels(640,1.3f));
        check(BoardControlLayout.fullCompassLabels(900,1.3f));
        check(!BoardControlLayout.fullCompassLabels(500,.8f));
        check(!BoardControlLayout.fullCompassLabels(Float.NaN,1));
        check(!BoardControlLayout.fullCompassLabels(900,Float.NaN));
        check(!BoardControlLayout.fullCompassLabels(900,0));
        // Ordinary phone and unfolded tablet: compact 256-dp dialog.
        check(BoardControlLayout.returnPromptWidth(336,88,16,8,256)==256);
        check(BoardControlLayout.returnPromptWidth(960,88,16,8,256)==256);
        check(!BoardControlLayout.stackReturnActions(336,88,16,8));
        // Respect safe viewport width and stack actions when needed.
        check(BoardControlLayout.returnPromptWidth(240,88,16,8,256)==240);
        check(!BoardControlLayout.stackReturnActions(216,88,16,8));
        check(BoardControlLayout.stackReturnActions(215,88,16,8));
        check(BoardControlLayout.returnPromptWidth(190,88,16,8,256)==190);
        // Large measured text can grow the prompt rather than clipping.
        check(BoardControlLayout.returnPromptWidth(960,140,16,8,256)==320);
        check(BoardControlLayout.stackReturnActions(300,140,16,8));
        check(BoardControlLayout.returnPromptWidth(300,140,16,8,256)==256);
        check(BoardControlLayout.returnPromptWidth(260,230,16,8,256)==260);
        // Glyphs retain their previous size, centred in a wider column.
        check(BoardControlLayout.departureGlyphDp(false)==30);
        check(BoardControlLayout.departureGlyphInsetDp(false)==7);
        check(BoardControlLayout.departureGlyphColumnPx(30,7)==44);
        check(BoardControlLayout.departureGlyphDp(true)==26);
        check(BoardControlLayout.departureGlyphInsetDp(true)==4);
        check(BoardControlLayout.departureGlyphColumnPx(26,4)==34);
        // Use the rounded pixel inset on both sides even at fractional density.
        for(float density:new float[]{1f,1.3f,2.625f,3f}){
            for(boolean compact:new boolean[]{false,true}){
                int glyph=Math.round(BoardControlLayout.departureGlyphDp(compact)*density);
                int inset=Math.round(BoardControlLayout.departureGlyphInsetDp(compact)*density);
                int width=BoardControlLayout.departureGlyphColumnPx(glyph,inset);
                check(width-glyph==2*inset);
            }
        }
        System.out.println("BoardControlLayout: "+checks+" checks passed");
    }
}
