package org.transitexplorer.veilocity;

/** Run without Android or Gradle: see docs/UNIFIED_BOARD_TEST_PLAN.md. */
public final class CompassFilterTest {
    private static int checks;
    private static void check(boolean ok){
        checks++;
        if(!ok)throw new AssertionError("CompassFilter check "+checks+" failed");
    }
    public static void main(String[] args){
        String[] headings={"← W","→ E","↓ S","↑ N"};
        int[] bits={CompassFilter.WEST,CompassFilter.EAST,CompassFilter.SOUTH,CompassFilter.NORTH};
        for(int i=0;i<headings.length;i++){
            String selected=headings[i];
            check(CompassFilter.bit(selected)==bits[i]);
            check(CompassFilter.toggle(CompassFilter.ALL,selected).equals(selected));
            check(CompassFilter.toggle(selected,selected).equals(CompassFilter.ALL));
            check(CompassFilter.cleared(selected,CompassFilter.ALL));
            check(!CompassFilter.cleared(CompassFilter.ALL,selected));
            check(!CompassFilter.cleared(selected,selected));
            check(CompassFilter.label(bits[i]).equals(selected));
            check(!CompassFilter.matches(selected,CompassFilter.PENDING));
            for(int mask=0;mask<16;mask++){
                check(CompassFilter.matches(selected,mask)==((mask&bits[i])!=0));
                check(CompassFilter.matches(CompassFilter.ALL,mask));
            }
            for(String other:headings)if(!selected.equals(other)){
                check(CompassFilter.toggle(selected,other).equals(other));
                check(!CompassFilter.cleared(selected,other));
            }
        }
        check(CompassFilter.matches(CompassFilter.ALL,CompassFilter.PENDING));
        check(!CompassFilter.cleared(CompassFilter.ALL,CompassFilter.ALL));
        check(CompassFilter.namedMask("Kingston Eastbound @ Glenanna")==CompassFilter.EAST);
        check(CompassFilter.namedMask("Glenanna Southbound @ Kingston")==CompassFilter.SOUTH);
        check(CompassFilter.namedMask("GLENANNA WESTBOUND")==CompassFilter.WEST);
        check(CompassFilter.namedMask("Northbound @ Highway 7")==CompassFilter.NORTH);
        check(CompassFilter.namedMask("Terminal Platform B12")==CompassFilter.UNKNOWN);
        check(CompassFilter.label(CompassFilter.EAST|CompassFilter.WEST).equals("↔ E/W"));
        check(CompassFilter.label(CompassFilter.NORTH|CompassFilter.SOUTH).equals("↕ N/S"));
        check(CompassFilter.label(CompassFilter.EAST|CompassFilter.SOUTH).equals("✥ MULTI"));
        System.out.println("CompassFilter: "+checks+" checks passed");
    }
}
