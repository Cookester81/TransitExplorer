package org.transitexplorer.veilocity;

public final class BoardControlLayoutTest {
    private static int checks;
    private static void check(boolean condition){
        checks++;
        if(!condition)throw new AssertionError("Compass layout check "+checks+" failed");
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
        System.out.println("BoardControlLayout: "+checks+" checks passed");
    }
}
