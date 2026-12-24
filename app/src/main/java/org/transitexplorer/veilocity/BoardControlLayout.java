package org.transitexplorer.veilocity;

/** The single control panel uses compact compass labels on narrow screens. */
final class BoardControlLayout {
    private BoardControlLayout() {}
    static boolean fullCompassLabels(float availableDp,float fontScale){
        if(!Float.isFinite(availableDp)||!Float.isFinite(fontScale)||fontScale<=0)return false;
        return availableDp>=640f*Math.max(1f,fontScale);
    }
}
