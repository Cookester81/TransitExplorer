package org.transitexplorer.veilocity;

/** Responsive geometry for the board controls and return confirmation. */
final class BoardControlLayout {
    private BoardControlLayout() {}
    static boolean fullCompassLabels(float availableDp,float fontScale){
        if(!Float.isFinite(availableDp)||!Float.isFinite(fontScale)||fontScale<=0)return false;
        return availableDp>=640f*Math.max(1f,fontScale);
    }

    // Dimensions are in pixels here, after Android density/font measurement.
    static boolean stackReturnActions(int availableWidth,int buttonWidth,int padding,int gap){
        return availableWidth<2*buttonWidth+2*padding+gap;
    }
    static int returnPromptWidth(int availableWidth,int buttonWidth,int padding,int gap,int comfortableWidth){
        int needed=2*padding+(stackReturnActions(availableWidth,buttonWidth,padding,gap)
            ?buttonWidth:2*buttonWidth+gap);
        return Math.max(1,Math.min(availableWidth,Math.max(needed,comfortableWidth)));
    }

    // Keep the glyph itself at the existing size and give both sides equal space.
    static int departureGlyphDp(boolean compact){return compact?26:30;}
    static int departureGlyphInsetDp(boolean compact){return compact?4:7;}
    static int departureGlyphColumnPx(int glyphPx,int insetPx){return glyphPx+2*insetPx;}
}
